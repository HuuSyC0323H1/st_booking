package com.nv.bookingservice.service.product.impl;

import com.nv.bookingservice.api.forms.product.DayTimeOfPackageForm;
import com.nv.bookingservice.api.forms.product.ProductForm;
import com.nv.bookingservice.api.forms.product.ProductPackageForm;
import com.nv.bookingservice.api.view.product.DetailProductViewApp;
import com.nv.bookingservice.api.view.product.ProductCardView;
import com.nv.bookingservice.api.view.product.ProductImagesView;
import com.nv.bookingservice.api.view.product.ProductPoliciesView;
import com.nv.bookingservice.infrastructure.config.EntityPageIntoDtoPage;
import com.nv.bookingservice.infrastructure.constants.Constant;
import com.nv.bookingservice.infrastructure.constants.ErrorCode;
import com.nv.bookingservice.infrastructure.exception.NVException;
import com.nv.bookingservice.model.document.Region;
import com.nv.bookingservice.model.product.*;
import com.nv.bookingservice.repositories.nosql.RegionCustomRepository;
import com.nv.bookingservice.repositories.product.*;
import com.nv.bookingservice.service.product.ProductService;
import jakarta.annotation.Resource;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@SuppressWarnings({"java:S1135"})
public class ProductServiceImpl implements ProductService {

    @Resource
    private ModelMapper modelMapper;
    @Resource
    private ProductRepository productRepository;
    @Resource
    private ProductImagesDescriptionRepository productImagesDescriptionRepository;
    @Resource
    private ProductPackageRepository productPackageRepository;
    @Resource
    private ProductLocationRepository productLocationRepository;
    @Resource
    private ProductPoliciesRepository productPoliciesRepository;
    @Resource
    private ProductTypePolicyRepository productTypePolicyRepository;
    @Resource
    private ObjectRepository objectRepository;
    @Resource
    private RegionCustomRepository regionCustomRepository;
    @Resource
    private EntityPageIntoDtoPage entityPageIntoDtoPage;

    private final Random random = new Random();

