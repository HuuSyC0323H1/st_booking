package com.nv.bookingservice.service.product.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nv.bookingservice.api.forms.NotificationForm;
import com.nv.bookingservice.api.forms.dto.ValidateDto;
import com.nv.bookingservice.api.forms.product.*;
import com.nv.bookingservice.api.forms.ticket.CreateBookingForm;
import com.nv.bookingservice.api.view.product.*;
import com.nv.bookingservice.api.view.productPackage.PackageInfoInDetailProduct;
import com.nv.bookingservice.api.view.user.UserMerchantInfoRes;
import com.nv.bookingservice.api.view.user.UsersInfoView;
import com.nv.bookingservice.infrastructure.config.ApplicationConfig;
import com.nv.bookingservice.infrastructure.config.EntityPageIntoDtoPage;
import com.nv.bookingservice.infrastructure.constants.*;
import com.nv.bookingservice.infrastructure.exception.NVException;
import com.nv.bookingservice.infrastructure.object.JwtUser;
import com.nv.bookingservice.infrastructure.proxy.UserProxy;
import com.nv.bookingservice.infrastructure.rabbitmq.message.UpdateRateMessage;
import com.nv.bookingservice.infrastructure.rabbitmq.producer.SendFileTransferProducer;
import com.nv.bookingservice.infrastructure.rabbitmq.producer.UpdateRateProducer;
import com.nv.bookingservice.infrastructure.security.JwtTokenUtil;
import com.nv.bookingservice.infrastructure.validate.validator.UpPointGroup;
import com.nv.bookingservice.infrastructure.validate.validator.UpPointValidator;
import com.nv.bookingservice.model.MailTemplate;
import com.nv.bookingservice.model.Province;
import com.nv.bookingservice.model.Ward;
import com.nv.bookingservice.model.document.*;
import com.nv.bookingservice.model.elk.*;
import com.nv.bookingservice.model.product.*;
import com.nv.bookingservice.repositories.MailTemplateRepository;
import com.nv.bookingservice.repositories.ProvinceRepository;
import com.nv.bookingservice.repositories.WardRepository;
import com.nv.bookingservice.repositories.elk.ContentElkRepository;
import com.nv.bookingservice.repositories.elk.ProductServiceElkRepository;
import com.nv.bookingservice.repositories.elk.custom.ContentElkRepositoryCustom;
import com.nv.bookingservice.repositories.elk.custom.ProductServiceElkRepositoryCustom;
import com.nv.bookingservice.repositories.impl.DayTimeOfPackageSpec;
import com.nv.bookingservice.repositories.nosql.*;
import com.nv.bookingservice.repositories.product.*;
import com.nv.bookingservice.service.BookingCommandService;
import com.nv.bookingservice.service.MailService;
import com.nv.bookingservice.service.NotificationService;
import com.nv.bookingservice.service.product.ProductService;
import com.nv.bookingservice.utils.SecurityUtils;
import com.nv.bookingservice.utils.Utils;
import com.nv.bookingservice.utils.ValidationUtils;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.bson.types.ObjectId;
import org.modelmapper.ModelMapper;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Slf4j
@SuppressWarnings({"java:S1135", "java:S3358"})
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
    private ProductTypeLogicRepository productTypeLogicRepository;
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
    private UpdateRateProducer updateRateProducer;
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
    @Resource
    private ProductPackageProgramRepository productPackageProgramRepository;
    @Resource
    private NotificationService notificationService;
    @Resource
    private ProductPackageProgramStagesRepository productPackageProgramStagesRepository;
    @Resource
    private ProvinceRepository provinceRepository;
    @Resource
    private WardRepository wardRepository;
    @Resource
    private DayTimeOfPackageRepository dayTimeOfPackageRepository;
    @Resource
    private BookingRepositoryCustom bookingOrderRepositoryCustom;
    @Resource
    private LikeRepository likeRepository;
    @Resource
    private ApprovalReasonRepository approvalReasonRepository;
    @Resource
    private ObjectMapper objectMapper;
    @Resource
    private CommentRepository commentRepository;
    @Resource
    private BookingOrderRepository bookingOrderRepository;
    @Resource
    private RedisTemplate<String, Object> redisTemplate;


    private final Random random = new Random();
    private static final String CONTENT_TYPE = "services";
    private static final String ADULT = Constant.ObjectEntity.ObjectCode.ADULT;

    @Override
    @Transactional
    public Product createProduct(ProductForm request, HttpServletRequest httpServletRequest) {
        LocalDateTime now = LocalDateTime.now();
        List<String> urlFile = new ArrayList<>();

        ValidateDto validateDto = validateCreateProduct(request, now);

        Product product = modelMapper.map(request, Product.class);

        product.setCode(validateDto.getCode());
        product.setCreatedAt(now);
        product.setStatus(request.getStatus());
        product.setIsShow(false);
        product.setSupplier(request.getSupplier().getId());
        for (String url : request.getThumbnail()) {
            if (url != null && !url.trim().isEmpty()) {
                String urlImage = url.substring(applicationConfig.getBucketTmp().length() + 1);
                urlFile.add(urlImage);
            }
        }
        product.setThumbnail(String.join(",", urlFile));
        if (request.getVideo() != null && !request.getVideo().trim().isEmpty()) {
            String videoPath = request.getVideo()
                    .substring(applicationConfig.getBucketTmp().length() + 1);
            product.setVideo(videoPath);
            urlFile.add(videoPath);
        }
        product = productRepository.save(product);
        Long productId = product.getId();

        List<ProductLocation> locations = request.getProductLocations()
                .stream()
                .map(t -> {
                    ProductLocation pl = modelMapper.map(t, ProductLocation.class);
                    pl.setProductId(productId);
                    pl.setIsPlace(t.getIsPlace() != null && t.getIsPlace());
                    pl.setCreatedAt(now);
                    pl.setCreatedBy(request.getCreatedBy());
                    return pl;
                }).toList();

        productLocationRepository.saveAll(locations);
        if (request.getProductImagesDescription() != null) {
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
        List<ProductPolicies> policies = request.getProductPolicies()
                .stream()
                .map(t -> {
                    productTypePolicyRepository
                            .findById(t.getProductTypePolicyId())
                            .orElseThrow(() ->
                                    new NVException(ErrorCode.PRODUCT_TYPE_POLICY_NOT_FOUND)
                            );
                    ProductPolicies p = modelMapper.map(t, ProductPolicies.class);
                    p.setProductId(productId);
                    p.setCreatedAt(now);
                    p.setCreatedBy(request.getCreatedBy());
                    return p;
                })
                .toList();
        productPoliciesRepository.saveAll(policies);

        List<ProductPackage> productPackageList = new ArrayList<>();

        mapProductPackageWhenCreateProduct(request, validateDto, productId, urlFile, productPackageList, now);

        productPackageRepository.saveAll(productPackageList);
        // Move files from tmp folder -> service
        urlFile.forEach(url -> sendFileTransferProducer.sendToQueue(url, url, applicationConfig.getBucketTmp(), applicationConfig.getBucketService()));
        //Gửi thông báo đến admin, nếu là admin thì duyệt luôn
        productWithAdminAndCreateElk(product, request, httpServletRequest);
        return product;
    }

    private ValidateDto validateCreateProduct(ProductForm request, LocalDateTime now) {
        ProductType productType;
        boolean isTicketOrSpa;
        String code;
        if (request.getProductTypeId() != null) {
            productType = productTypeRepository.findById(request.getProductTypeId())
                    .orElseThrow(() -> new NVException(ErrorCode.PRODUCT_TYPE_NOT_FOUND));
            isTicketOrSpa = isTicketOrSpa(productType);
            code = generateCode(now, productType.getCode(), false);
        } else {
            throw new NVException(ErrorCode.PRODUCT_TYPE_NOT_FOUND);
        }

        if (request.getStatus() != null && request.getStatus() != 0 && !isTicketOrSpa) {
            ValidationUtils.validateTime(request.getTimeDay(), request.getTimeNight(), request.getStatus());
            ValidationUtils.validateText(request.getStatus(), request.getShortDescription(), ErrorCode.SHORT_DESCRIPTION_REQUIRED, null,ErrorCode.SHORT_DESCRIPTION_REQUIRED_SIZE_500, 500, false);
            ValidationUtils.validate(request.getStatus(), request.getThumbnail(), ErrorCode.NOT_EMPTY, 1, ErrorCode.ONLY_ONE_FILE_IMAGE);
            ValidationUtils.validate(request.getStatus(), request.getProductImagesDescription(), ErrorCode.PRODUCT_IMAGE_NOT_EMPTY, 20, ErrorCode.MAX_FILE_IMAGE_20);
        }


        ValidationUtils.validateText(request.getStatus(), request.getName(), ErrorCode.PRODUCT_NAME_REQUIRED, ErrorCode.PRODUCT_NAME_INVALID_FORMAT,ErrorCode.PRODUCT_NAME_REQUIRED_SIZE_255 ,255, true);
        ValidationUtils.validate(request.getStatus(), request.getProductPolicies(), ErrorCode.PRODUCT_POLICY_NOT_EMPTY, null, null);
        ValidationUtils.validate(request.getStatus(), request.getPackages(), ErrorCode.PRODUCT_PACKAGE_NOT_EMPTY, null, null);
        ValidationUtils.validateStatus(request.getStatus(), ErrorCode.PRODUCT_STATUS_REQUIRED);
        validateNew(request);

        return ValidateDto.builder().isTicketOrSpa(isTicketOrSpa).code(code).productType(productType).build();
    }

    private void validateNew(ProductForm request) {

        Integer status = request.getStatus();
        Integer timeDay= request.getTimeDay();
        Long productTypeId = request.getProductTypeId();

        ProductType productType;
        boolean isTicketOrSpa = false;

        if (status != 0 || productTypeId != null) {
            productType = productTypeRepository.findById(productTypeId)
                    .orElseThrow(() -> new NVException(ErrorCode.PRODUCT_TYPE_NOT_FOUND));
            if (!List.of(Constant.ProductType.TICKET, Constant.ProductType.SPA).contains(productType.getCode())) {
                ValidationUtils.validate(request.getStatus(), request.getProductImagesDescription(), ErrorCode.PRODUCT_IMAGE_NOT_EMPTY, 20, ErrorCode.MAX_FILE_IMAGE_20);
            }
            isTicketOrSpa = isTicketOrSpa(productType);
        }

        validateLocations(request.getProductLocations(), isTicketOrSpa);

        if (status != 0) {
            validateProductPackages(status, timeDay, request.getPackages(), isTicketOrSpa);
        } else {
            if (productTypeId == null && !request.getPackages().isEmpty()) {
                throw new NVException(ErrorCode.PRODUCT_TYPE_NOT_FOUND);
            }
        }
    }

    private void productWithAdminAndCreateElk( Product product, ProductForm request, HttpServletRequest httpServletRequest) {
        Integer typeRole = SecurityUtils.getTypeRole();
        if (Constant.Account.ADMIN_INTERNAL_TOUR.equals(typeRole) && !Objects.equals(request.getStatus(), ProductStatus.DRAFT.getStatus())) {
            product.setStatus(ProductStatus.APPROVED.getStatus());
            product.setIsShow(true);
            if (product.getProductPackages() != null) {
                product.getProductPackages().forEach(pkg -> pkg.setIsShow(true));
            }
        } else {
            String className = this.getClass().getSimpleName();
            String methodName = Thread.currentThread().getStackTrace()[1].getMethodName();
            notificationService.sendInternalNotification(product, null, httpServletRequest, MailType.APPROVE_SERVICE.getCode(), String.join(" - ", List.of(methodName, className)));
        }
        if (!Objects.equals(request.getStatus(), ProductStatus.DRAFT.getStatus())) {
            pushProductElk(1, product.getId());
        }
    }

    private boolean isTicketOrSpa(ProductType productType) {
        return List.of(
                Constant.ProductType.TICKET,
                Constant.ProductType.SPA
        ).contains(productType.getCode());
    }

    private void validateLocations(List<?> locations, boolean isTicketOrSpa) {

        if (locations == null) {
            return;
        }

        if (isTicketOrSpa) {
            if (locations.size() > 1) {
                throw new NVException(ErrorCode.ONLY_ONE_POINT_ASSIGNED);
            }
        } else {
            if (locations.size() > 10) {
                throw new NVException(ErrorCode.SIZE_SCHEDULE_ALLOWABLE_LIMIT);
            }
        }
    }

    @Resource
    private Validator validator;

    void validateProductPackages(Integer status, Integer timeDay, List<ProductPackageForm> packages, Boolean productTicketAndSpa) {
        for (ProductPackageForm pkg : packages) {
            if (Boolean.FALSE.equals(productTicketAndSpa)) {
                ValidationUtils.validate(status, pkg.getUpPoints(), ErrorCode.PRODUCT_UP_POINT_NOT_EMPTY, null, null);
                Set<ConstraintViolation<ProductPackageForm>> violations =
                        validator.validate(pkg, UpPointGroup.class);
                if (!violations.isEmpty()) {
                    throw new NVException(
                            violations.iterator().next().getMessage(), true
                    );
                }
                ValidationUtils.validate(status, pkg.getGroupPackageScheduleForms(), ErrorCode.GROUP_PACKAGE_SCHEDULE_NOT_EMPTY, null, null);
                if (timeDay != null
                        && pkg.getGroupPackageScheduleForms() != null
                        && pkg.getGroupPackageScheduleForms().size() > timeDay) {
                    throw new NVException(ErrorCode.GROUP_SCHEDULE_EXCEEDS_ALLOWED_LIMIT);
                }
                boolean checkFieldSchedule = pkg.getGroupPackageScheduleForms()
                        .stream()
                        .flatMap(g -> g.getPackageInfoScheduleForms().stream())
                        .anyMatch(i -> StringUtils.isBlank(i.getAddress()) || i.getHours() == null);
                if (Boolean.TRUE.equals(checkFieldSchedule)) {
                    throw new NVException(ErrorCode.LACK_SCHEDULE_INFORMATION);
                }
            }

            ValidationUtils.validate(status, pkg.getPackageObjectForms(), ErrorCode.PACKAGE_OBJECT_NOT_EMPTY, null, null);
        }
    }

    private void mapProductPackageWhenCreateProduct(ProductForm request, ValidateDto validateDto, Long productId, List<String> urlFile, List<ProductPackage> productPackageList, LocalDateTime now) {
        for (ProductPackageForm packageForm : request.getPackages()) {
            String codePackage = generateCode(now, validateDto.getProductType().getCode(), true);
            ProductPackage productPackage = modelMapper.map(packageForm, ProductPackage.class);
            productPackage.setCode(codePackage);
            productPackage.setProductId(productId);
            productPackage.setIsShow(false);
            productPackage.setCreatedAt(now);
            productPackage.setCreatedBy(request.getCreatedBy());

            if (Boolean.FALSE.equals(validateDto.getIsTicketOrSpa())) {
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
                                            if (StringUtils.isNotBlank(infoForm.getAddressId())) {
                                                info.setIdAddress(infoForm.getAddressId());
                                            } else {
                                                info.setIdAddress(null);
                                            }
                                            info.setAddress(infoForm.getAddress());
                                            if (!CollectionUtils.isEmpty(infoForm.getUrlImages())) {
                                                List<String> urls = new ArrayList<>();
                                                for (String url : infoForm.getUrlImages()) {
                                                    String img = url.substring(applicationConfig.getBucketTmp().length() + 1);
                                                    urls.add(img);
                                                    urlFile.add(img);
                                                }
                                                info.setUrlImages(String.join(",", urls));
                                            } else {
                                                info.setUrlImages(null);
                                            }
                                            return info;
                                        }).toList();
                                group.setInfoSchedules(infos);
                            }
                            return group;
                        }).toList();

                productPackage.setGroupPackageSchedules(groups);
            }
            List<PackageObjectForm> objectForms = packageForm.getPackageObjectForms();
            if (!CollectionUtils.isEmpty(objectForms)) {

                boolean hasValidPrice = false;

                for (PackageObjectForm o : objectForms) {
                    if (o.getListPrice() != null && o.getListPrice() > 0) {
                        hasValidPrice = true;
                        break;
                    }
                }

                if (!hasValidPrice) {
                    throw new NVException(
                            objectForms.size() == 1
                                    ? ErrorCode.OBJECT_PRICE_INVALID
                                    : ErrorCode.AT_LEAST_ONE_OBJECT_MUST_HAVE_PRICE
                    );
                }
            }
            List<ProductPackageObject> objects = CollectionUtils.isEmpty(objectForms)
                    ? Collections.emptyList()
                    : objectForms.stream()
                    .map(p -> {
                        ProductPackageObject obj = modelMapper.map(p, ProductPackageObject.class);
                        obj.setProductPackage(productPackage);
                        obj.setCreatedAt(now);
                        obj.setCreatedBy(request.getCreatedBy());
                        return obj;
                    })
                    .toList();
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
    }

    // Cập nhật product lên elk
    private void pushProductElk(Integer type, Long productId) {
        Runnable asyncTask = () -> CompletableFuture.runAsync(() -> {
            try {
                switch (type) {
                    // Tạo mới product trên elk
                    case 1 -> createProductElk(productId);
                    // Cập nhật thông tin product trên elk
                    case 2 -> updateProductElk(productId);
                    // Cập nhật trạng thái product trên elk
                    case 3 -> updateStatusProductElk(productId);
                    // Cập nhật ẩn hiện product trên elk
                    case 4 -> updateHideProductElk(productId);
                    default -> log.info("Unknown type: {}", type);
                }
            } catch (Exception e) {
                log.error("Push product failed: {} - {}", type, productId, e);
            }
        }, threadPoolExecutor);

        //Nếu đang trong Transaction thì đợi Commit xong mới chạy
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    asyncTask.run();
                }
            });
        } else {
            // Nếu không có transaction thì chạy luôn
            asyncTask.run();
        }
    }

    private void createProductElk(Long productId) {
        Product product = productRepository.findById(productId).orElse(null);
        if (product == null) return;
        ProductElk elk = getProductElk(product);
        findLocationOfProduct(product, elk);
        findMinPriceOfProductPackage(elk);
        productServiceElkRepository.save(elk);
    }

    private ProductElk getProductElk(Product product) {
        ContentElk contentElk = null;
        Region region = null;
        ProductElk elk = new ProductElk();
        List<ProductLocation> locationList = productLocationRepository.findByProduct_Id(product.getId());
        ProductType productType = productTypeRepository.findById(product.getProductTypeId()).orElseThrow(() -> new NVException(ErrorCode.PRODUCT_TYPE_NOT_FOUND));
        if (List.of(Constant.ProductType.TICKET, Constant.ProductType.SPA).contains(productType.getCode())) {
            if (Boolean.TRUE.equals(locationList.getFirst().getIsPlace())) {
                region = regionCustomRepository.getRegionSingle(locationList.getFirst().getIdLocation(), "vi");
            } else {
                contentElk = contentElkRepository.findById(locationList.getFirst().getIdLocation()).orElseThrow(() -> new NVException(ErrorCode.PRODUCT_LOCATION_NOT_FOUND));
            }
        }
        elk.setId(product.getId());
        elk.setName(product.getName());
        elk.setDescription(product.getDescription());
        elk.setShortDescription(product.getShortDescription());
        elk.setStatus(product.getStatus());
        elk.setIsShow(product.getIsShow());
        if (product.getStatus() == 2) {
            elk.setIsShow(true);
        }
        elk.setProductTypeId(product.getProductTypeId());
        elk.setImage(product.getThumbnail());
        if (List.of(Constant.ProductType.TICKET, Constant.ProductType.SPA).contains(productType.getCode())) {
            if (Boolean.TRUE.equals(locationList.getFirst().getIsPlace()) && region != null) {
                elk.setImage(region.getLogo());
            } else if (contentElk != null) {
                elk.setImage(contentElk.getLogo());
            }
        }
        elk.setRun(0);
        elk.setTimeDay(product.getTimeDay());
        elk.setTimeNight(product.getTimeNight());
        return elk;
    }

    private void updateProductElk(Long productId) {
        productRepository.findById(productId).ifPresent(product -> {
            ContentElk contentElk = null;
            Region region = null;
            log.info("Find Product: {} - {}", productId, product.getName());
            List<ProductLocation> locationList = productLocationRepository.findByProduct_Id(product.getId());
            ProductType productType = productTypeRepository.findById(product.getProductTypeId()).orElseThrow(() -> new NVException(ErrorCode.PRODUCT_TYPE_NOT_FOUND));
            if (List.of(Constant.ProductType.TICKET, Constant.ProductType.SPA).contains(productType.getCode())) {
                if (Boolean.TRUE.equals(locationList.getFirst().getIsPlace())) {
                    region = regionCustomRepository.getRegionSingle(locationList.getFirst().getIdLocation(), "vi");
                } else {
                    contentElk = contentElkRepository.findById(locationList.getFirst().getIdLocation()).orElseThrow(() -> new NVException(ErrorCode.PRODUCT_LOCATION_NOT_FOUND));
                }
            }
            ProductElk productElk = productServiceElkRepository.findById(productId).orElse(null);
            if (productElk != null) {
                productElk.setDescription(product.getDescription());
                productElk.setName(product.getName());
                productElk.setProductTypeId(product.getProductTypeId());
                productElk.setIsShow(product.getIsShow());
                if (product.getStatus() == 2) {
                    productElk.setIsShow(true);
                }
                productElk.setShortDescription(product.getShortDescription());
                productElk.setDescription(product.getDescription());
                productElk.setStatus(product.getStatus());
                if (List.of(Constant.ProductType.TICKET, Constant.ProductType.SPA).contains(productType.getCode())) {
                    if (Boolean.TRUE.equals(locationList.getFirst().getIsPlace())) {
                        if (region != null) {
                            productElk.setImage(region.getLogo());
                        }
                    } else {
                        if (contentElk != null) {
                            productElk.setImage(contentElk.getLogo());
                        }
                    }
                } else {
                    productElk.setImage(product.getThumbnail());
                }
                productElk.setTimeDay(product.getTimeDay());
                productElk.setTimeNight(product.getTimeNight());
                findLocationOfProduct(product, productElk);
                findMinPriceOfProductPackage(productElk);
                productServiceElkRepository.save(productElk);
            } else {
                createProductElk(productId);
            }
        });
    }

    private void findLocationOfProduct(Product product, ProductElk productElk) {
        List<ProductLocation> productLocations =
                productLocationRepository.findByProduct_Id(product.getId());
        if (productLocations == null || productLocations.isEmpty()) {
            productElk.setLocations(List.of());
            return;
        }
        List<Locations> locations = productLocations.stream().map(pl -> {

            Locations location = new Locations();
            location.setId(pl.getIdLocation());
            location.setName(pl.getNameLocation());

            Content content = contentRepository.findContentById(pl.getIdLocation());
            if (content != null && content.getMetaData() != null) {
                location.setAddress(content.getMetaData().getAddress());
            }
            return location;
        }).toList();
        productElk.setLocations(locations);
    }

    private void findMinPriceOfProductPackage(
            ProductElk productElk
    ) {
        if (productElk == null || productElk.getId() == null) {
            return;
        }
        BigDecimal minAdultPrice = productPackageProgramRepository.calculateMinPriceByProductId(productElk.getId()).divide(new BigDecimal(1), 0, RoundingMode.HALF_UP);
        productElk.setListPrice(minAdultPrice);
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

    private void updateHideProductElk(Long productId) {
        Product product = productRepository.findById(productId).orElse(null);
        if (product == null) {
            log.warn("Product with id {} not found for update hide", productId);
            return;
        }

        productServiceElkRepository.findById(productId).ifPresentOrElse(elk -> {
            elk.setIsShow(product.getIsShow());
            productServiceElkRepository.save(elk);
        }, () -> log.warn("Product ELK with id {} not found", productId));
    }

    @Override
    @Transactional
    public ProductView updateProduct(Long id, UpdateProductForm request, HttpServletRequest httpServletRequest) {
        if (request.getStatus() == null
                || ProductStatus.fromStatus(request.getStatus()) == null) {
            throw new NVException(ErrorCode.PRODUCT_STATUS_REQUIRED);
        }
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new NVException(ErrorCode.PRODUCT_NOT_FOUND));
        if (request.getStatus() != 0) {
            boolean isTicketOnsen = productTypeLogicRepository.findTypeByProductTypeId(request.getProductTypeId()).equals("TICKET_ONSEN");
            ValidationUtils.validateText(request.getStatus(), request.getName(), ErrorCode.PRODUCT_NAME_REQUIRED, ErrorCode.PRODUCT_NAME_INVALID_FORMAT, ErrorCode.PRODUCT_NAME_REQUIRED_SIZE_255,255, true);
            if (!isTicketOnsen) {
                ValidationUtils.validateTime(request.getTimeDay(), request.getTimeNight(), request.getStatus());
                ValidationUtils.validateText(request.getStatus(), request.getShortDescription(), ErrorCode.SHORT_DESCRIPTION_REQUIRED, null,ErrorCode.SHORT_DESCRIPTION_REQUIRED_SIZE_500, 500, false);
                ValidationUtils.validate(request.getStatus(), request.getThumbnail(), ErrorCode.NOT_EMPTY, 1, ErrorCode.ONLY_ONE_FILE_IMAGE);
                ValidationUtils.validate(request.getStatus(), request.getProductImagesDescription(), ErrorCode.PRODUCT_IMAGE_NOT_EMPTY, 20, ErrorCode.MAX_FILE_IMAGE_20);
            }
            Long productTypeId = request.getProductTypeId();
            boolean isTicketOrSpa = false;
            if (productTypeId != null) {
                ProductType productType = productTypeRepository.findById(productTypeId)
                        .orElseThrow(() -> new NVException(ErrorCode.PRODUCT_TYPE_NOT_FOUND));
                isTicketOrSpa = isTicketOrSpa(productType);
            }
            validateLocations(request.getProductLocations(), isTicketOrSpa);
            ValidationUtils.validate(request.getStatus(), request.getProductPolicies(), ErrorCode.PRODUCT_POLICY_NOT_EMPTY, null, null);
            ValidationUtils.validate(request.getStatus(), request.getPackages(), ErrorCode.PRODUCT_PACKAGE_NOT_EMPTY, null, null);
            ValidationUtils.validateStatus(request.getStatus(), ErrorCode.PRODUCT_STATUS_REQUIRED);
        }
        LocalDateTime now = LocalDateTime.now();
        updateBasicInfo(product, request, now);
        updateLocations(id, request, now);
        updateImages(id, request, now);
        updatePolicies(id, request, now);
        updatePackages(id, request, now);
        Integer typeRole = SecurityUtils.getTypeRole();
        if (Constant.Account.ADMIN_INTERNAL_TOUR.equals(typeRole) && !Objects.equals(request.getStatus(), ProductStatus.DRAFT.getStatus())) {
            product.setStatus(ProductStatus.APPROVED.getStatus());
            product.setIsShow(true);
            if (product.getProductPackages() != null) {
                product.getProductPackages().forEach(pkg -> pkg.setIsShow(true));
            }
            productServiceElkRepository
                    .findById(product.getId())
                    .ifPresent(elk -> {
                        elk.setIsShow(true);
                        productServiceElkRepository.save(elk);
                    });
            sendNotificationSubmitForApproval(product, null);
            findUserViewProduct(id);
        } else {
            String className = this.getClass().getSimpleName();
            String methodName = Thread.currentThread().getStackTrace()[1].getMethodName();
            notificationService.sendInternalNotification(product, null, httpServletRequest, MailType.APPROVE_SERVICE.getCode(), String.join(" - ", List.of(methodName, className)));
        }

        if (!Objects.equals(request.getStatus(), ProductStatus.DRAFT.getStatus())) {
            pushProductElk(2, id);
            pushProductElk(3, id);
        }
        return toProductView(product);
    }

    private String normalizeServiceImage(String url) {
        if (url == null) {
            return null;
        }
        url = url.trim();
        if (url.isEmpty()) {
            return null;
        }
        if (url.startsWith(applicationConfig.getBucketService())) {
            return url.substring(applicationConfig.getBucketService().length() + 1);
        }
        if (url.startsWith(applicationConfig.getBucketTmp())) {
            return url.substring(applicationConfig.getBucketTmp().length() + 1);
        }
        return url;
    }

    private void transferTmpFiles(List<String> urls) {
        if (CollectionUtils.isEmpty(urls)) return;

        urls.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(url -> url.startsWith(applicationConfig.getBucketTmp()))
                .forEach(url ->
                        sendFileTransferProducer.sendToQueue(
                                url.substring(applicationConfig.getBucketTmp().length() + 1),
                                url.substring(applicationConfig.getBucketTmp().length() + 1),
                                applicationConfig.getBucketTmp(),
                                applicationConfig.getBucketService()
                        )
                );
    }


    private void updateBasicInfo(Product product, UpdateProductForm request, LocalDateTime now) {
        if (request.getName() != null)
            product.setName(request.getName());

        if (request.getTimeDay() != null)
            product.setTimeDay(request.getTimeDay());

        if (request.getTimeNight() != null)
            product.setTimeNight(request.getTimeNight());

        if (request.getShortDescription() != null)
            product.setShortDescription(request.getShortDescription());

        if (request.getDescription() != null)
            product.setDescription(request.getDescription());

        if (request.getThumbnail() != null) {
            List<String> urls = new ArrayList<>();
            transferTmpFiles(request.getThumbnail());
            for (String url : request.getThumbnail()) {
                String normalized = normalizeServiceImage(url);
                if (normalized != null) {
                    urls.add(normalized);
                }
            }
            product.setThumbnail(String.join(",", urls));
        }
        if (request.getVideo() != null) {
            transferTmpFiles(List.of(request.getVideo()));
            String normalizedVideo = normalizeServiceImage(request.getVideo());
            if (normalizedVideo != null) {
                product.setVideo(normalizedVideo);
            }
        }
        if (request.getStatus() != null) product.setStatus(request.getStatus());
        if (StringUtils.isBlank(product.getCode())) {
            Long productTypeId = request.getProductTypeId();
            if (productTypeId == null) {
                productTypeId = product.getProductTypeId();
            }
            if (productTypeId == null) {
                throw new NVException(ErrorCode.PRODUCT_TYPE_NOT_FOUND);
            }
            ProductType productType = productTypeRepository.findById(productTypeId).orElseThrow(() -> new NVException(ErrorCode.PRODUCT_TYPE_NOT_FOUND));
            String productTypeCode = productType.getCode();
            product.setCode(generateCode(now, productTypeCode, false));
        }
        product.setCreatedAt(now);
        product.setSupplier(request.getSupplier().getId());
        product.setIsShow(false);
        product.setUpdatedBy(request.getCreatedBy());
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
                loc.setCreatedBy(request.getCreatedBy());
                productLocationRepository.save(loc);
                continue;
            }

            ProductLocation loc = productLocationRepository.findById(f.getId())
                    .orElseThrow(() -> new NVException(ErrorCode.PRODUCT_LOCATION_NOT_FOUND));

            if (f.getIdLocation() != null)
                loc.setIdLocation(f.getIdLocation());

            if (f.getNameLocation() != null)
                loc.setNameLocation(f.getNameLocation());

            loc.setIsPlace(f.getIsPlace() != null && f.getIsPlace());
            loc.setUpdatedAt(now);
            loc.setUpdatedBy(request.getCreatedBy());
        }
    }

    private void updateImages(Long productId, UpdateProductForm request, LocalDateTime now) {

        if (request.getProductImagesDescription() == null) return;

        for (ProductImagesDescriptionForm f : request.getProductImagesDescription()) {
            transferTmpFiles(List.of(f.getUrl()));
            if (f.getId() == null) {
                ProductImagesDescription img = new ProductImagesDescription();
                img.setProductId(productId);
                img.setUrl(normalizeServiceImage(f.getUrl()));
                img.setDescription(f.getDescription());
                img.setCreatedAt(now);
                img.setCreatedBy(request.getCreatedBy());
                productImagesDescriptionRepository.save(img);
                continue;
            }

            ProductImagesDescription img = productImagesDescriptionRepository.findById(f.getId())
                    .orElseThrow(() -> new NVException(ErrorCode.PRODUCT_IMAGE_NOT_FOUND));

            if (f.getUrl() != null)
                img.setUrl(normalizeServiceImage(f.getUrl()));

            if (f.getDescription() != null)
                img.setDescription(f.getDescription());

            img.setUpdatedAt(now);
            img.setUpdatedBy(request.getCreatedBy());
        }
    }

    private void updatePolicies(Long productId, UpdateProductForm request, LocalDateTime now) {
        if (request.getProductPolicies() == null) return;
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new NVException(ErrorCode.PRODUCT_NOT_FOUND));
        ProductType productType = product.getProductType();
        if (productType == null) {
            throw new NVException(ErrorCode.PRODUCT_TYPE_NOT_FOUND);
        }
        for (ProductPoliciesForm f : request.getProductPolicies()) {
            productTypePolicyRepository
                    .findById(f.getProductTypePolicyId())
                    .orElseThrow(() ->
                            new NVException(ErrorCode.PRODUCT_TYPE_POLICY_NOT_FOUND)
                    );
            if (f.getId() == null) {
                ProductPolicies p = new ProductPolicies();
                p.setProductId(productId);
                p.setProductTypePolicyId(f.getProductTypePolicyId());
                p.setValue(f.getValue());
                p.setCreatedAt(now);
                p.setCreatedBy(request.getCreatedBy());
                productPoliciesRepository.save(p);
                continue;
            }
            ProductPolicies p = productPoliciesRepository.findById(f.getId())
                    .orElseThrow(() -> new NVException(ErrorCode.PRODUCT_POLICY_NOT_FOUND));

            if (f.getValue() != null) {
                p.setValue(f.getValue());
            }

            p.setUpdatedAt(now);
            p.setUpdatedBy(request.getCreatedBy());
        }
    }

    private void updatePackages(Long productId, UpdateProductForm request, LocalDateTime now) {
        if (request.getPackages() == null) return;
        List<ProductPackage> existingPackages =
                productPackageRepository.findByProductId(productId);
        Set<Long> requestPackageIds = request.getPackages().stream()
                .map(ProductPackageForm::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        existingPackages.stream()
                .filter(pkg -> pkg.getId() != null)
                .filter(pkg -> !requestPackageIds.contains(pkg.getId()))
                .forEach(pkg -> {
                    Long pkgId = pkg.getId();
                    productPackageUpPointRepository.deleteByProductPackageId(pkgId);
                    List<ProductGroupPackageSchedule> groups =
                            productGroupPackageScheduleRepository
                                    .findByProductPackageId(pkgId);
                    for (ProductGroupPackageSchedule g : groups) {
                        productPackageInfoScheduleRepository
                                .deleteByProductGroupPackageScheduleId(g.getId());
                    }
                    productGroupPackageScheduleRepository
                            .deleteByProductPackageId(pkgId);
                    productPackageObjectRepository
                            .deleteByProductPackageId(pkgId);
                    productPackageSurchargeRepository
                            .deleteByProductPackageId(pkgId);
                    productPackageRepository.delete(pkg);
                });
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
        Integer timeDay = request.getTimeDay();
        if (timeDay != null
                && f.getGroupPackageScheduleForms() != null
                && f.getGroupPackageScheduleForms().size() > timeDay) {
            throw new NVException(ErrorCode.GROUP_SCHEDULE_EXCEEDS_ALLOWED_LIMIT);
        }
        if (f.getGroupPackageScheduleForms() == null) return;
        List<ProductGroupPackageSchedule> existingGroups = productGroupPackageScheduleRepository.findByProductPackageId(pkg.getId());
        Set<Long> requestGroupIds = f.getGroupPackageScheduleForms().stream()
                .map(GroupPackageScheduleForm::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        existingGroups.stream()
                .filter(g -> g.getId() != null)
                .filter(g -> !requestGroupIds.contains(g.getId()))
                .forEach(g -> {
                    productPackageInfoScheduleRepository
                            .deleteByProductGroupPackageScheduleId(g.getId());
                    productGroupPackageScheduleRepository.delete(g);
                });
        for (GroupPackageScheduleForm gForm : f.getGroupPackageScheduleForms()) {

            ProductGroupPackageSchedule group;

            if (gForm.getId() == null) {
                group = new ProductGroupPackageSchedule();
                group.setCreatedAt(now);
                group.setCreatedBy(request.getCreatedBy());
            } else {
                group = productGroupPackageScheduleRepository.findById(gForm.getId())
                        .orElseThrow(() -> new NVException(ErrorCode.GROUP_PACKAGE_SCHEDULE_NOT_FOUND));
                group.setUpdatedAt(now);
                group.setUpdatedBy(request.getCreatedBy());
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
        List<ProductPackageInfoSchedule> existingInfos =
                productPackageInfoScheduleRepository.findByProductGroupPackageScheduleId(group.getId());
        Set<Long> requestInfoIds = gForm.getPackageInfoScheduleForms().stream()
                .map(PackageInfoScheduleForm::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        existingInfos.stream()
                .filter(info -> info.getId() != null)
                .filter(info -> !requestInfoIds.contains(info.getId()))
                .forEach(productPackageInfoScheduleRepository::delete);

        for (PackageInfoScheduleForm infoForm : gForm.getPackageInfoScheduleForms()) {
            ProductPackageInfoSchedule info;
            if (infoForm.getId() == null) {
                info = new ProductPackageInfoSchedule();
                info.setCreatedAt(now);
                info.setCreatedBy(request.getCreatedBy());
            } else {
                info = productPackageInfoScheduleRepository.findById(infoForm.getId())
                        .orElseThrow(() -> new NVException(ErrorCode.PACKAGE_INFO_SCHEDULE_NOT_FOUND));
                info.setUpdatedAt(now);
                info.setUpdatedBy(request.getCreatedBy());
            }
            modelMapper.map(infoForm, info);
            if (infoForm.getAddressId() != null && !infoForm.getAddressId().trim().isEmpty()) {
                info.setIdAddress(infoForm.getAddressId());
            } else {
                info.setIdAddress(null);
            }
            if (!CollectionUtils.isEmpty(infoForm.getUrlImages())) {
                transferTmpFiles(infoForm.getUrlImages());
                List<String> urls = new ArrayList<>();
                for (String url : infoForm.getUrlImages()) {
                    urls.add(normalizeServiceImage(url));
                }
                info.setUrlImages(String.join(",", urls));
            } else {
                info.setUrlImages(null);
            }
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
            pkg.setIsShow(false);
            pkg.setCreatedBy(request.getCreatedBy());
        } else {
            pkg = productPackageRepository.findById(f.getId())
                    .orElseThrow(() -> new NVException(ErrorCode.PRODUCT_PACKAGE_NOT_FOUND));
            pkg.setUpdatedAt(now);
            pkg.setIsShow(false);
            pkg.setUpdatedBy(request.getCreatedBy());
        }

        pkg.setName(f.getName());
        pkg.setDescription(f.getDescription());
        pkg.setTicketBookingDeadline(f.getTicketBookingDeadline());
        pkg.setRegulationsCustomer(f.getRegulationsCustomer());

        return productPackageRepository.save(pkg);
    }

    private void updateUpPoints(ProductPackage pkg,
                                UpdateProductForm request,
                                ProductPackageForm f,
                                LocalDateTime now) {

        List<ProductPackageUpPoint> existing = productPackageUpPointRepository.findByProductPackageId(pkg.getId());
        Set<Long> requestIds = f.getUpPoints().stream()
                .map(ProductPackageUpPointForm::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        existing.stream()
                .filter(e -> !requestIds.contains(e.getId()))
                .forEach(productPackageUpPointRepository::delete);
        for (ProductPackageUpPointForm upForm : f.getUpPoints()) {
            if (upForm.getId() == null) {
                ProductPackageUpPoint up = modelMapper.map(upForm, ProductPackageUpPoint.class);
                up.setProductPackage(pkg);
                up.setCreatedAt(now);
                up.setCreatedBy(request.getCreatedBy());
                productPackageUpPointRepository.save(up);
            } else {
                ProductPackageUpPoint up = productPackageUpPointRepository.findById(upForm.getId())
                        .orElseThrow(() -> new NVException(ErrorCode.UP_POINT_NOT_FOUND));
                modelMapper.map(upForm, up);
                up.setUpdatedAt(now);
                up.setUpdatedBy(request.getCreatedBy());
            }
        }
    }

    private void updatePackageObjects(ProductPackage pkg, UpdateProductForm request,
                                      ProductPackageForm f, LocalDateTime now) {
        List<ProductPackageObject> existing = productPackageObjectRepository.findByProductPackageId(pkg.getId());
        Set<Long> requestIds = f.getPackageObjectForms().stream()
                .map(PackageObjectForm::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        existing.stream()
                .filter(o -> !requestIds.contains(o.getId()))
                .forEach(productPackageObjectRepository::delete);
        for (PackageObjectForm o : f.getPackageObjectForms()) {
            if (o.getId() == null) {
                ProductPackageObject obj = modelMapper.map(o, ProductPackageObject.class);
                obj.setProductPackage(pkg);
                obj.setCreatedAt(now);
                obj.setCreatedBy(request.getCreatedBy());
                productPackageObjectRepository.save(obj);
                continue;
            }
            ProductPackageObject obj = productPackageObjectRepository.findById(o.getId())
                    .orElseThrow(() -> new NVException(ErrorCode.PACKAGE_OBJECT_NOT_FOUND));
            modelMapper.map(o, obj);
            obj.setUpdatedAt(now);
            obj.setUpdatedBy(request.getCreatedBy());
        }
    }

    private void updatePackageSurcharges(ProductPackage pkg,
                                         UpdateProductForm request,
                                         ProductPackageForm f,
                                         LocalDateTime now) {
        List<ProductPackageSurcharge> existing =
                productPackageSurchargeRepository.findByProductPackageId(pkg.getId());
        Set<Long> requestIds = f.getPackageSurcharges().stream()
                .flatMap(ps -> ps.getSurchargeChild().stream())
                .map(PackageSurchargeForm.SurchargeChild::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        existing.stream()
                .filter(e -> !requestIds.contains(e.getId()))
                .forEach(productPackageSurchargeRepository::delete);
        List<PackageSurchargeForm.SurchargeChild> children = f.getPackageSurcharges().stream()
                .flatMap(ps -> ps.getSurchargeChild().stream())
                .toList();
        Set<Long> surchargeIds = children.stream().map(PackageSurchargeForm.SurchargeChild::getSurchargeId).collect(Collectors.toSet());
        List<Surcharge> surchargeList = surchargeRepository.findAllById(surchargeIds);
        Map<Long, Surcharge> surchargeMap = surchargeList.stream().collect(Collectors.toMap(Surcharge::getId, Function.identity()));

        if (surchargeMap.size() != surchargeIds.size()) {
            throw new NVException(ErrorCode.SURCHARGE_NOT_FOUND);
        }
        Set<Long> updateIds = children.stream().map(PackageSurchargeForm.SurchargeChild::getId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, ProductPackageSurcharge> existingMap = productPackageSurchargeRepository.findAllById(updateIds)
                .stream().collect(Collectors.toMap(ProductPackageSurcharge::getId, Function.identity()));

        List<ProductPackageSurcharge> toSave = new ArrayList<>();
        for (PackageSurchargeForm group : f.getPackageSurcharges()) {
            for (PackageSurchargeForm.SurchargeChild child : group.getSurchargeChild()) {
                Surcharge surcharge = surchargeMap.get(child.getSurchargeId());
                if (surcharge == null) {
                    throw new NVException(ErrorCode.SURCHARGE_NOT_FOUND);
                }
                ProductPackageSurcharge entity;
                if (child.getId() != null) {
                    entity = existingMap.get(child.getId());
                    if (entity == null) {
                        throw new NVException(ErrorCode.PACKAGE_SURCHARGE_NOT_FOUND);
                    }
                } else {
                    entity = new ProductPackageSurcharge();
                    entity.setCreatedAt(now);
                    entity.setCreatedBy(request.getCreatedBy());
                }
                entity.setProductPackage(pkg);
                entity.setSurchargeId(surcharge.getId());
                entity.setName(group.getName());
                entity.setPrice(child.getPrice());
                entity.setUpdatedAt(now);
                entity.setUpdatedBy(request.getCreatedBy());

                toSave.add(entity);
            }
        }
        productPackageSurchargeRepository.saveAll(toSave);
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
    @Transactional
    public void hideAllProductByMerchant(String uuidAccount, Integer status) {
        boolean isShow = (status == 1); // 1 = mở | 3 = khóa
        log.info("[LOCK_MERCHANT] uuid={}, status={}, isShow={}", uuidAccount, status, isShow);
        int updated = productRepository.hideAllByCreatedBy(uuidAccount, isShow);
        log.info("[LOCK_MERCHANT_RESULT] uuid={}, updated={}", uuidAccount, updated);
        syncHideProductElkByMerchant(uuidAccount, isShow);
    }

    @Override
    public void syncHideProductElkByMerchant(String uuidAccount, boolean isShow) {
        List<Long> productIds =
                productRepository.findAllProductIdsByCreatedBy(uuidAccount);

        if (productIds.isEmpty()) {
            log.info("No products found for merchant {}", uuidAccount);
            return;
        }
        List<ProductElk> elks = new ArrayList<>();
        productServiceElkRepository.findAllById(productIds).forEach(elks::add);
        elks.forEach(elk -> elk.setIsShow(isShow));
        productServiceElkRepository.saveAll(elks);
        log.info("Synced {} products to ELK (isShow={})", elks.size(), isShow);
    }

    @Override
    public DetailProductViewTool getDetailProductTool(Long id) {
        Product product = productRepository.findById(id).orElseThrow(() -> new NVException(ErrorCode.PRODUCT_NOT_FOUND));
        DetailProductViewTool view = modelMapper.map(product, DetailProductViewTool.class);
        if (product.getProductTypeId() != null) {
            ProductType productType = productTypeRepository
                    .findById(product.getProductTypeId())
                    .orElse(null);
            if (productType != null) {
                view.setProductTypeName(productType.getName());
                view.setProductTypeCode(productType.getCode());
            }
        }
        String uuidMerchant = product.getSupplier();
        UserMerchantInfoRes user = userProxy.getUserByUuid(uuidMerchant);
        String supplierName = user.getMerchant() != null ? user.getMerchant().getName() : null;
        view.setSupplier(new SupplierView(uuidMerchant, supplierName));
        BigDecimal minPrice =getMinPriceByProduct(product.getId());
        view.setPrice(minPrice != null ? minPrice : BigDecimal.ZERO);
        if (Objects.equals(product.getStatus(), ProductStatus.REJECTED.getStatus())) {
            approvalReasonRepository
                    .findTopByTargetTypeAndTargetIdAndStatusOrderByCreatedAtDesc(
                            ApprovalTargetType.PRODUCT,
                            product.getId(),
                            ProductStatus.REJECTED.getStatus()
                    )
                    .ifPresent(ar -> view.setReasonReject(ar.getReason()));
        }

        if (StringUtils.isNotBlank(product.getThumbnail())) {
            List<String> thumbnails = Arrays.stream(product.getThumbnail().split(","))
                    .map(String::trim)
                    .filter(StringUtils::isNotBlank)
                    .map(st -> applicationConfig.getBucketService() + "/" + st)
                    .toList();

            view.setThumbnail(thumbnails.isEmpty() ? null : thumbnails);
        } else {
            view.setThumbnail(Collections.emptyList());
        }
        if (StringUtils.isNotBlank(product.getVideo())) {
            view.setVideo(applicationConfig.getBucketService() + "/" + product.getVideo());
        } else {
            view.setVideo(null);
        }
        List<ProductLocationView> locationViews =
                productLocationRepository.findByProduct_Id(id)
                        .stream()
                        .map(this::toLocationView)
                        .toList();
        view.setProductLocations(locationViews);
        view.setProductImagesDescription(null);
        List<ProductImagesDescriptionView> imageViews =
                productImagesDescriptionRepository.findByProductId(id)
                        .stream()
                        .map(this::toImageView)
                        .toList();
        view.setProductImagesDescription(
                imageViews.isEmpty() ? Collections.emptyList() : imageViews
        );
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

    @Override
    public DetailProductViewTool getDetailInfoProduct(Long id) {
        Product product = productRepository.findById(id).orElseThrow(() -> new NVException(ErrorCode.PRODUCT_NOT_FOUND));
        DetailProductViewTool view = modelMapper.map(product, DetailProductViewTool.class);
        if (product.getProductTypeId() != null) {
            ProductType productType = productTypeRepository
                    .findById(product.getProductTypeId())
                    .orElse(null);
            if (productType != null) {
                view.setProductTypeName(productType.getName());
                view.setProductTypeCode(productType.getCode());
            }
        }
        List<ProductLocationView> locationViews =
                productLocationRepository.findByProduct_Id(id)
                        .stream()
                        .map(this::toLocationView)
                        .toList();
        view.setProductLocations(locationViews);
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
                .id(e.getId())
                .url(StringUtils.isNotBlank(e.getUrl()) ? applicationConfig.getBucketService() + "/" + e.getUrl() : null)
                .description(e.getDescription())
                .build();
    }

    private ProductPoliciesView toPolicyView(ProductPolicies e) {

        ProductPoliciesView v = new ProductPoliciesView();
        v.setId(e.getId());
        v.setProductTypePolicyId(e.getProductTypePolicyId());
        v.setValue(e.getValue());
        v.setCancelDuration(e.getCancelDuration());
        v.setCancelUnit(e.getCancelUnit());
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
                List<ProductPackageSurcharge> surcharges = entry.getValue();
                PackageSurchargeView packageSurchargeView = new PackageSurchargeView();
                packageSurchargeView.setId(
                        surcharges.stream()
                                .map(ProductPackageSurcharge::getId)
                                .findFirst()
                                .orElse(null)
                );
                packageSurchargeView.setName(entry.getKey());
                List<PackageSurchargeView.SurchargeChildView> listChild = entry.getValue().stream().map(t -> {
                    PackageSurchargeView.SurchargeChildView surchargeChildViews = modelMapper.map(t, PackageSurchargeView.SurchargeChildView.class);
                    surchargeChildViews.setId(t.getId());
                    return surchargeChildViews;
                }).toList();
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
                                        isv.setUrlImages(Arrays.stream(info.getUrlImages().split(","))
                                                .map(String::trim)
                                                .map(url -> StringUtils.isNotBlank(url) ? applicationConfig.getBucketService() + "/" + url : null)
                                                .toList()
                                        );
                                    } else {
                                        isv.setUrlImages(Collections.emptyList());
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
                        if (po.getObjectEntity() != null) {
                            pov.setName(po.getObjectEntity().getName());
                        }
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
            List<Integer> status,
            List<String> code,
            String type,
            Pageable pageable
    ) {
        String uuidAccount = SecurityUtils.getUuidKeycloak();
        Integer typeRole = SecurityUtils.getTypeRole();
        boolean isAdmin = Constant.Account.ADMIN_INTERNAL_TOUR.equals(typeRole);
        List<String> merchantUuids = null;
        if (isAdmin && StringUtils.isNotBlank(keyword)) {
            MerchantSearchData merchantData =
                    userProxy.searchMerchantByName(keyword, 0, 20);
            if (merchantData != null && merchantData.getData() != null) {
                merchantUuids = merchantData.getData()
                        .stream()
                        .map(MerchantSearchItem::getUuidAccount)
                        .toList();
            }
        }
        keyword = StringUtils.isBlank(keyword) ? null : keyword;
        type = StringUtils.isBlank(type) ? null : type;
        status = (status == null || status.isEmpty()) ? null : status;
        code = (code == null || code.isEmpty()) ? null : code;

        LocalDateTime startDateTime = null;
        LocalDateTime endDateTime = null;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

        if (StringUtils.isNotBlank(startDate)) {
            startDateTime = LocalDate.parse(startDate, formatter).atStartOfDay();
        }
        if (StringUtils.isNotBlank(endDate)) {
            endDateTime = LocalDate.parse(endDate, formatter).atTime(LocalTime.MAX);
        }

        Pageable sortedPageable = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        Page<Product> productPage = productRepository.searchProductTool(
                keyword,
                startDateTime,
                endDateTime,
                status,
                code,
                type,
                uuidAccount,
                isAdmin,
                merchantUuids,
                sortedPageable
        );
        List<Product> filtered = productPage.getContent();
        Map<String, String> merchantNameMap = Collections.emptyMap();
        if (isAdmin) {
            List<String> userIds = filtered.stream()
                    .map(Product::getSupplier)
                    .filter(StringUtils::isNotBlank)
                    .distinct()
                    .toList();
            if (!userIds.isEmpty()) {
                merchantNameMap = userProxy.getUsers(userIds)
                        .stream()
                        .collect(Collectors.toMap(
                                UsersInfoView::getUuid,
                                UsersInfoView::getName,
                                (a, b) -> a
                        ));
            }
        }
        Map<String, String> finalMerchantNameMap = merchantNameMap;

        List<ProductListViewTool> views = filtered.stream().map(product -> {
            ProductListViewTool view = modelMapper.map(product, ProductListViewTool.class);
            if (product.getProductType() != null) {
                view.setProductTypeName(product.getProductType().getName());
            }
            BigDecimal minPrice =getMinPriceByProduct(product.getId());
            view.setPrice(minPrice != null ? minPrice : BigDecimal.ZERO);

            if (isAdmin) {
                view.setMerchantName(finalMerchantNameMap.get(product.getSupplier()));
            }
            return view;
        }).toList();

        return new PageImpl<>(views, sortedPageable, productPage.getTotalElements());
    }

    @Override
    public ProductStatusCountView countProductStatus(String type) {
        List<ProductStatusItemView> items =
                productRepository.countByStatus(type);
        List<ProductStatusItemView> result = new ArrayList<>();
        for (ProductStatusItemView item : items) {
            if (ProductStatus.DELETED.getStatus().equals(item.getStatus())) {
                continue;
            }
            ProductStatus ps = ProductStatus.fromStatus(item.getStatus());
            if (ProductStatus.DRAFT.getStatus().equals(item.getStatus())) {
                List<String> draftCreatedBys =
                        productRepository.findCreatedByByStatus(type, ProductStatus.DRAFT.getStatus());
                long adminDraftCount = draftCreatedBys.stream()
                        .filter(this::isAdminInternalFromCreatedBy)
                        .count();
                if (adminDraftCount > 0) {
                    item.setCountStatus((int) adminDraftCount);
                    item.setName(ps.getLabel());
                    result.add(item);
                }
            } else {
                item.setName(ps != null ? ps.getLabel() : null);
                result.add(item);
            }
        }

        int total = result.stream()
                .mapToInt(ProductStatusItemView::getCountStatus)
                .sum();

        return new ProductStatusCountView(total, result);
    }

    private boolean isAdminInternalFromCreatedBy(String createdBy) {
        if (createdBy == null) {
            return false;
        }

        UserMerchantInfoRes creator =
                userProxy.getUserByUuid(createdBy);

        return creator != null
                && Constant.Account.ADMIN_INTERNAL_TOUR.equals(creator.getTypeRole());
    }


    @Override
    @Transactional
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new NVException(ErrorCode.PRODUCT_NOT_FOUND));
        if (!Objects.equals(product.getStatus(), ProductStatus.DRAFT.getStatus())) {
            throw new NVException(ErrorCode.STATUS_INVALID);
        }
        product.setStatus(ProductStatus.DELETED.getStatus());
        productRepository.save(product);
    }

    public BigDecimal getMinPriceByProduct(Long productId) {
        BigDecimal adultPrice =
                productRepository.findMinAdultPrice(productId);

        if (adultPrice != null) {
            return adultPrice;
        }

        return  productRepository.findMinAnyPrice(productId);
    }

    private String generateCode(LocalDateTime local, String codeTypeProduct, Boolean isPackage) {
        String code;
        switch (codeTypeProduct) {
            case Constant.ProductType.TICKET -> code = generateAutoCode(local, isPackage, "TI");
            case Constant.ProductType.TOUR, Constant.ProductType.MULTI_DAY_TOUR -> code = generateAutoCode(local, isPackage, "TO");
            case Constant.ProductType.DAY_CRUISE, Constant.ProductType.OVERNIGHT_CRUISE -> code = generateAutoCode(local, isPackage, "CR");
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
        return Map.of(1, List.of(Constant.ProductType.TICKET, Constant.ProductType.SPA),
                      2, List.of(Constant.ProductType.TOUR, Constant.ProductType.MULTI_DAY_TOUR),
                      3, List.of(Constant.ProductType.DAY_CRUISE, Constant.ProductType.OVERNIGHT_CRUISE));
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
    public Page<ProductCardView> getPageProduct(String keyword, List<String> productType, Long minPrice, Long maxPrice, List<Double> rate,
                                                String locationName, Integer filterSort, Boolean isFavorite, String langCode,
                                                Pageable pageable, HttpServletRequest request) {
        String requestTokenHeader = request.getHeader(applicationConfig.getTokenKey());
        JwtUser jwtUser = null;
        if (StringUtils.isNotBlank(requestTokenHeader)) {
            jwtUser = jwtTokenUtil.getJwUserFromToken(requestTokenHeader);
            if ( StringUtils.isNotBlank(keyword)) {
                HistoryUserProduct historyExistingPrefix = historyUserProductRepository.existSearchPrefix(jwtUser.getId(), keyword);
                if (historyExistingPrefix == null) {
                    HistoryUserProduct historySearch = new HistoryUserProduct();
                    historySearch.setUserId(jwtUser.getId());
                    historySearch.setKeySearch(keyword);
                    historySearch.setIsSearch(0);
                    historySearch.setCreated(LocalDateTime.now());
                    historyUserProductRepository.save(historySearch);
                } else {
                    historyExistingPrefix.setCreated(LocalDateTime.now());
                    historyUserProductRepository.save(historyExistingPrefix);
                }
            }
        }

        List<String> productTypes = productType;
        if (ObjectUtils.isEmpty(productType)) {
            productTypes = null;
        }

        Page<Product> productPage = findPageProductBy(isFavorite, keyword, productTypes, rate, locationName, pageable);
        List<Like> likeList = new ArrayList<>();
        if (jwtUser != null) {
            List<String> productIdsString = productPage.getContent()
                    .stream()
                    .map(Product::getId)
                    .map(String::valueOf)
                    .toList();
            likeList = likeRepository.findByStatusAndContentIdInAndUserIdAndType(1, productIdsString, jwtUser.getId(), CONTENT_TYPE);
        }

        Map<Long, Like> mapLike =
                likeList.stream()
                        .collect(Collectors.toMap(
                                like -> Long.valueOf(like.getContentId()),
                                c -> c
                        ));
        return entityPageIntoDtoPage.mapFilterEntityPageIntoDtoPages(productPage, null,
                product -> mapProductCardViewFormProduct(langCode, product, mapLike, minPrice, maxPrice, null, null),
                buildProductCardComparator(filterSort), pageable);
    }

    private Page<Product> findPageProductBy(Boolean isFavorite, String keyword, List<String> productTypes, List<Double> rate, String locationName, Pageable pageable) {
        Page<Product> productPage;
        if (Boolean.FALSE.equals(isFavorite)) {
            rate = CollectionUtils.isEmpty(rate) ? null : rate;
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
            default ->
                    Comparator.comparing(ProductCardView::getIsTrend, Comparator.nullsLast(Boolean::compareTo).reversed());
        };
    }

    @Override
    public DetailProductViewApp getDetailProduct(Long id, String langCode, HttpServletRequest header) {
        Product product = productRepository.findById(id).orElseThrow(() -> new NVException(ErrorCode.PRODUCT_NOT_FOUND));
        product.setViewCount(product.getViewCount() != null ? product.getViewCount() + 1 : 1);
        productRepository.save(product);
        Boolean checkProductActive = product.getStatus() == 2 && product.getProductPackages()
                .stream()
                .anyMatch(pkg -> Boolean.TRUE.equals(pkg.getIsShow()));
        if (Boolean.FALSE.equals(checkProductActive)) throw new NVException(ErrorCode.PRODUCT_TEMPORARILY_STOPPED_OPERATING);
        Boolean checkProductActiveSale = productPackageProgramRepository.existsProductPackageProgramsByProductIdAndStatus(id, 2);
        if (Boolean.FALSE.equals(checkProductActiveSale)) throw new NVException(ErrorCode.PRODUCT_NOT_ACTIVE_SALE);
        Like like = null;
        String requestTokenHeader = header.getHeader("NVTRAVEL-TOKEN");
        if (!StringUtils.isBlank(requestTokenHeader)) {
            LocalDateTime timeCreateHistory = LocalDateTime.now();
            JwtUser jwtUser = jwtTokenUtil.getJwUserFromToken(requestTokenHeader);
            HistoryUserProduct checkExist = historyUserProductRepository.listProductHistoryCheck(jwtUser.getId(), product.getId());
            if (checkExist == null) {
                HistoryUserProduct history = new HistoryUserProduct();
                history.setUserId(jwtUser.getId());
                history.setProductId(product.getId());
                history.setIsSearch(1);
                history.setCreated(timeCreateHistory);
                historyUserProductRepository.save(history);
            } else {
                checkExist.setCreated(timeCreateHistory);
                historyUserProductRepository.save(checkExist);
            }
            like = likeRepository.findByStatusAndContentIdAndUserIdAndType(1, String.valueOf(id), jwtUser.getId(), CONTENT_TYPE);

            // cache info action user view detail
            String key = "product:view:" + product.getId() + ":" + jwtUser.getId();
            redisTemplate.opsForValue().set(key, "1", Duration.ofMinutes(10));
        }
        DetailProductViewApp detailProductViewApp = modelMapper.map(product, DetailProductViewApp.class);
        // Lấy thông tin riêng theo từng loại dịch vụ
        Map<Long, List<PackageScheduleView>> map = specificInformationForEachType(product, detailProductViewApp, langCode);

        List<ProductImagesDescription> imagesDescriptions = productImagesDescriptionRepository.findAByProductId(id);
        List<ProductImagesView> imagesViews = imagesDescriptions.
                stream()
                .map(cp -> {
                    ProductImagesView productImagesView = modelMapper.map(cp, ProductImagesView.class);
                    productImagesView.setUrl(getLinkFullCdn(applicationConfig.getBucketService(), cp.getUrl()));
                    return productImagesView;
                })
                .toList();

        BigDecimal minAdultPrice = productPackageProgramRepository.calculateMinPriceByProductId(product.getId()).divide(new BigDecimal(1), 0, RoundingMode.HALF_UP);

        List<Long> productTypePolicy = product.getProductPolicies().stream().map(ProductPolicies::getProductTypePolicyId).toList();
        List<ProductTypePolicy> productTypePolicyList = productTypePolicyRepository.findAllById(productTypePolicy);
        Map<Long, ProductTypePolicy> mapProductTypePolicy = productTypePolicyList.stream().collect(
                Collectors.toMap(ProductTypePolicy::getId, u -> u, (a, b) -> a));
        CancelUnit cancelUnit = CancelUnit.DAY;
        Integer cancelDuration = null;
        List<ProductPoliciesView> productPoliciesViews = new ArrayList<>();
        for (ProductPolicies pp : product.getProductPolicies()) {
            ProductPoliciesView productPoliciesView = modelMapper.map(pp, ProductPoliciesView.class);
            if ("POLICY_REFUND".equals(pp.getProductTypePolicy().getCode())) {
                cancelUnit = pp.getCancelUnit();
                cancelDuration = pp.getCancelDuration();
            }
            ProductTypePolicy policy = mapProductTypePolicy.get(productPoliciesView.getProductTypePolicyId());
            productPoliciesView.setName(policy != null ? policy.getName() : "Chính sách áp dụng");
            productPoliciesViews.add(productPoliciesView);
        }
        LocalDate now = LocalDate.now();
        DayTimeOfPackage nearest =
                dayTimeOfPackageRepository
                        .findNearestDayTime(id, now, PageRequest.of(0, 1))
                        .stream()
                        .findFirst()
                        .orElse(null);

        detailProductViewApp.setDateSearch(resolveNearestDate(nearest, now));
        detailProductViewApp.setProductImages(imagesViews);
        detailProductViewApp.setListPrice(minAdultPrice);
        detailProductViewApp.setBookedCount(product.getBookingCount() != null ? product.getBookingCount() : 0);
        Map<String, Object> languageEvaluateEnum = LanguageEvaluateEnum.getLanguageEvaluate(product.getRate(), langCode);
        detailProductViewApp.setEvaluateText(languageEvaluateEnum.getOrDefault("text", "").toString());
        detailProductViewApp.setIcon(getLinkFullCdn(applicationConfig.getBucketCms(), languageEvaluateEnum.getOrDefault("icon", "").toString()));
        detailProductViewApp.setIsLike(like != null && like.getStatus() == 1);
        mapInfoLotion(detailProductViewApp, langCode);

        CancelUnit finalCancelUnit = cancelUnit;
        Integer finalCancelDuration = cancelDuration;
        for (ProductPackageView pl : detailProductViewApp.getProductPackages()) {
            pl.setProductPolicies(productPoliciesViews);
            pl.setCancelUnit(finalCancelUnit);
            pl.setCancelDuration(finalCancelDuration);
            List<PackageScheduleView> packageScheduleViews = map.getOrDefault(pl.getId(), new ArrayList<>());
            pl.setGroupPackageScheduleForms(packageScheduleViews);
        }
        return detailProductViewApp;
    }

    public void getRanceTimeForDetail(OpenHoursElk openHoursElk, DetailProductViewApp detailProductViewApp, String langCode) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        Calendar calendar = Calendar.getInstance();
        int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK);
        int customKey = dayOfWeek == Calendar.SUNDAY ? 8 : dayOfWeek;

        LocalTime now = LocalTime.now();
        long currentMinutes = (now.getHour() * 60 + now.getMinute());
        List<Map<String, Object>> timeList = new ArrayList<>();

        boolean isToday;
        if (openHoursElk.getMon() != null) {
            isToday = customKey == 2;
            mapOpenHour(timeList, openHoursElk.getMon(), isToday, currentMinutes, langCode, LanguageDayEnum.MON.getDay(), formatter);
        }
        if (ObjectUtils.isNotEmpty(openHoursElk.getTue())) {
            isToday = customKey == 3;
            mapOpenHour(timeList, openHoursElk.getTue(), isToday, currentMinutes, langCode, LanguageDayEnum.TUE.getDay(), formatter);
        }
        if (ObjectUtils.isNotEmpty(openHoursElk.getWed())) {
            isToday = customKey == 4;
            mapOpenHour(timeList, openHoursElk.getWed(), isToday, currentMinutes, langCode, LanguageDayEnum.WED.getDay(), formatter);
        }
        if (ObjectUtils.isNotEmpty(openHoursElk.getThu())) {
            isToday = customKey == 5;
            mapOpenHour(timeList, openHoursElk.getThu(), isToday, currentMinutes, langCode,LanguageDayEnum.THU.getDay(), formatter);
        }
        if (ObjectUtils.isNotEmpty(openHoursElk.getFri())) {
            isToday = customKey == 6;
            mapOpenHour(timeList, openHoursElk.getFri(), isToday, currentMinutes, langCode,LanguageDayEnum.FRI.getDay(), formatter);
        }
        if (ObjectUtils.isNotEmpty(openHoursElk.getSat())) {
            isToday = customKey == 7;
            mapOpenHour(timeList, openHoursElk.getSat(), isToday, currentMinutes, langCode,LanguageDayEnum.SAT.getDay(), formatter);
        }
        if (ObjectUtils.isNotEmpty(openHoursElk.getSun())) {
            isToday = customKey == 8;
            mapOpenHour(timeList, openHoursElk.getSun(), isToday, currentMinutes, langCode,LanguageDayEnum.SUN.getDay(), formatter);
        }
        detailProductViewApp.setOpenHours(timeList);
    }

    private void mapOpenHour(List<Map<String, Object>> timeList, Time time, Boolean isToday, Long currentMinutes, String langCode, String lang, DateTimeFormatter formatter) {
        Map<String, Object> dataOpen = new HashMap<>();
        long start = 0;
        long end = 0;
        String hour = "";
        if (StringUtils.isNotBlank(time.getStart()) && StringUtils.isNotBlank(time.getEnd())) {
            hour = "(" + time.getStart() + "-" + time.getEnd() + ")";
            LocalTime timeStartConvert = LocalTime.parse(time.getStart(), formatter);
            LocalTime timeEndConvert = LocalTime.parse(time.getEnd(), formatter);

            start = (long) timeStartConvert.getHour() * 60 + timeStartConvert.getMinute();
            end = (long) timeEndConvert.getHour() * 60 + timeEndConvert.getMinute();
        }
        dataOpen.put("isToday", isToday);
        dataOpen.put("day", LanguageDayEnum.getLanguageDay(lang, langCode));
        dataOpen.put("hours", hour);
        getTypeOpen(dataOpen, langCode, currentMinutes, start, end);
        timeList.add(dataOpen);
    }

    private void getTypeOpen(Map<String, Object> dataOpen, String langCode, Long currentMinutes, Long start, Long end) {
        if (currentMinutes < start || currentMinutes > end) {
            dataOpen.put("typeOpen", (LanguageTypeOpenEnum.getTextByScore(LanguageTypeOpenEnum.CLOSE, langCode)));
            dataOpen.put("typeOpenColor", (LanguageTypeOpenEnum.getColor(LanguageTypeOpenEnum.CLOSE_COLOR, Constant.KeyAvailable.OPEN_CLOSE_TYPE)));
        } else {
            dataOpen.put("typeOpen", (LanguageTypeOpenEnum.getTextByScore(LanguageTypeOpenEnum.OPEN, langCode)));
            dataOpen.put("typeOpenColor", (LanguageTypeOpenEnum.getColor(LanguageTypeOpenEnum.OPEN_COLOR, "OPEN")));
        }
    }

    private LocalDate resolveNearestDate(DayTimeOfPackage d, LocalDate now) {
        if (d == null) {
            return null;
        }

        if (!now.isBefore(d.getStartDate()) && !now.isAfter(d.getEndDate())) {
            return now;
        }

        if (now.isBefore(d.getStartDate())) {
            return d.getStartDate();
        }

        return null;
    }

    private Map<Long, List<PackageScheduleView>> specificInformationForEachType(Product product, DetailProductViewApp detailProductViewApp, String langCode) {
        Map<Long, List<PackageScheduleView>> map = new HashMap<>();
        String contentTypeProduct = "tour";
        if (List.of(Constant.ProductType.TICKET, Constant.ProductType.SPA).contains(product.getProductType().getCode())) {
            ContentElk contentElk = contentElkRepository.findById(product.getLocations().getFirst().getIdLocation()).orElseThrow(() -> new NVException(ErrorCode.PRODUCT_LOCATION_NOT_FOUND));
            detailProductViewApp.setDescription(contentElk.getDescription());
            detailProductViewApp.setShortDescription(contentElk.getShortDescription());
            if (contentElk.getMetaData() != null) {
                detailProductViewApp.setAddress(contentElk.getMetaData().getAddress());
                detailProductViewApp.setDescription(contentElk.getDescription().replaceAll(
                        "<img([^>]+)src=\"(?!http)([^\"]+)\"",
                        "<img$1src=\"" + applicationConfig.getCdnUrl() + "$2\""
                ));
                detailProductViewApp.setDistanceToCenter(contentElk.getMetaData().getDistanceToCenter());
                detailProductViewApp.setOpenHours(null);
                if (contentElk.getMetaData().getOpenHours() != null) {
                    getRanceTimeForDetail(contentElk.getMetaData().getOpenHours(), detailProductViewApp, langCode);
                }
            }
            detailProductViewApp.setDistanceText("Cách Trung Tâm tp");
            detailProductViewApp.setUrlImage(contentElk.getThumbnails()
                    .stream()
                    .map(st -> getLinkFullCdn(applicationConfig.getBucketCms(), st))
                    .toList()
            );
        } else {
            List<ProductPackageUpPointView> upPointViews = product.getProductPackages()
                    .stream()
                    .flatMap(productPackage -> productPackage.getUpPoints()
                            .stream())
                    .map(upPoint -> {
                        ProductPackageUpPointView productPackageUpPointView = modelMapper.map(upPoint, ProductPackageUpPointView.class);
                        Province province = provinceRepository.findById(upPoint.getCity().longValue()).orElse(null);
                        Ward ward = wardRepository.findById(upPoint.getWard().longValue()).orElse(null);
                        productPackageUpPointView.setCity(province);
                        productPackageUpPointView.setWard(ward);
                        return productPackageUpPointView;
                    }).sorted(Comparator.comparing(ProductPackageUpPointView::getCheckInTime)).toList();
            detailProductViewApp.setProductUpPoints(upPointViews);
            detailProductViewApp.setOpenHours(null);
            String tourDuration = LanguageTourDurationEnum.IN_DAY.getTextByLang(langCode);
            if (List.of(Constant.ProductType.MULTI_DAY_TOUR, Constant.ProductType.OVERNIGHT_CRUISE).contains(product.getProductType().getCode())) {
                tourDuration = LanguageTourDurationEnum.LONG_DAYS.getTextByLang(langCode).formatted(product.getTimeDay(), product.getTimeNight());
            }
            detailProductViewApp.setTourDuration(tourDuration);
            detailProductViewApp.setTimeDay(product.getTimeDay());
            detailProductViewApp.setTimeNight(product.getTimeNight());

            map = product.getProductPackages()
                    .stream()
                    .collect(Collectors.groupingBy(ProductPackage::getId,
                            Collectors.flatMapping(productPackage ->
                                            productPackage.getGroupPackageSchedules().stream()
                                                    .map(schedule -> {
                                                        PackageScheduleView scheduleView =
                                                                modelMapper.map(schedule, PackageScheduleView.class);

                                                        List<PackageInfoScheduleView> infoViews =
                                                                schedule.getInfoSchedules()
                                                                        .stream()
                                                                        .map(info ->
                                                                                modelMapper.map(info, PackageInfoScheduleView.class))
                                                                        .toList();

                                                        scheduleView.setPackageInfoScheduleForms(infoViews);
                                                        return scheduleView;
                                                    }),
                                    Collectors.toList()
                            )
                    ));

            detailProductViewApp.setUrlImage(Arrays.stream(product.getThumbnail().split(","))
                    .map(st -> getLinkFullCdn(applicationConfig.getBucketService(), st))
                    .toList()
            );
        }
        detailProductViewApp.setLinkShare(applicationConfig.getWebUrl() + "/share?content_type=%s&content_id=%s".formatted(contentTypeProduct, product.getId()));
        return map;
    }

    private void mapInfoLotion(DetailProductViewApp detailProductViewApp, String langCode) {
        List<String> idContent = detailProductViewApp.getLocations()
                .stream()
                .filter(l -> Boolean.FALSE.equals(l.getIsPlace()))
                .map(ProductLocationView::getIdLocation)
                .toList();
        Map<String, Content> contentMap;
        if ("vi".equals(langCode)) {
            List<Content> contentList = contentRepository.findAllById(idContent);
            contentMap = contentList.stream().collect(Collectors.toMap(Content::getId, c -> c));
        } else {
            List<Content> contentList = contentRepository.findContentByParentIdInAndLangCode(idContent.stream().map(ObjectId::new).toList(), langCode);
            contentMap = contentList.stream().collect(Collectors.toMap(Content::getParentId, c -> c));
        }
        for (ProductLocationView l : detailProductViewApp.getLocations()) {
            Content content = contentMap.get(l.getIdLocation());
            if (content != null) {
                Region region = regionCustomRepository.getRegionSingle(content.getRegion().getFirst(), langCode);
                l.setRegionName(region.getName());
                l.setRegionId(content.getRegion().getFirst());
                Double latContent = content.getMetaData().getLoc().getCoordinates().getLast();
                Double lonContent = content.getMetaData().getLoc().getCoordinates().getFirst();
                l.setLatitude(latContent);
                l.setLongitude(lonContent);
                l.setNameLocation(content.getName());
            }
        }
    }

    @Override
    @Transactional
    public Boolean approveProduct(ApproveForm request) {
        Product product = productRepository.getDetail(request.getId());
        if (product == null) {
            throw new NVException(ErrorCode.PRODUCT_NOT_FOUND);
        }
        ProductStatus newStatus = ProductStatus.fromStatus(request.getStatus());
        if (newStatus != ProductStatus.PENDING
                && newStatus != ProductStatus.APPROVED
                && newStatus != ProductStatus.REJECTED) {
            throw new NVException(ErrorCode.STATUS_INVALID);
        }
        if (newStatus == ProductStatus.REJECTED
                && StringUtils.isBlank(request.getReason())) {
            throw new NVException(ErrorCode.REASON_REQUIRED);
        }
        if (newStatus == ProductStatus.APPROVED) {
            product.setIsShow(true);
            if (product.getProductPackages() != null) {
                product.getProductPackages().forEach(pkg -> pkg.setIsShow(true));
            }
            productServiceElkRepository
                    .findById(product.getId())
                    .ifPresent(elk -> {
                        elk.setIsShow(true);
                        productServiceElkRepository.save(elk);
                    });

        }
        product.setStatus(newStatus.getStatus());
        product.setCreatedAt(LocalDateTime.now());
        productRepository.saveAndFlush(product);
        if (newStatus == ProductStatus.REJECTED) {
            UserMerchantInfoRes merchant = userProxy.getUserByUuid(product.getCreatedBy());
            ApprovalReason ar = new ApprovalReason();
            ar.setTargetType(ApprovalTargetType.PRODUCT);
            ar.setTargetId(product.getId());
            ar.setStatus(newStatus.getStatus());
            ar.setReason(request.getReason());
            ar.setCreatedAt(LocalDateTime.now());
            ar.setCreatedBy(merchant.getUserName());
            approvalReasonRepository.save(ar);
        }
        String accountUuid = product.getCreatedBy();
        if (StringUtils.isNotBlank(accountUuid)) {
            UserMerchantInfoRes userInfo = userProxy.getUserByUuid(accountUuid);
            if (userInfo != null) {
                Integer typeRole = userInfo.getTypeRole();
                if (Constant.Account.ADMIN_INTERNAL_TOUR.equals(typeRole)) {
                    sendNotificationSubmitForApproval(product, request);
                }
            }
        }
        pushProductElk(3, product.getId());
        return true;
    }

    private void sendNotificationSubmitForApproval(Product product, ApproveForm req) {
        String accountUuid = product.getCreatedBy();
        if (io.micrometer.common.util.StringUtils.isBlank(accountUuid)) {
            return;
        }
        UserMerchantInfoRes creator = userProxy.getUserByUuid(accountUuid);
        if (creator == null) {
            return;
        }
        if (Constant.Account.ADMIN_INTERNAL_TOUR.equals(creator.getTypeRole())) {
            return;
        }
        String mailType;
        if (Objects.equals(product.getStatus(), ProductStatus.PENDING.getStatus())) {
            mailType = MailType.APPROVE_SERVICE.getCode();
        } else if (Objects.equals(product.getStatus(), ProductStatus.APPROVED.getStatus())) {
            mailType = MailType.SERVICE_SUCCESS_MERCHANT.getCode();
        } else {
            mailType = MailType.SERVICE_FAIL_MERCHANT.getCode();
        }
        if (io.micrometer.common.util.StringUtils.isBlank(creator.getEmail())) {
            return;
        }
        MailTemplate mailTemplate = mailTemplateRepository.findByCode(mailType);
        if (mailTemplate == null) {
            return;
        }
        mailService.sendMail(
                mailTemplate,
                mailType,
                creator.getEmail(),
                product.getName(),
                req,
                "",
                creator.getMerchant() != null ? creator.getMerchant().getName() : null,
                null,
                applicationConfig.getToolUrl() + "/services/detail/" + product.getId()
        );
    }

    @Override
    public Page<ProductTypeView> listProductTypeByCreator(String type, Pageable pageable) {
        if (type != null && type.trim().isEmpty()) {
            type = null;
        }
        Integer typeRole = SecurityUtils.getTypeRole();
        String uuidAccount = SecurityUtils.getUuidKeycloak();

        if (uuidAccount == null) {
            return Page.empty(pageable);
        }
        Page<ProductType> page;
        if (Constant.Account.ADMIN_INTERNAL_TOUR.equals(typeRole)) {
            page = productTypeRepository.findAllByType(type, pageable);
        }
        else {
            List<UsersInfoView> users =
                    userProxy.getUsers(List.of(uuidAccount));

            if (users.isEmpty() || users.getFirst().getTourType() == null) {
                return Page.empty(pageable);
            }

            List<Integer> tourTypes = users.getFirst().getTourType();

            if (tourTypes.isEmpty()) {
                return Page.empty(pageable);
            }

            page = productTypeRepository.findByIdIn(tourTypes, pageable);

        }
        return page.map(pt -> modelMapper.map(pt, ProductTypeView.class));
    }

    @Override
    public Page<ProductListItemSelect> listProductItemSelect(HttpServletRequest header, String name, Long type, Pageable pageable) {
        String uuidAccount = SecurityUtils.getUuidKeycloak();
        Integer typeRole = SecurityUtils.getTypeRole();
        Integer excludeStatus = null;
        if (Constant.Account.ADMIN_INTERNAL_TOUR.equals(typeRole)) {
            uuidAccount = null;
            excludeStatus = 0;
        }
        List<Product> listProduct = productRepository.getAll(name, type, 2, uuidAccount, excludeStatus, pageable);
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
    public Map<String, Object> toggleHide(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new NVException(ErrorCode.PRODUCT_NOT_FOUND));
        product.setIsShow(!Boolean.TRUE.equals(product.getIsShow()));
        product.setUpdatedAt(LocalDateTime.now());
        productRepository.saveAndFlush(product);
        pushProductElk(4, product.getId());
        findUserViewProduct(productId);
        return Map.of(
                "id", product.getId(),
                "IsShow", product.getIsShow(),
                "statusText", Boolean.TRUE.equals(product.getIsShow()) ? "On" : "Off"
        );
    }

    @Override
    @Transactional
    public Map<String, Object> toggleHidePackage(Long packageId) {
        ProductPackage productPackage = productPackageRepository.findById(packageId)
                .orElseThrow(() -> new NVException(ErrorCode.PRODUCT_PACKAGE_NOT_FOUND));
        productPackage.setIsShow(!Boolean.TRUE.equals(productPackage.getIsShow()));
        productPackage.setUpdatedAt(LocalDateTime.now());
        productPackageRepository.save(productPackage);
        Boolean isPackageActive = productPackageRepository.existsByProductIdAndIsShowTrue(productPackage.getProductId());
        ProductElk productElk = productServiceElkRepository.findById(productPackage.getProductId()).orElseThrow(() -> new NVException(ErrorCode.PRODUCT_ERROR));
        if (Boolean.FALSE.equals(isPackageActive)) {
            productElk.setIsShow(false);
            productServiceElkRepository.save(productElk);
            findUserViewProduct(productPackage.getProductId());
        } else {
            productElk.setIsShow(true);
            productServiceElkRepository.save(productElk);
        }

        return Map.of(
                "id", productPackage.getId(),
                "IsShow", productPackage.getIsShow(),
                "statusText", Boolean.TRUE.equals(productPackage.getIsShow()) ? "On" : "Off"
        );

    }

    @Override
    public List<ListPackageView> getListPackageByProduct(Long productId) {
        List<ProductPackage> packages = productPackageRepository.findAllByProductId(productId);
        return packages.stream()
                .map(p -> {
                    ListPackageView view = new ListPackageView();
                    view.setId(p.getId());
                    view.setName(p.getName());
                    view.setIsShow(p.getIsShow());
                    return view;
                })
                .toList();
    }

    @EventListener(ApplicationReadyEvent.class)
    public void init() {
        UpdateRateMessage message = new UpdateRateMessage();
        message.setContentId("426");
        message.setContentType("services");
        message.setPostRate(3);
        message.setCommentId(null);
        message.setCountType("comment_count");
        message.setOrderCode("1770430191463jt");
        message.setType(1);
        updateInfoProduct(message);
    }

    @Override
    public void updateInfoProduct(UpdateRateMessage message) {
        try {
            productRepository.findDetailById(Long.valueOf(message.getContentId())).ifPresentOrElse(product -> {
                        if (List.of(Constant.ProductType.TICKET, Constant.ProductType.SPA).contains(product.getProductType().getCode())) {
                            updateRateProducer.sendToQueue(message);
                            updateIsRateInOrder(message.getOrderCode());
                            return;
                        }
                        long commentCount = Optional.ofNullable(product.getCommentCount()).orElse(0L);
                        if (message.getType() > 0) {
                            commentCount++;
                        } else {
                            commentCount = Math.max(0, commentCount - 1);
                        }
                        product.setCommentCount(commentCount);
                        int rate = message.getPostRate();

                        if (message.getType() > 0) {
                            increaseRateCount(product, rate);
                        } else {
                            decreaseRateCount(product, rate);
                        }

                        if (commentCount > 0) {
                            BigDecimal avgRate = getBigDecimal(product, commentCount);
                            product.setRate(avgRate);
                        } else {
                            product.setRate(BigDecimal.TEN);
                        }
                        productRepository.save(product);
                        updateIsRateInOrder(message.getOrderCode());
                    },
                    () -> log.warn("Update info product error: {} - {} with comment: {} - {} - {}", message.getContentId(), message.getContentType(),
                            message.getCommentId(), message.getType(), message.getPostRate()));
        } catch (Exception e) {
            log.warn(e.getMessage());
        }
    }

    private void updateIsRateInOrder(String orderCode) {
        BookingOrder bookingOrder = bookingOrderRepository.findByOrderCode(orderCode);
        if (bookingOrder != null) {
            Object ordersObj = bookingOrder.getMoreInfo().get(Constant.KeyAvailable.ORDERS);
            if (ordersObj == null) return;

            List<CreateBookingForm.Order> orderList =
                    objectMapper.convertValue(
                            ordersObj,
                            new TypeReference<List<CreateBookingForm.Order>>() {}
                    );
            orderList.forEach(o -> o.setIsRate(false));
            bookingOrder.getMoreInfo().remove(Constant.KeyAvailable.ORDERS);
            bookingOrder.getMoreInfo().put(Constant.KeyAvailable.ORDERS, orderList);
            bookingOrderRepository.save(bookingOrder);
        }
    }

    private BigDecimal getBigDecimal(Product product, long commentCount) {
        long totalPoint =
                safe(product.getCount1()) * 2 +
                        safe(product.getCount2()) * 4 +
                        safe(product.getCount3()) * 6 +
                        safe(product.getCount4()) * 8 +
                        safe(product.getCount5()) * 10;

        return BigDecimal.valueOf(totalPoint).divide(BigDecimal.valueOf(commentCount), 2, RoundingMode.HALF_UP);
    }

    private void increaseRateCount(Product p, int rate) {
        switch (rate) {
            case 1 -> p.setCount1(safe(p.getCount1()) + 1);
            case 2 -> p.setCount2(safe(p.getCount2()) + 1);
            case 3 -> p.setCount3(safe(p.getCount3()) + 1);
            case 4 -> p.setCount4(safe(p.getCount4()) + 1);
            default -> p.setCount5(safe(p.getCount5()) + 1);
        }
    }

    private void decreaseRateCount(Product p, int rate) {
        switch (rate) {
            case 1 -> p.setCount1(Math.max(0, safe(p.getCount1()) - 1));
            case 2 -> p.setCount2(Math.max(0, safe(p.getCount2()) - 1));
            case 3 -> p.setCount3(Math.max(0, safe(p.getCount3()) - 1));
            case 4 -> p.setCount4(Math.max(0, safe(p.getCount4()) - 1));
            default -> p.setCount5(Math.max(0, safe(p.getCount5()) - 1));
        }
    }

    private Long safe(Long v) {
        return v == null ? 0 : v;
    }

    @Override
    public List<ProductInspirationPlaces> getInspirationPlaces(String address, Pageable pageable, HttpServletRequest request) {
        List<ProductElk> productElk = productServiceElkRepositoryCustom.getListProductWithFilter(address, pageable);
        return resultProductInspirationPlaces(productElk, request);
    }

    @Override
    public List<ProductInspirationPlaces> getTopExperience(Pageable pageable, HttpServletRequest request) {
        List<ProductElk> productElks = productServiceElkRepositoryCustom.getListProduct(pageable);
        return resultProductInspirationPlaces(productElks, request);
    }

    private List<ProductInspirationPlaces> resultProductInspirationPlaces(List<ProductElk> productElks, HttpServletRequest request) {
        try {
            List<ProductInspirationPlaces> view = new ArrayList<>();
            if (!productElks.isEmpty()) {
                List<Long> productTypeId = productElks.stream().map(ProductElk::getProductTypeId).toList();
                List<ProductType> productTypes = productTypeRepository.findAllById(productTypeId);
                Map<Long, ProductType> mapProductType = productTypes.stream().collect(Collectors.toMap(ProductType::getId, u -> u));
                List<Long> productIds = productElks.stream().map(ProductElk::getId).distinct().toList();
                List<ProductPackageProgram> programs = productPackageProgramRepository.findByProductIdInAndStatus(productIds, 2);

                String requestTokenHeader = request.getHeader(applicationConfig.getTokenKey());
                Map<Long, Like> mapLike = new HashMap<>();
                if (StringUtils.isNotBlank(requestTokenHeader)) {
                    JwtUser jwtUser = jwtTokenUtil.getJwUserFromToken(requestTokenHeader);
                    List<String> productIdsString = productIds
                            .stream()
                            .map(String::valueOf)
                            .toList();
                    List<Like> likeList = likeRepository.findByStatusAndContentIdInAndUserIdAndType(1, productIdsString, jwtUser.getId(), CONTENT_TYPE);
                    mapLike = likeList.stream()
                                .collect(Collectors.toMap(
                                        like -> Long.valueOf(like.getContentId()),
                                        c -> c
                                ));
                }

                Map<Long, List<ProductPackageProgram>> mapPrograms = programs.stream()
                        .collect(Collectors.groupingBy(ProductPackageProgram::getProductId));

                Set<Long> allPackageIds = programs.stream()
                        .flatMap(p -> Arrays.stream(p.getProductPackageId().split(",")))
                        .map(Long::valueOf)
                        .collect(Collectors.toSet());

                List<ProductPackageObject> allBaseObjects = productPackageObjectRepository.findByProductPackageId(new ArrayList<>(allPackageIds));
                Map<Long, List<ProductPackageObject>> mapPackageObjects = allBaseObjects.stream()
                        .collect(Collectors.groupingBy(ProductPackageObject::getProductPackageId));

                Map<Long, ObjectEntity> mapObjectEntities = allBaseObjects.stream()
                        .filter(obj -> obj.getObjectEntity() != null)
                        .collect(Collectors.toMap(
                                ProductPackageObject::getObjectId,
                                ProductPackageObject::getObjectEntity,
                                (existing, replacement) -> existing
                        ));

                Map<Long, Like> finalMapLike = mapLike;
                view = productElks.stream().map(pe -> {
                    ProductInspirationPlaces productInspirationPlaces = modelMapper.map(pe, ProductInspirationPlaces.class);

                    ProductType productType = mapProductType.getOrDefault(pe.getProductTypeId(), null);
                    ProductTypeView productTypeView = modelMapper.map(productType, ProductTypeView.class);
                    productInspirationPlaces.setProductType(productTypeView);

                    if (productType != null && (productType.getCode().equals("TICKET") || productType.getCode().equals("SPA"))) {
                        productInspirationPlaces.setImage(applicationConfig.getCdnUrl() + "/" + applicationConfig.getBucketCms() + "/" + pe.getImage());
                    } else {
                        productInspirationPlaces.setImage(applicationConfig.getCdnUrl() + "/" + applicationConfig.getBucketService() + "/" + pe.getImage());
                    }

                    BigDecimal minPrice = BigDecimal.ZERO;
                    List<ProductPackageProgram> productPrograms = mapPrograms.get(pe.getId());

                    if (productPrograms != null && !productPrograms.isEmpty()) {
                        class CalculatedPriceInfo {
                            final BigDecimal price;
                            final String objectCode;
                            public CalculatedPriceInfo(BigDecimal price, String objectCode) {
                                this.price = price;
                                this.objectCode = objectCode;
                            }
                        }

                        List<CalculatedPriceInfo> calculatedInfos = productPrograms.stream()
                                .flatMap(prog -> prog.getProductPackageProgramStageList().stream())
                                .flatMap(ppp -> {
                                    Long targetPackageId = ppp.getProductPackageId();

                                    List<ProductPackageObject> baseObjects = mapPackageObjects.getOrDefault(targetPackageId, new ArrayList<>());

                                    Map<Long, ObjectPrice> mapAdjustments = ppp.getObjectPrices().stream()
                                            .collect(Collectors.toMap(
                                                    ObjectPrice::getObjectId,
                                                    Function.identity(),
                                                    (existing, replacement) -> existing
                                            ));

                                    return baseObjects.stream().map(baseObj -> {
                                        BigDecimal basePrice = baseObj.getListPrice() != null ? baseObj.getListPrice() : BigDecimal.ZERO;

                                        ObjectPrice op = mapAdjustments.get(baseObj.getObjectId());

                                        BigDecimal finalPrice;

                                        if (op == null) {
                                            finalPrice = basePrice;
                                        } else {
                                            BigDecimal opPrice = op.getPrice() != null ? op.getPrice() : BigDecimal.ZERO;
                                            int unit = op.getUnit() != null ? op.getUnit() : 0;
                                            int method = op.getPricingMethod() != null ? op.getPricingMethod() : 1;
                                            BigDecimal platformFee = op.getPlatformFee() != null ? op.getPlatformFee() : BigDecimal.ZERO;
                                            int platformUnit = op.getPlatformUnit() != null ? op.getPlatformUnit() : 0;

                                            if (unit == 0) {
                                                if (method == 0) finalPrice = basePrice.add(opPrice);
                                                else finalPrice = basePrice.subtract(opPrice);
                                            } else {
                                                BigDecimal percentageAmount = basePrice.multiply(opPrice)
                                                        .divide(BigDecimal.valueOf(100), MathContext.DECIMAL128);
                                                if (method == 0) finalPrice = basePrice.add(percentageAmount);
                                                else finalPrice = basePrice.subtract(percentageAmount);
                                            }

                                            if (op.getPlatformFee() != null) {
                                                if (platformUnit == 0) {
                                                    finalPrice = finalPrice.add(platformFee);
                                                } else {
                                                    BigDecimal feeAmount = finalPrice.multiply(platformFee)
                                                            .divide(BigDecimal.valueOf(100), MathContext.DECIMAL128);
                                                    finalPrice = finalPrice.add(feeAmount);
                                                }
                                            }
                                        }

                                        if (finalPrice.compareTo(BigDecimal.ZERO) < 0) {
                                            finalPrice = BigDecimal.ZERO;
                                        }

                                        String objCode = null;
                                        ObjectEntity objEntity = mapObjectEntities.get(baseObj.getObjectId());
                                        if(objEntity != null) {
                                            objCode = objEntity.getCode();
                                        }

                                        return new CalculatedPriceInfo(finalPrice, objCode);
                                    });
                                })
                                .toList();
                        List<CalculatedPriceInfo> validCalculatedInfos = calculatedInfos.stream()
                                .filter(info -> info.price != null && info.price.compareTo(BigDecimal.ZERO) > 0)
                                .toList();
                        if (!validCalculatedInfos.isEmpty()) {
                            boolean hasAdult = validCalculatedInfos.stream()
                                    .anyMatch(info -> Constant.ObjectEntity.ObjectCode.ADULT.equals(info.objectCode));

                            if (hasAdult) {
                                minPrice = validCalculatedInfos.stream()
                                        .filter(info -> Constant.ObjectEntity.ObjectCode.ADULT.equals(info.objectCode))
                                        .map(info -> info.price)
                                        .min(BigDecimal::compareTo)
                                        .orElse(BigDecimal.ZERO);
                            } else {
                                minPrice = validCalculatedInfos.stream()
                                        .map(info -> info.price)
                                        .min(BigDecimal::compareTo)
                                        .orElse(BigDecimal.ZERO);
                            }
                        }
                    }

                    productInspirationPlaces.setListPrice(minPrice);

                    pe.getLocations().stream().filter(lo -> StringUtils.isNotBlank(lo.getAddress())).findFirst()
                            .ifPresent(location -> {
                                productInspirationPlaces.setLocationId(location.getId());
                                productInspirationPlaces.setAddress(location.getAddress());
                            });
                    Like like = finalMapLike.getOrDefault(pe.getId(), null);
                    productInspirationPlaces.setIsLike(like != null && like.getStatus() == 1);
                    return productInspirationPlaces;
                }).toList();
            }

            return view;
        } catch (Exception e) {
            log.error("getInspirationPlaces error: {}", e.getMessage());
            return new ArrayList<>();
        }
    }

    @Override
    public List<ProductInspirationPlaces> getHistoryProduct(HttpServletRequest header, Pageable pageable) {
        String requestTokenHeader = header.getHeader("NVTRAVEL-TOKEN");
        JwtUser jwtUser = jwtTokenUtil.getJwUserFromToken(requestTokenHeader);
        List<HistoryUserProduct> historyUserProducts = historyUserProductRepository.listProductHistory(jwtUser.getId());
        if (historyUserProducts != null) {
            List<Long> listId = historyUserProducts.stream().map(HistoryUserProduct::getProductId).toList();
            List<ProductElk> productElksLists = productServiceElkRepositoryCustom.getListProductByIds(listId, pageable);
            if (productElksLists == null || productElksLists.isEmpty()) {
                return new ArrayList<>();
            }
            Map<Long, ProductElk> productMap = productElksLists.stream()
                    .collect(Collectors.toMap(ProductElk::getId, Function.identity()));
            List<ProductElk> sortedProductElks = listId.stream()
                    .map(productMap::get)
                    .filter(Objects::nonNull)
                    .toList();
            List<Long> productTypeId = sortedProductElks.stream().map(ProductElk::getProductTypeId).toList();
            List<ProductType> productTypes = productTypeRepository.findAllById(productTypeId);
            Map<Long, ProductType> mapProductType = productTypes.stream().collect(Collectors.toMap(ProductType::getId, u -> u));
            return sortedProductElks.stream().map(pe -> {
                ProductInspirationPlaces place = new ProductInspirationPlaces();
                modelMapper.map(pe, place);
                ProductType productType = mapProductType.getOrDefault(pe.getProductTypeId(), null);
                ProductTypeView productTypeView = modelMapper.map(productType, ProductTypeView.class);
                place.setProductType(productTypeView);
                if (productType.getCode().equals("TICKET") || productType.getCode().equals("SPA")) {
                    place.setImage(applicationConfig.getCdnUrl() + "/" + applicationConfig.getBucketCms() + "/" + pe.getImage());
                } else {
                    place.setImage(applicationConfig.getCdnUrl() + "/" + applicationConfig.getBucketService() + "/" + pe.getImage());
                }
                place.setRate(pe.getRate() == null ? BigDecimal.valueOf(5) : pe.getRate());
                place.setCommentCount(pe.getCommentCount() == null ? 0 : pe.getCommentCount());
                pe.getLocations().stream().filter(lo -> StringUtils.isNotBlank(lo.getAddress())).findFirst()
                        .ifPresent(location -> {
                            place.setLocationId(location.getId());
                            place.setAddress(location.getAddress());
                        });
                return place;
            }).toList();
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
    @Transactional
    public void deleteSearchHistory(Long id, HttpServletRequest request) {
        JwtUser jwtUser = (JwtUser) SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();
        Long userId = jwtUser.getId();
        if (userId == null) {
            throw new NVException(ErrorCode.USER_NOT_FOUND);
        }
        if (id != null) {
            historyUserProductRepository
                    .deleteByIdAndUserIdAndIsSearch(id, userId, 0);
        } else {
            historyUserProductRepository
                    .deleteByUserIdAndIsSearch(userId, 0);
        }
    }

    @Override
    public Page<ProductCardView> pageTabProductSuggest(Double latitude, Double longitude, String langCode, Pageable pageable, HttpServletRequest request) {
        Long numberRandom = bookingCommandService.generateSeed(request, null, null, pageable);
        Page<Product> productPage = productRepository.findRandomProductActive(numberRandom, pageable);

        String requestTokenHeader = request.getHeader(applicationConfig.getTokenKey());
        JwtUser jwtUser = null;
        if (StringUtils.isNotBlank(requestTokenHeader)) {
            jwtUser = jwtTokenUtil.getJwUserFromToken(requestTokenHeader);
        }
        List<Like> likeList = new ArrayList<>();
        if (jwtUser != null) {
            List<String> productIdsString = productPage.getContent()
                    .stream()
                    .map(Product::getId)
                    .map(String::valueOf)
                    .toList();
            likeList = likeRepository.findByStatusAndContentIdInAndUserIdAndType(1, productIdsString, jwtUser.getId(), CONTENT_TYPE);
        }
        Map<Long, Like> mapLike =
                likeList.stream()
                        .collect(Collectors.toMap(
                                like -> Long.valueOf(like.getContentId()),
                                c -> c
                        ));

        return entityPageIntoDtoPage.mapFilterEntityPageIntoDtoPages(productPage, null,
                product -> mapProductCardViewFormProduct(langCode, product, mapLike, null, null, latitude, longitude),
                buildProductCardComparator(null), pageable);
    }

    private ProductCardView mapProductCardViewFormProduct(String langCode, Product product, Map<Long, Like> mapLike,
                                                          Long minPrice, Long maxPrice, Double latitude, Double longitude) {
        ProductCardView cardView = modelMapper.map(product, ProductCardView.class);
        ProductTypeView productTypeView = modelMapper.map(product.getProductType(), ProductTypeView.class);
        cardView.setProductType(productTypeView);
        Integer type = groupProductType(productTypeView.getCode());
        if (type != null && type == 1) {
            mapInfoWithContent(product, cardView, latitude, longitude, langCode);
        } else {
            cardView.setThumbnailUrl(getLinkFullCdn(applicationConfig.getBucketService(), product.getThumbnail()));
            cardView.setCommentCount(Optional.ofNullable(product.getCommentCount()).orElse(0L));
            cardView.setRate(Objects.equals(product.getRate(), BigDecimal.valueOf(0)) || product.getRate() == null ? BigDecimal.valueOf(5.0) : product.getRate().divide(BigDecimal.valueOf(2), 1, RoundingMode.HALF_UP));
        }
        BigDecimal price = productPackageProgramRepository.calculateMinPriceByProductId(product.getId());

        price = price.stripTrailingZeros().scale() <= 0 ? price.setScale(0, RoundingMode.HALF_UP) : price.setScale(2, RoundingMode.HALF_UP);

        ProductElk productElk = productServiceElkRepository.findById(product.getId()).orElse(null);
        int discountPercent = Optional.ofNullable(productElk).map(ProductElk::getDiscountPercent).orElse(0);

        cardView.setDiscountPercent(discountPercent);

        cardView.setListPrice(price);
        cardView.setBookedCount(Optional.ofNullable(product.getBookingCount()).orElse(0));
        cardView.setDetailLink(getDetailLink(product.getId(), langCode, productTypeView.getCode()));
        Like like = mapLike.getOrDefault(product.getId(), null);
        cardView.setIsLike(like != null && like.getStatus() == 1);
        if (minPrice != null && maxPrice != null) {
            return (price.compareTo(BigDecimal.valueOf(minPrice)) >= 0 && price.compareTo(BigDecimal.valueOf(maxPrice)) <= 0)
                    ? cardView
                    : null;
        }
        return cardView;
    }

    private void mapInfoWithContent(Product product, ProductCardView cardView, Double latitude, Double longitude, String langCode) {
        Content content = contentRepository.findContentById(product.getLocations().getFirst().getIdLocation());
        if (content == null) {
            return;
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
        cardView.setAddress(content.getMetaData().getAddress());
    }

    @Override
    public List<Map<String, Object>> findPriceLocation(List<String> contentIds) {
        List<Product> products = productRepository.findProductByLocations(contentIds, groupCodeProductType(1));
        ObjectEntity adultObject = objectRepository.findByCode(Constant.ObjectEntity.ObjectCode.ADULT);
        Long adultObjectId = adultObject != null ? adultObject.getId() : null;
        return products.stream()
                .flatMap(product -> {
                    List<ProductPackageObject> packageObjects =
                            Optional.ofNullable(product.getProductPackages())
                                    .orElse(Collections.emptyList())
                                    .stream()
                                    .flatMap(pkg -> Optional.ofNullable(pkg.getProductPackageObjects())
                                            .orElse(Collections.emptyList())
                                            .stream())
                                    .toList();
                    BigDecimal minAdultPrice = adultObjectId == null ? null :
                            packageObjects.stream()
                                    .filter(p -> adultObjectId.equals(p.getObjectId()))
                                    .map(ProductPackageObject::getListPrice)
                                    .filter(Objects::nonNull)
                                    .min(BigDecimal::compareTo)
                                    .orElse(null);

                    BigDecimal minPrice = minAdultPrice != null
                            ? minAdultPrice
                            : packageObjects.stream()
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
                                map.put("locationId",
                                        location != null ? location.getIdLocation() : null);
                                map.put("productType",
                                        product.getProductType() != null
                                                ? product.getProductType().getName()
                                                : "Vé");
                                return map;
                            });
                })
                .toList();
    }


    public String getLinkFullCdn(String bucket, String path) {
        return applicationConfig.getCdnUrl() + "/" + bucket + "/" + path;
    }

    public String getDetailLink(Long productId, String langCode, String productType) {
        return applicationConfig.getBusinessUrl() + "/api/v1/booking/product?id=" + productId + "&langCode=" + langCode + "&productType=" + productType;
    }

    @Override
    public PackageInfoInDetailProduct getPackageInfo(Long id, LocalDate date, HttpServletRequest header) {
        Product product = productRepository.findById(id).orElseThrow(() -> new NVException(ErrorCode.PRODUCT_NOT_FOUND));
        List<ProductPackage> packages = product.getProductPackages();
        if (packages == null || packages.isEmpty()) {
            return PackageInfoInDetailProduct.builder().times(new ArrayList<>()).packageTime(new ArrayList<>()).build();
        }
        PackageInfoInDetailProduct packageInfoInDetailProduct = new PackageInfoInDetailProduct();

        BigDecimal discount = null;
        // nếu có voucher hoặc chương trình khuyến mãi thì set lại discount
        // TODO

        List<DayTimeOfPackage> dayTimeOfPackages =
                productPackageProgramRepository.findProgramByProductAndDate(id, date);

        Set<Long> programStageIds = dayTimeOfPackages.stream()
                .map(DayTimeOfPackage::getProductPackageProgramStageId)
                .collect(Collectors.toSet());

        Map<Long, ProductPackageProgramStages> programStagesMap =
                productPackageProgramStagesRepository.findAllByIdIn(programStageIds)
                        .stream()
                        .collect(Collectors.toMap(ProductPackageProgramStages::getId, p -> p));

        Map<String, PackageInfoInDetailProduct.PackageTime> packageTimeMap = new HashMap<>();

        dayTimeOfPackages.forEach(dtop -> {
            ProductPackageProgramStages programStages = programStagesMap.getOrDefault(dtop.getProductPackageProgramStageId(), null);
            if (programStages == null) return;

            String[] hourArr = dtop.getHour().split(",");
            log.info("{}", programStages.getProductPackage().getId());
            Map<Long, ProductPackageObject> objectMap = programStages.getProductPackage().getProductPackageObjects()
                    .stream()
                    .filter(ppo -> ppo.getObjectEntity() != null)
                    .collect(Collectors.toMap(
                            ProductPackageObject::getObjectId,
                            Function.identity()
                    ));
            List<PackageInfoInDetailProduct.ObjectPricesView> objectPricesViews = programStages.getObjectPrices().stream().map(op -> {
                ProductPackageObject basePrice = objectMap.get(op.getObjectId());

                BigDecimal finalPrice = calculateMinPriceInPackage(basePrice, op);

                return PackageInfoInDetailProduct.ObjectPricesView.builder().id(op.getId())
                        .price(finalPrice)
                        .quantity(op.getQuantity())
                        .objectEntity(op.getObjectEntity())
                        .multiples(basePrice.getMultiples())
                        .minimumQuantity(basePrice.getMinimumQuantity())
                        .platformFee(op.getPlatformFee())
                        .platformUnit(op.getPlatformUnit())
                        .pricingMethod(op.getPricingMethod())
                        .build();
            }).toList();

            for (String hour : hourArr) {
                hour = hour.trim();

                PackageInfoInDetailProduct.PackageTime packageTime =
                        packageTimeMap.computeIfAbsent(hour, h -> {
                            PackageInfoInDetailProduct.PackageTime pt = new PackageInfoInDetailProduct.PackageTime();
                            pt.setTime(h);
                            pt.setPackageDtoList(new ArrayList<>());


                            return pt;
                        });

                PackageInfoInDetailProduct.ProductPackageDto dto = new PackageInfoInDetailProduct.ProductPackageDto();
                dto.setPackageId(programStages.getProductPackage().getId());
                dto.setPackageName(programStages.getProductPackage().getName());
                dto.setDiscount(discount);

                List<PackageInfoInDetailProduct.PackageSurchargeDto> groupPackageSurcharges = programStages.getProductPackage().getPackageSurcharges()
                        .stream()
                        .map(ps -> modelMapper.map(ps, PackageInfoInDetailProduct.PackageSurchargeDto.class)).toList();

                Map<String, List<PackageInfoInDetailProduct.PackageSurchargeDto>> mapPackageSurcharge = groupPackageSurcharges.stream().collect(Collectors.groupingBy(PackageInfoInDetailProduct.PackageSurchargeDto::getName));
                List<PackageInfoInDetailProduct.GroupPackageSurchargeDto> groupPackageSurchargeDtos =
                        mapPackageSurcharge.entrySet().stream()
                                .map(e -> new PackageInfoInDetailProduct.GroupPackageSurchargeDto(e.getKey(), e.getValue()))
                                .toList();

                dto.setGroupPackageSurcharges(groupPackageSurchargeDtos);
                dto.setObjectPricesView(objectPricesViews);
                boolean checkHavePackage = packageTime.getPackageDtoList().stream().anyMatch(pkg -> Objects.equals(pkg.getPackageId(), dto.getPackageId()));
                if (Boolean.FALSE.equals(checkHavePackage)) {
                    packageTime.getPackageDtoList().add(dto);
                }
            }
        });

        List<PackageInfoInDetailProduct.PackageTime> packageTimeList =
                packageTimeMap.values().stream()
                        .sorted(Comparator.comparing(PackageInfoInDetailProduct.PackageTime::getTime))
                        .toList();

        packageInfoInDetailProduct.setPackageTime(packageTimeList);
        packageInfoInDetailProduct.setTimes(
                packageTimeList.stream()
                        .map(PackageInfoInDetailProduct.PackageTime::getTime)
                        .toList()
        );
        return packageInfoInDetailProduct;
    }

    @Override
    public Page<ProductCardView> getPageAttractionsTop(Long id, String regionId, String langCode, HttpServletRequest header) {
        Pageable pageable = PageRequest.of(0, 15);
        List<String> idLocationList = new ArrayList<>();
        if (StringUtils.isNotBlank(regionId)) {
            List<ContentElk> contentElkList =
                    elkContentRepo.getListContentByRegionId(regionId, langCode);
            idLocationList = contentElkList.stream()
                    .map(ContentElk::getId)
                    .toList();
        }

        Page<Product> productPage =
                productRepository.getProductByRegionOrderByBookingCountDesc(
                        id, idLocationList.isEmpty() ? null : idLocationList,
                        pageable
                );

        List<Product> result = new ArrayList<>(productPage.getContent());

        int missing = 15 - result.size();
        long total = productPage.getTotalElements();

        if (missing > 0) {
            Pageable extraPageable = PageRequest.of(0, missing);

            Page<Product> additionalPage =
                    productRepository.getProductByRegionOrderByViewCountOrCreatedDesc(
                            id, idLocationList.isEmpty() ? null : idLocationList,
                            extraPageable
                    );

            result.addAll(additionalPage.getContent());
            total += additionalPage.getTotalElements();
            productPage =  new PageImpl<>(result, pageable, total);
        }

        String requestTokenHeader = header.getHeader(applicationConfig.getTokenKey());
        JwtUser jwtUser = null;
        if (StringUtils.isNotBlank(requestTokenHeader)) {
            jwtUser = jwtTokenUtil.getJwUserFromToken(requestTokenHeader);
        }
        List<Like> likeList = new ArrayList<>();
        if (jwtUser != null) {
            List<String> productIdsString = productPage.getContent()
                    .stream()
                    .map(Product::getId)
                    .map(String::valueOf)
                    .toList();
            likeList = likeRepository.findByStatusAndContentIdInAndUserIdAndType(1, productIdsString, jwtUser.getId(), CONTENT_TYPE);
        }
        Map<Long, Like> mapLike =
                likeList.stream()
                        .collect(Collectors.toMap(
                                like -> Long.valueOf(like.getContentId()),
                                c -> c
                        ));
        return entityPageIntoDtoPage.mapFilterEntityPageIntoDtoPages(productPage, p -> !p.getId().equals(id),
                product -> mapProductCardViewFormProduct(langCode, product, mapLike, null, null, null, null),
                buildProductCardComparator(null), pageable);
    }

    @Override
    public List<Map<String, Object>> getMonthPriceProduct(MonthPriceForm monthPriceForm, HttpServletRequest header) {
        LocalDate today = LocalDate.now();
        Specification<DayTimeOfPackage> spec = DayTimeOfPackageSpec.byProductAndMonths(monthPriceForm.getProductId(), monthPriceForm.getDates());

        List<DayTimeOfPackage> list = dayTimeOfPackageRepository.findAll(spec);

        Set<Long> programStageIds = list.stream()
                .map(DayTimeOfPackage::getProductPackageProgramStageId)
                .collect(Collectors.toSet());

        Map<Long, ProductPackageProgramStages> programStagesMap =
                productPackageProgramStagesRepository.findAllByIdIn(programStageIds)
                        .stream()
                        .collect(Collectors.toMap(ProductPackageProgramStages::getId, p -> p));
        List<Map<String, Object>> data = new ArrayList<>();

        list.stream().filter(l -> l.getStartDate().isBefore(today) && l.getEndDate().isAfter(today)).forEach(dtop -> {
            Map<String, Object> dataMap = new HashMap<>();
            dataMap.put("id", dtop.getId());
            dataMap.put("dtop", dtop);
            ProductPackageProgramStages programStages = programStagesMap.get(dtop.getProductPackageProgramStageId());
            if (programStages == null) return;
            Map<Long, ProductPackageObject> objectMap = programStages.getProductPackage().getProductPackageObjects()
                    .stream()
                    .filter(ppo -> ppo.getObjectEntity() != null && ADULT.equals(ppo.getObjectEntity().getCode()))
                    .collect(Collectors.toMap(
                            ppo -> ppo.getObjectEntity().getId(),
                            Function.identity()
                    ));

            boolean checkObjectAdult = programStages.getObjectPrices().stream().anyMatch(op -> ADULT.equals(op.getObjectEntity().getCode()));
            List<Map<String, Object>> results = new ArrayList<>();
            if (Boolean.TRUE.equals(checkObjectAdult)) {
                programStages.getObjectPrices().stream().filter(op -> op.getObjectEntity().getCode().equals(ADULT)).forEach(op -> {
                    ProductPackageObject basePrice = objectMap.get(op.getObjectId());

                    BigDecimal finalPrice = calculateMinPriceInPackage(basePrice, op);
                    Map<String, Object> dataPrice = new HashMap<>();
                    dataPrice.put(Constant.KeyAvailable.PROGRAM_PACKAGE_ID, programStages.getProductPackageId());
                    dataPrice.put(Constant.KeyAvailable.PRICE, finalPrice);
                    dataPrice.put("quantity", op.getQuantity());
                    results.add(dataPrice);
                });
            } else {
                programStages.getObjectPrices().forEach(op -> {
                    ProductPackageObject basePrice = objectMap.get(op.getObjectId());

                    BigDecimal finalPrice = calculateMinPriceInPackage(basePrice, op);
                    Map<String, Object> dataPrice = new HashMap<>();
                    dataPrice.put(Constant.KeyAvailable.PROGRAM_PACKAGE_ID, programStages.getProductPackageId());
                    dataPrice.put(Constant.KeyAvailable.PRICE, finalPrice);
                    dataPrice.put("quantity", op.getQuantity());
                    results.add(dataPrice);
                });
            }
            results.sort(
                    Comparator.comparing(
                            m -> (BigDecimal) m.get(Constant.KeyAvailable.PRICE),
                            Comparator.nullsLast(BigDecimal::compareTo)
                    )
            );
            Map<String, Object> result = results.getFirst();
            dataMap.put(Constant.KeyAvailable.PROGRAM_PACKAGE_ID, result.get(Constant.KeyAvailable.PROGRAM_PACKAGE_ID));
            dataMap.put(Constant.KeyAvailable.PRICE, result.get(Constant.KeyAvailable.PRICE));
            dataMap.put("quantity", result.get("quantity"));
            data.add(dataMap);
        });

        List<Map<String, Object>> days = new ArrayList<>();
        if (!data.isEmpty()) {
            data.forEach(df -> {
                DayTimeOfPackage dayTimeOfPackage = (DayTimeOfPackage) df.get("dtop");
                LocalDate cur = dayTimeOfPackage.getStartDate();
                while (!cur.isAfter(dayTimeOfPackage.getEndDate())) {
                    Map<String, Object> day = new HashMap<>();
                    day.put("date", cur.toString());
                    day.put("minPrice", df.get(Constant.KeyAvailable.PRICE));
                    day.put("isShow", df.get("quantity") instanceof Integer quantity && quantity > 0);
                    days.add(day);
                    cur = cur.plusDays(1);
                }
            });
        }
        days.sort(Comparator.comparing(
                m -> LocalDate.parse((String) m.get("date"))
        ));

        return days;
    }

    private BigDecimal calculateMinPriceInPackage(ProductPackageObject basePrice, ObjectPrice op) {
        BigDecimal priceAfterAdj;
        BigDecimal finalPrice;

        BigDecimal base = basePrice != null && basePrice.getListPrice() != null ? basePrice.getListPrice(): BigDecimal.ZERO;

        if (op.getPricingMethod() == null) {
            priceAfterAdj = base;
        } else {
            boolean isPlus = op.getPricingMethod() == 0;
            boolean isFixed = op.getUnit() == 0;
            priceAfterAdj = isPlus
                    ? base.add(op.getPrice())
                    : base.subtract(op.getPrice());
            if (!isFixed) {
                BigDecimal percentValue = base
                        .multiply(op.getPrice())
                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

                priceAfterAdj = isPlus
                        ? base.add(percentValue)
                        : base.subtract(percentValue);
            }
        }

        if (op.getPlatformFee() == null) {
            finalPrice = priceAfterAdj;
        } else if (op.getPlatformUnit() == 0) {
            finalPrice = priceAfterAdj.add(op.getPlatformFee());
        } else {
            BigDecimal platformFeeValue = priceAfterAdj
                    .multiply(op.getPlatformFee())
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

            finalPrice = priceAfterAdj.add(platformFeeValue);
        }
        return finalPrice;
    }

    @Override
    public Page<ProductCard> getFavoritesList(Pageable pageable, HttpServletRequest request) {
        String requestTokenHeader = request.getHeader(applicationConfig.getTokenKey());
        JwtUser jwtUser = jwtTokenUtil.getJwUserFromToken(requestTokenHeader);
        List<Like> likeList = likeRepository.findByUserIdAndType(jwtUser.getId(), CONTENT_TYPE);
        List<Long> productIds = likeList.stream().map(Like::getContentId).filter(Objects::nonNull).map(Long::valueOf).toList();
        Page<Product> productPage = productRepository.findByProductIds(productIds, pageable);
        return productPage.map(this::mapToProductCardView);
    }

    public ProductCard mapToProductCardView(Product p) {
        ProductCard dto = new ProductCard();
        dto.setId(p.getId());
        dto.setName(Optional.ofNullable(p.getName()).orElse(""));
        dto.setProductType(p.getProductType() != null ? modelMapper.map(p.getProductType(), ProductTypeView.class) : null);
        List<ProductPackage> productPackages = Optional.ofNullable(productPackageRepository.findByProductId(p.getId())).orElse(Collections.emptyList());
        List<ProductPackageObject> productPackageObjects = productPackages.stream().filter(Objects::nonNull).flatMap(pkg -> Optional.ofNullable(pkg.getProductPackageObjects()).orElse(Collections.emptyList()).stream()).toList();
        List<String> objectCodes = objectRepository.findAllById(productPackageObjects.stream().map(ProductPackageObject::getObjectId).filter(Objects::nonNull).distinct().toList()).stream().map(ObjectEntity::getCode).filter(Objects::nonNull).toList();
        BigDecimal minPrice;
        if (objectCodes.contains(ADULT)) {
            minPrice = productPackageObjects.stream().filter(ppo -> ppo.getObjectEntity() != null && ADULT.equals(ppo.getObjectEntity().getCode())).map(ProductPackageObject::getListPrice).filter(Objects::nonNull).min(Comparator.naturalOrder()).orElse(BigDecimal.ZERO);
            log.info("trả ra người lớn");
        } else {
            minPrice = productPackageObjects.stream().map(ProductPackageObject::getListPrice).filter(Objects::nonNull).min(Comparator.naturalOrder()).orElse(BigDecimal.ZERO);
            log.info("không trả ra người lớn");
        }

        ProductElk productElk = productServiceElkRepository.findById(p.getId()).orElse(null);
        int discountPercent = Optional.ofNullable(productElk).map(ProductElk::getDiscountPercent).orElse(0);

        BigDecimal safeMinPrice = Optional.ofNullable(minPrice).orElse(BigDecimal.ZERO);
        BigDecimal discountAmount = safeMinPrice.multiply(BigDecimal.valueOf(discountPercent)).divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);
        BigDecimal priceAfterDiscount = safeMinPrice.subtract(discountAmount);

        dto.setBookedCount(Optional.ofNullable(p.getBookingCount()).orElse(0));
        dto.setDiscountPercent(discountPercent);
        dto.setDiscountedPrice(discountAmount);
        dto.setListPrice(discountPercent == 0 ? safeMinPrice : priceAfterDiscount);
        List<ProductLocation> locationList = Optional.ofNullable(productLocationRepository.findByProduct_Id(p.getId())).orElse(Collections.emptyList());
        if (p.getProductType() != null && List.of(Constant.ProductType.TICKET, Constant.ProductType.SPA).contains(p.getProductType().getCode()) && !locationList.isEmpty()) {
            ProductLocation firstLocation = locationList.getFirst();
            if (Boolean.TRUE.equals(firstLocation.getIsPlace())) {
                Region region = regionCustomRepository.getRegionSingle(firstLocation.getIdLocation(), "vi");
                if (region != null) {
                    dto.setThumbnailUrl(getLinkFullCdn(applicationConfig.getBucketService(), region.getLogo()));
                }
            } else {
                Content content = contentRepository.findById(firstLocation.getIdLocation()).orElse(null);
                if (content != null) {
                    dto.setThumbnailUrl(getLinkFullCdn(applicationConfig.getBucketService(), content.getLogo()));
                }
            }
        } else {
            dto.setThumbnailUrl(getLinkFullCdn(applicationConfig.getBucketService(), p.getThumbnail()));
        }
        dto.setCommentCount(Optional.ofNullable(p.getCommentCount()).orElse(0L));
        dto.setRate((p.getRate() == null || Objects.equals(p.getRate(), BigDecimal.ZERO)) ? BigDecimal.valueOf(5) : p.getRate());
        dto.setDetailLink(getDetailLink(p.getId(), "v", dto.getProductType() != null ? dto.getProductType().getCode() : ""));
        return dto;
    }




    @Override
    public Page<UnratedProductView> getUnratedProduct(HttpServletRequest request, Pageable pageable) {
        String requestTokenHeader = request.getHeader(applicationConfig.getTokenKey());
        JwtUser jwtUser = jwtTokenUtil.getJwUserFromToken(requestTokenHeader);
        List<BookingOrder> orders = bookingOrderRepositoryCustom.getListPaidOrders(jwtUser.getId(), pageable);
        Map<String, List<CreateBookingForm.Order>> orderGroup =
                orders.stream()
                        .map(p -> Map.entry(
                                p.getOrderCode(),
                                objectMapper.convertValue(
                                        p.getMoreInfo().get(Constant.KeyAvailable.ORDERS),
                                        CreateBookingForm.Order.class
                                )
                        ))
                        .collect(Collectors.groupingBy(
                                Map.Entry::getKey,
                                Collectors.mapping(Map.Entry::getValue, Collectors.toList())
                        ));
        List<UnratedProductView> finalView = new ArrayList<>();
        for (Map.Entry<String, List<CreateBookingForm.Order>> entry : orderGroup.entrySet()) {
            String orderCode = entry.getKey();
            List<CreateBookingForm.Order> orderList = entry.getValue();
            List<Long> productIds = orderList.stream().map(CreateBookingForm.Order::getProductId).distinct().toList();
            List<ProductElk> productList = productServiceElkRepositoryCustom.getListProductByIds(productIds, pageable);
            Map<Long, ProductElk> productMap = productList.stream()
                    .collect(Collectors.toMap(ProductElk::getId, p -> p, (p1, p2) -> p1));

            finalView.addAll(orderList.stream().map(order -> {
                UnratedProductView view = new UnratedProductView();
                ProductElk product = productMap.get(order.getProductId());
                if (product != null) {
                    view.setId(product.getId());
                    view.setName(product.getName());
                    view.setImageUrl(order.getThumbnail());
                } else {
                    view.setId(order.getProductId());
                    view.setName(order.getProductName());
                    view.setImageUrl(applicationConfig.getCdnUrl() + order.getThumbnail());
                }
                view.setOrderCode(orderCode);
                LocalDate calculatedEndDate = calculateEndDate(order.getCheckInDate(), order.getTimeDay(), order.getTimeNight());
                view.setEndDate(calculatedEndDate);

                return view;
            }).toList());
        }

        return new PageImpl<>(finalView, pageable, finalView.size());
    }

    private LocalDate calculateEndDate(String checkInDateStr, Integer timeDay, Integer timeNight) {
        if (checkInDateStr == null || checkInDateStr.isEmpty()) {
            return null;
        }
        try {
            LocalDate checkInDate = LocalDate.parse(checkInDateStr, DateTimeFormatter.ISO_LOCAL_DATE);
            int d = (timeDay == null) ? 0 : timeDay;
            int n = (timeNight == null) ? 0 : timeNight;
            int duration = Math.max(d, n);
            long daysToAdd = duration > 0 ? duration - 1 : 0;
            return checkInDate.plusDays(daysToAdd);

        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public Page<RatedProductView> getRatedProduct(HttpServletRequest request, Pageable pageable) {
        String requestTokenHeader = request.getHeader(applicationConfig.getTokenKey());
        JwtUser jwtUser = jwtTokenUtil.getJwUserFromToken(requestTokenHeader);
        Page<Comment> commentPage = commentRepository.findAllByUserIdAndContentType(jwtUser.getId().toString(), CONTENT_TYPE, pageable);
        List<Comment> comments = commentPage.getContent();
        if (comments.isEmpty()) {
            return new PageImpl<>(Collections.emptyList(), pageable, 0);
        }
        List<Long> productIds = comments.stream()
                .map(c -> Long.valueOf(c.getContentId()))
                .distinct()
                .toList();

        List<Product> products = productRepository.findByIds(productIds);
        Map<Long, Product> productMap = products.stream().collect(Collectors.toMap(Product::getId, p -> p));

        List<RatedProductView> views = comments.stream().map(comment -> {
                    RatedProductView view = new RatedProductView();
                    Long productId = Long.valueOf(comment.getContentId());
                    Product product = productMap.get(productId);
                    if (product == null) return null;
                    view.setCommentId(comment.getId());
                    view.setProductName(product.getName());
                    view.setCommentContent(comment.getContent());
                    view.setRating(comment.getPostRate());
                    view.setUserName(comment.getUser().getFullname());
                    view.setUserAvatar(comment.getUser().getImageProfile());
                    view.setCreated(comment.getCreatedAt().toLocalDate());
                    view.setImages(comment.getGalleryUris().stream()
                            .map(url -> getLinkFullCdn(applicationConfig.getBucketCms(), url))
                            .toList());
                    return view;
                })
                .filter(Objects::nonNull)
                .toList();

        return new PageImpl<>(views, pageable, commentPage.getTotalElements());
    }

    @Override
    public void findUserViewProduct(Long productId) {
        Set<String> keys = redisTemplate.keys("product:view:" + productId + ":*");
        if (keys != null && !keys.isEmpty()) {
            List<Long> userIds = keys.stream().map(key -> key.split(":")).filter(parts -> parts.length == 4)
                    .map(parts -> Long.parseLong(parts[3]))
                    .toList();
            notificationService.sendExternalNotification(NotificationForm.builder()
                    .userIds(userIds)
                    .code(Constant.NotificationCode.CHANGED_PRODUCT_DATA).build());
        }
    }

}
