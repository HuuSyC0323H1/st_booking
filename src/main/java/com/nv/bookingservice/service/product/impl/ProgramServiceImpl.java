package com.nv.bookingservice.service.product.impl;

import com.nv.bookingservice.api.forms.product.*;
import com.nv.bookingservice.api.view.product.ProductInfoViews;
import com.nv.bookingservice.api.view.product.ProgramListItemSelect;
import com.nv.bookingservice.api.view.sale_services.SaleOpenViewList;
import com.nv.bookingservice.api.view.user.UsersInfoView;
import com.nv.bookingservice.infrastructure.constants.Constant;
import com.nv.bookingservice.infrastructure.constants.ErrorCode;
import com.nv.bookingservice.infrastructure.exception.NVException;
import com.nv.bookingservice.infrastructure.proxy.UserProxy;
import com.nv.bookingservice.model.product.*;
import com.nv.bookingservice.repositories.product.*;
import com.nv.bookingservice.service.product.ProgramService;
import com.nv.bookingservice.utils.SecurityUtils;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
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

        String uuidAccount = SecurityUtils.getUuidKeycloak();
        Integer typeRole = SecurityUtils.getTypeRole();
        if (Constant.Account.ADMIN_INTERNAL_TOUR.equals(typeRole)) {
            uuidAccount = null;
        }
        if (startDate != null && endDate != null) {
            start = startDate.atStartOfDay();
            end = endDate.atStartOfDay();
        }
        List<ProductPackageProgram> programList = productPackageProgramRepository.searchProgram(name, code, serviceType, start, end, status, supplier, uuidAccount, pageable);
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