    @Override
    @Transactional
    public Product createProduct(ProductForm request) {
        log.info("Create product {}", request.toString());
        LocalDateTime now = LocalDateTime.now();
        Product product = modelMapper.map(request, Product.class);
        product.setCode(generateCode(now, request.getProductTypeCode(), false));
        product.setThumbnail(String.join(",", request.getThumbnail()));
        product.setCreatedAt(now);
        product = productRepository.save(product);
        Long productId = product.getId();
        List<ProductLocation> productLocations = request.getProductLocations().stream().map(t -> {
            ProductLocation productLocation = modelMapper.map(t, ProductLocation.class);
            productLocation.setProductId(productId);
            productLocation.setCreatedAt(now);
            productLocation.setCreatedBy(request.getCreatedBy());
            return productLocation;
        }).toList();
        productLocationRepository.saveAll(productLocations);
        List<ProductImagesDescription> productImagesDescriptions = request.getProductImagesDescription()
                .stream()
                .map(productImagesDescriptionReq -> {
                    ProductImagesDescription productImagesDescription = modelMapper.map(productImagesDescriptionReq, ProductImagesDescription.class);
                    productImagesDescription.setProductId(productId);
                    productImagesDescription.setCreatedAt(now);
                    productImagesDescription.setCreatedBy(request.getCreatedBy());
                    return productImagesDescription;
                })
                .toList();
        productImagesDescriptionRepository.saveAll(productImagesDescriptions);

        List<ProductPolicies> productPolicies = request.getProductPolicies().stream().map(t -> {
            ProductTypePolicy productTypePolicy = productTypePolicyRepository.findById(t.getProductTypePolicyId()).orElse(null);
            if (productTypePolicy != null) {
                ProductPolicies productLocation = modelMapper.map(t, ProductPolicies.class);
                productLocation.setProductId(productId);
                productLocation.setProductTypePolicyId(t.getProductTypePolicyId());
                productLocation.setCreatedAt(now);
                productLocation.setCreatedBy(request.getCreatedBy());
                return productLocation;
            } else {
                throw new NVException(ErrorCode.PRODUCT_TYPE_POLICY_NOT_FOUND);
            }
        }).toList();
        productPoliciesRepository.saveAll(productPolicies);

        List<ProductPackage> productPackageList = new ArrayList<>();
        for (ProductPackageForm productPackageForm : request.getPackages()) {
            ProductPackage productPackage = modelMapper.map(productPackageForm, ProductPackage.class);
            productPackage.setCode(generateCode(now, request.getProductTypeCode(), true));
            productPackage.setProductId(productId);
            productPackage.setCreatedBy(request.getCreatedBy());
            productPackage.setCreatedAt(now);

            List<ProductPackageUpPoint> upPoints = productPackageForm.getUpPoints().stream().map(pPup -> {
                ProductPackageUpPoint upPoint = modelMapper.map(pPup, ProductPackageUpPoint.class);
                upPoint.setProductPackage(productPackage);
                upPoint.setCreatedBy(request.getCreatedBy());
                upPoint.setCreatedAt(now);
                return upPoint;
            }).toList();

            List<ProductGroupPackageSchedule> groupSchedules = productPackageForm.getGroupPackageScheduleForms().stream().map(groupForm -> {
                ProductGroupPackageSchedule group = modelMapper.map(groupForm, ProductGroupPackageSchedule.class);
                group.setProductPackage(productPackage);
                group.setCreatedBy(request.getCreatedBy());
                group.setCreatedAt(now);

                List<ProductPackageInfoSchedule> infoSchedules = groupForm.getPackageInfoScheduleForms().stream().map(infoForm -> {
                    ProductPackageInfoSchedule info = modelMapper.map(infoForm, ProductPackageInfoSchedule.class);
                    info.setProductGroupPackageSchedule(group);
                    info.setCreatedBy(request.getCreatedBy());
                    info.setCreatedAt(now);
                    return info;
                }).toList();
                group.setInfoSchedules(infoSchedules);
                return group;
            }).toList();

            List<ProductPackageObject> productPackageObjects = productPackageForm.getPackageObjectForms().stream().map(pPc -> {
                ProductPackageObject productPackageCustom = modelMapper.map(pPc, ProductPackageObject.class);
                productPackageCustom.setProductPackage(productPackage);
                productPackageCustom.setCreatedBy(request.getCreatedBy());
                productPackageCustom.setCreatedAt(now);
                return productPackageCustom;
            }).toList();

            List<ProductPackageSurcharge> productPackageSurcharges = productPackageForm.getPackageSurcharges().stream().map(tPs -> {
                ProductPackageSurcharge productPackageSurcharge = modelMapper.map(tPs, ProductPackageSurcharge.class);
                productPackageSurcharge.setProductPackage(productPackage);
                productPackageSurcharge.setCreatedBy(request.getCreatedBy());
                productPackageSurcharge.setCreatedAt(now);
                return productPackageSurcharge;
            }).toList();

            List<ProductPackageProgram> productPackagePrograms = productPackageForm.getProductPackageProgramForms().stream().map(tPp -> {
                ProductPackageProgram productPackageProgram = modelMapper.map(tPp, ProductPackageProgram.class);
                productPackageProgram.setProductPackage(productPackage);
                productPackageProgram.setCreatedBy(request.getCreatedBy());
                productPackageProgram.setCreatedAt(now);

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
                }).toList();

                List<ObjectPrice> customerPrices = tPp.getCustomerPriceForms().stream().map(cp -> {
                    ObjectPrice objectPrice = modelMapper.map(cp, ObjectPrice.class);
                    objectPrice.setProductPackageProgram(productPackageProgram);
                    objectPrice.setCreatedBy(request.getCreatedBy());
                    objectPrice.setCreatedAt(now);
                    return objectPrice;
                }).toList();
                productPackageProgram.setDayTimeOfPackages(dayTimeOfPackages);
                productPackageProgram.setObjectPrices(customerPrices);
                return productPackageProgram;
            }).toList();

