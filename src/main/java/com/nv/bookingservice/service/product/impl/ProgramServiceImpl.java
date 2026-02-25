package com.nv.bookingservice.service.product.impl;

import com.nv.bookingservice.api.forms.product.*;
import com.nv.bookingservice.api.view.product.*;
import com.nv.bookingservice.api.view.sale_services.SaleOpenViewList;
import com.nv.bookingservice.api.view.user.UsersInfoView;
import com.nv.bookingservice.infrastructure.constants.*;
import com.nv.bookingservice.infrastructure.exception.NVException;
import com.nv.bookingservice.infrastructure.proxy.UserProxy;
import com.nv.bookingservice.model.Province;
import com.nv.bookingservice.model.document.Region;
import com.nv.bookingservice.model.elk.ContentElk;
import com.nv.bookingservice.model.elk.ProductElk;
import com.nv.bookingservice.model.product.*;
import com.nv.bookingservice.repositories.ProvinceRepository;
import com.nv.bookingservice.repositories.elk.ProductServiceElkRepository;
import com.nv.bookingservice.repositories.elk.custom.ContentElkRepositoryCustom;
import com.nv.bookingservice.repositories.nosql.RegionCustomRepository;
import com.nv.bookingservice.repositories.product.*;
import com.nv.bookingservice.service.NotificationService;
import com.nv.bookingservice.service.product.ProductService;
import com.nv.bookingservice.service.product.ProgramService;
import com.nv.bookingservice.utils.SecurityUtils;
import com.nv.bookingservice.utils.ValidationUtils;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.MathContext;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.nv.bookingservice.infrastructure.constants.Constant.KeyAvailable;

@Slf4j
@Service
@SuppressWarnings({"java:S6204"})
public class ProgramServiceImpl implements ProgramService {

    @Resource
    private ProductRepository productRepository;
    @Resource
    private ProductPackageRepository productPackageRepository;
    @Resource
    private ModelMapper modelMapper;
    @Resource
    private ProductPackageProgramRepository productPackageProgramRepository;
    @Resource
    private UserProxy userProxy;
    @Resource
    private NotificationService notificationService;
    @Resource
    private DayTimeOfPackageRepository dayTimeOfPackageRepository;
    @Resource
    private ObjectPriceRepository objectPriceRepository;
    @Resource
    private ProductPackageProgramConfigRepository productPackageProgramConfigRepository;
    @Resource
    private ProductPackageProgramStagesRepository productPackageProgramStagesRepository;
    @Resource
    private ProductPackageUpPointRepository productPackageUpPointRepository;
    @Resource
    private ProvinceRepository provinceRepository;
    @Resource
    private ContentElkRepositoryCustom contentElkRepositoryCustom;
    @Resource
    private PackageProgramServiceImpl packageProgramServiceImpl;
    @Resource
    private ApprovalReasonRepository approvalReasonRepository;
    @Resource
    private ProductPackageObjectRepository productPackageObjectRepository;
    @Resource
    private ProductServiceElkRepository productServiceElkRepository;
    @Resource
    private RegionCustomRepository regionCustomRepository;
    @Resource
    private ProductService productService;

    @Override
    @Transactional
    public Boolean createProgram(ProgramFormCreate programFormCreate, HttpServletRequest request) {
        LocalDateTime now = LocalDateTime.now();
        Product product = productRepository.findById(programFormCreate.getProductId()).orElseThrow(() -> new NVException(ErrorCode.PRODUCT_NOT_FOUND));
        List<ProgramForm> programForms = programFormCreate.getProgramForms();
        List<Long> packageIds = programForms.stream().map(ProgramForm::getPackageId).toList();
        List<ProductPackage> productPackages = productPackageRepository.findAllById(packageIds);
        if (productPackages.size() != programForms.size()) {
            throw new NVException(ErrorCode.PACKAGE_NOT_FOUND);
        }
        Map<Long, ProductPackage> packageMap = productPackages.stream().collect(Collectors.toMap(ProductPackage::getId, pp -> pp));

        Map<Long, List<DayTimeOfPackage>> map = mapDataDayTimeByPackageId(programFormCreate, packageIds);

        ProductPackageProgram productPackageProgram = new ProductPackageProgram();
        productPackageProgram.setCreatedBy(programFormCreate.getCreatedBy());
        productPackageProgram.setCreatedAt(now);
        productPackageProgram.setCode(genCode());
        productPackageProgram.setProductPackageId(packageIds.stream().map(Objects::toString).collect(Collectors.joining(",")));
        productPackageProgram.setProductId(programFormCreate.getProductId());
        productPackageProgram.setStartDate(programFormCreate.getStartDate());
        productPackageProgram.setEndDate(programFormCreate.getEndDate());
        if (programFormCreate.getStatus() == 0) {
            productPackageProgram.setStatus(0);
        } else {
            productPackageProgram.setStatus(programFormCreate.getStatus());
        }
        Integer typeRole = SecurityUtils.getTypeRole();
        Integer isEditValue = Constant.Account.ADMIN_INTERNAL_TOUR.equals(typeRole) ? 1 : 0;
        if (programFormCreate.getHours() != null) {
            productPackageProgram.setStartHour(String.join(",", programFormCreate.getHours()));
        }
        if (programFormCreate.getProgramForms() != null) {
            List<ProductPackageProgramStages> allStages = new ArrayList<>();
            for (ProgramForm programForm : programForms) {
                ProductPackage productPackage = packageMap.get(programForm.getPackageId());
                if (productPackage == null) {
                    continue;
                }
                List<DayTimeOfPackageForm> allDayTimesInPackage = new ArrayList<>();
                if (programForm.getProductPackageProgramForms() != null) {
                    for (ProductPackageProgramForm pPpF : programForm.getProductPackageProgramForms()) {
                        if (pPpF.getDayTimeOfPackageForms() != null) {
                            allDayTimesInPackage.addAll(pPpF.getDayTimeOfPackageForms());
                        }
                    }
                }

                overLoadWithMoreProgram(map, allDayTimesInPackage, programForm);

                try {
                    if (programForm.getProductPackageProgramForms() != null && !programForm.getProductPackageProgramForms().isEmpty()) {
                        List<ProductPackageProgramStages> productPackageProgramStageList = programForm.getProductPackageProgramForms().stream().map(tPp -> {
                            List<DayTimeOfPackage> dayTimeOfPackages = new ArrayList<>();

                            ValidationUtils.validateText(productPackageProgram.getStatus(), tPp.getName(), ErrorCode.TITLE_REQUIRED, ErrorCode.TITLE_INVALID_FORMAT,ErrorCode.TITLE_REQUIRED_SIZE_200, 200, false);

                            List<ObjectPrice> customerPrices = new ArrayList<>();
                            List<ProductPackageProgramConfig> productPackageProgramConfigs = new ArrayList<>();
                            ProductPackageProgramStages productPackageProgramStage = modelMapper.map(tPp, ProductPackageProgramStages.class);
                            productPackageProgramStage.setCreatedBy(programFormCreate.getCreatedBy());
                            productPackageProgramStage.setCreatedAt(now);
                            productPackageProgramStage.setProductPackage(productPackage);
                            productPackageProgramStage.setProductPackageProgram(productPackageProgram);
                            if (allDayTimesInPackage.size() > 1) {
                                validateNoOverlappingDates(allDayTimesInPackage, programFormCreate.getStartDate(), programFormCreate.getEndDate());
                            }
                            if (tPp.getDayTimeOfPackageForms() != null) {
                                boolean filterDayTime = tPp.getDayTimeOfPackageForms().stream().anyMatch(filter -> filter.getHours() != null);
                                if (programFormCreate.getStatus() != 0 && !filterDayTime) {
                                    throw new NVException(ErrorCode.PACKAGE_HOUR_NOT_EMPTY);
                                }
                                dayTimeOfPackages = tPp.getDayTimeOfPackageForms().stream().map(dTpf -> {
                                    DayTimeOfPackage dayTimeOfPackage = modelMapper.map(dTpf, DayTimeOfPackage.class);
                                    dayTimeOfPackage.setProductPackageProgramStage(productPackageProgramStage);
                                    dayTimeOfPackage.setStartDate(dTpf.getStartDate());
                                    dayTimeOfPackage.setEndDate(dTpf.getEndDate());
                                    if (dTpf.getHours() != null) {
                                        dayTimeOfPackage.setHour(String.join(",", dTpf.getHours()));
                                    }
                                    dayTimeOfPackage.setCreatedBy(programFormCreate.getCreatedBy());
                                    dayTimeOfPackage.setCreatedAt(now);
                                    return dayTimeOfPackage;
                                }).collect(Collectors.toList());
                            }
                            if (tPp.getCustomerPriceForms() != null) {
                                customerPrices = tPp.getCustomerPriceForms().stream().map(cp -> {
                                    ObjectPrice objectPrice = modelMapper.map(cp, ObjectPrice.class);
                                    objectPrice.setProductPackageProgramStage(productPackageProgramStage);
                                    objectPrice.setCreatedBy(programFormCreate.getCreatedBy());
                                    objectPrice.setCreatedAt(now);
                                    if (cp.getPlatformFee() == null) {
                                        objectPrice.setPlatformFee(BigDecimal.ZERO);
                                    }
                                    objectPrice.setIsEdit(isEditValue);
                                    return objectPrice;
                                }).collect(Collectors.toList());
                            }
                            if (tPp.getIgnoreDate() != null) {
                                productPackageProgramConfigs = tPp.getIgnoreDate().stream().map(programDayConfig -> {
                                    ProductPackageProgramConfig config = new ProductPackageProgramConfig();
                                    modelMapper.map(programDayConfig, config);
                                    if (StringUtils.isNotBlank(programDayConfig.getStartDate()) && StringUtils.isNotBlank(programDayConfig.getEndDate()) && programDayConfig.getName().equals(KeyAvailable.IGNORE_TIME_RANGE)) {
                                        String dateJoin = String.join(",", programDayConfig.getStartDate(), programDayConfig.getEndDate());
                                        config.setDate(dateJoin);
                                    }
                                    config.setConfigName(tPp.getName());
                                    if (programDayConfig.getDates() != null) {
                                        config.setDate(String.join(",", programDayConfig.getDates()));
                                    }
                                    config.setCreatedAt(now);
                                    config.setType(tPp.getType());
                                    config.setProductPackageProgramStage(productPackageProgramStage);
                                    config.setType(tPp.getType());
                                    return config;
                                }).collect(Collectors.toList());
                            }
                            productPackageProgramStage.setProductPackageProgramConfigs(productPackageProgramConfigs);
                            productPackageProgramStage.setDayTimeOfPackages(dayTimeOfPackages);
                            productPackageProgramStage.setObjectPrices(customerPrices);
                            return productPackageProgramStage;
                        }).collect(Collectors.toList());
                        allStages.addAll(productPackageProgramStageList);
                        productPackageProgram.setProductPackageProgramStageList(allStages);
                    } else {
                        ProductPackageProgramStages defaultStage = new ProductPackageProgramStages();
                        defaultStage.setProductPackage(productPackage);
                        defaultStage.setProductPackageProgram(productPackageProgram);
                        defaultStage.setCreatedBy(programFormCreate.getCreatedBy());
                        defaultStage.setCreatedAt(now);
                        defaultStage.setDayTimeOfPackages(new ArrayList<>());
                        defaultStage.setObjectPrices(new ArrayList<>());
                        defaultStage.setProductPackageProgramConfigs(new ArrayList<>());
                        allStages.add(defaultStage);
                    }

                } catch (Exception e) {
                    log.error(e.getMessage());
                    throw e;
                }
            }
            productPackageProgram.setProductPackageProgramStageList(allStages);
            productPackageProgramRepository.save(productPackageProgram);
            if (Constant.Account.ADMIN_INTERNAL_TOUR.equals(typeRole) && programFormCreate.getStatus() != 0) {
                LocalDate today = LocalDate.now();
                productPackageProgram.setStatus(2);
                productPackageProgramRepository.save(productPackageProgram);
                ProductElk productElk = productServiceElkRepository.findById(product.getId()).orElseThrow(() -> new NVException(ErrorCode.PRODUCT_NOT_FOUND));
                if (productPackageProgram.getEndDate() == null || !productPackageProgram.getEndDate().isBefore(today)) {
                    productElk.setRun(1);
                    productServiceElkRepository.save(productElk);
                }
                List<Long> stageIdsFinal = productPackageProgram.getProductPackageProgramStageList()
                        .stream()
                        .map(ProductPackageProgramStages::getId)
                        .toList();
                Long objectPriceList = objectPriceRepository.countObjectPriceMissingPlatformFeeByProgramStageIds(stageIdsFinal);
                if (objectPriceList > 0) {
                    throw new NVException(ErrorCode.PLATFORM_FEE_REQUIRED);
                }
            }
            if (programFormCreate.getStatus() != 0) {
                String className = this.getClass().getSimpleName();
                String methodName = Thread.currentThread().getStackTrace()[1].getMethodName();
                notificationService.sendInternalNotification(product, productPackageProgram, request, MailType.APPROVE_PROGRAM.getCode(), String.join(" - ", List.of(methodName, className)));
            }
            return true;

        }
        return false;
    }