//    private Boolean validateDayTime(List<DayTimeOfPackageForm> dayTimeOfPackageForms, List<DayTimeOfPackage> dayTimeOfPackages) {
//        if (dayTimeOfPackages != null && dayTimeOfPackageForms != null) {
//            dayTimeOfPackageForms.forEach(formTime -> {
//                da
//            });
//        }
//    }

    @Override
    public ProgramFormCreate getSaleOpenServiceDetail(Long id) {
        try {
            ProductPackageProgram detailProgram = productPackageProgramRepository.findById(id).orElseThrow(() -> new NVException(ErrorCode.PROGRAM_NOT_FOUND));
            Long getDetailProduct = detailProgram.getProductPackage().getProduct().getId();

            Product detailProduct = productRepository.findById(getDetailProduct).orElseThrow(() -> new NVException(ErrorCode.PRODUCT_NOT_FOUND));
            ProgramFormCreate view = modelMapper.map(detailProduct, ProgramFormCreate.class);

            List<String> timeHourProduct = Arrays.stream(detailProduct.getStartHour().split(",")).map(String::trim).collect(Collectors.toList());
            view.setProductId(detailProduct.getId());
            view.setHours(timeHourProduct);
            view.setStartDate(detailProduct.getStartDate());
            view.setEndDate(detailProduct.getEndDate());


            List<ProgramForm> formPackage = detailProduct.getProductPackages().stream().map(data -> {
                ProgramForm formItem = new ProgramForm();
                formItem.setPackageId(data.getId());
                List<ProductPackageProgramForm> programForms = new ArrayList<>();
                data.getPackagePrograms().stream().filter(pp -> Objects.equals(pp.getId(), id)).forEach(formProgram -> {
                    Map<String, List<ProductPackageProgramConfig>> formconfig = formProgram.getProductPackageProgramConfigs().stream().collect(Collectors.groupingBy(ProductPackageProgramConfig::getConfigName));

                    for (Map.Entry<String, List<ProductPackageProgramConfig>> entry : formconfig.entrySet()) {
                        ProductPackageProgramForm programForm = new ProductPackageProgramForm();
                        programForm.setId(formProgram.getId());
                        programForm.setName(entry.getKey());
                        Set<Integer> typeInt = entry.getValue().stream().map(ProductPackageProgramConfig::getType).collect(Collectors.toSet());
                        Integer firstElement = null;
                        if (typeInt != null && !typeInt.isEmpty()) {
                            firstElement = typeInt.iterator().next();
                        }
                        programForm.setType(firstElement);
                        programForm.setIgnoreDate(entry.getValue().stream().map(dataConfig -> {
                            ProductPackageProgramForm.ProgramDayConfig configItem = modelMapper.map(dataConfig, ProductPackageProgramForm.ProgramDayConfig.class);
                            if (dataConfig.getName().equals("ignoreTimeRange") && !StringUtils.isBlank(dataConfig.getDate())) {
                                String[] parts = dataConfig.getDate().split(",");
                                if (parts.length > 0) {
                                    configItem.setStartDate(parts[0].trim());
                                }
                                if (parts.length > 1) {
                                    configItem.setEndDate(parts[1].trim());
                                }
                            } else if (dataConfig.getName().equals("ignoreOption") && !StringUtils.isBlank(dataConfig.getDate())) {
                                List<String> listDates = Arrays.stream(dataConfig.getDate().split(","))
                                        .map(String::trim)
                                        .collect(Collectors.toList());

                                configItem.setDates(listDates);
                            }
                            return configItem;
                        }).toList());

                        if (formProgram.getDayTimeOfPackages() != null) {
                            programForm.setDayTimeOfPackageForms(
                                    formProgram.getDayTimeOfPackages().stream().map(dtEntity -> {
                                        DayTimeOfPackageForm dtForm = modelMapper.map(dtEntity, DayTimeOfPackageForm.class);
                                        // Tách chuỗi giờ "1,2,3" thành List<String>
                                        if (dtEntity.getHour() != null && !dtEntity.getHour().isEmpty()) {
                                            dtForm.setHours(Arrays.asList(dtEntity.getHour().split(",")));
                                        }
                                        return dtForm;
                                    }).toList()
                            );
                        }

                        // 2. Map CustomerPrice (Lấy từ biến formProgram của vòng lặp cha)
                        if (formProgram.getObjectPrices() != null) {
                            programForm.setCustomerPriceForms(
                                    formProgram.getObjectPrices().stream()
                                            .map(priceEntity -> modelMapper.map(priceEntity, CustomerPriceForm.class))
                                            .toList()
                            );
                        }
                        programForms.add(programForm);
                    }

                });
                formItem.setProductPackageProgramForms(programForms);
                return formItem;
            }).toList();
            view.setProgramForms(formPackage);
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
    public Boolean updateProgram(ProgramFormCreate request) {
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

        List<Long> productProgramIds = request.getProgramForms().stream()
                .flatMap(map -> map.getProductPackageProgramForms().stream().map(ProductPackageProgramForm::getId))
                .filter(id -> id != null)
                .collect(Collectors.toList());

        List<ProductPackageProgram> listProgram = productPackageProgramRepository.findAllById(productProgramIds);

        Map<Long, ProductPackageProgram> programEntityMap = listProgram.stream()
                .collect(Collectors.toMap(ProductPackageProgram::getId, o -> o));

        List<Long> allDayTimeIdsToUpdate = new ArrayList<>();
        Map<Long, DayTimeOfPackageForm> mapDayTimeUpdate = new HashMap<>();

        List<Long> allPriceIdsToUpdate = new ArrayList<>();
        Map<Long, CustomerPriceForm> mapPriceUpdate = new HashMap<>();

        List<Long> allIgnoreDateIdsToUpdate = new ArrayList<>();
        Map<Long, ProductPackageProgramForm.ProgramDayConfig> mapIgnoreDateUpdate = new HashMap<>();

        List<DayTimeOfPackage> newDayTimeList = new ArrayList<>();
        List<ObjectPrice> newPriceList = new ArrayList<>();
        List<ProductPackageProgramConfig> newConfigList = new ArrayList<>();

        if (request.getProgramForms() != null) {
            request.getProgramForms().forEach(data -> {
                if (data.getProductPackageProgramForms() != null) {
                    data.getProductPackageProgramForms().forEach(pppf -> {

                        ProductPackageProgram parentEntity = programEntityMap.get(pppf.getId());

                        if (parentEntity != null) {

                            parentEntity.setUpdatedAt(newUpdateTime);

                            if (pppf.getDayTimeOfPackageForms() != null) {
                                pppf.getDayTimeOfPackageForms().forEach(dt -> {
                                    if (dt.getId() != null) {
                                        allDayTimeIdsToUpdate.add(dt.getId());
                                        mapDayTimeUpdate.put(dt.getId(), dt);
                                    } else {
                                        DayTimeOfPackage newEntity = modelMapper.map(dt, DayTimeOfPackage.class);
                                        newEntity.setProductPackageProgram(parentEntity);
                                        newEntity.setCreatedAt(newUpdateTime);
                                        newEntity.setUpdatedAt(newUpdateTime);
                                        if (dt.getHours() != null && !dt.getHours().isEmpty()) {
                                            newEntity.setHour(String.join(",", dt.getHours()));
                                        }
                                        newEntity.setCreatedBy(request.getCreatedBy());
                                        newDayTimeList.add(newEntity);
                                    }
                                });
                            }

                            if (pppf.getCustomerPriceForms() != null) {
                                pppf.getCustomerPriceForms().forEach(cp -> {
                                    if (cp.getId() != null) {
                                        // CASE UPDATE
                                        allPriceIdsToUpdate.add(cp.getId());
                                        mapPriceUpdate.put(cp.getId(), cp);
                                    } else {
                                        ObjectPrice newEntity = modelMapper.map(cp, ObjectPrice.class);
                                        newEntity.setProductPackageProgram(parentEntity);
                                        newEntity.setCreatedAt(newUpdateTime);
                                        newEntity.setUpdatedAt(newUpdateTime);
                                        newPriceList.add(newEntity);
                                    }
                                });
                            }

                            // C. Xử lý IgnoreDate (Config)
                            if (pppf.getIgnoreDate() != null) {
                                pppf.getIgnoreDate().forEach(ig -> {
                                    if (ig.getId() != null) {
                                        // CASE UPDATE
                                        allIgnoreDateIdsToUpdate.add(ig.getId());
                                        mapIgnoreDateUpdate.put(ig.getId(), ig);
                                    } else {
                                        // CASE CREATE (NEW)
                                        ProductPackageProgramConfig newEntity = modelMapper.map(ig, ProductPackageProgramConfig.class);
                                        newEntity.setProductPackageProgram(parentEntity); // Quan trọng: Set Parent
                                        newEntity.setCreatedAt(newUpdateTime);
                                        newEntity.setUpdatedAt(newUpdateTime);

                                        // Logic gộp date cho item mới
                                        if ("ignoreTimeRange".equals(ig.getName()) && ig.getStartDate() != null && ig.getEndDate() != null) {
                                            String dateJoin = String.join(",", ig.getStartDate(), ig.getEndDate());
                                            newEntity.setDate(dateJoin);
                                        } else if ("ignoreOption".equals(ig.getName()) && ig.getDates() != null) {
                                            // Nếu model mapper không tự map list string -> string
                                            newEntity.setDate(String.join(",", ig.getDates()));
                                        }

                                        newConfigList.add(newEntity);
                                    }
                                });
                            }
                        }
                    });
                }
            });
        }

        productPackageProgramRepository.saveAll(listProgram);

        if (!allDayTimeIdsToUpdate.isEmpty()) {
            List<DayTimeOfPackage> dayTimeList = dayTimeOfPackageRepository.findAllById(allDayTimeIdsToUpdate);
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
        if (!newDayTimeList.isEmpty()) {
            dayTimeOfPackageRepository.saveAll(newDayTimeList);
        }

        if (!allPriceIdsToUpdate.isEmpty()) {
            List<ObjectPrice> priceList = objectPriceRepository.findAllById(allPriceIdsToUpdate);
            priceList.forEach(item -> {
                CustomerPriceForm form = mapPriceUpdate.get(item.getId());
                if (form != null) {
                    modelMapper.map(form, item);
                    item.setUpdatedAt(newUpdateTime);
                }
            });
            objectPriceRepository.saveAll(priceList);
        }
        // Insert mới
        if (!newPriceList.isEmpty()) {
            objectPriceRepository.saveAll(newPriceList);
        }

        // --- IGNORE DATE (CONFIG) ---
        // Update cũ
        if (!allIgnoreDateIdsToUpdate.isEmpty()) {
            List<ProductPackageProgramConfig> configList = productPackageProgramConfigRepository.findAllById(allIgnoreDateIdsToUpdate);
            configList.forEach(item -> {
                ProductPackageProgramForm.ProgramDayConfig form = mapIgnoreDateUpdate.get(item.getId());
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
        // Insert mới
        if (!newConfigList.isEmpty()) {
            productPackageProgramConfigRepository.saveAll(newConfigList);
        }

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
