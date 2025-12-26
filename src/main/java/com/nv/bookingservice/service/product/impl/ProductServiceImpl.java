package com.nv.bookingservice.service.product.impl;

import com.google.gson.Gson;
import com.nv.bookingservice.api.forms.product.*;
import com.nv.bookingservice.api.view.product.*;
import com.nv.bookingservice.api.view.user.UserInfo;
import com.nv.bookingservice.api.view.user.UserMerchantInfoRes;
import com.nv.bookingservice.infrastructure.config.ApplicationConfig;
import com.nv.bookingservice.infrastructure.config.EntityPageIntoDtoPage;
import com.nv.bookingservice.infrastructure.constants.*;
import com.nv.bookingservice.infrastructure.exception.NVException;
import com.nv.bookingservice.infrastructure.object.JwtUser;
import com.nv.bookingservice.infrastructure.proxy.UserProxy;
import com.nv.bookingservice.infrastructure.rabbitmq.message.SentripNotifiMessage;
import com.nv.bookingservice.infrastructure.rabbitmq.message.UpdateRateMessage;
import com.nv.bookingservice.infrastructure.rabbitmq.producer.NotificationProducer;
import com.nv.bookingservice.infrastructure.rabbitmq.producer.SendFileTransferProducer;
import com.nv.bookingservice.infrastructure.security.JwtTokenUtil;
import com.nv.bookingservice.model.MailTemplate;
import com.nv.bookingservice.model.document.Content;
import com.nv.bookingservice.model.document.Region;
import com.nv.bookingservice.model.elk.ContentElk;
import com.nv.bookingservice.model.elk.Locations;
import com.nv.bookingservice.model.elk.ProductElk;
import com.nv.bookingservice.model.product.*;
import com.nv.bookingservice.repositories.MailTemplateRepository;
import com.nv.bookingservice.repositories.elk.ContentElkRepository;
import com.nv.bookingservice.repositories.elk.ProductServiceElkRepository;
import com.nv.bookingservice.repositories.elk.custom.ContentElkRepositoryCustom;
import com.nv.bookingservice.repositories.elk.custom.ProductServiceElkRepositoryCustom;
import com.nv.bookingservice.repositories.nosql.RegionCustomRepository;
import com.nv.bookingservice.repositories.product.*;
import com.nv.bookingservice.service.BookingCommandService;
import com.nv.bookingservice.service.MailService;
import com.nv.bookingservice.service.product.ProductService;
import com.nv.bookingservice.utils.SecurityUtils;
import com.nv.bookingservice.utils.Utils;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadPoolExecutor;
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
    private ProductTypeRepository productTypeRepository;
    @Resource
    private ProductLocationRepository productLocationRepository;
    @Resource
    private ProductPoliciesRepository productPoliciesRepository;
    @Resource
    private ProductTypePolicyRepository productTypePolicyRepository;
    @Resource
    private ProductPackageUpPointRepository productPackageUpPointRepository;
    @Resource
    private ProductGroupPackageScheduleRepository productGroupPackageScheduleRepository;
    @Resource
    private ProductPackageInfoScheduleRepository productPackageInfoScheduleRepository;
    @Resource
    private ProductPackageObjectRepository productPackageObjectRepository;
    @Resource
    private ProductPackageSurchargeRepository productPackageSurchargeRepository;
    @Resource
    private SurchargeRepository surchargeRepository;
    @Resource
    private ObjectRepository objectRepository;
    @Resource
    private RegionCustomRepository regionCustomRepository;
    @Resource
    private EntityPageIntoDtoPage entityPageIntoDtoPage;
    @Resource
    private MailService mailService;
    @Resource
    private MailTemplateRepository mailTemplateRepository;
    @Resource
    private UserProxy userProxy;
    @Resource
    private NotificationProducer notificationProducer;
    @Resource
    private SendFileTransferProducer sendFileTransferProducer;
    @Resource
    private ApplicationConfig applicationConfig;
    @Resource
    private ProductServiceElkRepositoryCustom productServiceElkRepositoryCustom;
    @Resource
    private HistoryUserProductRepository historyUserProductRepository;
    @Resource
    private ContentRepository contentRepository;
    @Resource
    private ProductServiceElkRepository productServiceElkRepository;
    @Resource
    private JwtTokenUtil jwtTokenUtil;
    @Resource
    private ThreadPoolExecutor threadPoolExecutor;
    @Resource
    private BookingCommandService bookingCommandService;
    @Resource
    private ContentElkRepository contentElkRepository;
    @Resource
    private ContentElkRepositoryCustom elkContentRepo;
    private final Random random = new Random();

