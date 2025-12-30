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
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new NVException(ErrorCode.PRODUCT_NOT_FOUND));
        product.setStartDate(request.getStartDate());
        product.setEndDate(request.getEndDate());
        product.setStartHour(String.join(",", request.getHours()));
        productRepository.save(product);

        List<ProgramForm> programForms = request.getProgramForms();
        List<Long> packageIds = programForms.stream().map(ProgramForm::getPackageId).toList();
        List<ProductPackage> productPackages = productPackageRepository.findAllById(packageIds);
        if (productPackages.size() != programForms.size()) { // Logic check size cũ của bạn
            throw new NVException(ErrorCode.PACKAGE_NOT_FOUND);
        }
        Map<Long, ProductPackage> packageMap = productPackages.stream()
                .collect(Collectors.toMap(ProductPackage::getId, pp -> pp));

        List<ProductPackage> packages = new ArrayList<>();

        for (ProgramForm programForm : programForms) {
            ProductPackage productPackage = packageMap.get(programForm.getPackageId());
            if (productPackage == null) continue;

            try {
                ProductPackageProgramForm programFormC = programForm.getProductPackageProgramForms();

                ProductPackageProgram productPackageProgram = modelMapper.map(programFormC, ProductPackageProgram.class);
                productPackageProgram.setProductPackage(productPackage);
                productPackageProgram.setCreatedBy(request.getCreatedBy());
                productPackageProgram.setCreatedAt(now);
                productPackageProgram.setStatus(request.getStatus());
                productPackageProgram.setCode(genCode());

                List<DayTimeOfPackage> totalDayTimes = new ArrayList<>();
                List<ObjectPrice> totalPrices = new ArrayList<>();
                List<ProgramPricePerDay> totalMappings = new ArrayList<>();

                // List tạm để validate trùng giờ giữa các nhóm
                List<DayTimeOfPackageForm> allTimeForms = new ArrayList<>();

                if (programFormC.getDaytimePrices() != null) {
                    for (ProductPackageProgramForm.DaytimePrice group : programFormC.getDaytimePrices()) {

                        // A. Xử lý DayTime trong nhóm này
                        List<DayTimeOfPackage> groupDayTimes = new ArrayList<>();
                        if (group.getDayTimeOfPackageForms() != null) {
                            allTimeForms.addAll(group.getDayTimeOfPackageForms()); // Gom lại để validate sau

                            groupDayTimes = group.getDayTimeOfPackageForms().stream().map(dTpf -> {
                                DayTimeOfPackage dayTime = modelMapper.map(dTpf, DayTimeOfPackage.class);
                                // Logic cũ
                                dayTime.setProductPackageProgram(productPackageProgram);
                                dayTime.setStartDate(dTpf.getStartDate());
                                dayTime.setEndDate(dTpf.getEndDate());
                                dayTime.setHour(String.join(",", dTpf.getHours()));
                                dayTime.setCreatedBy(request.getCreatedBy());
                                dayTime.setCreatedAt(now);
                                return dayTime;
                            }).collect(Collectors.toList());

                            totalDayTimes.addAll(groupDayTimes);
                        }

                        List<ObjectPrice> groupPrices = new ArrayList<>();
                        if (group.getCustomerPriceForms() != null) {
                            groupPrices = group.getCustomerPriceForms().stream().map(cp -> {
                                ObjectPrice price = modelMapper.map(cp, ObjectPrice.class);
                                // Logic cũ
                                price.setProductPackageProgram(productPackageProgram);
                                price.setCreatedBy(request.getCreatedBy());
                                price.setCreatedAt(now);
                                return price;
                            }).collect(Collectors.toList());

                            totalPrices.addAll(groupPrices);
                        }

                        for (DayTimeOfPackage dt : groupDayTimes) {
                            for (ObjectPrice op : groupPrices) {
                                ProgramPricePerDay mapping = new ProgramPricePerDay();
                                mapping.setProductPackageProgram(productPackageProgram);
                                mapping.setDayTimeOfPackage(dt);
                                mapping.setObjectPrice(op);

                                totalMappings.add(mapping);
                            }
                        }
                    }
                }

                if (allTimeForms.size() > 1) {
                    validateNoOverlappingDates(allTimeForms);
                }

                productPackageProgram.setDayTimeOfPackages(totalDayTimes);
                productPackageProgram.setObjectPrices(totalPrices);
                productPackageProgram.setPricePerDays(totalMappings);

                List<ProductPackageProgramConfig> productPackageProgramConfigs = programFormC.getIgnoreDate().stream().map(programDayConfig -> {
                    ProductPackageProgramConfig config = new ProductPackageProgramConfig();
                    modelMapper.map(programDayConfig, config);
                    if (programDayConfig.getName().equals("ignoreTimeRange")) {
                        String dateJoin = String.join(",", programDayConfig.getStartDate(), programDayConfig.getEndDate());
                        config.setDate(dateJoin);
                    }
                    if (programDayConfig.getDates() != null && !programDayConfig.getDates().isEmpty()) {
                        config.setDate(String.join(",", programDayConfig.getDates()));
                    }
                    config.setProductPackageProgram(productPackageProgram);
                    config.setCreatedAt(now);
                    return config;
                }).collect(Collectors.toList());
                productPackageProgram.setProductPackageProgramConfigs(productPackageProgramConfigs);


                if (productPackage.getPackagePrograms() == null) {
                    productPackage.setPackagePrograms(new ArrayList<>());
                }
                productPackage.getPackagePrograms().add(productPackageProgram);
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

        List<Long> productProgramIds = request.getProgramForms().stream().map(data -> data.getProductPackageProgramForms().getId()).toList();

        List<ProductPackageProgram> listProgram = productPackageProgramRepository.findAllById(productProgramIds);

        Map<Long, ProgramForm> mapProgram = request.getProgramForms().stream().collect(Collectors.toMap(ProgramForm::getPackageId, o -> o));

        listProgram.forEach(data -> {
            ProgramForm itemProgram = mapProgram.get(data.getProductPackageId());
            if (itemProgram != null) {
                data.setName(itemProgram.getProductPackageProgramForms().getName());
                data.setUpdatedAt(newUpdateTime);
                data.setType(itemProgram.getProductPackageProgramForms().getType());
            }
        });

        List<Long> allDayTimeIds = new ArrayList<>();
        List<Long> allPriceIds = new ArrayList<>();
        List<Long> allIgnoreDateIds = new ArrayList<>();

        Map<Long, DayTimeOfPackageForm> mapDayTimeUpdate = new HashMap<>();
        Map<Long, CustomerPriceForm> mapPriceUpdate = new HashMap<>();
        Map<Long, ProductPackageProgramForm.ProgramDayConfig> mapIgnoreDate = new HashMap<>();

        if (request.getProgramForms() != null) {
            request.getProgramForms().forEach(data -> {
                ProductPackageProgramForm programForm = data.getProductPackageProgramForms();
                if (programForm != null) {

                    if (programForm.getDaytimePrices() != null) {
                        programForm.getDaytimePrices().forEach(group -> {

                            if (group.getDayTimeOfPackageForms() != null) {
                                group.getDayTimeOfPackageForms().forEach(dt -> {
                                    if (dt.getId() != null) {
                                        allDayTimeIds.add(dt.getId());
                                        mapDayTimeUpdate.put(dt.getId(), dt);
                                    }
                                });
                            }
                            if (group.getCustomerPriceForms() != null) {
                                group.getCustomerPriceForms().forEach(cp -> {
                                    if (cp.getId() != null) {
                                        allPriceIds.add(cp.getId());
                                        mapPriceUpdate.put(cp.getId(), cp);
                                    }
                                });
                            }
                        });
                    }

                    if (programForm.getIgnoreDate() != null) {
                        programForm.getIgnoreDate().forEach(ig -> {
                            if (ig.getId() != null) {
                                allIgnoreDateIds.add(ig.getId());
                                mapIgnoreDate.put(ig.getId(), ig);
                            }
                        });
                    }
                }
            });
        }

        if (!allDayTimeIds.isEmpty()) {
            List<DayTimeOfPackage> dayTimeList = dayTimeOfPackageRepository.findAllById(allDayTimeIds);
            dayTimeList.forEach(item -> {
                DayTimeOfPackageForm form = mapDayTimeUpdate.get(item.getId());
                if (form != null) {
                    modelMapper.map(form, item);
                    if (form.getHours() != null && !form.getHours().isEmpty()) {
                        item.setHour(String.join(",", form.getHours()));
                    }
                    item.setUpdatedAt(newUpdateTime);
                }
            });
            dayTimeOfPackageRepository.saveAll(dayTimeList);
        }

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

        if (!allIgnoreDateIds.isEmpty()) {
            List<ProductPackageProgramConfig> configList = productPackageProgramConfigRepository.findAllById(allIgnoreDateIds);

            configList.forEach(item -> {
                ProductPackageProgramForm.ProgramDayConfig form = mapIgnoreDate.get(item.getId());
                if (form != null) {
                    modelMapper.map(form, item);

                    if ("ignoreTimeRange".equals(form.getName())) {
                        String dateJoin = String.join(",", form.getStartDate(), form.getEndDate());
                        item.setDate(dateJoin);
                    }

                    item.setUpdatedAt(newUpdateTime);
                }
            });
            productPackageProgramConfigRepository.saveAll(configList);
        }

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
                .name(source.getName())
                .type(source.getType())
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
        ProductPackageProgram getDetail = productPackageProgramRepository.findById(id).orElseThrow(() -> new NVException(ErrorCode.PROGRAM_NOT_FOUND));


    }

}