    public String genCode() {
        LocalDate now = LocalDate.now();
        String timePart = now.format(DateTimeFormatter.ofPattern("yyMM"));
        String prefix = "OS_" + timePart;

        String maxCode = productPackageProgramRepository.findMaxCodeByPrefix(prefix);

        int nextSequence = 0;
        if (maxCode != null && maxCode.length() >= 4) {
            String suffix = maxCode.substring(maxCode.length() - 4);
            try {
                int currentSequence = Integer.parseInt(suffix);
                nextSequence = currentSequence + 1;
            } catch (NumberFormatException e) {
                log.error(e.getMessage());
            }
        }
        if (nextSequence > 9999) {
            nextSequence = 0;
        }
        return prefix + "_" + String.format("%04d", nextSequence);
    }

    private void validateNoOverlappingDates(List<DayTimeOfPackageForm> list, LocalDate startDate, LocalDate endDate) {
        if (list.isEmpty()) return;

        List<DayTimeOfPackageForm> sortedList = new ArrayList<>(list);
        sortedList.sort(Comparator.comparing(DayTimeOfPackageForm::getStartDate));

        for (int i = 0; i < sortedList.size(); i++) {
            DayTimeOfPackageForm current = sortedList.get(i);
            LocalDate currentStart = current.getStartDate();
            LocalDate currentEnd = normalizeEndDate(current);

            if (currentStart.isAfter(currentEnd)) {
                throw new NVException(ErrorCode.START_DATE_AFTER_END_DATE);
            }
            if (currentStart.isBefore(startDate) || currentEnd.isAfter(endDate)) {
                throw new NVException(ErrorCode.PACKAGE_DATE_OUT_OF_RANGE);
            }

            if (i < sortedList.size() - 1) {
                DayTimeOfPackageForm next = sortedList.get(i + 1);

                if (isOverlapNew(current.getStartDate(), current.getEndDate(), next.getStartDate(), next.getEndDate())) {

                    List<String> h1 = current.getHours();
                    List<String> h2 = next.getHours();

                    boolean isHourOverlap;

                    if (h1 == null || h1.isEmpty() || h2 == null || h2.isEmpty()) {
                        isHourOverlap = true;
                    } else {
                        isHourOverlap = h1.stream().anyMatch(h2::contains);
                    }

                    if (isHourOverlap) {
                        throw new NVException(ErrorCode.PACKAGE_DATE_OVERLAP);
                    }
                }
            }
        }
    }

    private boolean isOverlapNew(LocalDate a, LocalDate b, LocalDate c, LocalDate d) {
        LocalDate aEnd = b != null ? b : a;

        LocalDate bEnd = d != null ? d : c;

        return !aEnd.isBefore(c) && !bEnd.isBefore(a);
    }

    private boolean isOverlap(DayTimeOfPackageForm a, DayTimeOfPackageForm b) {
        LocalDate aStart = a.getStartDate();
        LocalDate aEnd = normalizeEndDate(a);

        LocalDate bStart = b.getStartDate();
        LocalDate bEnd = normalizeEndDate(b);

        return !aEnd.isBefore(bStart) && !bEnd.isBefore(aStart);
    }

    private LocalDate normalizeEndDate(DayTimeOfPackageForm d) {
        return d.getEndDate() != null ? d.getEndDate() : d.getStartDate();
    }