//    @Override
//    @Transactional
//    public Product createProduct(ProductForm request, HttpServletRequest httpServletRequest) {
//        log.info("Create product {}", request.toString());
//        LocalDateTime now = LocalDateTime.now();
//        List<String> urlFile = new ArrayList<>();
//        Product product = modelMapper.map(request, Product.class);
//        ProductType productType = productTypeRepository.findById(request.getProductTypeId()).orElseThrow(() -> new NVException(ErrorCode.PRODUCT_TYPE_NOT_FOUND));
//        product.setCode(generateCode(now, productType.getCode(), false));
//        for (String url : request.getThumbnail()) {
//            String urlImage = url.substring(applicationConfig.getBucketTmp().length() + 1);
//            urlFile.add(urlImage);
//        }
//        product.setThumbnail(String.join(",", urlFile));
//        product.setCreatedAt(now);
//        product.setStatus(request.getStatus());
//        product.setIsHigh(true);
//        product = productRepository.save(product);
//        Long productId = product.getId();
//        if (List.of("TICKET", "SPA").contains(productType.getCode()) && request.getProductLocations().size() > 1) {
//            throw new NVException(ErrorCode.ONLY_ONE_POINT_ASSIGNED);
//        }
//        List<ProductLocation> productLocations = request.getProductLocations().stream().map(t -> {
//            ProductLocation productLocation = modelMapper.map(t, ProductLocation.class);
//            productLocation.setProductId(productId);
//            productLocation.setCreatedAt(now);
//            productLocation.setCreatedBy(request.getCreatedBy());
//            return productLocation;
//        }).toList();
//        productLocationRepository.saveAll(productLocations);
//        List<ProductImagesDescription> productImagesDescriptions = request.getProductImagesDescription()
//                .stream()
//                .map(productImagesDescriptionReq -> {
//                    ProductImagesDescription productImagesDescription = modelMapper.map(productImagesDescriptionReq, ProductImagesDescription.class);
//                    productImagesDescription.setProductId(productId);
//                    productImagesDescription.setCreatedAt(now);
//                    productImagesDescription.setCreatedBy(request.getCreatedBy());
//                    String urlImage = productImagesDescriptionReq.getUrl().substring(applicationConfig.getBucketTmp().length() + 1);
//                    urlFile.add(urlImage);
//                    productImagesDescription.setUrl(urlImage);
//                    return productImagesDescription;
//                })
//                .toList();
//        productImagesDescriptionRepository.saveAll(productImagesDescriptions);
//
//        List<ProductPolicies> productPolicies = request.getProductPolicies().stream().map(t -> {
//            ProductTypePolicy productTypePolicy = productTypePolicyRepository.findById(t.getProductTypePolicyId()).orElse(null);
//            if (productTypePolicy != null) {
//                ProductPolicies productLocation = modelMapper.map(t, ProductPolicies.class);
//                productLocation.setProductId(productId);
//                productLocation.setProductTypePolicyId(t.getProductTypePolicyId());
//                productLocation.setCreatedAt(now);
//                productLocation.setCreatedBy(request.getCreatedBy());
//                return productLocation;
//            } else {
//                throw new NVException(ErrorCode.PRODUCT_TYPE_POLICY_NOT_FOUND);
//            }
//        }).toList();
//        productPoliciesRepository.saveAll(productPolicies);
//
//        List<ProductPackage> productPackageList = new ArrayList<>();
//        for (ProductPackageForm productPackageForm : request.getPackages()) {
//            Set<Long> objectIds = productPackageForm.getPackageObjectForms().stream().map(PackageObjectForm::getObjectId).collect(Collectors.toSet());
//            List<ObjectEntity> objectEntities = objectRepository.findObjectEntitiesByIdIn(new ArrayList<>(objectIds));
//            boolean hasAdult = objectEntities.stream()
//                    .anyMatch(o -> Constant.ObjectEntity.ObjectCode.ADULT.equals(o.getCode()));
//            if (!hasAdult) {
//                throw new NVException(ErrorCode.ERR_REQUIRE_ADULT);
//            }
//
//            ProductPackage productPackage = modelMapper.map(productPackageForm, ProductPackage.class);
//            productPackage.setCode(generateCode(now, productType.getCode(), true));
//            productPackage.setProductId(productId);
//            productPackage.setCreatedBy(request.getCreatedBy());
//            productPackage.setCreatedAt(now);
//            List<ProductPackageUpPoint> upPoints = new ArrayList<>();
//            if(productPackageForm.getUpPoints()!= null) {
//                upPoints = productPackageForm.getUpPoints().stream().map(pPup -> {
//                    ProductPackageUpPoint upPoint = modelMapper.map(pPup, ProductPackageUpPoint.class);
//                    upPoint.setProductPackage(productPackage);
//                    upPoint.setCreatedBy(request.getCreatedBy());
//                    upPoint.setCreatedAt(now);
//                    return upPoint;
//                }).toList();
//            }
//
//            List<ProductGroupPackageSchedule> groupSchedules = new ArrayList<>();
//            if(productPackageForm.getGroupPackageScheduleForms()!= null){
//                groupSchedules = productPackageForm.getGroupPackageScheduleForms().stream().map(groupForm -> {
//                    ProductGroupPackageSchedule group = modelMapper.map(groupForm, ProductGroupPackageSchedule.class);
//                    group.setProductPackage(productPackage);
//                    group.setCreatedBy(request.getCreatedBy());
//                    group.setCreatedAt(now);
//
//                    List<String> urls = new ArrayList<>();
//                    List<ProductPackageInfoSchedule> infoSchedules = groupForm.getPackageInfoScheduleForms().stream().map(infoForm -> {
//                        ProductPackageInfoSchedule info = modelMapper.map(infoForm, ProductPackageInfoSchedule.class);
//                        info.setProductGroupPackageSchedule(group);
//                        info.setCreatedBy(request.getCreatedBy());
//                        for (String url : infoForm.getUrlImages()) {
//                            String urlImage = url.substring(applicationConfig.getBucketTmp().length() + 1);
//                            urls.add(urlImage);
//                        }
//                        info.setUrlImages(String.join(",", urls));
//                        info.setCreatedAt(now);
//                        return info;
//                    }).toList();
//                    urlFile.addAll(urls);
//                    group.setInfoSchedules(infoSchedules);
//                    return group;
//                }).toList();
//            }
//
//
//            List<ProductPackageObject> productPackageObjects = productPackageForm.getPackageObjectForms().stream().map(pPc -> {
//                ProductPackageObject productPackageCustom = modelMapper.map(pPc, ProductPackageObject.class);
//                productPackageCustom.setProductPackage(productPackage);
//                productPackageCustom.setCreatedBy(request.getCreatedBy());
//                productPackageCustom.setCreatedAt(now);
//                return productPackageCustom;
//            }).toList();
//
//            List<ProductPackageSurcharge> productPackageSurcharges = new ArrayList<>();
//            productPackageForm.getPackageSurcharges().forEach(tPs -> tPs.getSurchargeChild().forEach(item -> {
//                ProductPackageSurcharge productPackageSurcharge = modelMapper.map(item, ProductPackageSurcharge.class);
//                productPackageSurcharge.setProductPackage(productPackage);
//                productPackageSurcharge.setName(tPs.getName());
//                productPackageSurcharge.setCreatedBy(request.getCreatedBy());
//                productPackageSurcharge.setCreatedAt(now);
//                productPackageSurcharges.add(productPackageSurcharge);
//            }));
//
//            productPackage.setUpPoints(upPoints);
//            productPackage.setGroupPackageSchedules(groupSchedules);
//            productPackage.setProductPackageObjects(productPackageObjects);
//            productPackage.setPackageSurcharges(productPackageSurcharges);
//            productPackageList.add(productPackage);
//        }
//        productPackageRepository.saveAll(productPackageList);
//        // Move files from tmp folder -> service
//        urlFile.forEach(url -> sendFileTransferProducer.sendToQueue(url, url, applicationConfig.getBucketTmp(), applicationConfig.getBucketService()));
//        //Gửi thông báo và mail đến admin
//        sendNotificationAndMail(product, httpServletRequest);
//
//        pushProductElk(1, productId);
//        return product;
//    }
    @Override
    @Transactional
    public Product createProduct(ProductForm request, HttpServletRequest httpServletRequest) {
        log.info("Create product {}", request);
        LocalDateTime now = LocalDateTime.now();
        List<String> urlFile = new ArrayList<>();
        Product product = modelMapper.map(request, Product.class);
        ProductType productType = productTypeRepository.findById(request.getProductTypeId())
                .orElseThrow(() -> new NVException(ErrorCode.PRODUCT_TYPE_NOT_FOUND));

        product.setCode(generateCode(now, productType.getCode(), false));
        product.setCreatedAt(now);
        product.setStatus(request.getStatus());
        product.setIsHigh(true);
        if (!CollectionUtils.isEmpty(request.getThumbnail())) {
            for (String url : request.getThumbnail()) {
                if (url != null && !url.trim().isEmpty()) {
                    String urlImage = url.substring(applicationConfig.getBucketTmp().length() + 1);
                    urlFile.add(urlImage);
                }
            }
            product.setThumbnail(String.join(",", urlFile));
        }

        product = productRepository.save(product);
        Long productId = product.getId();
        if (!CollectionUtils.isEmpty(request.getProductLocations())) {

            if (List.of("TICKET", "SPA").contains(productType.getCode())
                    && request.getProductLocations().size() > 1) {
                throw new NVException(ErrorCode.ONLY_ONE_POINT_ASSIGNED);
            }

            List<ProductLocation> locations = request.getProductLocations()
                    .stream()
                    .map(t -> {
                        ProductLocation pl = modelMapper.map(t, ProductLocation.class);
                        pl.setProductId(productId);
                        pl.setCreatedAt(now);
                        pl.setCreatedBy(request.getCreatedBy());
                        return pl;
                    }).toList();

            productLocationRepository.saveAll(locations);
        }
        if (!CollectionUtils.isEmpty(request.getProductImagesDescription())) {
            List<ProductImagesDescription> images = request.getProductImagesDescription()
                    .stream()
                    .map(req -> {
                        ProductImagesDescription img = modelMapper.map(req, ProductImagesDescription.class);
                        img.setProductId(productId);
                        img.setCreatedAt(now);
                        img.setCreatedBy(request.getCreatedBy());

                        if (req.getUrl() != null && !req.getUrl().trim().isEmpty()) {
                            String urlImage = req.getUrl()
                                    .substring(applicationConfig.getBucketTmp().length() + 1);
                            img.setUrl(urlImage);
                            urlFile.add(urlImage);
                        }
                        return img;
                    }).toList();

            productImagesDescriptionRepository.saveAll(images);
        }
        if (!CollectionUtils.isEmpty(request.getProductPolicies())) {
            List<ProductPolicies> policies = request.getProductPolicies()
                    .stream()
                    .map(t -> {
                        ProductTypePolicy ptp = productTypePolicyRepository
                                .findById(t.getProductTypePolicyId())
                                .orElseThrow(() -> new NVException(ErrorCode.PRODUCT_TYPE_POLICY_NOT_FOUND));

                        ProductPolicies p = modelMapper.map(t, ProductPolicies.class);
                        p.setProductId(productId);
                        p.setCreatedAt(now);
                        p.setCreatedBy(request.getCreatedBy());
                        return p;
                    }).toList();

            productPoliciesRepository.saveAll(policies);
        }
        if (!CollectionUtils.isEmpty(request.getPackages())) {

            List<ProductPackage> productPackageList = new ArrayList<>();

            for (ProductPackageForm packageForm : request.getPackages()) {

                if (CollectionUtils.isEmpty(packageForm.getPackageObjectForms())) {
                    throw new NVException(ErrorCode.ERR_REQUIRE_ADULT);
                }

                Set<Long> objectIds = packageForm.getPackageObjectForms()
                        .stream()
                        .map(PackageObjectForm::getObjectId)
                        .collect(Collectors.toSet());

                List<ObjectEntity> objectEntities =
                        objectRepository.findObjectEntitiesByIdIn(new ArrayList<>(objectIds));

                boolean hasAdult = objectEntities.stream()
                        .anyMatch(o -> Constant.ObjectEntity.ObjectCode.ADULT.equals(o.getCode()));

                if (!hasAdult) {
                    throw new NVException(ErrorCode.ERR_REQUIRE_ADULT);
                }

                ProductPackage productPackage = modelMapper.map(packageForm, ProductPackage.class);
                productPackage.setCode(generateCode(now, productType.getCode(), true));
                productPackage.setProductId(productId);
                productPackage.setCreatedAt(now);
                productPackage.setCreatedBy(request.getCreatedBy());
                if (!CollectionUtils.isEmpty(packageForm.getUpPoints())) {
                    List<ProductPackageUpPoint> upPoints = packageForm.getUpPoints()
                            .stream()
                            .map(p -> {
                                ProductPackageUpPoint up = modelMapper.map(p, ProductPackageUpPoint.class);
                                up.setProductPackage(productPackage);
                                up.setCreatedAt(now);
                                up.setCreatedBy(request.getCreatedBy());
                                return up;
                            }).toList();
                    productPackage.setUpPoints(upPoints);
                }
                if (!CollectionUtils.isEmpty(packageForm.getGroupPackageScheduleForms())) {
                    List<ProductGroupPackageSchedule> groups =
                            packageForm.getGroupPackageScheduleForms().stream().map(gf -> {
                                ProductGroupPackageSchedule group =
                                        modelMapper.map(gf, ProductGroupPackageSchedule.class);
                                group.setProductPackage(productPackage);
                                group.setCreatedAt(now);
                                group.setCreatedBy(request.getCreatedBy());

                                if (!CollectionUtils.isEmpty(gf.getPackageInfoScheduleForms())) {
                                    List<ProductPackageInfoSchedule> infos =
                                            gf.getPackageInfoScheduleForms().stream().map(infoForm -> {
                                                ProductPackageInfoSchedule info =
                                                        modelMapper.map(infoForm, ProductPackageInfoSchedule.class);
                                                info.setProductGroupPackageSchedule(group);
                                                info.setCreatedAt(now);
                                                info.setCreatedBy(request.getCreatedBy());

                                                if (!CollectionUtils.isEmpty(infoForm.getUrlImages())) {
                                                    List<String> urls = new ArrayList<>();
                                                    for (String url : infoForm.getUrlImages()) {
                                                        String img = url.substring(applicationConfig.getBucketTmp().length() + 1);
                                                        urls.add(img);
                                                        urlFile.add(img);
                                                    }
                                                    info.setUrlImages(String.join(",", urls));
                                                }
                                                return info;
                                            }).toList();
                                    group.setInfoSchedules(infos);
                                }
                                return group;
                            }).toList();

                    productPackage.setGroupPackageSchedules(groups);
                }
                List<ProductPackageObject> objects = packageForm.getPackageObjectForms()
                        .stream()
                        .map(p -> {
                            ProductPackageObject obj = modelMapper.map(p, ProductPackageObject.class);
                            obj.setProductPackage(productPackage);
                            obj.setCreatedAt(now);
                            obj.setCreatedBy(request.getCreatedBy());
                            return obj;
                        }).toList();

                productPackage.setProductPackageObjects(objects);
                if (!CollectionUtils.isEmpty(packageForm.getPackageSurcharges())) {
                    List<ProductPackageSurcharge> surcharges = new ArrayList<>();
                    packageForm.getPackageSurcharges().forEach(ps ->
                            ps.getSurchargeChild().forEach(child -> {
                                ProductPackageSurcharge s = modelMapper.map(child, ProductPackageSurcharge.class);
                                s.setProductPackage(productPackage);
                                s.setName(ps.getName());
                                s.setCreatedAt(now);
                                s.setCreatedBy(request.getCreatedBy());
                                surcharges.add(s);
                            })
                    );
                    productPackage.setPackageSurcharges(surcharges);
                }

                productPackageList.add(productPackage);
            }

            productPackageRepository.saveAll(productPackageList);
        }
        // Move files from tmp folder -> service
        urlFile.forEach(url -> sendFileTransferProducer.sendToQueue(url, url, applicationConfig.getBucketTmp(), applicationConfig.getBucketService()
                )
        );
        sendNotificationAndMail(product, httpServletRequest);

        pushProductElk(1, productId);
        return product;
    }


    private void sendNotificationAndMail(Product product, HttpServletRequest httpServletRequest) {
        if (product.getStatus() == 1) {
            String token = SecurityUtils.getTokenFormHttpServletRequest(httpServletRequest);
            String accountUuid = product.getCreatedBy();
            if (io.micrometer.common.util.StringUtils.isBlank(accountUuid)) return;
            UserMerchantInfoRes merchant = userProxy.getUserByUuid(accountUuid);
            Map<String, Object> data = new HashMap<>();
            data.put("code", Constant.KeyAvailable.APPROVE_SERVICE);
            List<UserInfo> userInfos = userProxy.getUserAdmin(token);
            List<Map<String, Object>> accounts = new ArrayList<>();
            for (UserInfo userInfo : userInfos) {
                if (userInfo != null && StringUtils.isNotBlank(userInfo.getEmail()) &&
                        (Constant.Account.ADMIN_INTERNAL_USER_SYSTEM.equals(userInfo.getRole()) || Constant.Account.ADMIN_INTERNAL_TOUR.equals(userInfo.getRole()))
                ) {
                    MailTemplate mailTemplate = mailTemplateRepository.findByCode(MailType.APPROVE_SERVICE.getCode());
                    mailService.sendMail(mailTemplate, MailType.APPROVE_SERVICE.getCode(), userInfo.getEmail(), product, merchant.getMerchant().getNameBusiness());
                    Map<String, Object> account = new HashMap<>();
                    account.put("uuid", userInfo.getUuid());
                    accounts.add(account);
                }
            }
            data.put("serviceId", product.getId());
            data.put("serviceName", product.getName());
            data.put("accounts", accounts);
            data.put("langCode", "vi");
            if (!accounts.isEmpty()) {
                SentripNotifiMessage sentripNotifiMessage = new SentripNotifiMessage();
                sentripNotifiMessage.setData(data);
                sentripNotifiMessage.setNotificationType("SERVICE");
                notificationProducer.sendToQueue(sentripNotifiMessage);
            }
        }
    }

    // Cập nhật product lên elk
    private void pushProductElk(Integer type, Long productId) {
        CompletableFuture.runAsync(() -> {
            try {
                switch (type) {
                    // Tạo mới product trên elk
                    case 1 -> createProductElk(productId);
                    // Cập nhật thông tin product trên elk
                    case 2 -> updateProductElk(productId);
                    // Cập nhật trạng thái product trên elk
                    case 3 -> updateStatusProductElk(productId);
                    default -> log.info("");
                }
            } catch (Exception e) {
                log.error("Push product failed: {} - {}", type, productId, e);
            }
        }, threadPoolExecutor);
    }

    private void createProductElk(Long productId) {
        Product product = productRepository.findById(productId).orElse(null);
        if (product != null) {
            ProductElk productElk = modelMapper.map(product, ProductElk.class);
            findLocationOfProduct(product, productElk);
            findMinPriceOfProdcutPackage(productElk, product.getProductPackages());
            productServiceElkRepository.save(productElk);
        } else {
            log.warn("Product with id {} not found to create", productId);
        }
    }

    private void updateProductElk(Long productId) {
        Product product = productRepository.findById(productId).orElse(null);
        if (product != null) {
            ProductElk productElk = productServiceElkRepository.findById(productId).orElse(null);
            if (productElk != null) {
                productElk.setDescription(product.getDescription());
                productElk.setName(product.getName());
                productElk.setProductTypeId(product.getProductTypeId());
                productElk.setShortDescription(product.getShortDescription());
                productElk.setDescription(product.getDescription());
                productElk.setStatus(product.getStatus());
                productElk.setImage(product.getThumbnail());
                productElk.setTimeDay(product.getTimeDay());
                productElk.setTimeNight(product.getTimeNight());
                findLocationOfProduct(product, productElk);
                findMinPriceOfProdcutPackage(productElk, product.getProductPackages());
                productServiceElkRepository.save(productElk);
            } else {
                createProductElk(productId);
            }
        } else {
            log.warn("Product with id {} not found to update", productId);
        }
    }

    private void findLocationOfProduct(Product product, ProductElk productElk) {
        List<Locations> locations = product.getLocations().stream().map(pl -> {
            Locations location = modelMapper.map(pl, Locations.class);
            Content content = contentRepository.findContentById(pl.getIdLocation());
            location.setAddress(content.getMetaData().getAddress());
            return location;
        }).toList();
        productElk.setLocations(locations);
    }

    private void findMinPriceOfProdcutPackage(ProductElk productElk, List<ProductPackage> productPackages) {
        List<ProductPackageObject> productPackageObjects = productPackages.stream()
                .flatMap(pkg -> pkg.getProductPackageObjects().stream())
                .toList();

        ObjectEntity objectEntity = objectRepository.findByCode(Constant.ObjectEntity.ObjectCode.ADULT);
        Map<Long, List<ProductPackageObject>> mapProductPackageObjects = productPackageObjects.stream().collect(
                Collectors.groupingBy(ProductPackageObject::getObjectId));

        List<ProductPackageObject> productPackageObjectList = mapProductPackageObjects.get(objectEntity.getId());

        // Lấy giá nhỏ nhất từ giá của các đối tượng thuộc các gói được áp dụng trong dịch vụ
        BigDecimal price = productPackageObjectList.stream().min(Comparator.comparing(ProductPackageObject::getListPrice))
                .map(ProductPackageObject::getListPrice).orElse(null);

        productElk.setListPrice(price);
    }

    private void updateStatusProductElk(Long productId) {
        Product product = productRepository.findById(productId).orElse(null);
        if (product != null) {
            productServiceElkRepository.findById(productId).ifPresentOrElse(elk -> {
                elk.setStatus(product.getStatus());
                productServiceElkRepository.save(elk);
            }, () -> log.error(""));
        } else {
            log.warn("Product with id {} not found form update status", productId);
        }
    }

    @Override
    @Transactional
    public ProductView updateProduct(Long id, UpdateProductForm request) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new NVException(ErrorCode.PRODUCT_NOT_FOUND));
        LocalDateTime now = LocalDateTime.now();
        updateBasicInfo(product, request, now);
        updateLocations(id, request, now);
        updateImages(id, request, now);
        updatePolicies(id, request, now);
        updatePackages(id, request, now);

        pushProductElk(2, id);
        return toProductView(product);
    }

    private void updateBasicInfo(Product product, UpdateProductForm request, LocalDateTime now) {

        if (request.getName() != null)
            product.setName(request.getName());

        if (request.getShortDescription() != null)
            product.setShortDescription(request.getShortDescription());

        if (request.getDescription() != null)
            product.setDescription(request.getDescription());

        if (request.getThumbnail() != null)
            product.setThumbnail(String.join(",", request.getThumbnail()));

        if (request.getStatus() != null)
            product.setStatus(request.getStatus());

        product.setUpdatedAt(now);
        product.setUpdatedBy(request.getUpdatedBy());
        productRepository.save(product);
    }

    private void updateLocations(Long productId, UpdateProductForm request, LocalDateTime now) {

        if (request.getProductLocations() == null) return;

        for (ProductLocationForm f : request.getProductLocations()) {

            if (f.getId() == null) {
                ProductLocation loc = new ProductLocation();
                loc.setProductId(productId);
                loc.setIdLocation(f.getIdLocation());
                loc.setNameLocation(f.getNameLocation());
                loc.setCreatedAt(now);
                loc.setCreatedBy(request.getUpdatedBy());
                productLocationRepository.save(loc);
                continue;
            }

            ProductLocation loc = productLocationRepository.findById(f.getId())
                    .orElseThrow(() -> new NVException(ErrorCode.PRODUCT_LOCATION_NOT_FOUND));

            if (f.getIdLocation() != null)
                loc.setIdLocation(f.getIdLocation());

            if (f.getNameLocation() != null)
                loc.setNameLocation(f.getNameLocation());

            loc.setUpdatedAt(now);
            loc.setUpdatedBy(request.getUpdatedBy());
        }
    }

    private void updateImages(Long productId, UpdateProductForm request, LocalDateTime now) {

        if (request.getProductImagesDescription() == null) return;

        for (ProductImagesDescriptionForm f : request.getProductImagesDescription()) {

            if (f.getId() == null) {
                ProductImagesDescription img = new ProductImagesDescription();
                img.setProductId(productId);
                img.setUrl(f.getUrl());
                img.setDescription(f.getDescription());
                img.setCreatedAt(now);
                img.setCreatedBy(request.getUpdatedBy());
                productImagesDescriptionRepository.save(img);
                continue;
            }

            ProductImagesDescription img = productImagesDescriptionRepository.findById(f.getId())
                    .orElseThrow(() -> new NVException(ErrorCode.PRODUCT_IMAGE_NOT_FOUND));

            if (f.getUrl() != null)
                img.setUrl(f.getUrl());

            if (f.getDescription() != null)
                img.setDescription(f.getDescription());

            img.setUpdatedAt(now);
            img.setUpdatedBy(request.getUpdatedBy());
        }
    }

    private void updatePolicies(Long productId, UpdateProductForm request, LocalDateTime now) {

        if (request.getProductPolicies() == null) return;

        for (ProductPoliciesForm f : request.getProductPolicies()) {

            if (f.getId() == null) {
                ProductPolicies p = new ProductPolicies();
                p.setProductId(productId);
                p.setProductTypePolicyId(f.getProductTypePolicyId());
                p.setValue(f.getValue());
                p.setCreatedAt(now);
                p.setCreatedBy(request.getUpdatedBy());
                productPoliciesRepository.save(p);
                continue;
            }

            ProductPolicies p = productPoliciesRepository.findById(f.getId())
                    .orElseThrow(() -> new NVException(ErrorCode.PRODUCT_POLICY_NOT_FOUND));

            if (f.getValue() != null)
                p.setValue(f.getValue());

            p.setUpdatedAt(now);
            p.setUpdatedBy(request.getUpdatedBy());
        }
    }

    private void updatePackages(Long productId, UpdateProductForm request, LocalDateTime now) {

        if (request.getPackages() == null) return;

        for (ProductPackageForm f : request.getPackages()) {

            ProductPackage pkg = saveOrUpdatePackage(productId, request, f, now);
            updateUpPoints(pkg, request, f, now);
            updateGroupSchedules(pkg, request, f, now);
            updatePackageObjects(pkg, request, f, now);
            updatePackageSurcharges(pkg, request, f, now);
        }
    }

    private void updateGroupSchedules(ProductPackage pkg,
                                      UpdateProductForm request,
                                      ProductPackageForm f,
                                      LocalDateTime now) {

        if (f.getGroupPackageScheduleForms() == null) return;

        for (GroupPackageScheduleForm gForm : f.getGroupPackageScheduleForms()) {

            ProductGroupPackageSchedule group;

            if (gForm.getId() == null) {
                group = new ProductGroupPackageSchedule();
                group.setCreatedAt(now);
                group.setCreatedBy(request.getUpdatedBy());
            } else {
                group = productGroupPackageScheduleRepository.findById(gForm.getId())
                        .orElseThrow(() -> new NVException(ErrorCode.GROUP_PACKAGE_SCHEDULE_NOT_FOUND));
                group.setUpdatedAt(now);
                group.setUpdatedBy(request.getUpdatedBy());
            }

            modelMapper.map(gForm, group);
            group.setProductPackage(pkg);
            productGroupPackageScheduleRepository.save(group);
            updatePackageInfoSchedules(group, request, gForm, now);
        }
    }

    private void updatePackageInfoSchedules(ProductGroupPackageSchedule group,
                                            UpdateProductForm request,
                                            GroupPackageScheduleForm gForm,
                                            LocalDateTime now) {

        if (gForm.getPackageInfoScheduleForms() == null) return;

        for (PackageInfoScheduleForm infoForm : gForm.getPackageInfoScheduleForms()) {

            ProductPackageInfoSchedule info;

            if (infoForm.getId() == null) {
                info = new ProductPackageInfoSchedule();
                info.setCreatedAt(now);
                info.setCreatedBy(request.getUpdatedBy());
            } else {
                info = productPackageInfoScheduleRepository.findById(infoForm.getId())
                        .orElseThrow(() -> new NVException(ErrorCode.PACKAGE_INFO_SCHEDULE_NOT_FOUND));
                info.setUpdatedAt(now);
                info.setUpdatedBy(request.getUpdatedBy());
            }

            modelMapper.map(infoForm, info);
            info.setUrlImages(String.join(",", infoForm.getUrlImages()));
            info.setProductGroupPackageSchedule(group);

            productPackageInfoScheduleRepository.save(info);
        }
    }

    private ProductPackage saveOrUpdatePackage(
            Long productId, UpdateProductForm request,
            ProductPackageForm f, LocalDateTime now) {

        ProductPackage pkg;

        if (f.getId() == null) {
            pkg = new ProductPackage();
            pkg.setProductId(productId);
            pkg.setCode(generateCode(now, request.getProductTypeCode(), true));
            pkg.setCreatedAt(now);
            pkg.setCreatedBy(request.getUpdatedBy());
        } else {
            pkg = productPackageRepository.findById(f.getId())
                    .orElseThrow(() -> new NVException(ErrorCode.PRODUCT_PACKAGE_NOT_FOUND));
            pkg.setUpdatedAt(now);
            pkg.setUpdatedBy(request.getUpdatedBy());
        }

        pkg.setName(f.getName());
        pkg.setDescription(f.getDescription());
        pkg.setTicketBookingDeadline(f.getTicketBookingDeadline());
        pkg.setRegulationsCustomer(f.getRegulationsCustomer());

        return productPackageRepository.save(pkg);
    }

    private void updateUpPoints(ProductPackage pkg, UpdateProductForm request,
                                ProductPackageForm f, LocalDateTime now) {

        for (ProductPackageUpPointForm upForm : f.getUpPoints()) {
            if (upForm.getId() == null) {
                ProductPackageUpPoint up = modelMapper.map(upForm, ProductPackageUpPoint.class);
                up.setProductPackage(pkg);
                up.setCreatedAt(now);
                up.setCreatedBy(request.getUpdatedBy());
                productPackageUpPointRepository.save(up);
                continue;
            }
            ProductPackageUpPoint up = productPackageUpPointRepository.findById(upForm.getId())
                    .orElseThrow(() -> new NVException(ErrorCode.UP_POINT_NOT_FOUND));
            modelMapper.map(upForm, up);
            up.setUpdatedAt(now);
            up.setUpdatedBy(request.getUpdatedBy());
        }
    }

    private void updatePackageObjects(ProductPackage pkg, UpdateProductForm request,
                                      ProductPackageForm f, LocalDateTime now) {

        for (PackageObjectForm o : f.getPackageObjectForms()) {
            if (o.getId() == null) {
                ProductPackageObject obj = modelMapper.map(o, ProductPackageObject.class);
                obj.setProductPackage(pkg);
                obj.setCreatedAt(now);
                obj.setCreatedBy(request.getUpdatedBy());
                productPackageObjectRepository.save(obj);
                continue;
            }
            ProductPackageObject obj = productPackageObjectRepository.findById(o.getId())
                    .orElseThrow(() -> new NVException(ErrorCode.PACKAGE_OBJECT_NOT_FOUND));
            modelMapper.map(o, obj);
            obj.setUpdatedAt(now);
            obj.setUpdatedBy(request.getUpdatedBy());
        }
    }

    private void updatePackageSurcharges(ProductPackage pkg,
                                         UpdateProductForm request,
                                         ProductPackageForm f,
                                         LocalDateTime now) {

        for (PackageSurchargeForm s : f.getPackageSurcharges()) {
            if (s.getId() == null || s.getId() <= 0) {

                for (PackageSurchargeForm.SurchargeChild child : s.getSurchargeChild()) {

                    Surcharge surcharge = surchargeRepository.findById(child.getSurchargeId())
                            .orElseThrow(() -> new NVException(ErrorCode.SURCHARGE_NOT_FOUND));

                    ProductPackageSurcharge sc = new ProductPackageSurcharge();
                    sc.setProductPackage(pkg);
                    sc.setSurchargeId(surcharge.getId());
                    sc.setName(s.getName());
                    sc.setPrice(child.getPrice());
                    sc.setCreatedAt(now);
                    sc.setCreatedBy(request.getUpdatedBy());

                    productPackageSurchargeRepository.save(sc);
                }
                continue;
            }
            ProductPackageSurcharge sc = productPackageSurchargeRepository
                    .findById(s.getId())
                    .orElseThrow(() -> new NVException(ErrorCode.PACKAGE_SURCHARGE_NOT_FOUND));

            PackageSurchargeForm.SurchargeChild child = s.getSurchargeChild().get(0);
            surchargeRepository.findById(child.getSurchargeId())
                    .orElseThrow(() -> new NVException(ErrorCode.SURCHARGE_NOT_FOUND));
            sc.setSurchargeId(child.getSurchargeId());
            sc.setName(s.getName());
            sc.setPrice(child.getPrice());
            sc.setUpdatedAt(now);
            sc.setUpdatedBy(request.getUpdatedBy());
        }
    }

    private ProductView toProductView(Product product) {

        return ProductView.builder()
                .id(product.getId())
                .productTypeId(product.getProductTypeId())
                .productTypeName(
                        product.getProductType() != null
                                ? product.getProductType().getName()
                                : null
                )
                .name(product.getName())
                .code(product.getCode())
                .startDate(product.getStartDate())
                .endDate(product.getEndDate())
                .startHour(product.getStartHour())
                .status(product.getStatus())
                .timeDay(product.getTimeDay())
                .timeNight(product.getTimeNight())
                .shortDescription(product.getShortDescription())
                .description(product.getDescription())
                .thumbnail(
                        product.getThumbnail() != null
                                ? List.of(product.getThumbnail().split(","))
                                : null
                )
                .video(product.getVideo())
                .rate(product.getRate())
                .commentCount(product.getCommentCount())
                .isTrend(product.getIsTrend())
                .createdAt(product.getCreatedAt())
                .createdBy(product.getCreatedBy())
                .updatedAt(product.getUpdatedAt())
                .updatedBy(product.getUpdatedBy())
                .build();
    }

    @Override
    public DetailProductViewTool getDetailProductTool(Long id) {
        Product product = productRepository.findById(id).orElseThrow(() -> new NVException(ErrorCode.PRODUCT_NOT_FOUND));
        DetailProductViewTool view = modelMapper.map(product, DetailProductViewTool.class);
        if (product.getThumbnail() != null) {
            view.setThumbnail(List.of(product.getThumbnail().split(",")));
        }
        List<ProductLocationView> locationViews =
                productLocationRepository.findByProduct_Id(id)
                        .stream()
                        .map(this::toLocationView)
                        .toList();
        view.setProductLocations(locationViews);
        List<ProductImagesDescriptionView> imageViews =
                productImagesDescriptionRepository.findByProductId(id)
                        .stream()
                        .map(this::toImageView)
                        .toList();
        view.setProductImagesDescription(imageViews);
        List<ProductPoliciesView> policyViews =
                productPoliciesRepository.findByProductId(id)
                        .stream()
                        .map(this::toPolicyView)
                        .toList();
        view.setProductPolicies(policyViews);
        List<ProductPackageView> packageViews =
                productPackageRepository.findByProduct_Id(id)
                        .stream()
                        .map(this::toPackageView)
                        .toList();
        view.setPackages(packageViews);

        return view;
    }

    private ProductLocationView toLocationView(ProductLocation e) {
        ProductLocationView v = new ProductLocationView();
        v.setId(e.getId());
        v.setIdLocation(e.getIdLocation());
        v.setNameLocation(e.getNameLocation());
        return v;
    }

    private ProductImagesDescriptionView toImageView(ProductImagesDescription e) {
        return ProductImagesDescriptionView.builder()
                .url(e.getUrl())
                .description(e.getDescription())
                .build();
    }

    private ProductPoliciesView toPolicyView(ProductPolicies e) {

        ProductPoliciesView v = new ProductPoliciesView();
        v.setId(e.getId());
        v.setProductTypePolicyId(e.getProductTypePolicyId());
        v.setValue(e.getValue());

        if (e.getProductTypePolicy() != null) {
            v.setName(e.getProductTypePolicy().getName());
        }

        return v;
    }

    private ProductPackageView toPackageView(ProductPackage p) {
        ProductPackageView v = new ProductPackageView();
        v.setId(p.getId());
        v.setCode(p.getCode());
        v.setName(p.getName());
        v.setTicketBookingDeadline(p.getTicketBookingDeadline());
        v.setDescription(p.getDescription());
        v.setRegulationsCustomer(p.getRegulationsCustomer());
        if (p.getUpPoints() != null) {
            v.setUpPoints(
                    p.getUpPoints().stream()
                            .map(up -> modelMapper.map(up, PackageUpPointView.class))
                            .toList()
            );
        }
        if (p.getPackageSurcharges() != null) {
            Map<String, List<ProductPackageSurcharge>> listMap = p.getPackageSurcharges().stream().collect(Collectors.groupingBy(ProductPackageSurcharge::getName));
            List<PackageSurchargeView> surchargeViewsList = new ArrayList<>();
            for (Map.Entry<String, List<ProductPackageSurcharge>> entry : listMap.entrySet()) {
                PackageSurchargeView packageSurchargeView = new PackageSurchargeView();

                packageSurchargeView.setName(entry.getKey());
                List<PackageSurchargeView.SurchargeChildView> listChild = entry.getValue().stream().map(t -> modelMapper.map(t, PackageSurchargeView.SurchargeChildView.class)).toList();
                packageSurchargeView.setSurchargeChild(listChild);
                surchargeViewsList.add(packageSurchargeView);
            }

            v.setPackageSurcharges(surchargeViewsList);
        }
        if (p.getGroupPackageSchedules() != null) {
            v.setGroupPackageScheduleForms(
                    p.getGroupPackageSchedules().stream().map(gs -> {

                        PackageScheduleView gsv = new PackageScheduleView();
                        gsv.setId(gs.getId());
                        gsv.setStt(gs.getStt());
                        gsv.setName(gs.getName());

                        gsv.setPackageInfoScheduleForms(
                                gs.getInfoSchedules().stream().map(info -> {

                                    PackageInfoScheduleView isv = new PackageInfoScheduleView();
                                    isv.setId(info.getId());
                                    isv.setHours(info.getHours());
                                    isv.setAddress(info.getAddress());
                                    isv.setDescription(info.getDescription());
                                    if (info.getUrlImages() != null && !info.getUrlImages().isBlank()) {
                                        isv.setUrlImages(
                                                Arrays.stream(info.getUrlImages().split(","))
                                                        .map(String::trim)
                                                        .toList()
                                        );
                                    } else {
                                        isv.setUrlImages(List.of());
                                    }
                                    return isv;
                                }).toList()
                        );

                        return gsv;
                    }).toList()
            );
        }
        if (p.getProductPackageObjects() != null) {
            v.setPackageObjectForms(
                    p.getProductPackageObjects().stream().map(po -> {

                        PackageObjectView pov = new PackageObjectView();
                        pov.setId(po.getId());
                        pov.setObjectId(po.getObjectId());

                        if (po.getListPrice() != null) {
                            pov.setListPrice(po.getListPrice().longValue());
                        }

                        pov.setMinimumQuantity(po.getMinimumQuantity());
                        pov.setMultiples(po.getMultiples());

                        return pov;
                    }).toList()
            );
        }

        return v;
    }

    @Override
    public Page<ProductListViewTool> searchProductTool(
            String keyword,
            String startDate,
            String endDate,
            Integer status,
            String code,
            String type,
            Pageable pageable) {

        keyword = (keyword == null || keyword.trim().isEmpty()) ? null : keyword;
        code = (code == null || code.trim().isEmpty()) ? null : code;
        type = (type == null || type.trim().isEmpty()) ? null : type;

        LocalDateTime startDateTime = null;
        LocalDateTime endDateTime = null;

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

        if (startDate != null && !startDate.isBlank()) {
            startDateTime = LocalDate.parse(startDate, formatter).atStartOfDay();
        }

        if (endDate != null && !endDate.isBlank()) {
            endDateTime = LocalDate.parse(endDate, formatter).atTime(LocalTime.MAX);
        }

        Page<Product> productPage = productRepository.searchProductTool(
                keyword,
                startDateTime,
                endDateTime,
                status,
                code,
                type,
                pageable
        );
        return productPage.map(product -> {
            ProductListViewTool view = modelMapper.map(product, ProductListViewTool.class);
            if (product.getProductType() != null) {
                view.setProductTypeName(product.getProductType().getName());
            }
            BigDecimal minAdultPrice = productRepository.findMinAdultPriceByProductId(product.getId());
            view.setPrice(minAdultPrice != null ? minAdultPrice : BigDecimal.ZERO);
            return view;
        });
    }

    @Override
    @Transactional
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new NVException(ErrorCode.PRODUCT_NOT_FOUND));
        if (!Objects.equals(product.getStatus(), ProductStatus.DRAFT.getStatus())) {
            throw new NVException(ErrorCode.STATUS_INVALID);
        }
        List<ProductPackage> packages = productPackageRepository.findByProductId(id);

        for (ProductPackage pkg : packages) {

            Long pkgId = pkg.getId();

            productPackageUpPointRepository.deleteByProductPackageId(pkgId);

            List<ProductGroupPackageSchedule> groups =
                    productGroupPackageScheduleRepository.findByProductPackageId(pkgId);

            for (ProductGroupPackageSchedule g : groups) {
                productPackageInfoScheduleRepository
                        .deleteByProductGroupPackageScheduleId(g.getId());
            }

            productGroupPackageScheduleRepository.deleteByProductPackageId(pkgId);
            productPackageObjectRepository.deleteByProductPackageId(pkgId);
            productPackageSurchargeRepository.deleteByProductPackageId(pkgId);
        }
        productPackageRepository.deleteByProductId(id);
        productLocationRepository.deleteByProductId(id);
        productImagesDescriptionRepository.deleteByProductId(id);
        productPoliciesRepository.deleteByProductId(id);
        productRepository.delete(product);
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

    private List<String> groupCodeProductType(Integer type) {
        return codeProductType().getOrDefault(type, null);
    }

    private Integer groupProductType(String code) {
        return codeProductType().entrySet()
                .stream()
                .filter(e -> e.getValue().contains(code))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(null);
    }

    private Map<Integer, List<String>> codeProductType() {
        return Map.of(1, List.of("TICKET", "SPA"), 2, List.of("DAY_TOUR", "MULTI_DAY_TOUR"), 3, List.of("DAY_CRUISE", "OVERNIGHT_CRUISE"));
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

    @Override
    public Page<ProductCardView> getPageProduct(String keyword, String productType, Long minPrice, Long maxPrice, Double rate,
                                                String locationName, Integer filterSort, Boolean isFavorite, String langCode,
                                                Pageable pageable, HttpServletRequest request) {
        String requestTokenHeader = request.getHeader(applicationConfig.getTokenKey());
        if (requestTokenHeader != null && StringUtils.isNotBlank(keyword)) {
            JwtUser jwtUser = jwtTokenUtil.getJwUserFromToken(requestTokenHeader);
            HistoryUserProduct historySearch = new HistoryUserProduct();
            historySearch.setUserId(jwtUser.getId());
            historySearch.setKeySearch(keyword);
            historySearch.setIsSearch(0);
            historySearch.setCreated(LocalDate.now());
            historyUserProductRepository.save(historySearch);
        }
        Page<Product> productPage = findPageProductBy(isFavorite, keyword, productType, rate, locationName, pageable);

        Map<Long, List<ProductPackageObject>> map =
                productPage.stream()
                        .collect(Collectors.toMap(
                                Product::getId,
                                product -> product.getProductPackages().stream()
                                        .flatMap(pkg -> pkg.getProductPackageObjects().stream())
                                        .toList()
                        ));
        return entityPageIntoDtoPage.mapFilterEntityPageIntoDtoPages(productPage, null,
                product -> mapProductCardViewFormProduct(langCode, product, map, minPrice, maxPrice, null, null),
                buildProductCardComparator(filterSort), pageable);
    }

    private Page<Product> findPageProductBy(Boolean isFavorite, String keyword, String productType, Double rate, String locationName, Pageable pageable) {
        Page<Product> productPage;
        if (Boolean.FALSE.equals(isFavorite)) {
            List<String> idLocationList = new ArrayList<>();
            if (StringUtils.isNotBlank(keyword)) {
                List<Region> regionList = regionCustomRepository.getRegionCustom(keyword, "vi");
                idLocationList.addAll(regionList.stream().map(Region::getId).toList());
            }
            if (StringUtils.isNotBlank(locationName)) {
                List<String> locationNames = Arrays.asList(locationName.split(","));
                List<ContentElk> contentElkList = elkContentRepo.getListContentByListLocationInAddress(locationNames);
                idLocationList.addAll(contentElkList.stream().map(ContentElk::getId).toList());
            }
            List<String> productTypes = null;
            if (StringUtils.isNotBlank(productType)) {
                productTypes = Arrays.asList(productType.split(","));
            }
            productPage = productRepository.searchByNameOrLocation(keyword, productTypes, idLocationList.isEmpty() ? null : idLocationList, rate, pageable);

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
            case 2 -> Comparator.comparing(ProductCardView::getListPrice, Comparator.nullsLast(BigDecimal::compareTo));
            case 3 ->
                    Comparator.comparing(ProductCardView::getRate, Comparator.nullsLast(BigDecimal::compareTo).reversed());
            default -> null;
        };
    }

    @Override
    public DetailProductViewApp getDetailProduct(Long id, String langCode, HttpServletRequest header) {
        Product product = productRepository.findById(id).orElseThrow(() -> new NVException(ErrorCode.PRODUCT_NOT_FOUND));
        String requestTokenHeader = header.getHeader("NVTRAVEL-TOKEN");
        if (!StringUtils.isBlank(requestTokenHeader)) {
            JwtUser jwtUser = jwtTokenUtil.getJwUserFromToken(requestTokenHeader);
            HistoryUserProduct history = new HistoryUserProduct();
            history.setUserId(jwtUser.getId());
            history.setProductId(product.getId());
            historyUserProductRepository.save(history);
        }
        DetailProductViewApp detailProductViewApp = modelMapper.map(product, DetailProductViewApp.class);
        if (List.of("TICKET", "SPA").contains(product.getProductType().getCode())) {
            ContentElk contentElk = contentElkRepository.findById(product.getLocations().getFirst().getIdLocation()).orElseThrow(() -> new NVException(ErrorCode.PRODUCT_LOCATION_NOT_FOUND));
            detailProductViewApp.setDescription(contentElk.getDescription());
            detailProductViewApp.setShortDescription(contentElk.getShortDescription());
            if (contentElk.getMetaData() != null) {
                detailProductViewApp.setAddress(contentElk.getMetaData().getAddress());
                detailProductViewApp.setDistanceToCenter(contentElk.getMetaData().getDistanceToCenter());
            }
            detailProductViewApp.setDistanceText("Cách Trung Tâm tp");
        }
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
                Collectors.toMap(ProductTypePolicy::getId, u -> u, (a, b) -> a));
        for (ProductPoliciesView productPoliciesView : detailProductViewApp.getProductPolicies()) {
            ProductTypePolicy policy = mapProductTypePolicy.get(productPoliciesView.getProductTypePolicyId());
            productPoliciesView.setName(policy != null ? policy.getName() : "Chính sách áp dụng");
        }

        detailProductViewApp.setProductImages(imagesViews);
        detailProductViewApp.setListPrice(minAdultPrice);
        detailProductViewApp.setBookedCount(80000);
        return detailProductViewApp;
    }

    @Override
    @Transactional
    public Boolean approveProduct(ApproveForm request) {
        Product product = productRepository.getDetail(request.getId().intValue());
        if (product == null) {
            throw new NVException(ErrorCode.PRODUCT_NOT_FOUND);
        }
        ProductStatus newStatus;
        switch (request.getStatus()) {
            case 2:
                newStatus = ProductStatus.APPROVED;
                if (request.getReason() == null) {
                    throw new NVException(ErrorCode.REASON_REQUIRED);
                }
                sendNotificationSubmitForApproval(product);
                break;
            case 3:
                newStatus = ProductStatus.REJECTED;
                sendNotificationSubmitForApproval(product);
                break;
            default:
                throw new NVException(ErrorCode.INVALID_STATUS);
        }
        product.setStatus(newStatus.getStatus());
        productRepository.save(product);
        return true;
    }

    private void sendNotificationSubmitForApproval(Product product) {
        String accountUuid = product.getCreatedBy();
        if (io.micrometer.common.util.StringUtils.isBlank(accountUuid)) return;
        UserMerchantInfoRes merchant = userProxy.getUserByUuid(accountUuid);
        log.info(new Gson().toJson(merchant));
        if (merchant == null || io.micrometer.common.util.StringUtils.isBlank(merchant.getEmail())) return;
        MailTemplate mailTemplate = mailTemplateRepository.findByCode(
                MailType.APPROVE_SERVICE.getCode()
        );
        mailService.sendMail(
                mailTemplate,
                MailType.APPROVE_SERVICE.getCode(),
                merchant.getEmail(),
                product,
                merchant.getMerchant().getNameBusiness()
        );
        Map<String, Object> data = new HashMap<>();
        data.put("code", Constant.KeyAvailable.APPROVE_SERVICE);
        data.put("serviceId", product.getId());
        data.put("serviceName", product.getName());
        data.put("langCode", "vi");
        Map<String, Object> account = new HashMap<>();
        account.put("uuid", merchant.getUuid());
        data.put("accounts", List.of(account));
        SentripNotifiMessage message = new SentripNotifiMessage();
        message.setNotificationType("SERVICE");
        message.setData(data);
        notificationProducer.sendToQueue(message);
    }


    @Override
    public Page<ProductListItemSelect> listProductItemSelect(Pageable pageable) {
        List<Product> listProduct = productRepository.getAll(pageable);
        List<ProductListItemSelect> view = listProduct.stream().map(data -> modelMapper.map(data, ProductListItemSelect.class)).toList();
        return new PageImpl<>(view, pageable, listProduct.size());
    }

    @Override
    public Page<ProductTypeView> listProductType(String type, Pageable pageable) {
        if (type != null && type.trim().isEmpty()) {
            type = null;
        }
        Page<ProductType> page = productTypeRepository.findAllByType(type, pageable);
        return page.map(productType ->
                modelMapper.map(productType, ProductTypeView.class)
        );
    }

    @Override
    @Transactional
    public Map<String, Object> toggleHigh(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new NVException(ErrorCode.PRODUCT_NOT_FOUND));
        product.setIsHigh(!Boolean.TRUE.equals(product.getIsHigh()));
        product.setUpdatedAt(LocalDateTime.now());
        productRepository.save(product);
        return Map.of(
                "id", product.getId(),
                "isHigh", product.getIsHigh(),
                "statusText", product.getIsHigh() ? "On" : "Off"
        );
    }

    @Override
    public void updateInfoProduct(UpdateRateMessage message) {
        try {
            productRepository.findById(Long.valueOf(message.getContentId())).ifPresentOrElse(product -> {
                        Long commentCount = product.getCommentCount();
                        if (message.getType() > 0) {
                            product.setCommentCount(commentCount != null ? commentCount + 1 : 1);
                        } else {
                            commentCount = commentCount - 1;
                            product.setCommentCount(commentCount < 0 ? 0 : commentCount);
                        }
                        switch (message.getPostRate()) {
                            case 1 -> product.setCount1(product.getCount1() + 1);
                            case 2 -> product.setCount1(product.getCount2() + 1);
                            case 3 -> product.setCount1(product.getCount3() + 1);
                            case 4 -> product.setCount1(product.getCount4() + 1);
                            default -> product.setCount1(product.getCount5() + 1);
                        }
                        Long countPoint = product.getCount1() * 2 + product.getCount2() * 4 + product.getCount3() * 6 + product.getCount4() * 8 + product.getCount5() * 10;
                        BigDecimal rate = BigDecimal.valueOf(countPoint / product.getCommentCount());
                        product.setRate(rate);
                        productRepository.save(product);
                    },
                    () -> log.warn("Update info product error: {} - {} with comment: {} - {} - {}", message.getContentId(), message.getContentType(),
                            message.getCommentId(), message.getType(), message.getPostRate()));
        } catch (Exception e) {
            log.warn(e.getMessage());
        }
    }

    @Override
    public List<ProductInspirationPlaces> getInspirationPlaces(String address, Pageable pageable) {
        List<ProductElk> productElk = productServiceElkRepositoryCustom.getListProductWithFilter(address, pageable);
        return resultProductInspirationPlaces(productElk);
    }

    @Override
    public List<ProductInspirationPlaces> getTopExperience(Pageable pageable) {
        List<ProductElk> productElks = productServiceElkRepositoryCustom.getListProduct(pageable);
        return resultProductInspirationPlaces(productElks);
    }

    private List<ProductInspirationPlaces> resultProductInspirationPlaces(List<ProductElk> productElks) {
        List<ProductInspirationPlaces> view = new ArrayList<>();
        if (!productElks.isEmpty()) {
            List<Long> productTypeId = productElks.stream().map(ProductElk::getProductTypeId).toList();

            List<ProductType> productTypes = productTypeRepository.findAllById(productTypeId);
            Map<Long, ProductType> mapProductType = productTypes.stream().collect(Collectors.toMap(ProductType::getId, u -> u));
            view = productElks.stream().map(pe -> {
                ProductInspirationPlaces productInspirationPlaces = modelMapper.map(pe, ProductInspirationPlaces.class);

                ProductType productType = mapProductType.getOrDefault(pe.getProductTypeId(), null);
                ProductTypeView productTypeView = modelMapper.map(productType, ProductTypeView.class);
                productInspirationPlaces.setProductType(productTypeView);
                productInspirationPlaces.setImage(applicationConfig.getCdnUrl() + "/" + pe.getImage());
                pe.getLocations().stream().filter(lo -> StringUtils.isNotBlank(lo.getAddress())).findFirst()
                        .ifPresent(location -> {
                            productInspirationPlaces.setLocationId(location.getId());
                            productInspirationPlaces.setAddress(location.getAddress());
                        });
                return productInspirationPlaces;
            }).toList();
        }

        return view;
    }

    @Override
    public List<ProductInspirationPlaces> getHistoryProduct(HttpServletRequest header, Pageable pageable) {
        String requestTokenHeader = header.getHeader("NVTRAVEL-TOKEN");
        JwtUser jwtUser = jwtTokenUtil.getJwUserFromToken(requestTokenHeader);
        List<HistoryUserProduct> historyUserProducts = historyUserProductRepository.listProductHistory(jwtUser.getId());
        if (historyUserProducts != null) {
            List<Long> listId = historyUserProducts.stream().map(HistoryUserProduct::getId).toList();
            List<ProductElk> productElksLists = productServiceElkRepositoryCustom.getListProductByIds(listId, pageable);
            if (productElksLists != null) {
                return productElksLists.stream().map(pe -> modelMapper.map(pe, ProductInspirationPlaces.class)).toList();
            }
        }
        return new ArrayList<>();
    }

    @Override
    public List<Map<String, Object>> getHistorySearch(HttpServletRequest header) {
        String requestTokenHeader = header.getHeader(applicationConfig.getTokenKey());
        JwtUser jwtUser = jwtTokenUtil.getJwUserFromToken(requestTokenHeader);
        List<HistoryUserProduct> historyUserProducts = historyUserProductRepository.listSearchHistory(jwtUser.getId());
        return historyUserProducts.stream()
                .map(historyUserProduct -> Map.<String, Object>of(
                        "id", historyUserProduct.getId(),
                        "value", historyUserProduct.getKeySearch()
                ))
                .toList();
    }

    @Override
    public Page<ProductCardView> pageTabProductSuggest(Double latitude, Double longitude, String langCode, Pageable pageable, HttpServletRequest request) {
        Long numberRandom = bookingCommandService.generateSeed(request, null, null, pageable);
        Page<Product> productPage = productRepository.findRandomProductActive(numberRandom, pageable);
        Map<Long, List<ProductPackageObject>> map =
                productPage.stream()
                        .collect(Collectors.toMap(
                                Product::getId,
                                product -> product.getProductPackages().stream()
                                        .flatMap(pkg -> pkg.getProductPackageObjects().stream())
                                        .toList()
                        ));

        return entityPageIntoDtoPage.mapFilterEntityPageIntoDtoPages(productPage, null,
                product -> mapProductCardViewFormProduct(langCode, product, map, null, null, latitude, longitude),
                buildProductCardComparator(null), pageable);
    }

    private ProductCardView mapProductCardViewFormProduct(String langCode, Product product, Map<Long, List<ProductPackageObject>> map, Long minPrice, Long maxPrice, Double latitude, Double longitude) {
        ProductCardView cardView = modelMapper.map(product, ProductCardView.class);
        ProductTypeView productTypeView = modelMapper.map(product.getProductType(), ProductTypeView.class);
        cardView.setProductType(productTypeView);
        Integer type = groupProductType(productTypeView.getCode());
        if (type != null && type == 1) {
            Content content = contentRepository.findContentById(product.getLocations().getFirst().getIdLocation());
            if (content == null) {
                return null;
            }
            cardView.setThumbnailUrl(getLinkFullCdn(applicationConfig.getBucketCms(), content.getLogo()));
            cardView.setCommentCount(content.getCommentData().getCommentCount());
            cardView.setRate(BigDecimal.valueOf(content.getCommentData().getEvaluatePoint() > 5 ? content.getCommentData().getEvaluatePoint() / 2 : content.getCommentData().getEvaluatePoint() == 0 ? 5 : content.getCommentData().getEvaluatePoint()));
            String distanceText;
            int distance = 0;
            Double latitudeContent = (double) 0;
            Double longitudeContent = (double) 0;
            if (content.getMetaData() != null && content.getMetaData().getLoc() != null) {
                Content.Loc loc = content.getMetaData().getLoc();
                if (loc.getCoordinates() != null && !CollectionUtils.isEmpty(loc.getCoordinates())) {
                    latitudeContent = loc.getCoordinates().getLast();
                    longitudeContent = loc.getCoordinates().getFirst();
                }
            }

            if (latitude == null || longitude == null) {
                latitude = applicationConfig.getLatRegionDefault();
                longitude = applicationConfig.getLonRegionDefault();
                distance = Utils.distance(latitude, longitude, latitudeContent, longitudeContent);
                distanceText = Utils.getDistanceTextByLangCode(langCode, DistanceType.AWAY_THE_CENTER);
            } else {
                distanceText = Utils.getDistanceTextByLangCode(langCode, DistanceType.YOUR_WAY);
            }
            cardView.setDistance(distance);
            cardView.setDistanceText(distanceText);
        } else {
            cardView.setThumbnailUrl(getLinkFullCdn(applicationConfig.getBucketService(), product.getThumbnail()));
            cardView.setCommentCount(product.getCommentCount() == null ? 0 : product.getCommentCount());
            cardView.setRate(Objects.equals(product.getRate(), BigDecimal.valueOf(0)) || product.getRate() == null ? BigDecimal.valueOf(5) : product.getRate());
        }
        List<ProductPackageObject> productPackageObjects = map.get(product.getId());
        Map<Long, List<ProductPackageObject>> mapProductPackageObjects = productPackageObjects.stream().collect(
                Collectors.groupingBy(ProductPackageObject::getObjectId));

        ObjectEntity objectEntity = objectRepository.findByCode(Constant.ObjectEntity.ObjectCode.ADULT);
        List<ProductPackageObject> productPackageObjectList = mapProductPackageObjects.get(objectEntity.getId());

        BigDecimal price = productPackageObjectList.stream().min(Comparator.comparing(ProductPackageObject::getListPrice))
                .map(ProductPackageObject::getListPrice).orElse(null);

        cardView.setDiscountPercent(20);
        cardView.setListPrice(price);
        cardView.setBookedCount(80000);
        cardView.setDetailLink(getDetailLink(product.getId(), langCode, productTypeView.getCode()));
        if (minPrice != null && maxPrice != null) {
            if (price != null && price.compareTo(BigDecimal.valueOf(minPrice)) >= 0 && price.compareTo(BigDecimal.valueOf(maxPrice)) <= 0) {
                return cardView;
            }
            return null;
        }
        return cardView;
    }

    @Override
    public List<Map<String, Object>> findPriceLocation(List<String> contentIds) {

        List<Product> products = productRepository.findProductByLocations(contentIds, groupCodeProductType(1));

        ObjectEntity adultObject = objectRepository
                .findByCode(Constant.ObjectEntity.ObjectCode.ADULT);

        if (adultObject == null) {
            return Collections.emptyList();
        }

        Long adultObjectId = adultObject.getId();

        return products.stream()
                .flatMap(product -> {
                    BigDecimal minPrice = Optional.ofNullable(product.getProductPackages())
                            .orElse(Collections.emptyList())
                            .stream()
                            .flatMap(pkg -> Optional.ofNullable(pkg.getProductPackageObjects())
                                    .orElse(Collections.emptyList())
                                    .stream())
                            .filter(p -> adultObjectId.equals(p.getObjectId()))
                            .map(ProductPackageObject::getListPrice)
                            .filter(Objects::nonNull)
                            .min(BigDecimal::compareTo)
                            .orElse(null);

                    return Optional.ofNullable(product.getLocations())
                            .orElse(Collections.emptyList())
                            .stream()
                            .map(location -> {
                                Map<String, Object> map = new HashMap<>();
                                map.put("id", product.getId());
                                map.put("name", product.getName());
                                map.put("listPrice", minPrice);
                                map.put("locationId", location != null ? location.getIdLocation() : null);
                                map.put("productType", product.getProductType() != null ? product.getProductType().getName() : "Vé");
                                return map;
                            });
                })
                .toList();
    }

    public String getLinkFullCdn(String bucket, String path) {
        return applicationConfig.getCdnUrl() + "/" + bucket + "/" + path;
    }

    public String getDetailLink(Long productId, String langCode, String productType) {
        return applicationConfig.getAppUrl() + "/api/v1/booking/product?id=" + productId + "&langCode=" + langCode + "&productType=" + productType;
    }
}
