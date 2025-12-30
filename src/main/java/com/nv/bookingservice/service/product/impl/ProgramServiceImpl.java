package com.nv.bookingservice.service.product.impl;

import com.nv.bookingservice.api.forms.product.*;
import com.nv.bookingservice.api.view.product.ProductInfoViews;
import com.nv.bookingservice.api.view.product.ProgramListItemSelect;
import com.nv.bookingservice.api.view.sale_services.SaleOpenDetail;
import com.nv.bookingservice.api.view.sale_services.SaleOpenViewList;
import com.nv.bookingservice.api.view.user.UsersInfoView;
import com.nv.bookingservice.infrastructure.constants.ErrorCode;
import com.nv.bookingservice.infrastructure.exception.NVException;
import com.nv.bookingservice.infrastructure.proxy.UserProxy;
import com.nv.bookingservice.model.product.*;
import com.nv.bookingservice.repositories.product.*;
import com.nv.bookingservice.service.product.ProgramService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ProgramServiceImpl implements ProgramService {

    @Resource
    private ProductRepository productRepository;
    @Resource
    private ProductPackageRepository productPackageRepository;
    @Resource
    private ObjectEntityRepository objectEntityRepository;
    @Resource
    private ModelMapper modelMapper;
    @Resource
    private ProductPackageProgramRepository productPackageProgramRepository;
    @Resource
    private UserProxy userProxy;
    @Resource
    private DayTimeOfPackageRepository dayTimeOfPackageRepository;
    @Resource
    private ObjectPriceRepository objectPriceRepository;
    @Resource
    private ProductPackageProgramConfigRepository productPackageProgramConfigRepository;

    @Override
    public Boolean createProgram(ProgramFormCreate request) {
        LocalDateTime now = LocalDateTime.now();
        Product product = productRepository.findById(request.getProductId()).orElseThrow(() -> new NVException(ErrorCode.PRODUCT_NOT_FOUND));
        product.setStartDate(request.getStartDate());
        product.setEndDate(request.getEndDate());
        product.setStartHour(String.join(",", request.getHours()));
        productRepository.save(product);

        List<ProgramForm> programForms = request.getProgramForms();
        List<Long> packageIds = programForms.stream().map(ProgramForm::getPackageId).toList();
        List<ProductPackage> productPackages = productPackageRepository.findAllById(packageIds);
        if (productPackages.size() != programForms.size()) {
            throw new NVException(ErrorCode.PACKAGE_NOT_FOUND);
        }
        Map<Long, ProductPackage> packageMap = productPackages.stream().collect(Collectors.toMap(ProductPackage::getId, pp -> pp));
        List<ProductPackage> packages = new ArrayList<>();
        for (ProgramForm programForm : programForms) {
            ProductPackage productPackage = packageMap.get(programForm.getPackageId());
            if (productPackage == null) {
                continue;
            }
            try {
                List<ProductPackageProgram> productPackagePrograms = programForm.getProductPackageProgramForms().stream().map(tPp -> {
                    ProductPackageProgram productPackageProgram = modelMapper.map(tPp, ProductPackageProgram.class);
                    productPackageProgram.setProductPackage(productPackage);
                    productPackageProgram.setCreatedBy(request.getCreatedBy());
                    productPackageProgram.setCreatedAt(now);
                    productPackageProgram.setStatus(request.getStatus());

                    if (tPp.getDayTimeOfPackageForms().size() > 1) {
                        validateNoOverlappingDates(tPp.getDayTimeOfPackageForms());
                    }

                    List<DayTimeOfPackage> dayTimeOfPackages = tPp.getDayTimeOfPackageForms().stream().map(dTpf -> {
                        DayTimeOfPackage dayTimeOfPackage = modelMapper.map(dTpf, DayTimeOfPackage.class);
                        dayTimeOfPackage.setProductPackageProgram(productPackageProgram);
                        dayTimeOfPackage.setStartDate(dTpf.getStartDate());
                        dayTimeOfPackage.setEndDate(dTpf.getEndDate());
                        dayTimeOfPackage.setHour(String.join(",", dTpf.getHours()));
                        dayTimeOfPackage.setCreatedBy(request.getCreatedBy());
                        dayTimeOfPackage.setCreatedAt(now);
                        return dayTimeOfPackage;
                    }).collect(Collectors.toList());

                    List<ObjectPrice> customerPrices = tPp.getCustomerPriceForms().stream().map(cp -> {
                        ObjectPrice objectPrice = modelMapper.map(cp, ObjectPrice.class);
                        objectPrice.setProductPackageProgram(productPackageProgram);
                        objectPrice.setCreatedBy(request.getCreatedBy());
                        objectPrice.setCreatedAt(now);
                        return objectPrice;
                    }).collect(Collectors.toList());

                    List<ProductPackageProgramConfig> productPackageProgramConfigs = tPp.getIgnoreDate().stream().map(programDayConfig -> {
                        ProductPackageProgramConfig config = new ProductPackageProgramConfig();
                        modelMapper.map(programDayConfig, config);
                        if (programDayConfig.getName().equals("ignoreTimeRange")) {
                            String dateJoin = String.join(",", programDayConfig.getStartDate(), programDayConfig.getEndDate());
                            config.setDate(dateJoin);
                        }
                        config.setConfigName(tPp.getName());
                        if (programDayConfig.getDates() != null && !programDayConfig.getDates().isEmpty()) {
                            config.setDate(String.join(",", programDayConfig.getDates()));
                        }
                        config.setProductPackageProgram(productPackageProgram);
                        config.setCreatedAt(now);
                        config.setType(tPp.getType());
                        return config;
                    }).collect(Collectors.toList());
                    productPackageProgram.setProductPackageProgramConfigs(productPackageProgramConfigs);
                    productPackageProgram.setDayTimeOfPackages(dayTimeOfPackages);
                    productPackageProgram.setObjectPrices(customerPrices);
                    productPackageProgram.setCode(genCode());
                    return productPackageProgram;
                }).collect(Collectors.toList());
                if (productPackage.getPackagePrograms() == null) {
                    productPackage.setPackagePrograms(new ArrayList<>());
                }
                productPackage.getPackagePrograms().addAll(productPackagePrograms);
                packages.add(productPackage);
            } catch (Exception e) {
                log.error(e.getMessage());
            }
        }
        if (packages.isEmpty()) {
            return false;
        }
        productPackageRepository.saveAll(packages);
        return true;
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
            }
        }
        if (nextSequence > 9999) {
            nextSequence = 0;
        }
        return prefix + "_" + String.format("%04d", nextSequence);
    }

    private void validateNoOverlappingDates(List<DayTimeOfPackageForm> list) {
        list.sort(Comparator.comparing(DayTimeOfPackageForm::getStartDate));

        for (int i = 0; i < list.size() - 1; i++) {
            DayTimeOfPackageForm current = list.get(i);
            DayTimeOfPackageForm next = list.get(i + 1);

            if (isOverlap(current, next)) {
                throw new NVException(ErrorCode.PACKAGE_DATE_OVERLAP);
            }
        }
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
    public Page<SaleOpenViewList> getSaleOpenService(String name, String code, Integer serviceType, LocalDate startDate, LocalDate endDate, Integer status, String supplier, Pageable pageable) {
        LocalDateTime start = null;
        LocalDateTime end = null;
        List<UsersInfoView> userData = new ArrayList<>();
        if (startDate != null && endDate != null) {
            start = startDate.atStartOfDay();
            end = endDate.atStartOfDay();
        }
        List<ProductPackageProgram> programList = productPackageProgramRepository.searchProgram(name, code, serviceType, start, end, status, supplier, pageable);
        List<String> userIds = programList.stream()
                .map(ProductPackageProgram::getCreatedBy)
                .collect(Collectors.toList());
        if (!userIds.isEmpty()) {
            userData = userProxy.getUsers(userIds);
        }
        Map<String, List<String>> codeToPackageNames = programList.stream()
                .filter(p -> p.getCode() != null)
                .collect(Collectors.groupingBy(
                        ProductPackageProgram::getCode,
                        Collectors.mapping(
                                p -> p.getProductPackage().getName(),
                                Collectors.collectingAndThen(Collectors.toSet(), ArrayList::new)
                        )
                ));
        Map<String, String> mapName = userData.stream().collect(Collectors.toMap(UsersInfoView::getUuid, UsersInfoView::getName));
        List<SaleOpenViewList> view = programList.stream().map(data -> {
            SaleOpenViewList item = modelMapper.map(data, SaleOpenViewList.class);
            List<String> packageNames = codeToPackageNames.getOrDefault(data.getCode(), new ArrayList<>());
            item.setName(data.getProductPackage().getProduct().getName());
            item.setCreatedBy(mapName.get(data.getCreatedBy()));
            item.setStartDate(data.getProductPackage().getProduct().getStartDate());
            item.setEndDate(data.getProductPackage().getProduct().getEndDate());
            DoubleSummaryStatistics prices = data.getObjectPrices().stream().map(ObjectPrice::getPrice).mapToDouble(BigDecimal::doubleValue)
                    .summaryStatistics();
            item.setMinPrice((long) prices.getMin());
            item.setMaxPrice((long) prices.getMax());
            String type = data.getProductPackage().getProduct().getProductType().getName();
            item.setServiceType(type);
            item.setPackageAppliedName(packageNames);
            return item;
        }).toList();

        return new PageImpl<>(view, pageable, programList.size());
    }

    @Override
    public SaleOpenDetail getSaleOpenServiceDetail(Long id) {
        try {
            ProductPackageProgram detailProgram = productPackageProgramRepository.findById(id).orElseThrow(() -> new NVException(ErrorCode.PROGRAM_NOT_FOUND));
            Long getDetailProduct = detailProgram.getProductPackage().getProduct().getId();
            Product detailProduct = productRepository.findById(getDetailProduct).orElseThrow(() -> new NVException(ErrorCode.PRODUCT_NOT_FOUND));
            return modelMapper.map(detailProduct, SaleOpenDetail.class);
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
    public Boolean updateProgram(ProgramFormCreate request) {
        // 1. Update Product Info
        Product detailProduct = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new NVException(ErrorCode.PRODUCT_NOT_FOUND));

        LocalDateTime newUpdateTime = LocalDateTime.now();
        detailProduct.setStartDate(request.getStartDate());
        detailProduct.setEndDate(request.getEndDate());
        detailProduct.setUpdatedAt(newUpdateTime);

        if (request.getHours() != null && !request.getHours().isEmpty()) {
            detailProduct.setStartHour(String.join(",", request.getHours()));
        }
        productRepository.save(detailProduct);

        // 2. Prepare Maps and Lists for Bulk Update
        List<Long> productProgramIds = request.getProgramForms().stream()
                .flatMap(map -> map.getProductPackageProgramForms().stream().map(ProductPackageProgramForm::getId))
                .collect(Collectors.toList());

        List<ProductPackageProgram> listProgram = productPackageProgramRepository.findAllById(productProgramIds);

        Map<Long, ProductPackageProgramForm> mapProgram = request.getProgramForms().stream()
                .flatMap(map -> map.getProductPackageProgramForms().stream())
                .collect(Collectors.toMap(ProductPackageProgramForm::getId, o -> o));

        // Update ProductPackageProgram basic info
        listProgram.forEach(data -> {
            ProductPackageProgramForm itemProgram = mapProgram.get(data.getId());
            if (itemProgram != null) {
                data.setUpdatedAt(newUpdateTime);
                // Lưu ý: Nếu có update status hay các field khác thì thêm vào đây
            }
        });

        // 3. Collect IDs for Child Entities
        List<Long> allDayTimeIds = new ArrayList<>();
        List<Long> allPriceIds = new ArrayList<>();
        List<Long> allIgnoreDateIds = new ArrayList<>(); // ID cho Config

        Map<Long, DayTimeOfPackageForm> mapDayTimeUpdate = new HashMap<>();
        Map<Long, CustomerPriceForm> mapPriceUpdate = new HashMap<>();
        Map<Long, ProductPackageProgramForm.ProgramDayConfig> mapIgnoreDate = new HashMap<>();

        if (request.getProgramForms() != null) {
            request.getProgramForms().forEach(data -> {
                if (data.getProductPackageProgramForms() != null) {
                    data.getProductPackageProgramForms().forEach(pppf -> {
                        // Collect DayTime
                        if (pppf.getDayTimeOfPackageForms() != null) {
                            pppf.getDayTimeOfPackageForms().forEach(dt -> {
                                if (dt.getId() != null) { // Chỉ lấy những cái có ID (để update)
                                    allDayTimeIds.add(dt.getId());
                                    mapDayTimeUpdate.put(dt.getId(), dt);
                                }
                            });
                        }
                        // Collect Price
                        if (pppf.getCustomerPriceForms() != null) {
                            pppf.getCustomerPriceForms().forEach(cp -> {
                                if (cp.getId() != null) {
                                    allPriceIds.add(cp.getId());
                                    mapPriceUpdate.put(cp.getId(), cp);
                                }
                            });
                        }
                        // Collect IgnoreDate (Config)
                        if (pppf.getIgnoreDate() != null) {
                            pppf.getIgnoreDate().forEach(ig -> {
                                if (ig.getId() != null) {
                                    allIgnoreDateIds.add(ig.getId());
                                    mapIgnoreDate.put(ig.getId(), ig);
                                }
                            });
                        }
                    });
                }
            });
        }

        // 4. Update DayTimeOfPackage
        if (!allDayTimeIds.isEmpty()) {
            List<DayTimeOfPackage> dayTimeList = dayTimeOfPackageRepository.findAllById(allDayTimeIds);
            dayTimeList.forEach(item -> {
                DayTimeOfPackageForm form = mapDayTimeUpdate.get(item.getId());
                if (form != null) {
                    modelMapper.map(form, item);
                    // QUAN TRỌNG: ModelMapper có thể không tự join List<String> thành String được
                    if (form.getHours() != null && !form.getHours().isEmpty()) {
                        item.setHour(String.join(",", form.getHours()));
                    }
                    item.setUpdatedAt(newUpdateTime);
                }
            });
            dayTimeOfPackageRepository.saveAll(dayTimeList);
        }

        // 5. Update ObjectPrice
        if (!allPriceIds.isEmpty()) {
            List<ObjectPrice> priceList = objectPriceRepository.findAllById(allPriceIds);
            priceList.forEach(item -> {
                CustomerPriceForm form = mapPriceUpdate.get(item.getId());
                if (form != null) {
                    modelMapper.map(form, item);
                    item.setUpdatedAt(newUpdateTime);
                }
            });
            objectPriceRepository.saveAll(priceList);
        }

        // 6. Update ProductPackageProgramConfig (Ignore Date) - PHẦN MỚI THÊM
        if (!allIgnoreDateIds.isEmpty()) {
            // Giả sử repository của bạn tên là productPackageProgramConfigRepository
            List<ProductPackageProgramConfig> configList = productPackageProgramConfigRepository.findAllById(allIgnoreDateIds);

            configList.forEach(item -> {
                ProductPackageProgramForm.ProgramDayConfig form = mapIgnoreDate.get(item.getId());
                if (form != null) {
                    modelMapper.map(form, item);

                    // Xử lý logic gộp ngày nếu là ignoreTimeRange (giống hệt logic Create)
                    if ("ignoreTimeRange".equals(form.getName())) {
                        String dateJoin = String.join(",", form.getStartDate(), form.getEndDate());
                        item.setDate(dateJoin);
                    }

                    item.setUpdatedAt(newUpdateTime);
                }
            });
            productPackageProgramConfigRepository.saveAll(configList);
        }

        // 7. Save Parent Entities
        productPackageProgramRepository.saveAll(listProgram);

        return true;
    }

    @Override
    @Transactional
    public Boolean cloneProgram(Long id) {
        ProductPackageProgram source = productPackageProgramRepository.findById(id)
                .orElseThrow(() -> new NVException(ErrorCode.PRODUCT_NOT_FOUND));

        LocalDateTime now = LocalDateTime.now();

        ProductPackageProgram clone = ProductPackageProgram.builder()
                .productPackage(source.getProductPackage())
                .status(0)
                .createdAt(now)
                .createdBy(source.getCreatedBy())
                .build();

        source.getDayTimeOfPackages().forEach(item -> {
            DayTimeOfPackage copy = new DayTimeOfPackage();
            copy.setStartDate(item.getStartDate());
            copy.setEndDate(item.getEndDate());
            copy.setProductPackageProgram(clone);
            copy.setCreatedAt(now);
            copy.setCreatedBy(source.getCreatedBy());
            clone.getDayTimeOfPackages().add(copy);
        });

        source.getObjectPrices().forEach(item -> {
            ObjectPrice copy = new ObjectPrice();
            copy.setObjectId(item.getObjectId());
            copy.setPrice(item.getPrice());
            copy.setProductPackageProgram(clone);
            copy.setCreatedAt(now);
            copy.setCreatedBy(source.getCreatedBy());
            clone.getObjectPrices().add(copy);
        });

        source.getProductPackageProgramConfigs().forEach(item -> {
            ProductPackageProgramConfig copy = new ProductPackageProgramConfig();
            copy.setDate(item.getDate());
            copy.setName(item.getName());
            copy.setProductPackageProgram(clone);
            copy.setCreatedAt(now);
            clone.getProductPackageProgramConfigs().add(copy);
        });

        productPackageProgramRepository.save(clone);
        return true;
    }

    @Override
    public ProductInfoViews getProgramOptionDetail(Long productId, List<Long> packageIds) {
        Product product = productRepository.findById(productId).orElseThrow(() -> new NVException(ErrorCode.PRODUCT_NOT_FOUND));
        List<String> listLocationName = product.getLocations().stream().map(ProductLocation::getNameLocation).toList();
        ProductInfoViews view = new ProductInfoViews();
        modelMapper.map(product, view);
        if (product.getProductTypeId() != null) {
            view.setType(product.getProductType().getName());
        }
        view.setTo(String.join(",", listLocationName));
        return view;
    }

    @Override
    public void deleteProgram(Long id) {
        try {
            if (id != null) {
                ProductPackageProgram getDetail = productPackageProgramRepository.findById(id).orElseThrow(() -> new NVException(ErrorCode.PROGRAM_NOT_FOUND));
                if (getDetail.getStatus()!=6){
                    getDetail.setStatus(6);
                    getDetail.setUpdatedAt(LocalDateTime.now());
                    productPackageProgramRepository.save(getDetail);
                }
            }

        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new NVException(ErrorCode.ERROR_DELETE_PROGRAM);
        }
    }


}