    @Override
    public Page<SaleOpenViewList> getSaleOpenService(String name, String code, List<String> serviceType, LocalDate startDate, LocalDate endDate, List<Integer> status, Pageable pageable) {
        try {
            if (status != null && status.isEmpty()) {
                status = null;
            }
            if (serviceType != null && serviceType.isEmpty()) {
                serviceType = null;
            }
            List<UsersInfoView> userData = new ArrayList<>();
            String uuidAccount = SecurityUtils.getUuidKeycloak();
            String filterUuidAccount = uuidAccount;
            Integer typeRole = SecurityUtils.getTypeRole();
            boolean isAdmin = Constant.Account.ADMIN_INTERNAL_TOUR.equals(typeRole);

            Integer excludeStatus = null;
            List<String> merchantUuids = null;
            if (isAdmin) {
                excludeStatus = 0;
                filterUuidAccount = null;
                MerchantSearchData merchantData = userProxy.searchMerchantByName(name, 0, 20);
                if (merchantData != null
                        && merchantData.getData() != null
                        && !merchantData.getData().isEmpty()) {

                    merchantUuids = merchantData.getData()
                            .stream()
                            .map(MerchantSearchItem::getUuidAccount)
                            .toList();
                }
            }
            Page<ProductPackageProgram> programList = productPackageProgramRepository.searchProgram(
                    name,
                    serviceType,
                    startDate,
                    endDate,
                    status,
                    filterUuidAccount,
                    pageable,
                    excludeStatus,
                    merchantUuids,
                    uuidAccount
            );
            List<String> userIds = programList.stream()
                    .map(ProductPackageProgram::getCreatedBy)
                    .toList();
            if (!userIds.isEmpty()) {
                userData = userProxy.getUsers(userIds);
            }

            Map<String, List<ProductPackage>> codeToPackageNames =
                    programList.stream()
                            .collect(Collectors.toMap(
                                    ProductPackageProgram::getProductPackageId,
                                    p -> productPackageRepository.findAllById(
                                            Arrays.stream(p.getProductPackageId().split(","))
                                                    .map(Long::valueOf)
                                                    .toList()
                                    ),
                                    (existing, replacement) -> existing
                            ));

            List<Long> productIds = programList.stream().map(ProductPackageProgram::getProductId).collect(Collectors.toList());
            List<Product> productList = productRepository.findAllById(productIds);
            Map<Long, Product> productMap = productList.stream().collect(Collectors.toMap(Product::getId, p -> p));

            Map<String, String> mapName = userData.stream().collect(Collectors.toMap(UsersInfoView::getUuid, UsersInfoView::getName));

            List<SaleOpenViewList> view = programList.stream().map(data -> {
                List<ProductPackageObject> objectList = productPackageObjectRepository.findByProductPackageId(
                        Arrays.stream(data.getProductPackageId().split(","))
                                .map(Long::valueOf)
                                .toList());

                Map<Long, Map<Long, BigDecimal>> mapBasePrices = objectList.stream()
                        .collect(Collectors.groupingBy(
                                ProductPackageObject::getObjectId,
                                Collectors.toMap(
                                        ProductPackageObject::getProductPackageId, // Key con là PackageId
                                        obj -> obj.getListPrice() != null ? obj.getListPrice() : BigDecimal.ZERO,
                                        (existing, replacement) -> existing
                                )
                        ));

                SaleOpenViewList item = modelMapper.map(data, SaleOpenViewList.class);
                List<String> packageNames = codeToPackageNames.getOrDefault(data.getProductPackageId(), new ArrayList<>()).stream()
                        .map(ProductPackage::getName).collect(Collectors.toList());
                Product product = productMap.get(data.getProductId());
                if (product != null) {
                    item.setName(product.getName());
                    if (product.getProductType() != null) {
                        item.setServiceType(product.getProductType().getName());
                    }
                }
                item.setCreatedBy(mapName.get(data.getCreatedBy()));
                item.setStartDate(data.getStartDate());
                item.setEndDate(data.getEndDate());
                List<BigDecimal> calculatedPrices = data.getProductPackageProgramStageList()
                        .stream()
                        .flatMap(ppp -> ppp.getObjectPrices().stream())
                        .flatMap(op -> { // Dùng flatMap thay vì flatMapToDouble
                            Map<Long, BigDecimal> packagePrices = mapBasePrices.get(op.getObjectId());

                            if (packagePrices == null || packagePrices.isEmpty()) {
                                return java.util.stream.Stream.empty();
                            }

                            Long targetPackageId = op.getProductPackageProgramStage().getProductPackageId();
                            BigDecimal basePrice = packagePrices.get(targetPackageId);

                            if (basePrice == null) {
                                return java.util.stream.Stream.empty();
                            }

                            BigDecimal opPrice = op.getPrice() != null ? op.getPrice() : BigDecimal.ZERO;
                            int unit = op.getUnit() != null ? op.getUnit() : 0;
                            int method = op.getPricingMethod() != null ? op.getPricingMethod() : 1;

                            BigDecimal platformFee = op.getPlatformFee() != null ? op.getPlatformFee() : BigDecimal.ZERO;
                            int platformUnit = op.getPlatformUnit() != null ? op.getPlatformUnit() : 0;

                            BigDecimal finalPrice;

                            if (unit == 0) {
                                if (method == 0) finalPrice = basePrice.add(opPrice);
                                else finalPrice = basePrice.subtract(opPrice);
                            } else {
                                BigDecimal percentageAmount = basePrice.multiply(opPrice)
                                        .divide(BigDecimal.valueOf(100), MathContext.DECIMAL128);

                                if (method == 0) finalPrice = basePrice.add(percentageAmount);
                                else finalPrice = basePrice.subtract(percentageAmount);
                            }

                            if (isAdmin && op.getPlatformFee() != null) {
                                if (platformUnit == 0) {
                                    finalPrice = finalPrice.add(platformFee);
                                } else {
                                    BigDecimal feeAmount = finalPrice.multiply(platformFee)
                                            .divide(BigDecimal.valueOf(100), MathContext.DECIMAL128);
                                    finalPrice = finalPrice.add(feeAmount);
                                }
                            }

                            if (finalPrice.compareTo(BigDecimal.ZERO) < 0) {
                                return java.util.stream.Stream.of(BigDecimal.ZERO);
                            }

                            return java.util.stream.Stream.of(finalPrice);
                        })
                        .collect(Collectors.toList());

                if (!calculatedPrices.isEmpty()) {
                    item.setMinPrice(Collections.min(calculatedPrices));
                    item.setMaxPrice(Collections.max(calculatedPrices));
                } else {
                    List<BigDecimal> basePriceList = mapBasePrices.values().stream()
                            .flatMap(m -> m.values().stream())
                            .filter(Objects::nonNull)
                            .collect(Collectors.toList());

                    if (!basePriceList.isEmpty()) {
                        item.setMinPrice(Collections.min(basePriceList));
                        item.setMaxPrice(Collections.max(basePriceList));
                    } else {
                        item.setMinPrice(BigDecimal.ZERO);
                        item.setMaxPrice(BigDecimal.ZERO);
                    }
                }

                item.setPackageAppliedName(packageNames);
                return item;
            }).toList();

            return new PageImpl<>(view, pageable, programList.getTotalElements());
        } catch (Exception e) {
            log.error("Error calculating sale open prices: ", e);
            throw new NVException(ErrorCode.LIST_PROGRAM_ERROR);
        }
    }

    @Override
    public ProgramFormCreate getSaleOpenServiceDetail(Long id) {
        try {
            ProductPackageProgram detailProgram = productPackageProgramRepository.findById(id).orElseThrow(() -> new NVException(ErrorCode.PROGRAM_NOT_FOUND));

            Product detailProduct = productRepository.findById(detailProgram.getProductId()).orElseThrow(() -> new NVException(ErrorCode.PRODUCT_NOT_FOUND));
            ProgramFormCreate view = modelMapper.map(detailProduct, ProgramFormCreate.class);
            if (detailProgram.getStartHour() != null) {
                List<String> timeHourProduct = Arrays.stream(detailProgram.getStartHour().split(",")).map(String::trim).collect(Collectors.toList());
                view.setHours(timeHourProduct);
            } else {
                view.setHours(new ArrayList<>());
            }
            view.setProductId(detailProduct.getId());
            view.setStartDate(detailProgram.getStartDate());
            view.setEndDate(detailProgram.getEndDate());
            view.setProgramId(detailProgram.getId());
            view.setCode(detailProgram.getCode());
            if (Objects.equals(detailProgram.getStatus(), ProgramStatus.REJECTED.getValue())) {
                approvalReasonRepository
                        .findTopByTargetTypeAndTargetIdAndStatusOrderByCreatedAtDesc(
                                ApprovalTargetType.PROGRAM,
                                detailProgram.getId(),
                                ProgramStatus.REJECTED.getValue()
                        )
                        .ifPresent(ar -> view.setReasonReject(ar.getReason()));
            }
            view.setStatus(detailProgram.getStatus());
            Set<String> allUserIds = detailProgram.getProductPackageProgramStageList().stream()
                    .flatMap(pp -> pp.getObjectPrices().stream())
                    .map(ObjectPrice::getCreatedBy)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            Map<String, UsersInfoView> userMap;
            if (!allUserIds.isEmpty()) {
                List<UsersInfoView> users = userProxy.getUsers(new ArrayList<>(allUserIds));
                if (users != null) {
                    userMap = users.stream()
                            .collect(Collectors.toMap(
                                    UsersInfoView::getUuid,
                                    Function.identity(),
                                    (existing, replacement) -> existing
                            ));
                } else {
                    userMap = new HashMap<>();
                }
            } else {
                userMap = new HashMap<>();
            }
            Map<Long, List<ProductPackageProgramForm>> map = detailProgram.getProductPackageProgramStageList()
                    .stream()
                    .collect(Collectors.groupingBy(
                            ProductPackageProgramStages::getProductPackageId,
                            Collectors.mapping(
                                    pp -> {
                                        ProductPackageProgramForm form = new ProductPackageProgramForm();
                                        String createdBy = pp.getObjectPrices().stream()
                                                .map(ObjectPrice::getCreatedBy)
                                                .filter(Objects::nonNull)
                                                .findFirst()
                                                .orElse(null);
                                        if (createdBy != null && userMap.containsKey(createdBy)) {
                                            UsersInfoView user = userMap.get(createdBy);
                                            form.setIsAdmin(Constant.Account.ADMIN_INTERNAL_TOUR.equals(user.getTypeRole()));
                                        } else {
                                            form.setIsAdmin(false);
                                        }
                                        Integer getIsEdit = pp.getObjectPrices().stream()
                                                .map(ObjectPrice::getIsEdit)
                                                .filter(Objects::nonNull)
                                                .findFirst()
                                                .orElse(null);
                                        Map<Long, List<ProductPackageProgramConfig>> configMap = pp.getProductPackageProgramConfigs()
                                                .stream()
                                                .collect(Collectors.groupingBy(ProductPackageProgramConfig::getProductPackageProgramStageId));
                                        String name = Optional.of(pp.getProductPackageProgramConfigs())
                                                .orElse(Collections.emptyList())
                                                .stream()
                                                .filter(Objects::nonNull)
                                                .map(ProductPackageProgramConfig::getConfigName)
                                                .filter(n -> n != null && !n.trim().isEmpty())
                                                .findFirst()
                                                .orElse(null);
                                        Integer type = Optional.of(pp.getProductPackageProgramConfigs())
                                                .orElse(Collections.emptyList())
                                                .stream()
                                                .filter(Objects::nonNull)
                                                .map(ProductPackageProgramConfig::getType)
                                                .filter(Objects::nonNull)
                                                .findFirst()
                                                .orElse(null);
                                        List<ProductPackageProgramForm.ProgramDayConfig> configs;
                                        configs =
                                                configMap.values()
                                                        .stream()
                                                        .flatMap(List::stream)
                                                        .map(cfg -> {
                                                            ProductPackageProgramForm.ProgramDayConfig dayConfig = modelMapper.map(cfg, ProductPackageProgramForm.ProgramDayConfig.class);
                                                            if (KeyAvailable.IGNORE_TIME_RANGE.equals(cfg.getName()) && cfg.getDate() != null && !cfg.getDate().isEmpty()) {
                                                                String[] parts = cfg.getDate().split(",");
                                                                if (parts.length > 0)
                                                                    dayConfig.setStartDate(parts[0].trim());
                                                                if (parts.length > 1)
                                                                    dayConfig.setEndDate(parts[1].trim());
                                                            } else if (KeyAvailable.IGNORE_OPTION.equals(cfg.getName()) && cfg.getDate() != null && !cfg.getDate().isEmpty()) {
                                                                dayConfig.setDates(Arrays.stream(cfg.getDate().split(","))
                                                                        .map(String::trim)
                                                                        .collect(Collectors.toList()));
                                                            }
                                                            if (cfg.getIsActive() == null) {
                                                                dayConfig.setIsActive(false);
                                                            }
                                                            return dayConfig;
                                                        })
                                                        .toList();
                                        List<DayTimeOfPackageForm> dayTimeOfPackageForms = pp.getDayTimeOfPackages().stream().map(dayTimeOfPackage -> {
                                            DayTimeOfPackageForm dayTimeOfPackageForm = modelMapper.map(dayTimeOfPackage, DayTimeOfPackageForm.class);
                                            if (dayTimeOfPackage.getHour() != null) {
                                                dayTimeOfPackageForm.setHours(Arrays.asList(dayTimeOfPackage.getHour().split(",")));
                                            }
                                            return dayTimeOfPackageForm;
                                        }).toList();

                                        List<CustomerPriceForm> customerPriceForms = pp.getObjectPrices()
                                                .stream()
                                                .map(objectPrice ->
                                                        modelMapper.map(objectPrice, CustomerPriceForm.class))
                                                .toList();
                                        form.setId(pp.getId());
                                        form.setName(name);
                                        form.setType(type);
                                        form.setIgnoreDate(configs);
                                        form.setDayTimeOfPackageForms(dayTimeOfPackageForms);
                                        form.setCustomerPriceForms(customerPriceForms);
                                        form.setIsEdit(getIsEdit);
                                        return form;
                                    },
                                    Collectors.toList()
                            ))
                    );
            List<ProgramForm> programForms = map.entrySet()
                    .stream()
                    .map(e -> {
                        ProgramForm pf = new ProgramForm();
                        pf.setPackageId(e.getKey());
                        pf.setProductPackageProgramForms(e.getValue());
                        return pf;
                    })
                    .toList();
            view.setProgramForms(programForms);
            view.setCreatedBy(detailProgram.getCreatedBy());
            return view;
        } catch (NVException e) {
            log.error(e.getMessage(), e);
            return null;
        }
    }

