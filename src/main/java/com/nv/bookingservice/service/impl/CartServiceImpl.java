package com.nv.bookingservice.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nv.bookingservice.api.forms.DeleteCartTicketItemForm;
import com.nv.bookingservice.api.forms.UpdateCartForm;
import com.nv.bookingservice.api.forms.ticket.CreateBookingForm;
import com.nv.bookingservice.api.view.CartDetailItemView;
import com.nv.bookingservice.api.view.CartView;
import com.nv.bookingservice.api.view.product.ProductCard;
import com.nv.bookingservice.api.view.product.ProductTypeView;
import com.nv.bookingservice.api.view.sale_services.SaleOpenDetail;
import com.nv.bookingservice.infrastructure.config.ApplicationConfig;
import com.nv.bookingservice.infrastructure.constants.Constant;
import com.nv.bookingservice.infrastructure.constants.ErrorCode;
import com.nv.bookingservice.infrastructure.exception.NVException;
import com.nv.bookingservice.infrastructure.object.JwtUser;
import com.nv.bookingservice.infrastructure.vntrip.constants.BookingType;
import com.nv.bookingservice.model.PartnerMapping;
import com.nv.bookingservice.model.TicketSite;
import com.nv.bookingservice.model.document.Cart;
import com.nv.bookingservice.model.document.Content;
import com.nv.bookingservice.model.product.Product;
import com.nv.bookingservice.repositories.CartRepository;
import com.nv.bookingservice.repositories.PartnerMappingRepository;
import com.nv.bookingservice.repositories.TicketSiteRepository;
import com.nv.bookingservice.repositories.product.ProductRepository;
import com.nv.bookingservice.service.CartService;
import com.nv.bookingservice.service.JwtUserService;
import com.nv.bookingservice.service.product.impl.ProductServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.bson.types.ObjectId;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author Tieppv
 * @date 10/29/2025 - 1:32 PM
 * Description:
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {
    private final CartRepository cartRepository;
    private final JwtUserService jwtUserService;
    private final ModelMapper modelMapper;
    private final TicketSiteRepository ticketSiteRepository;
    private final PartnerMappingRepository partnerMappingRepository;
    private final ProductRepository productRepository;

    private final ProductServiceImpl productServiceImpl;
    private final ApplicationConfig applicationConfig;
    private static final String TICKET_LIST = "tickets";
    private static final String SITE_ID = "siteId";
    private static final String CHECK_IN_DATE = "checkInDate";
    private static final String SERVICE_GROUP_ID = "serviceGroupId";
    private static final String SERVICE_GROUP_TITLE = "serviceGroupTitle";
    private static final String REGION = Constant.KeyAvailable.FIELD_REGION;
    private final ObjectMapper objectMapper;
    private final MongoTemplate mongoTemplate;

    @Override
    public CartView addCart(List<Cart.Item> items) {
        Long userId = getCurrentUserId();

        Cart cart = cartRepository.findByUserId(userId);
        List<Cart.Item> itemList;
        if (cart == null) {
            cart = new Cart();
            cart.setUserId(userId);
        }
        itemList = ObjectUtils.defaultIfNull(cart.getItems(), new ArrayList<>());

        Set<String> incomingIds = items.stream().map(Cart.Item::getItemId).collect(Collectors.toSet());

        itemList.removeIf(i -> incomingIds.contains(i.getItemId()));

        itemList.addAll(items);

        cart.setItems(itemList);

        cartRepository.save(cart);

        return modelMapper.map(cart, CartView.class);
    }

    @Override
    public CartView getCart(String itemType, String langCode) {
        Long userId = getCurrentUserId();
        Cart cart = cartRepository.findByUserId(userId);
        CartView cartView;
        if (cart != null) {
            cartView = modelMapper.map(cart, CartView.class);
            if (!CollectionUtils.isEmpty(cartView.getItems())) {
                List<Cart.Item> filtered = cartView.getItems().stream().filter(item -> itemType == null || itemType.equalsIgnoreCase(item.getType())).sorted(Comparator.comparing(Cart.Item::getUpdatedAt, Comparator.nullsLast(Comparator.naturalOrder())).reversed()).toList();
                cartView.setItems(filtered);

                List<Long> siteIds = cartView.getItems().stream().filter(item -> BookingType.TICKET.getValue().equals(item.getType())).map(item -> {
                    Map<String, Object> moreInfo = item.getMoreInfo();
                    Object siteIdObj = moreInfo.get(SITE_ID);
                    return siteIdObj != null ? Long.valueOf(siteIdObj.toString()) : null;
                }).filter(Objects::nonNull).toList();

                List<PartnerMapping> mappings = partnerMappingRepository.findAllByPartnerEntityIdInAndLocalEntityType(siteIds, "TICKET_SITE");

                Map<Long, Long> siteIdToLocalId = mappings.stream().collect(Collectors.toMap(PartnerMapping::getPartnerEntityId, PartnerMapping::getLocalEntityId));

                List<TicketSite> ticketSites = ticketSiteRepository.findAllById(siteIdToLocalId.values());
                Map<Long, TicketSite> localIdToTicketSite = ticketSites.stream().collect(Collectors.toMap(TicketSite::getId, ts -> ts));

                cartView.getItems().forEach(item -> {
                    if (!BookingType.TICKET.getValue().equals(item.getType())) {
                        CreateBookingForm.Order order = (CreateBookingForm.Order) item.getMoreInfo().get(Constant.KeyAvailable.ORDERS);
                        order.setThumbnail(applicationConfig.getCdnUrl() + order.getThumbnail());
                        item.getMoreInfo().put(Constant.KeyAvailable.ORDERS, order);
                        return;
                    }
                    Map<String, Object> moreInfo = item.getMoreInfo();
                    Object siteIdObj = moreInfo.get(SITE_ID);
                    if (siteIdObj == null) return;

                    Long siteId = Long.valueOf(siteIdObj.toString());
                    Long localEntityId = siteIdToLocalId.get(siteId);
                    if (localEntityId == null) return;

                    TicketSite ticketSite = localIdToTicketSite.get(localEntityId);
                    if (ticketSite == null) return;

                    item.setImage(ticketSite.getAvatar() != null ? ticketSite.getAvatar() : ticketSite.getThumbList().getFirst());

                    String address = String.join(", ", ticketSite.getAddress(), ticketSite.getDistrict(), ticketSite.getCity(), ticketSite.getCountry());
                    moreInfo.put("address", address);

                    List<Map<String, Object>> ticketsRaw = (List<Map<String, Object>>) moreInfo.get(TICKET_LIST);
                    if (ticketsRaw != null) {
                        Map<String, Map<String, Object>> grouped = ticketsRaw.stream().collect(Collectors.groupingBy(t -> t.get(SERVICE_GROUP_ID).toString(), LinkedHashMap::new, Collectors.collectingAndThen(Collectors.toList(), list -> {
                            Map<String, Object> group = new HashMap<>();
                            group.put(SERVICE_GROUP_ID, list.getFirst().get(SERVICE_GROUP_ID));
                            group.put(SERVICE_GROUP_TITLE, list.getFirst().get(SERVICE_GROUP_TITLE));
                            group.put("serviceRates", list.stream().map(t -> {
                                Map<String, Object> copy = new HashMap<>(t);
                                copy.remove(SERVICE_GROUP_ID);
                                copy.remove(SERVICE_GROUP_TITLE);
                                return copy;
                            }).toList());
                            return group;
                        })));

                        List<Map<String, Object>> groupedTickets = new ArrayList<>(grouped.values());
                        moreInfo.put(TICKET_LIST, groupedTickets);
                    }
                    item.setMoreInfo(moreInfo);
                });
            }
            return cartView;
        }
        cartView = new CartView();
        cartView.setUserId(userId);
        cartView.setItems(new ArrayList<>());
        return cartView;
    }

    @Override
    public CartView updateCart(UpdateCartForm updateCartForm) {
        Cart cart = cartRepository.findByUserId(getCurrentUserId());
        if (cart == null) throw new NVException(ErrorCode.CART_NOT_FOUND);

        Optional<Cart.Item> optionalItem = cart.getItems().stream().filter(i -> Objects.equals(i.getItemId(), updateCartForm.getItemId())).findFirst();

        if (optionalItem.isPresent()) {
            Cart.Item item = optionalItem.get();
            item.setType(item.getType().toUpperCase());
            CreateBookingForm.Order order = (CreateBookingForm.Order) item.getMoreInfo().get(Constant.KeyAvailable.ORDERS);
            order.setThumbnail(order.getThumbnail().replace(applicationConfig.getCdnUrl(), ""));
            item.getMoreInfo().put(Constant.KeyAvailable.ORDERS, order);
            if (BookingType.TICKET.getValue().equals(item.getType())) {
                updateTicketItem(cart, item, updateCartForm);
            } else {
                modelMapper.map(updateCartForm, item);
            }
        }

        cartRepository.save(cart);
        return modelMapper.map(cart, CartView.class);
    }

    @Override
    public CartView deleteCart(List<String> itemIdList) {
        Cart cart = cartRepository.findByUserId(getCurrentUserId());
        if (cart == null) throw new NVException(ErrorCode.CART_NOT_FOUND);
        for (String itemId : itemIdList) {
            cart.getItems().removeIf(i -> Objects.equals(itemId, i.getItemId()));
        }
        cartRepository.save(cart);
        return modelMapper.map(cart, CartView.class);
    }

    @Override
    public CartDetailItemView getDetailItem(String itemId, String langCode) {
        Cart cart = cartRepository.findByUserId(getCurrentUserId());
        if (cart == null) throw new NVException(ErrorCode.CART_NOT_FOUND);

        return cart.getItems().stream().filter(i -> Objects.equals(i.getItemId(), itemId)).findFirst().map(item -> {
            if (Constant.ProductType.TICKET.equals(item.getType())) {
                PartnerMapping mapping = partnerMappingRepository.findByPartnerEntityIdAndLocalEntityType(Long.valueOf(item.getItemId()), "TICKET_SITE");

                Optional.ofNullable(mapping)
                        .map(PartnerMapping::getLocalEntityId)
                        .flatMap(ticketSiteRepository::findById)
                        .ifPresent(ticketSite -> item.setImage(ticketSite.getThumbList().getFirst()));
            } else {
                CreateBookingForm.Order order = (CreateBookingForm.Order) item.getMoreInfo().get(Constant.KeyAvailable.ORDERS);
                order.setThumbnail(applicationConfig.getCdnUrl() + order.getThumbnail());
                item.getMoreInfo().put(Constant.KeyAvailable.ORDERS, order);
            }
            return modelMapper.map(item, CartDetailItemView.class);
        }).orElseThrow(() -> new RuntimeException("Item not found in cart"));
    }

    @Override
    public CartView deleteTicketItem(List<DeleteCartTicketItemForm> list) {
        Long userId = getCurrentUserId();
        Cart cart = cartRepository.findByUserId(userId);
        if (cart == null) {
            throw new NVException(ErrorCode.CART_NOT_FOUND);
        }
        List<Cart.Item> items = cart.getItems();
        List<Cart.Item> itemsToRemove = new ArrayList<>();
        boolean isDeleteProduct = list.stream().allMatch(i -> StringUtils.isBlank(i.getServiceGroupId()));
        if (Boolean.TRUE.equals(isDeleteProduct)) {
            List<String> itemIdList = list.stream().map(DeleteCartTicketItemForm::getItemId).toList();
            itemsToRemove = items.stream().filter(i -> itemIdList.contains(i.getItemId())).collect(Collectors.toList());
            items.removeAll(itemsToRemove);
            cartRepository.save(cart);
            return modelMapper.map(cart, CartView.class);
        }

        Map<String, List<String>> deleteMap = list.stream().collect(Collectors.groupingBy(DeleteCartTicketItemForm::getItemId, Collectors.mapping(DeleteCartTicketItemForm::getServiceGroupId, Collectors.toList())));

        for (Cart.Item item : items) {

            List<String> toDelete = deleteMap.get(item.getItemId());
            if (toDelete == null || !BookingType.TICKET.getValue().equalsIgnoreCase(item.getType())) {
                continue;
            }

            Map<String, Object> more = item.getMoreInfo();
            List<Map<String, Object>> ticketsRaw = (List<Map<String, Object>>) more.get(TICKET_LIST);

            ticketsRaw.removeIf(t -> toDelete.contains(t.get(SERVICE_GROUP_ID).toString()));

            if (ticketsRaw.isEmpty()) {
                itemsToRemove.add(item);
            } else {
                BigDecimal newItemPrice = ticketsRaw.stream()
                        .map(t -> {
                            BigDecimal price = BigDecimal.valueOf(((Number) t.get("price")).doubleValue());
                            BigDecimal quantity = BigDecimal.valueOf(((Number) t.get("quantity")).intValue());
                            return price.multiply(quantity);
                        })
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                item.setPrice(newItemPrice);
                more.put(TICKET_LIST, ticketsRaw);
                item.setMoreInfo(more);
            }
        }

        items.removeAll(itemsToRemove);

        cartRepository.save(cart);
        return modelMapper.map(cart, CartView.class);
    }

    @Override
    public void updateExpiredTickets() {
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh"));

        List<Cart> carts = cartRepository.findAllHasTicketItems();
        for (Cart cart : carts) {

            boolean changed = false;

            for (Cart.Item item : cart.getItems()) {
                if (markExpiredIfNeeded(item, today)) {
                    changed = true;
                }
            }

            if (changed) {
                cartRepository.save(cart);
            }
        }
    }

    private Long getCurrentUserId() {
        JwtUser user = jwtUserService.getUser();
        return user.getId();
    }

    @SuppressWarnings("java:S6541")
    private void updateTicketItem(Cart cart, Cart.Item item, UpdateCartForm form) {
        Map<String, Object> more = form.getMoreInfo();
        Map<String, Object> itemMore = item.getMoreInfo();

        String oldCheckInDate = (String) itemMore.get(CHECK_IN_DATE);
        String newCheckInDate = (String) more.get(CHECK_IN_DATE);

        List<?> rawUpdateList = (List<?>) more.get(TICKET_LIST);
        List<CreateBookingForm.Ticket> updateTickets = new ArrayList<>(rawUpdateList.stream().map(o -> objectMapper.convertValue(o, CreateBookingForm.Ticket.class)).toList());


        List<?> rawItems = (List<?>) itemMore.get(TICKET_LIST);
        List<CreateBookingForm.Ticket> oldTickets = new ArrayList<>(rawItems.stream().map(o -> objectMapper.convertValue(o, CreateBookingForm.Ticket.class)).toList());

        boolean anyChangedDate = !Objects.equals(oldCheckInDate, newCheckInDate);

        if (anyChangedDate) {
            List<CreateBookingForm.Ticket> remainOldTickets = new ArrayList<>(oldTickets);
            for (CreateBookingForm.Ticket update : updateTickets) {
                remainOldTickets.removeIf(t -> t.getServiceRateId().equals(update.getServiceRateId()));
            }

            if (remainOldTickets.isEmpty()) {
                cart.getItems().remove(item);
            } else {
                itemMore.put(TICKET_LIST, remainOldTickets);
                BigDecimal oldTotal = remainOldTickets.stream()
                        .map(t -> t.getPrice().multiply(BigDecimal.valueOf(t.getQuantity())))
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                item.setPrice(oldTotal);
            }

            Cart.Item targetItem = cart.getItems().stream().filter(i -> i.getType().equals("TICKET")).filter(i -> {
                Map<String, Object> mi = i.getMoreInfo();
                return Objects.equals(mi.get(SITE_ID), itemMore.get(SITE_ID)) && Objects.equals(mi.get(CHECK_IN_DATE), newCheckInDate);
            }).findFirst().orElse(null);

            if (targetItem == null) {
                Cart.Item newItem = new Cart.Item();
                newItem.setItemId(String.valueOf(generateItemId((Integer) itemMore.get(SITE_ID), newCheckInDate)));
                newItem.setType("TICKET");
                newItem.setQuantity(1);

                Map<String, Object> newMore = new HashMap<>();
                newMore.put(SITE_ID, itemMore.get(SITE_ID));
                newMore.put("siteName", itemMore.get("siteName"));
                newMore.put("typeName", itemMore.get("typeName"));
                newMore.put(CHECK_IN_DATE, newCheckInDate);

                updateTickets = updateTickets.stream().filter(t -> t.getQuantity() != null && t.getQuantity() > 0).toList();

                validateTicketLimit(updateTickets);

                newMore.put(TICKET_LIST, new ArrayList<>(updateTickets));

                newItem.setMoreInfo(newMore);

                BigDecimal total = updateTickets.stream()
                        .map(t -> t.getPrice().multiply(BigDecimal.valueOf(t.getQuantity())))
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                newItem.setPrice(total);
                newItem.setUpdatedAt(LocalDateTime.now());

                cart.getItems().add(newItem);
            } else {
                List<?> tiRaw = (List<?>) targetItem.getMoreInfo().get(TICKET_LIST);
                List<CreateBookingForm.Ticket> targetTickets = new ArrayList<>(tiRaw.stream().map(o -> objectMapper.convertValue(o, CreateBookingForm.Ticket.class)).toList());

                for (CreateBookingForm.Ticket u : updateTickets) {
                    if (u.getQuantity() == null || u.getQuantity() == 0) {
                        continue;
                    }

                    CreateBookingForm.Ticket exist = targetTickets.stream().filter(t -> t.getServiceRateId().equals(u.getServiceRateId())).findFirst().orElse(null);

                    if (exist != null) {
                        exist.setQuantity(exist.getQuantity() + u.getQuantity());
                        exist.setPrice(u.getPrice());
                    } else {
                        targetTickets.add(u);
                    }
                }

                validateTicketLimit(targetTickets);

                targetItem.getMoreInfo().put(TICKET_LIST, targetTickets);

                BigDecimal totalNew = targetTickets.stream()
                        .map(t -> t.getPrice().multiply(BigDecimal.valueOf(t.getQuantity())))
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                targetItem.setPrice(totalNew);
                targetItem.setUpdatedAt(LocalDateTime.now());
            }

            return;
        }

        for (CreateBookingForm.Ticket update : updateTickets) {
            CreateBookingForm.Ticket matched = null;

            for (CreateBookingForm.Ticket t : oldTickets) {
                if (t.getServiceRateId().equals(update.getServiceRateId())) {
                    matched = t;
                    break;
                }
            }

            if (matched != null) {
                if (update.getQuantity() == null || update.getQuantity() == 0) {
                    oldTickets.remove(matched);
                } else {
                    matched.setQuantity(update.getQuantity());
                    matched.setPrice(update.getPrice());
                }
            } else {
                if (update.getQuantity() != null && update.getQuantity() > 0) {
                    oldTickets.add(update);
                }
            }
        }

        validateTicketLimit(oldTickets);

        itemMore.put(TICKET_LIST, oldTickets);

        BigDecimal total = oldTickets.stream()
                .map(t -> t.getPrice().multiply(BigDecimal.valueOf(t.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        item.setPrice(total);
        item.setUpdatedAt(LocalDateTime.now());
    }

    private long generateItemId(Integer siteId, String checkInDate) {
        String key = siteId + "|" + (checkInDate == null ? "" : checkInDate);
        return Integer.toUnsignedLong(key.hashCode());
    }

    private boolean markExpiredIfNeeded(Cart.Item item, LocalDate today) {
        if (!BookingType.TICKET.getValue().equals(item.getType())) {
            CreateBookingForm.Order order = objectMapper.convertValue(item.getMoreInfo().get(Constant.KeyAvailable.ORDERS), CreateBookingForm.Order.class);
            if (order.getCheckInDate() != null && order.getTicketBookingDeadline() != null) {
                LocalDate checkInDate = LocalDate.parse(order.getCheckInDate());
                LocalDate deadline = checkInDate.minusDays(order.getTicketBookingDeadline());
                item.setExpired(today.isAfter(deadline));
                return true;
            }
            return false;
        }

        Map<String, Object> more = item.getMoreInfo();
        if (more == null) {
            return false;
        }

        String checkInDateStr = (String) more.get(CHECK_IN_DATE);
        if (checkInDateStr == null) {
            return false;
        }

        LocalDate checkInDate = LocalDate.parse(checkInDateStr);

        if (checkInDate.isBefore(today)) {
            item.setExpired(true);
            return true;
        }
        return false;
    }

    private void validateTicketLimit(List<CreateBookingForm.Ticket> listTickets) {
        int total = listTickets.stream().map(t -> t.getQuantity() == null ? 0 : t.getQuantity()).reduce(0, Integer::sum);

        if (total > 200) {
            throw new NVException(ErrorCode.CART_ITEM_TICKET_LIMIT_EXCEEDED);
        }
    }

    @Override
    public Page<ProductCard> getProductCategory(Pageable pageable) {
        try {
        Long userId = getCurrentUserId();
            Cart cart = cartRepository.findByUserId(userId);
            log.info("cart {}", cart);

            if (cart == null || cart.getItems().isEmpty()) {
                Page<Product> randomTrendProducts = productRepository.findRandomTrendProducts(pageable);
                return randomTrendProducts.map(productServiceImpl::mapToProductCardView);
            }
            List<Cart.Item> items = cart.getItems();
            Set<String> regionIds = items.stream()
                    .map(item -> Optional.ofNullable(item.getMoreInfo().get(Constant.KeyAvailable.ORDERS))
                            .map(obj -> modelMapper.map(obj, CreateBookingForm.Order.class))
                            .map(CreateBookingForm.Order::getLocations)
                            .orElse(Collections.emptyList()))
                    .flatMap(List::stream)
                    .map(CreateBookingForm.Location::getRegionId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());

            Set<String> contentIds = items.stream()
                    .map(item -> Optional.ofNullable(item.getMoreInfo().get(Constant.KeyAvailable.ORDERS))
                            .map(obj -> modelMapper.map(obj, CreateBookingForm.Order.class))
                            .map(CreateBookingForm.Order::getLocations)
                            .orElse(Collections.emptyList()))
                    .flatMap(List::stream)
                    .map(CreateBookingForm.Location::getIdLocation)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());

            Set<String> productTypeCodes = items.stream()
                    .map(item -> Optional.ofNullable(item.getMoreInfo().get(Constant.KeyAvailable.ORDERS))
                            .map(obj -> modelMapper.map(obj, CreateBookingForm.Order.class))
                            .map(CreateBookingForm.Order::getProductType)
                            .map(ProductTypeView::getCode)
                            .orElse(null))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());

            List<Long> productIds = items.stream()
                    .map(item -> Optional.ofNullable(item.getMoreInfo().get(Constant.KeyAvailable.ORDERS))
                            .map(obj -> modelMapper.map(obj, CreateBookingForm.Order.class))
                            .map(CreateBookingForm.Order::getProductId)
                            .orElse(null))
                    .filter(Objects::nonNull)
                    .distinct()
                    .toList();

            log.info("regionIds {}", regionIds);
            log.info("productTypeCodes {}", productTypeCodes);
            log.info("productIds {}", productIds);

            Query tagRegionQuery = new Query(Criteria.where("_id").in(contentIds.stream().map(ObjectId::new).toList()));
            tagRegionQuery.fields().include("tags");
            List<Content> contents = mongoTemplate.find(tagRegionQuery, Content.class);

            Set<String> tagsFromContentIds = contents.stream()
                    .map(Content::getTags)
                    .filter(Objects::nonNull)
                    .flatMap(List::stream)
                    .collect(Collectors.toSet());

            log.info("tagsFromContentIds {}", tagsFromContentIds);

            Criteria criteria = new Criteria();
            criteria.orOperator(
                    Criteria.where(REGION).in(regionIds.stream().map(ObjectId::new).toList()),
                    Criteria.where("tags").in(tagsFromContentIds)
            );
            Query contentQuery = new Query(criteria);
            contentQuery.fields().include("_id");

            Set<String> contentsIdFromRegionsAndTags = mongoTemplate.find(contentQuery, Content.class).stream()
                    .map(Content::getId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());

            log.info("contentsIdFromRegionsAndTags {}", contentsIdFromRegionsAndTags);

            // Query sản phẩm theo locationId
            Page<Product> productPage = productRepository.findByLocationId(contentsIdFromRegionsAndTags, productTypeCodes, productIds, pageable);
            if (productPage.isEmpty()) {
                Page<Product> randomTrendProducts = productRepository.findRandomTrendProducts(pageable);
                return randomTrendProducts.map(productServiceImpl::mapToProductCardView);
            }
            return productPage.map(productServiceImpl::mapToProductCardView);

        } catch (Exception e) {
            log.error("Error in getProductCategory: {}", e.getMessage(), e);
            throw new NVException(ErrorCode.ERROR_GET_PRODUCT_CATEGORY);
        }
    }




}