            productPackage.setUpPoints(upPoints);
            productPackage.setGroupPackageSchedules(groupSchedules);
            productPackage.setProductPackageObjects(productPackageObjects);
            productPackage.setPackageSurcharges(productPackageSurcharges);
            productPackage.setPackagePrograms(productPackagePrograms);
            productPackageList.add(productPackage);
        }
        productPackageRepository.saveAll(productPackageList);

        //Gửi thông báo và mail đến admin
        //TODO


        return product;
    }

    private String generateCode(LocalDateTime local, String codeTypeProduct, Boolean isPackage) {
        String code;
        switch (codeTypeProduct) {
            case "TICKET" -> code = generateAutoCode(local, isPackage, "TI");
            case "DAY_TOUR" -> code = generateAutoCode(local, isPackage, "TO");
            case "MULTI_DAY_TOUR" -> code = generateAutoCode(local, isPackage, "MTO");
            case "DAY_CRUISE" -> code = generateAutoCode(local, isPackage, "CRL");
            case "OVERNIGHT_CRUISE" -> code = generateAutoCode(local, isPackage, "CRN");
            default -> code = generateAutoCode(local, isPackage, "ON");
        }
        return code;
    }

    private String generateAutoCode(LocalDateTime local, Boolean isPackage, String key) {
        String yy = String.format("%02d", local.getYear() % 100);
        String mm = String.format("%02d", local.getMonthValue());
        String x;
        String code;
        if (Boolean.FALSE.equals(isPackage)) {
            while (true) {
                x = String.format("%04d", random.nextInt(10000));
                code = key + "_" + yy + mm + "_" + x;
                if (Boolean.FALSE.equals(productRepository.existsByCode(code))) {
                    return code;
                }
            }
        } else {
            while (true) {
                x = String.format("%04d", random.nextInt(10000));
                code = "PK_" + key + "_" + yy + mm + "_" + x;
                if (Boolean.FALSE.equals(productPackageRepository.existsByCode(code))) {
                    return code;
                }
            }
        }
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
        LocalDate aEnd   = normalizeEndDate(a);

        LocalDate bStart = b.getStartDate();
        LocalDate bEnd   = normalizeEndDate(b);

        return !aEnd.isBefore(bStart) && !bEnd.isBefore(aStart);
    }

    private LocalDate normalizeEndDate(DayTimeOfPackageForm d) {
        return d.getEndDate() != null ? d.getEndDate() : d.getStartDate();
    }

    @Override
    public Page<ProductCardView> getPageProduct(String keyword, Long minPrice, Long maxPrice, Integer durationHours, String languageGuide, Double rate,
                                                String locationId, List<String> amenities, Integer filterSort, Boolean isFavorite, String langCode,
                                                Pageable pageable) {
        Page<Product> productPage = findPageProductBy(isFavorite, keyword, rate, locationId, pageable);

        Map<Long, List<ProductPackageObject>> map =
                productPage.stream()
                        .collect(Collectors.toMap(
                                Product::getId,
                                product -> product.getProductPackages().stream()
                                        .flatMap(pkg -> pkg.getProductPackageObjects().stream())
                                        .toList()
                        ));
        return entityPageIntoDtoPage.mapFilterEntityPageIntoDtoPages(productPage, null, product -> {
            ProductCardView cardView = modelMapper.map(product, ProductCardView.class);

            List<ProductPackageObject> productPackageObjects = map.get(product.getId());
            Map<Long, List<ProductPackageObject>> mapProductPackageObjects = productPackageObjects.stream().collect(
                    Collectors.groupingBy(ProductPackageObject::getObjectId));

            ObjectEntity objectEntity = objectRepository.findByCode(Constant.ObjectEntity.ObjectCode.ADULT);
            List<ProductPackageObject> productPackageObjectList = mapProductPackageObjects.get(objectEntity.getId());

            BigDecimal price = productPackageObjectList.stream().min(Comparator.comparing(ProductPackageObject::getListPrice))
                    .map(ProductPackageObject::getListPrice).orElse(null);

            cardView.setThumbnailUrl(product.getThumbnail());
            cardView.setDiscountPercent(20);
            cardView.setTag("Tour trải nghiệm");
            cardView.setBookedCount(80000);
            cardView.setListPrice(price);
            if (minPrice != null && maxPrice != null) {
                if (price != null && price.compareTo(BigDecimal.valueOf(minPrice)) >= 0 && price.compareTo(BigDecimal.valueOf(maxPrice)) <= 0) {
                    return cardView;
                }
                return null;
            }
            return cardView;
        }, buildProductCardComparator(filterSort), pageable);
    }

    private Page<Product> findPageProductBy(Boolean isFavorite, String keyword, Double rate, String locationId, Pageable pageable) {
        Page<Product> productPage;
        if (Boolean.FALSE.equals(isFavorite)) {
            List<String> idLocationList = new ArrayList<>();
            if (StringUtils.isNotBlank(keyword)) {
                List<Region> regionList = regionCustomRepository.getRegionCustom(keyword, "vi");
                idLocationList.addAll(regionList.stream().map(Region::getId).toList());
                if (locationId != null) {
                    idLocationList.add(locationId);
                }
            }
            productPage = productRepository.searchByNameOrLocation(keyword, idLocationList.isEmpty() ? null : idLocationList, rate, pageable);
        } else {
            productPage = productRepository.searchRandom(PageRequest.of(0, 5));
        }
        return productPage;
    }

    private Comparator<ProductCardView> buildProductCardComparator(Integer filterSort) {

        if (filterSort == null) {
            return null;
        }
        return switch (filterSort) {
            case 2 -> Comparator.comparing(ProductCardView::getListPrice, Comparator.nullsLast(BigDecimal::compareTo)).reversed();
            case 3 -> Comparator.comparing(ProductCardView::getRate, Comparator.nullsLast(Double::compareTo)).reversed();
            default -> null;
        };
    }

    @Override
    public DetailProductViewApp getDetailProduct(Long id, String langCode) {
        Product product = productRepository.findById(id).orElseThrow(() -> new NVException(ErrorCode.PRODUCT_NOT_FOUND));

        DetailProductViewApp detailProductViewApp = modelMapper.map(product, DetailProductViewApp.class);

        List<ProductImagesDescription> imagesDescriptions = productImagesDescriptionRepository.findAByProductId(id);
        List<ProductImagesView> imagesViews = imagesDescriptions.stream().map(cp -> modelMapper.map(cp, ProductImagesView.class)).toList();

        BigDecimal minAdultPrice = product.getProductPackages().stream()
                .flatMap(pkg -> pkg.getPackagePrograms().stream())
                .flatMap(program -> program.getObjectPrices().stream())
                .filter(op -> Constant.ObjectEntity.ObjectCode.ADULT.equals(op.getObjectEntity().getCode()))
                .map(ObjectPrice::getPrice)
                .min(BigDecimal::compareTo)
                .orElse(null);

        List<Long> productTypePolicy = detailProductViewApp.getProductPolicies().stream().map(ProductPoliciesView::getProductTypePolicyId).toList();
        List<ProductTypePolicy> productTypePolicyList = productTypePolicyRepository.findAllById(productTypePolicy);
        Map<Long, ProductTypePolicy> mapProductTypePolicy = productTypePolicyList.stream().collect(
                Collectors.toMap(ProductTypePolicy::getId, u -> u, (a,b) -> a));
        for (ProductPoliciesView productPoliciesView : detailProductViewApp.getProductPolicies()) {
            ProductTypePolicy policy = mapProductTypePolicy.get(productPoliciesView.getProductTypePolicyId());
            productPoliciesView.setName(policy != null ? policy.getName() : "Chính sách áp dụng");
        }

        detailProductViewApp.setProductImages(imagesViews);
        detailProductViewApp.setListPrice(minAdultPrice);
        detailProductViewApp.setBookedCount(80000);
        return detailProductViewApp;
    }
}