    @Override
    public Page<ProgramListItemSelect> getProgramListSelect(Long id, Pageable pageable) {
        List<ProductPackage> productPackageList = productPackageRepository.findByProduct_Id(id);
        List<ProgramListItemSelect> listItemSelects = productPackageList.stream().map(data -> modelMapper.map(data, ProgramListItemSelect.class)).toList();
        return new PageImpl<>(listItemSelects, pageable, productPackageList.size());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateProgram(ProgramFormCreate form, HttpServletRequest request) {
        try {

            Integer typeRole = SecurityUtils.getTypeRole();
            ProductPackageProgram program = productPackageProgramRepository.findById(form.getProgramId())
                    .orElseThrow(() -> new NVException(ErrorCode.PRODUCT_PACKAGE_PROGRAM_NOT_FOUND));
            Boolean checkStartDate = productPackageProgramRepository.checkStartDate(form.getStartDate(), form.getProductId());
            if(Boolean.TRUE.equals(checkStartDate)){
                throw new NVException(ErrorCode.START_DATE_CONFLICT);
            }
            Integer oldStatus = program.getStatus();
            LocalDateTime now = LocalDateTime.now();
            updateProgramInfo(program, form, now);
            boolean isChanged = hasProgramChanged(program, form);
            List<Long> stageIds = form.getProgramForms().stream()
                    .flatMap(p -> p.getProductPackageProgramForms().stream())
                    .map(ProductPackageProgramForm::getId)
                    .filter(Objects::nonNull)
                    .toList();

            List<Long> packageIds = form.getProgramForms().stream().map(ProgramForm::getPackageId).toList();
            Map<Long, List<DayTimeOfPackage>> map = mapDataDayTimeByPackageId(form, packageIds);
            for (ProgramForm pf : form.getProgramForms()) {
                if (pf.getProductPackageProgramForms() == null) continue;

                List<DayTimeOfPackageForm> dayTimesOfCurrentPackage = pf.getProductPackageProgramForms().stream()
                        .flatMap(ppf -> ppf.getDayTimeOfPackageForms() != null ? ppf.getDayTimeOfPackageForms().stream() : Stream.empty())
                        .toList();
                if (!dayTimesOfCurrentPackage.isEmpty()) {
                    validateNoOverlappingDates(dayTimesOfCurrentPackage, form.getStartDate(), form.getEndDate());
                }
            }
            Map<Long, ProductPackageProgramStages> stageMap =
                    loadStages(stageIds);

            processProgramForms(form, program, stageMap, now, stageIds, typeRole, map);

            //Nếu là admin nội bộ thì duyệt luôn
            if (Constant.Account.ADMIN_INTERNAL_TOUR.equals(typeRole) && form.getStatus() != 0) {
                program.setStatus(2);
                program.setUpdatedAt(now);
                LocalDate today = LocalDate.now();
                productPackageProgramRepository.save(program);
                packageProgramServiceImpl.sendNotificationSubmitForApproval(program.getProduct(), program, null);
                ProductElk productElk = productServiceElkRepository.findById(program.getProductId())
                        .orElseThrow(() -> new NVException(ErrorCode.PRODUCT_NOT_FOUND));
                if (program.getEndDate() == null || !program.getEndDate().isBefore(today)) {
                    productElk.setRun(1);
                    productServiceElkRepository.save(productElk);
                }
                productService.findUserViewProduct(program.getId());
            }
            if (Constant.Account.ADMIN_MERCHANT.equals(typeRole)) {
                String className = this.getClass().getSimpleName();
                String methodName = Thread.currentThread().getStackTrace()[1].getMethodName();
                String info = String.join(" - ", List.of(methodName, className));
                notificationService.sendInternalNotification(program.getProduct(), program, request, MailType.APPROVE_PROGRAM.getCode(), info);
                if (oldStatus == 4) {
                    if (isChanged) {
                        program.setStatus(1);
                        notificationService.sendInternalNotification(program.getProduct(), program, request, MailType.APPROVE_PROGRAM.getCode(), info);
                    } else {
                        program.setStatus(2);
                        LocalDate today = LocalDate.now();
                        if (!program.getStartDate().isAfter(today) && (program.getEndDate() == null || !program.getEndDate().isBefore(today))) {
                            ProductElk productElk = productServiceElkRepository.findById(program.getProductId()).orElse(null);
                            if (productElk != null) {
                                productElk.setRun(1);
                                productServiceElkRepository.save(productElk);
                            }
                        }
                    }
                }
            }
            return true;
        }catch (Exception e){
            log.error(e.getMessage());
            throw new NVException(e.getMessage());
        }

    }

    private Map<Long, List<DayTimeOfPackage>> mapDataDayTimeByPackageId(ProgramFormCreate form, List<Long> packageIds) {
        List<Integer> activeStatuses = List.of(1, 2, 3, 4);

        List<ProductPackageProgram> activePrograms = productPackageProgramRepository
                .findByProductIdAndStatusIn(form.getProductId(), activeStatuses);

        if (form.getProgramId() != null) {
            activePrograms = activePrograms.stream()
                    .filter(p -> !p.getId().equals(form.getProgramId()))
                    .toList();
        }

        List<ProductPackageProgram> potentialConflictPrograms = activePrograms.stream()
                .filter(ppp -> {
                    LocalDate pStart = ppp.getStartDate();
                    LocalDate pEnd = ppp.getEndDate() != null ? ppp.getEndDate() : pStart;
                    return !form.getStartDate().isAfter(pEnd) && !form.getEndDate().isBefore(pStart);
                })
                .toList();
        Map<Long, List<DayTimeOfPackage>> dbDataByPackage = potentialConflictPrograms.stream()
                .flatMap(prog -> prog.getProductPackageProgramStageList().stream())
                .filter(stage -> stage.getProductPackageId() != null)
                .collect(Collectors.groupingBy(
                        ProductPackageProgramStages::getProductPackageId,
                        Collectors.flatMapping(
                                stage -> stage.getDayTimeOfPackages().stream(),
                                Collectors.toList()
                        )
                ));

        if (!potentialConflictPrograms.isEmpty()) {
            for (ProgramForm programForm : form.getProgramForms()) {
                Long packageId = programForm.getPackageId();
                if (packageId == null) continue;

                List<DayTimeOfPackageForm> incomingDayTimes = new ArrayList<>();
                if (programForm.getProductPackageProgramForms() != null) {
                    incomingDayTimes = programForm.getProductPackageProgramForms().stream()
                            .flatMap(ppf -> ppf.getDayTimeOfPackageForms() != null ? ppf.getDayTimeOfPackageForms().stream() : Stream.empty())
                            .toList();
                }

                List<DayTimeOfPackage> dbDayTimes = dbDataByPackage.get(packageId);

                if (dbDayTimes != null && !dbDayTimes.isEmpty() && !incomingDayTimes.isEmpty()) {
                    if (isDeepTimeOverlap(dbDayTimes, incomingDayTimes)) {
                        log.error("Conflict found for Package ID: {}", packageId);
                        throw new NVException(ErrorCode.PACKAGE_PROGRAM_DATE_OVERLAP);
                    }
                }
            }
        }
        return activePrograms.stream()
                .flatMap(program -> program.getProductPackageProgramStageList().stream())
                .filter(stage -> packageIds.contains(stage.getProductPackageId()))
                .flatMap(stage ->
                        stage.getDayTimeOfPackages().stream()
                                .map(d -> Map.entry(stage.getProductPackageId(), d))
                )
                .collect(Collectors.groupingBy(
                        Map.Entry::getKey,
                        Collectors.mapping(Map.Entry::getValue, Collectors.toList())
                ));
    }

    private boolean isDeepTimeOverlap(List<DayTimeOfPackage> dbList, List<DayTimeOfPackageForm> formList) {
        for (DayTimeOfPackage dbItem : dbList) {
            LocalDate dbStart = dbItem.getStartDate();
            LocalDate dbEnd = dbItem.getEndDate() != null ? dbItem.getEndDate() : dbStart;

            for (DayTimeOfPackageForm formItem : formList) {
                LocalDate formStart = formItem.getStartDate();
                LocalDate formEnd = formItem.getEndDate() != null ? formItem.getEndDate() : formStart;

                boolean isDateOverlap = !formStart.isAfter(dbEnd) && !formEnd.isBefore(dbStart);

                if (isDateOverlap) {
                    String dbHourStr = dbItem.getHour();

                    List<String> formHours = formItem.getHours();

                    if (dbHourStr == null || dbHourStr.isEmpty() || formHours == null || formHours.isEmpty()) {
                        return true;
                    }

                    List<String> dbHourList = Arrays.stream(dbHourStr.split(","))
                            .map(String::trim)
                            .toList();

                    boolean isHourOverlap = formHours.stream()
                            .anyMatch(fh -> dbHourList.contains(fh.trim()));

                    if (isHourOverlap) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
    private void updateProgramInfo(ProductPackageProgram program, ProgramFormCreate form, LocalDateTime now) {
        program.setStartDate(form.getStartDate());
        program.setEndDate(form.getEndDate());
        program.setUpdatedAt(now);
        if (form.getStatus() == 0) {
            program.setStatus(0);
        } else {
            program.setStatus(1);

        }

        if (ObjectUtils.isNotEmpty(form.getHours())) {
            program.setStartHour(String.join(",", form.getHours()));
        }
    }

    private Map<Long, ProductPackageProgramStages> loadStages(List<Long> stageIds) {
        return productPackageProgramStagesRepository.findAllById(stageIds)
                .stream()
                .collect(Collectors.toMap(
                        ProductPackageProgramStages::getId,
                        Function.identity()
                ));
    }

    private void processProgramForms(ProgramFormCreate form, ProductPackageProgram program, Map<Long, ProductPackageProgramStages> stageMap,
                                     LocalDateTime now, List<Long> stageIds, Integer typeRole, Map<Long, List<DayTimeOfPackage>> map) {
        try {
            List<Long> formStageIds = form.getProgramForms().stream()
                    .filter(Objects::nonNull)
                    .flatMap(pf -> pf.getProductPackageProgramForms() != null ? pf.getProductPackageProgramForms().stream() : Stream.empty())
                    .map(ProductPackageProgramForm::getId)
                    .filter(Objects::nonNull)
                    .toList();
            List<Long> idToDelete = program.getProductPackageProgramStageList().stream().map(ProductPackageProgramStages::getId).toList();
            List<Long> stagesToDelete = idToDelete.stream()
                    .filter(dbId -> !formStageIds.contains(dbId))
                    .toList();

            if (!stagesToDelete.isEmpty()) {
                dayTimeOfPackageRepository.deleteByProductPackageProgramStage_IdIn(stagesToDelete);
                objectPriceRepository.deleteByProductPackageProgramStage_IdIn(stagesToDelete);
                productPackageProgramConfigRepository.deleteByProductPackageProgramStageIdIn(stagesToDelete);
                productPackageProgramStagesRepository.deleteByProductPackageProgramStageIdIn(stagesToDelete);

                stagesToDelete.forEach(stageMap::remove);
            }
            List<Long> allDayTimeIdsToUpdate = new ArrayList<>();
            Map<Long, DayTimeOfPackageForm> mapDayTimeUpdate = new HashMap<>();

            List<Long> allPriceIdsToUpdate = new ArrayList<>();
            Map<Long, CustomerPriceForm> mapPriceUpdate = new HashMap<>();

            List<Long> allIgnoreDateIdsToUpdate = new ArrayList<>();
            Map<Long, ProductPackageProgramForm.ProgramDayConfig> mapIgnoreDateUpdate = new HashMap<>();

            List<DayTimeOfPackage> newDayTimes = new ArrayList<>();
            List<ObjectPrice> newPrices = new ArrayList<>();
            List<ProductPackageProgramConfig> newConfigs = new ArrayList<>();

            for (var data : form.getProgramForms()) {
                List<DayTimeOfPackageForm> currentPackageDayTimes = data.getProductPackageProgramForms().stream()
                        .flatMap(ppf -> ppf.getDayTimeOfPackageForms() != null ? ppf.getDayTimeOfPackageForms().stream() : Stream.empty())
                        .toList();

                overLoadWithMoreProgram(map, currentPackageDayTimes, data);
                for (var f : data.getProductPackageProgramForms()) {

                    ProductPackageProgramStages stage =
                            getOrCreateStage(f, program, stageMap, data.getPackageId(), now, form.getCreatedBy());

                    handleDayTime(f, stage, newDayTimes, now, form.getCreatedBy(), allDayTimeIdsToUpdate, mapDayTimeUpdate);
                    handlePrice(f, stage, newPrices, now, form.getCreatedBy(), allPriceIdsToUpdate, mapPriceUpdate, typeRole);
                    handleIgnoreDate(f, stage, newConfigs, now, allIgnoreDateIdsToUpdate, mapIgnoreDateUpdate);
                }
            }

            handlerDayTimeOld(stageIds, newDayTimes, allDayTimeIdsToUpdate, mapDayTimeUpdate, now, form.getCreatedBy());
            handlerObjectPriceOld(stageIds, newPrices, allPriceIdsToUpdate, mapPriceUpdate, now, form.getCreatedBy());
            handlerIgnoreDateOld(allIgnoreDateIdsToUpdate, mapIgnoreDateUpdate, now);

            dayTimeOfPackageRepository.saveAll(newDayTimes);
            objectPriceRepository.saveAll(newPrices);
            productPackageProgramConfigRepository.saveAll(newConfigs);
        }catch (Exception e){
            log.error(e.getMessage());
            throw new NVException(e.getMessage());
        }
    }

    private void overLoadWithMoreProgram(Map<Long, List<DayTimeOfPackage>> map, List<DayTimeOfPackageForm> allDayTimesInPackage, ProgramForm pf) {
        List<DayTimeOfPackage> oldList = map.getOrDefault(pf.getPackageId(), List.of());
        for (DayTimeOfPackageForm newDt : allDayTimesInPackage) {
            boolean overlap = oldList.stream().anyMatch(oldDt ->
                    isOverlapNew(newDt.getStartDate(), newDt.getEndDate(), oldDt.getStartDate(), oldDt.getEndDate())
            );
            if (overlap) {
                throw new IllegalArgumentException(
                        String.format(
                                "DayTime bị trùng: NEW [%s - %s]",
                                newDt.getStartDate(), newDt.getEndDate()
                        )
                );
            }
        }
    }

    private ProductPackageProgramStages getOrCreateStage(ProductPackageProgramForm form, ProductPackageProgram program,
                                                         Map<Long, ProductPackageProgramStages> stageMap, Long packageId,
                                                         LocalDateTime now, String createdBy) {
        ProductPackageProgramStages programStages = stageMap.get(form.getId());
        if (programStages != null) {
            programStages.setUpdatedAt(now);
            programStages.setUpdatedBy(createdBy);
        } else {
            ProductPackage productPackage = productPackageRepository.findById(packageId)
                    .orElseThrow(
                            () -> new NVException(ErrorCode.PRODUCT_PACKAGE_NOT_FOUND)
                    );
            programStages = new ProductPackageProgramStages();
            programStages.setProductPackage(productPackage);
            programStages.setProductPackageProgram(program);
            programStages.setCreatedBy(createdBy);
            programStages.setCreatedAt(now);
            productPackageProgramStagesRepository.save(programStages);
        }
        return programStages;
    }

    private void handleDayTime(ProductPackageProgramForm form, ProductPackageProgramStages stage, List<DayTimeOfPackage> newList,
                               LocalDateTime now, String createdBy, List<Long> allDayTimeIdsToUpdate, Map<Long, DayTimeOfPackageForm> mapDayTimeUpdate) {

        if (ObjectUtils.isEmpty(form.getDayTimeOfPackageForms())) return;

        for (var dt : form.getDayTimeOfPackageForms()) {
            if (dt.getId() == null) {
                DayTimeOfPackage entity = modelMapper.map(dt, DayTimeOfPackage.class);
                entity.setProductPackageProgramStage(stage);
                entity.setCreatedAt(now);
                entity.setUpdatedAt(now);
                entity.setCreatedBy(createdBy);
                if (dt.getHours() == null || dt.getHours().isEmpty()) {
                    throw new NVException(ErrorCode.HOUR_CANNOT_BE_EMPTY);
                } else {
                    entity.setHour(String.join(",", dt.getHours()));
                }
                newList.add(entity);
            } else {
                allDayTimeIdsToUpdate.add(dt.getId());
                mapDayTimeUpdate.put(dt.getId(), dt);
            }
        }
    }

    private void handlePrice(ProductPackageProgramForm form, ProductPackageProgramStages stage, List<ObjectPrice> newList,
                             LocalDateTime now, String createdBy, List<Long> allPriceIdsToUpdate, Map<Long, CustomerPriceForm> mapPriceUpdate, Integer typeRole) {

        if (ObjectUtils.isEmpty(form.getCustomerPriceForms())) return;
        Integer isEditValue = Constant.Account.ADMIN_INTERNAL_TOUR.equals(typeRole) ? 1 : 0;
        for (var cp : form.getCustomerPriceForms()) {
            if (cp.getId() == null) {
                ObjectPrice newEntity = modelMapper.map(cp, ObjectPrice.class);
                newEntity.setIsEdit(isEditValue);
                newEntity.setProductPackageProgramStage(stage);
                newEntity.setCreatedAt(now);
                newEntity.setCreatedBy(createdBy);
                newList.add(newEntity);
            } else {
                allPriceIdsToUpdate.add(cp.getId());
                mapPriceUpdate.put(cp.getId(), cp);
            }
        }
    }

    private void handleIgnoreDate(ProductPackageProgramForm form, ProductPackageProgramStages stage, List<ProductPackageProgramConfig> newList,
                                  LocalDateTime now, List<Long> allIgnoreDateIdsToUpdate, Map<Long, ProductPackageProgramForm.ProgramDayConfig> mapIgnoreDateUpdate) {

        if (ObjectUtils.isEmpty(form.getIgnoreDate())) return;

        for (var ig : form.getIgnoreDate()) {
            if (ig.getId() == null) {
                ProductPackageProgramConfig newEntity = ProductPackageProgramConfig.builder()
                        .productPackageProgramStage(stage)
                        .createdAt(now)
                        .updatedAt(now)
                        .name(ig.getName())
                        .configName(form.getName())
                        .type(form.getType())
                        .build();

                if (KeyAvailable.IGNORE_TIME_RANGE.equals(ig.getName()) && ig.getStartDate() != null && ig.getEndDate() != null) {
                    String dateJoin = String.join(",", ig.getStartDate(), ig.getEndDate());
                    newEntity.setDate(dateJoin);
                } else if (KeyAvailable.IGNORE_OPTION.equals(ig.getName()) && ig.getDates() != null) {
                    newEntity.setDate(String.join(",", ig.getDates()));
                }
                newEntity.setIsActive(ig.getIsActive());
                newList.add(newEntity);
            } else {
                allIgnoreDateIdsToUpdate.add(ig.getId());
                ig.setConfigName(form.getName());
                ig.setType(form.getType());
                ig.setIsActive(ig.getIsActive());
                mapIgnoreDateUpdate.put(ig.getId(), ig);
            }
        }
    }

    private void handlerDayTimeOld(List<Long> stageIds, List<DayTimeOfPackage> newDayTimes, List<Long> allDayTimeIdsToUpdate, Map<Long, DayTimeOfPackageForm> mapDayTimeUpdate, LocalDateTime now, String createdBy) {
        try {
            List<DayTimeOfPackage> allDbDayTimes = dayTimeOfPackageRepository.findDayTimeOfPackageByProductPackageProgramStageIdIn(stageIds);
            List<DayTimeOfPackage> toDelete = new ArrayList<>();
            for (DayTimeOfPackage dbItem : allDbDayTimes) {
                if (allDayTimeIdsToUpdate.contains(dbItem.getId())) {
                    DayTimeOfPackageForm form = mapDayTimeUpdate.get(dbItem.getId());
                    if (form != null) {
                        modelMapper.map(form, dbItem);
                        if (form.getHours() != null && !form.getHours().isEmpty()) {
                            dbItem.setHour(String.join(",", form.getHours()));
                        }
                        dbItem.setUpdatedAt(now);
                        dbItem.setUpdatedBy(createdBy);
                        newDayTimes.add(dbItem);
                    }
                } else {
                    toDelete.add(dbItem);
                }
            }
            log.info("Deleting {} old DayTimeOfPackage records", toDelete.size());
            if (!toDelete.isEmpty()) {
                List<Long> ids = toDelete.stream().map(DayTimeOfPackage::getId).toList();
                dayTimeOfPackageRepository.deleteByIdIn(ids);
            }
        }catch (Exception e){
            log.error(e.getMessage());
            throw new NVException(e.getMessage());
        }
    }

    private void handlerObjectPriceOld(List<Long> stageIds, List<ObjectPrice> newPrices, List<Long> allPriceIdsToUpdate, Map<Long, CustomerPriceForm> mapPriceUpdate, LocalDateTime now, String createdBy) {
        if (!allPriceIdsToUpdate.isEmpty()) {
            List<ObjectPrice> objectPriceDb = objectPriceRepository.findObjectPricesByProductPackageProgramStageIdIn(stageIds)
                    .stream()
                    .filter(item -> !allPriceIdsToUpdate.contains(item.getId()))
                    .collect(Collectors.toList());
            List<ObjectPrice> priceList = objectPriceRepository.findAllById(allPriceIdsToUpdate);
            priceList.forEach(item -> {
                CustomerPriceForm customerPriceForm = mapPriceUpdate.get(item.getId());
                if (customerPriceForm != null) {
                    modelMapper.map(customerPriceForm, item);
                    item.setUpdatedAt(now);
                    item.setUpdatedBy(createdBy);
                    if (customerPriceForm.getPlatformFee() != null) {
                        item.setPlatformFee(customerPriceForm.getPlatformFee());
                    } else {
                        item.setPlatformFee(BigDecimal.ZERO);
                    }
                    newPrices.add(item);
                }
            });
            objectPriceRepository.deleteAll(objectPriceDb);
        }
    }

    private void handlerIgnoreDateOld(List<Long> allIgnoreDateIdsToUpdate, Map<Long, ProductPackageProgramForm.ProgramDayConfig> mapIgnoreDateUpdate, LocalDateTime now) {
        List<ProductPackageProgramConfig> configList = productPackageProgramConfigRepository.findAllById(allIgnoreDateIdsToUpdate);
        configList.forEach(item -> {
            ProductPackageProgramForm.ProgramDayConfig dayConfig = mapIgnoreDateUpdate.get(item.getId());
            if (dayConfig == null) return;
            modelMapper.map(dayConfig, item);
            if (KeyAvailable.IGNORE_TIME_RANGE.equals(dayConfig.getName())) {
                String dateJoin = StringUtils.isNotBlank(dayConfig.getStartDate()) && StringUtils.isNotBlank(dayConfig.getEndDate())
                        ? String.join(",", dayConfig.getStartDate(), dayConfig.getEndDate()) : null;
                item.setDate(dateJoin);
            }
            if (KeyAvailable.IGNORE_OPTION.equals(dayConfig.getName())) {
                item.setDate(ObjectUtils.isNotEmpty(dayConfig.getDates()) ? String.join(",", dayConfig.getDates()) : null);
            }
            item.setUpdatedAt(now);
        });
        productPackageProgramConfigRepository.saveAll(configList);
    }

    private boolean hasProgramChanged(ProductPackageProgram program, ProgramFormCreate form) {
        // 1. So sánh thông tin cơ bản
        if (isDateChanged(program.getStartDate(), form.getStartDate())) {
            log.info("[Change] StartDate: DB={} vs Form={}", program.getStartDate(), form.getStartDate());
            return true;
        }
        if (isDateChanged(program.getEndDate(), form.getEndDate())) {
            log.info("[Change] EndDate: DB={} vs Form={}", program.getEndDate(), form.getEndDate());
            return true;
        }

        String formHours = form.getHours() != null ? String.join(",", form.getHours()) : null;
        if (!Objects.equals(program.getStartHour(), formHours)) {
            log.info("[Change] StartHour: DB={} vs Form={}", program.getStartHour(), formHours);
            return true;
        }

        List<ProductPackageProgramForm> formStages = form.getProgramForms().stream()
                .flatMap(p -> p.getProductPackageProgramForms().stream())
                .toList();

        List<ProductPackageProgramStages> dbStages = program.getProductPackageProgramStageList();

        if (dbStages.size() != formStages.size()) {
            log.info("[Change] Stage Count: DB={} vs Form={}", dbStages.size(), formStages.size());
            return true;
        }

        Map<Long, ProductPackageProgramStages> dbStageMap = dbStages.stream()
                .collect(Collectors.toMap(ProductPackageProgramStages::getId, Function.identity()));

        for (ProductPackageProgramForm formStage : formStages) {
            if (formStage.getId() == null) {
                log.info("[Change] New Stage detected (ID is null)");
                return true;
            }

            ProductPackageProgramStages dbStage = dbStageMap.get(formStage.getId());
            if (dbStage == null) {
                log.info("[Change] Stage ID {} not found in DB", formStage.getId());
                return true;
            }


            if (isStageDetailChanged(dbStage, formStage)) {
                log.info("[Change] Detail changed in Stage ID: {}", formStage.getId());
                return true;
            }
        }

        return false;
    }

    private boolean isStageDetailChanged(ProductPackageProgramStages dbStage, ProductPackageProgramForm formStage) {
        if (isPriceListChanged(dbStage.getObjectPrices(), formStage.getCustomerPriceForms())) return true;
        if (isDayTimeListChanged(dbStage.getDayTimeOfPackages(), formStage.getDayTimeOfPackageForms())) return true;
        if (isConfigListChanged(dbStage.getProductPackageProgramConfigs(),
                formStage.getIgnoreDate(),
                formStage.getName())) return true;
        return false;
    }

    private boolean isPriceListChanged(List<ObjectPrice> dbPrices, List<CustomerPriceForm> formPrices) {
        if (getSafeSize(dbPrices) != getSafeSize(formPrices)) {
            log.info("[Change] Price list size: DB={} vs Form={}", getSafeSize(dbPrices), getSafeSize(formPrices));
            return true;
        }
        if (ObjectUtils.isEmpty(formPrices)) return false;

        Map<Long, ObjectPrice> dbMap = dbPrices.stream().collect(Collectors.toMap(ObjectPrice::getId, Function.identity()));

        for (CustomerPriceForm formPrice : formPrices) {
            if (formPrice.getId() == null) {
                log.info("[Change] New Price item detected");
                return true;
            }
            ObjectPrice dbPrice = dbMap.get(formPrice.getId());
            if (dbPrice == null) return true;

            if (compareBigDecimal(dbPrice.getPrice(), formPrice.getPrice()) != 0) {
                log.info("[Change] Price value at ID {}: DB={} vs Form={}", dbPrice.getId(), dbPrice.getPrice(), formPrice.getPrice());
                return true;
            }

            BigDecimal dbFee = dbPrice.getPlatformFee() != null ? dbPrice.getPlatformFee() : BigDecimal.ZERO;
            BigDecimal formFee = formPrice.getPlatformFee() != null ? formPrice.getPlatformFee() : BigDecimal.ZERO;
            if (compareBigDecimal(dbFee, formFee) != 0) {
                log.info("[Change] Platform Fee at ID {}: DB={} vs Form={}", dbPrice.getId(), dbFee, formFee);
                return true;
            }

            if (!Objects.equals(dbPrice.getUnit(), formPrice.getUnit())) {
                log.info("[Change] Price Unit at ID {}: DB={} vs Form={}", dbPrice.getId(), dbPrice.getUnit(), formPrice.getUnit());
                return true;
            }
            if (!Objects.equals(dbPrice.getPricingMethod(), formPrice.getPricingMethod())) {
                log.info("[Change] Pricing Method at ID {}: DB={} vs Form={}", dbPrice.getId(), dbPrice.getPricingMethod(), formPrice.getPricingMethod());
                return true;
            }
        }
        return false;
    }

    private boolean isDayTimeListChanged(List<DayTimeOfPackage> dbList, List<DayTimeOfPackageForm> formList) {
        if (getSafeSize(dbList) != getSafeSize(formList)) {
            log.info("[Change] DayTime list size changed");
            return true;
        }
        if (ObjectUtils.isEmpty(formList)) return false;

        Map<Long, DayTimeOfPackage> dbMap = dbList.stream().collect(Collectors.toMap(DayTimeOfPackage::getId, Function.identity()));

        for (DayTimeOfPackageForm formItem : formList) {
            if (formItem.getId() == null) return true;
            DayTimeOfPackage dbItem = dbMap.get(formItem.getId());
            if (dbItem == null) return true;

            String formHourStr = formItem.getHours() != null ? String.join(",", formItem.getHours()) : "";
            String dbHourStr = dbItem.getHour() != null ? dbItem.getHour() : "";
            if (!Objects.equals(formHourStr, dbHourStr)) {
                log.info("[Change] DayTime Hours at ID {}: DB='{}' vs Form='{}'", dbItem.getId(), dbHourStr, formHourStr);
                return true;
            }
        }
        return false;
    }

    private boolean isConfigListChanged(List<ProductPackageProgramConfig> dbList, List<ProductPackageProgramForm.ProgramDayConfig> formList, String formStageName) {
        if (getSafeSize(dbList) != getSafeSize(formList)) {
            log.info("[Change] Config list size changed");
            return true;
        }
        if (ObjectUtils.isEmpty(formList)) return false;

        Map<Long, ProductPackageProgramConfig> dbMap = dbList.stream().collect(Collectors.toMap(ProductPackageProgramConfig::getId, Function.identity()));

        for (ProductPackageProgramForm.ProgramDayConfig formItem : formList) {
            if (formItem.getId() == null) return true;
            ProductPackageProgramConfig dbItem = dbMap.get(formItem.getId());
            if (dbItem == null) return true;

            if (!Objects.equals(dbItem.getName(), formItem.getName())) {
                log.info("[Change] Config Name at ID {}: DB='{}' vs Form='{}'", dbItem.getId(), dbItem.getName(), formItem.getName());
                return true;
            }
            if (!Objects.equals(dbItem.getConfigName(), formStageName)) {
                log.info("[Change] ConfigName mismatch at ID {}: DB='{}' vs FormStageName='{}'",
                        dbItem.getId(), dbItem.getConfigName(), formStageName);
                return true;
            }
            String formDateStr = null;
            if (KeyAvailable.IGNORE_TIME_RANGE.equals(formItem.getName())) {
                formDateStr = StringUtils.isNotBlank(formItem.getStartDate()) && StringUtils.isNotBlank(formItem.getEndDate())
                        ? String.join(",", formItem.getStartDate(), formItem.getEndDate()) : null;
            } else if (KeyAvailable.IGNORE_OPTION.equals(formItem.getName())) {
                formDateStr = ObjectUtils.isNotEmpty(formItem.getDates()) ? String.join(",", formItem.getDates()) : null;
            }

            if (!Objects.equals(dbItem.getDate(), formDateStr)) {
                log.info("[Change] Config Dates at ID {}: DB='{}' vs Form='{}'", dbItem.getId(), dbItem.getDate(), formDateStr);
                return true;
            }
        }
        return false;
    }

    private int getSafeSize(List<?> list) {
        return list == null ? 0 : list.size();
    }

    private int compareBigDecimal(BigDecimal b1, BigDecimal b2) {
        if (b1 == null && b2 == null) return 0;
        if (b1 == null) return -1;
        if (b2 == null) return 1;
        return b1.compareTo(b2);
    }

    private boolean isDateChanged(LocalDate dbDate, LocalDate formDate) {
        if (dbDate == null && formDate == null) {
            return false;
        }
        if (dbDate == null || formDate == null) {
            return true;
        }
        return !dbDate.isEqual(formDate);
    }

    @Override
    @Transactional
    public Boolean cloneProgram(CloneProgramForm cloneProgramForm) {
        ProductPackageProgram source = productPackageProgramRepository.findById(cloneProgramForm.getProgramId())
                .orElseThrow(() -> new NVException(ErrorCode.PRODUCT_NOT_FOUND));
        String uuidAccount = SecurityUtils.getUuidKeycloak();
        LocalDateTime now = LocalDateTime.now();

        String newProductPackageIds = cloneProgramForm.getPackageIds().stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));
        ProductPackageProgram clone = ProductPackageProgram.builder()
                .productPackageId(newProductPackageIds)
                .productId(source.getProductId())
                .startDate(null)
                .endDate(null)
                .startHour(source.getStartHour())
                .code(genCode())
                .status(0)
                .createdAt(now)
                .createdBy(uuidAccount)
                .productPackageProgramStageList(new ArrayList<>())
                .build();

        Map<Long, ProductPackageProgramStages> sourceStageMap = source.getProductPackageProgramStageList().stream()
                .collect(Collectors.toMap(
                        s -> s.getProductPackage().getId(),
                        s -> s,
                        (existing, replacement) -> existing
                ));

        List<ProductPackageProgramStages> newStages = new ArrayList<>();
        for (Long pkgId : cloneProgramForm.getPackageIds()) {
            ProductPackageProgramStages newStage = new ProductPackageProgramStages();
            newStage.setObjectPrices(new ArrayList<>());
            newStage.setProductPackageProgramConfigs(new ArrayList<>());
            newStage.setDayTimeOfPackages(new ArrayList<>());
            if (sourceStageMap.containsKey(pkgId)) {
                ProductPackageProgramStages sourceStage = sourceStageMap.get(pkgId);
                newStage.setProductPackage(sourceStage.getProductPackage());
                newStage.setProductPackageProgram(clone);
                newStage.setCreatedAt(now);
                newStage.setCreatedBy(uuidAccount);
                if (sourceStage.getObjectPrices() != null) {
                    sourceStage.getObjectPrices().forEach(op -> {
                        ObjectPrice objectPrice = new ObjectPrice();
                        objectPrice.setObjectId(op.getObjectId());
                        objectPrice.setPrice(op.getPrice());
                        objectPrice.setProductPackageProgramStage(newStage);
                        objectPrice.setCreatedAt(now);
                        objectPrice.setCreatedBy(uuidAccount);
                        objectPrice.setPricingMethod(op.getPricingMethod());
                        objectPrice.setQuantity(op.getQuantity());
                        objectPrice.setUnit(op.getUnit());
                        objectPrice.setPlatformUnit(op.getPlatformUnit());
                        objectPrice.setPlatformFee(op.getPlatformFee());
                        newStage.getObjectPrices().add(objectPrice);
                    });
                }
                if (sourceStage.getProductPackageProgramConfigs() != null) {
                    sourceStage.getProductPackageProgramConfigs().forEach(pPpC -> {
                        ProductPackageProgramConfig config = new ProductPackageProgramConfig();
                        config.setDate(null);
                        config.setConfigName(pPpC.getConfigName());
                        config.setName(pPpC.getName());
                        config.setProductPackageProgramStage(newStage);
                        config.setCreatedAt(now);
                        config.setIsActive(pPpC.getIsActive());
                        config.setType(pPpC.getType());
                        newStage.getProductPackageProgramConfigs().add(config);
                    });
                }

                if (sourceStage.getDayTimeOfPackages() != null) {
                    sourceStage.getDayTimeOfPackages().stream().findFirst().ifPresent(dToP -> {
                        DayTimeOfPackage dayTimeOfPackage = new DayTimeOfPackage();
                        dayTimeOfPackage.setStartDate(null);
                        dayTimeOfPackage.setEndDate(null);
                        dayTimeOfPackage.setHour(null);
                        dayTimeOfPackage.setProductPackageProgramStage(newStage);
                        dayTimeOfPackage.setCreatedAt(now);
                        dayTimeOfPackage.setCreatedBy(uuidAccount);
                        newStage.getDayTimeOfPackages().add(dayTimeOfPackage);
                    });
                }
            } else {
                ProductPackage productPackage = productPackageRepository.findById(pkgId)
                        .orElseThrow(() -> new NVException(ErrorCode.PACKAGE_NOT_FOUND));

                newStage.setProductPackage(productPackage);
                newStage.setProductPackageProgram(clone);
                newStage.setCreatedAt(now);
                newStage.setCreatedBy(uuidAccount);
            }

            newStages.add(newStage);
        }

        clone.setProductPackageProgramStageList(newStages);
        productPackageProgramRepository.save(clone);
        return true;
    }

    @Override
    public ProductInfoViews getProgramOptionDetail(Long productId) {
        try {
            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new NVException(ErrorCode.PRODUCT_NOT_FOUND));
            List<Long> productPackages = product.getProductPackages().stream().map(ProductPackage::getId).toList();
            List<ProductPackageUpPoint> upPoints = productPackageUpPointRepository.findByProductPackageIdIn(productPackages);
            List<Long> listCityIds = upPoints.stream()
                    .filter(p -> p.getCity() != null)
                    .mapToLong(ProductPackageUpPoint::getCity)
                    .boxed()
                    .toList();
            List<Province> provinces = provinceRepository.findAllById(listCityIds);
            List<String> provinceNames = provinces.stream().map(Province::getName).toList();

            List<ProductLocation> locations = product.getLocations();
            List<String> destinationNames = new ArrayList<>();

            List<String> regionIds = new ArrayList<>();
            List<String> placeIds = new ArrayList<>();

            if (locations != null) {
                for (ProductLocation loc : locations) {
                    Boolean isPlace = loc.getIsPlace() != null ? loc.getIsPlace() : false;

                    if (isPlace == true) {
                        regionIds.add(loc.getIdLocation());
                    } else {
                        placeIds.add(loc.getIdLocation());
                    }
                }
            }
            if (!regionIds.isEmpty()) {
                List<Region> regions = regionCustomRepository.getRegionList(regionIds, "vi");
                destinationNames.addAll(regions.stream().map(Region::getName).toList());
            }

            if (!placeIds.isEmpty()) {
                List<ContentElk> smallPlaces = contentElkRepositoryCustom.getListContentByIds(placeIds);
                destinationNames.addAll(smallPlaces.stream().map(ContentElk::getName).toList());
            }

            ProductTypeView viewType = modelMapper.map(product.getProductType(), ProductTypeView.class);
            ProductInfoViews view = new ProductInfoViews();
            modelMapper.map(product, view);

            if (product.getProductType() != null) {
                view.setType(product.getProductType().getName());
            }

            view.setProductId(productId);
            view.setFrom(String.join(", ", provinceNames));
            view.setTo(String.join(", ", destinationNames));
            view.setProductType(viewType);

            return view;

        } catch (Exception e) {
            log.error("Error getting program option detail: ", e);
            throw new NVException(ErrorCode.ERROR_GET_PROGRAM_OPTION_DETAIL);
        }
    }

    @Override
    public void deleteProgram(Long id) {
        try {
            ProductPackageProgram getDetail = productPackageProgramRepository.findById(id).orElseThrow(() -> new NVException(ErrorCode.PROGRAM_NOT_FOUND));
            getDetail.setStatus(6);
            getDetail.setUpdatedAt(LocalDateTime.now());
            productPackageProgramRepository.save(getDetail);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new NVException(ErrorCode.ERROR_DELETE_PROGRAM);
        }
    }

    @Override
    public List<String> getPackageDay(Long programId, List<Long> packageIds, LocalDate programStart, LocalDate programEnd) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        Set<LocalDate> runDates = new HashSet<>();
        LocalDate now = LocalDate.now();
        addDatesToSet(runDates, now, now.plusDays(7), programStart, programEnd);
        if (programStart != null) {
            LocalDate maxDurationDate = programStart.plusDays(365);
            if (programEnd != null && programEnd.isAfter(maxDurationDate)) {
                addDatesToSet(runDates, maxDurationDate.plusDays(1), programEnd, programStart, programEnd);
            }
        }
        if (packageIds == null || packageIds.isEmpty()) {
            return convertSetToSortedList(runDates, formatter);
        }

        Long productId = productPackageRepository.findProductIdByPackageId(packageIds.getFirst());

        if (productId != null) {
            List<Integer> targetStatuses = List.of(1, 2, 3, 4);
            List<ProductPackageProgram> programs = productPackageProgramRepository
                    .findByProductIdAndStatusIn(productId, targetStatuses);

            for (ProductPackageProgram program : programs) {
                if (programId != null && programId.equals(program.getId())) {
                    continue;
                }

                if (program.getProductPackageProgramStageList() != null) {
                    program.getProductPackageProgramStageList().stream()
                            .filter(stage -> stage.getProductPackageId() != null && packageIds.contains(stage.getProductPackageId()))
                            .forEach(stage -> {

                                List<DayTimeOfPackage> dayTimes = stage.getDayTimeOfPackages();

                                if (!ObjectUtils.isEmpty(dayTimes)) {
                                    for (DayTimeOfPackage dt : dayTimes) {
                                        LocalDate dtStart = dt.getStartDate();
                                        LocalDate dtEnd = dt.getEndDate() != null ? dt.getEndDate() : dtStart;
                                        addDatesToSet(runDates, dtStart, dtEnd, programStart, programEnd);
                                    }
                                } else {
                                    LocalDate pStart = program.getStartDate();
                                    LocalDate pEnd = program.getEndDate() != null ? program.getEndDate() : pStart;
                                    addDatesToSet(runDates, pStart, pEnd, programStart, programEnd);
                                }
                            });
                }
            }
        }

        return convertSetToSortedList(runDates, formatter);
    }

    @Override
    public ProductStatusCountView countProgramStatus() {
        try {
            String uuidAccount = SecurityUtils.getUuidKeycloak();
            Integer typeRole = SecurityUtils.getTypeRole();
            boolean isAdmin = Constant.Account.ADMIN_INTERNAL_TOUR.equals(typeRole);
            String filterUser = isAdmin ? null : uuidAccount;
            List<Object[]> results = productPackageProgramRepository.countTotalStatus(filterUser);
            Map<Integer, Long> countMap = new HashMap<>();
            if (results != null) {
                for (Object[] row : results) {
                    Integer status = (Integer) row[0];
                    Long count = (Long) row[1];
                    countMap.put(status, count);
                }
            }
            List<ProductStatusItemView> items = new ArrayList<>();
            long totalCount = 0L;
            int[] statuses = {0, 1, 2, 3,4,5};

            for (int status : statuses) {
                Long count = countMap.getOrDefault(status, 0L);
                String statusName = getStatusName(status);

                items.add(ProductStatusItemView.builder()
                        .status(status)
                        .name(statusName)
                        .countStatus(Math.toIntExact(count))
                        .build());

                totalCount += count;
            }
            return ProductStatusCountView.builder()
                    .total(Math.toIntExact(totalCount))
                    .items(items)
                    .build();

        } catch (Exception e) {
            log.error("Error counting program status: ", e);
            return new ProductStatusCountView(0, new ArrayList<>());
        }
    }

    @Override
    public PackageOptionView packageOption(Long programId) {
        ProductPackageProgram program = productPackageProgramRepository.findById(programId)
                .orElseThrow(() -> new NVException(ErrorCode.PROGRAM_NOT_FOUND));

        Long productId = program.getProductId();

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new NVException(ErrorCode.PRODUCT_NOT_FOUND));

        List<ProductPackage> allPackages = productPackageRepository.findByProductId(productId);

        Set<Long> selectedPackageIds = new HashSet<>();
        if (StringUtils.isNotBlank(program.getProductPackageId())) {
            selectedPackageIds = Arrays.stream(program.getProductPackageId().split(","))
                    .map(String::trim)
                    .map(Long::valueOf)
                    .collect(Collectors.toSet());
        }

        PackageOptionView view = new PackageOptionView();
        view.setProductId(productId);
        view.setProductName(product.getName());
        view.setProgramId(programId);

        Set<Long> finalSelectedPackageIds = selectedPackageIds;
        List<PackageOptionView.PackageOption> options = allPackages.stream().map(pkg -> {
            PackageOptionView.PackageOption option = view.new PackageOption();

            option.setPackageId(pkg.getId());
            option.setPackageName(pkg.getName());

            option.setIsSelected(finalSelectedPackageIds.contains(pkg.getId()));

            return option;
        }).toList();

        view.setPackageOptions(options);
        view.setProductTypeId(product.getProductTypeId());
        view.setProductTypeName(product.getProductType() != null ? product.getProductType().getName() : null);
        return view;
    }

    private String getStatusName(Integer status) {
        if (status == null) return "Không xác định";
        return switch (status) {
            case 0 -> "Bản Nháp";
            case 1 -> "Chờ Phê Duyệt";
            case 2 -> "Đang chạy";
            case 3 -> "Từ Chối";
            case 4 -> "Tạm dừng";
            case 5 -> "Kết thúc";
            default -> "Khác";
        };
    }

    private void addDatesToSet(Set<LocalDate> dateSet, LocalDate start, LocalDate end, LocalDate limitStart, LocalDate limitEnd) {
        if (start != null && end != null && !start.isAfter(end)) {
            start.datesUntil(end.plusDays(1)).forEach(date -> {
                if (limitStart != null && limitEnd != null) {
                    if (!date.isBefore(limitStart) && !date.isAfter(limitEnd)) {
                        dateSet.add(date);
                    }
                } else {
                    dateSet.add(date);
                }
            });
        }
    }

    private List<String> convertSetToSortedList(Set<LocalDate> dateSet, DateTimeFormatter formatter) {
        return dateSet.stream()
                .sorted()
                .map(date -> date.format(formatter))
                .collect(Collectors.toList());
    }

    @Scheduled(cron = "${expired.schedule}")
    public void scheduledUpdateExpiredPrograms() {
        try {
            LocalDate today = LocalDate.now();
            List<Integer> listStatus = List.of(2, 4);
            List<ProductPackageProgram> expiredPrograms = productPackageProgramRepository.findByEndDateBeforeAndStatusNot(listStatus, today);
            Set<Long> affectedProductIds = new HashSet<>();
            if (!expiredPrograms.isEmpty()) {
                for (ProductPackageProgram program : expiredPrograms) {
                    program.setStatus(5);
                    program.setUpdatedAt(LocalDateTime.now());
                    if (program.getProductId() != null) {
                        affectedProductIds.add(program.getProductId());
                    }
                }
                productPackageProgramRepository.saveAll(expiredPrograms);
                log.info("Updated {} expired programs.", expiredPrograms.size());
            }
            if (affectedProductIds.isEmpty()) return;
            for (Long productId : affectedProductIds) {
                boolean hasActiveProgram = productPackageProgramRepository.existsActualRunningProgram(productId, 2, today);
                int targetRunStatus = hasActiveProgram ? 1 : 0;

                productServiceElkRepository.findById(productId).ifPresentOrElse(elk -> {
                    if (elk.getRun() == null || elk.getRun() != targetRunStatus) {
                        log.info("Syncing Product {} to ELK: set Run = {}", productId, targetRunStatus);
                        elk.setRun(targetRunStatus);
                        productServiceElkRepository.save(elk);
                    }
                }, () -> log.error("Elk product not found for id: {}", productId));
            }
        } catch (Exception e) {
            log.error("Error during scheduled update of expired programs: {}", e.getMessage(), e);
        }
    }
}
