package com.nv.bookingservice.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nv.bookingservice.api.forms.CheckoutCartForm;
import com.nv.bookingservice.api.forms.ticket.CreateBookingForm;
import com.nv.bookingservice.api.forms.DeleteCartTicketItemForm;
import com.nv.bookingservice.api.view.ticket.CreateBookingView;
import com.nv.bookingservice.api.view.PaymentCartView;
import com.nv.bookingservice.infrastructure.constants.Constant;
import com.nv.bookingservice.infrastructure.constants.ErrorCode;
import com.nv.bookingservice.infrastructure.constants.PaymentStatus;
import com.nv.bookingservice.infrastructure.exception.NVException;
import com.nv.bookingservice.infrastructure.object.JwtUser;
import com.nv.bookingservice.infrastructure.vntrip.constants.BookingType;
import com.nv.bookingservice.model.document.Cart;
import com.nv.bookingservice.model.document.PaymentLog;
import com.nv.bookingservice.repositories.PaymentLogRepository;
import com.nv.bookingservice.service.*;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author Tieppv
 * @date 11/1/2025 - 9:23 AM
 * Description:
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class CheckoutServiceImpl implements CheckoutService {
    private final TicketBookingService ticketBookingService;
    private final ObjectMapper mapper;
    private final ModelMapper modelMapper;
    private final PaymentService paymentService;
    private final PaymentLogRepository paymentLogRepository;
    private final JwtUserService jwtUserService;
    private final CartService cartService;

    @Override
    public PaymentCartView checkoutCart(CheckoutCartForm form, HttpServletRequest request) {
        if (Boolean.FALSE.equals(form.getIsConfirm())) {
            throw new NVException(ErrorCode.IS_CONFIRM_REQUIRED);
        }
        JwtUser user = jwtUserService.getUser();
        PaymentCartView paymentCartView = new PaymentCartView();
        PaymentLog paymentLog = new PaymentLog();
        List<String> orderCodes = new ArrayList<>();

        String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        String group = "G" + timestamp + "_" + random;

        BigDecimal totalAmount = BigDecimal.ZERO;
        List<DeleteCartTicketItemForm> ticketItemsDelete = new ArrayList<>();

        Map<Key, List<Cart.Item>> result = findItemsDifferentPackageSameSlot(form.getItems());
        boolean isCoupon = false;
        for (Map.Entry<Key, List<Cart.Item>> entry : result.entrySet()) {
            CreateBookingForm bookingForm = new CreateBookingForm();
            List<CreateBookingForm.Order> orders = new ArrayList<>();
            List<CreateBookingForm.Coupon> coupons = new ArrayList<>();
            BigDecimal amount = BigDecimal.ZERO;
            for (Cart.Item item : entry.getValue()) {
                amount = amount.add(processOrderInForm(item, bookingForm, orders, coupons, ticketItemsDelete));
            }

            bookingForm.setOrders(orders);
            bookingForm.setCoupons(coupons);
            bookingForm.setCheckInDate(entry.getKey().checkInDate);
            bookingForm.setCustomer(form.getCustomer());
            bookingForm.setInvoice(form.getInvoice());
            bookingForm.setRequestInvoice(form.getRequestInvoice());
            bookingForm.setChannel(form.getChannel());
            bookingForm.setNote(form.getNote());
            bookingForm.setCurrency(form.getCurrency());
            bookingForm.setPaymentGatewayCode(form.getPaymentGatewayCode());
            bookingForm.setPaymentMethod(form.getPaymentMethod());
            bookingForm.setGroup(group);
            bookingForm.setType(BookingType.PRODUCT.getValue());
            bookingForm.setTotalAmount(amount);

            if (!coupons.isEmpty()) {
                for (CreateBookingForm.Coupon coupon : coupons) {
                    isCoupon = true;
                    BigDecimal discount = getBigDecimal(coupon, amount);
                    amount = amount.subtract(discount);
                }
                totalAmount = totalAmount.add(amount);
            }
            bookingForm.setPaymentAmount(amount);
            CreateBookingView createBookingView = ticketBookingService.createBooking(bookingForm, true, request);
            orderCodes.add(createBookingView.getOrderCode());
        }
        if (Boolean.TRUE.equals(isCoupon)) {
            form.setPaymentAmount(totalAmount);
            form.setTotalAmount(totalAmount);
        }

        String orderCode = "CART_" + timestamp + "_" + random;
        paymentLog.setOrders(orderCodes);
        paymentLog.setStatus(PaymentStatus.PENDING.getValue());
        paymentLog.setUserId(user.getId());
        paymentLog.setTotalPrice(totalAmount);
        paymentLog.setOrderCode(orderCode);
        paymentLogRepository.save(paymentLog);

        paymentCartView.setPaymentData(paymentService.createPaymentInfo(form, orderCodes.getFirst(), user.getId(), user.getUsername(), true));
        paymentCartView.setOrderCode(orderCode);
        paymentCartView.setOrders(orderCodes);
        cartService.deleteTicketItem(ticketItemsDelete);

        return paymentCartView;
    }

    private BigDecimal getBigDecimal(CreateBookingForm.Coupon coupon, BigDecimal currentAmount) {
        if (coupon == null || currentAmount == null) {
            return BigDecimal.ZERO;
        }

        BigDecimal discount = BigDecimal.ZERO;

        BigDecimal min = coupon.getMinimumVoucherConditions() != null
                ? coupon.getMinimumVoucherConditions()
                : BigDecimal.ZERO;

        BigDecimal max = coupon.getMaximumVoucherConditions();

        boolean isValidMin = currentAmount.compareTo(min) >= 0;
        boolean isValidMax = (max == null || max.compareTo(BigDecimal.ZERO) == 0)
                || currentAmount.compareTo(max) <= 0;

        boolean isValidRange = isValidMin && isValidMax;

        if ("DISCOUNT_AMOUNT".equals(coupon.getType())) {
            if (isValidRange) {
                discount = coupon.getDiscount();
            }
        } else {
            if (isValidRange) {
                discount = currentAmount
                        .multiply(coupon.getDiscount())
                        .divide(BigDecimal.valueOf(100));
            }
        }
        if (discount.compareTo(currentAmount) > 0) {
            discount = currentAmount;
        }
        return discount;
    }

    private BigDecimal processOrderInForm(Cart.Item item, CreateBookingForm bookingForm, List<CreateBookingForm.Order> orders, List<CreateBookingForm.Coupon> coupons,
                                       List<DeleteCartTicketItemForm> ticketItemsDelete) {
        BigDecimal totalAmount = BigDecimal.ZERO;
        if (item.getType().equals(BookingType.TICKET.getValue())) {
            bookingForm.setType(BookingType.TICKET.getValue());
            Map<String, Object> data = item.getMoreInfo();

            bookingForm.setBookingName(data.get("siteName").toString());
            bookingForm.setCheckInDate(data.get("checkInDate").toString());
            bookingForm.setSiteId(Integer.parseInt(data.get("siteId").toString()));

            List<CreateBookingForm.Ticket> tickets = mapper.convertValue(
                    data.get("tickets"),
                    new TypeReference<>() {}
            );
            bookingForm.setTickets(tickets);
            for (CreateBookingForm.Ticket ticket : tickets) {
                DeleteCartTicketItemForm deleteCartTicketItemForm = new DeleteCartTicketItemForm();
                deleteCartTicketItemForm.setServiceGroupId(ticket.getServiceGroupId());
                deleteCartTicketItemForm.setItemId(item.getItemId());
                ticketItemsDelete.add(deleteCartTicketItemForm);
            }
            if (!CollectionUtils.isEmpty(item.getCoupons())) {
                List<CreateBookingForm.Coupon> couponList = item.getCoupons().stream()
                        .map(coupon -> modelMapper.map(coupon, CreateBookingForm.Coupon.class))
                        .toList();
                bookingForm.setCoupons(couponList);
            }
            totalAmount = totalAmount.add(item.getPrice());
            bookingForm.setTotalAmount(item.getPrice());
            bookingForm.setPaymentAmount(item.getPrice());
        }
        if (BookingType.PRODUCT.getValue().equals(item.getType())) {
            Map<String, Object> data = item.getMoreInfo();

            CreateBookingForm.Order order = mapper.convertValue(data.get(Constant.KeyAvailable.ORDERS), CreateBookingForm.Order.class);
            order.setNote(item.getNote());
            orders.add(order);

            DeleteCartTicketItemForm deleteCartTicketItemForm = new DeleteCartTicketItemForm();
            deleteCartTicketItemForm.setItemId(item.getItemId());
            ticketItemsDelete.add(deleteCartTicketItemForm);

            if (!CollectionUtils.isEmpty(item.getCoupons())) {
                Set<CreateBookingForm.Coupon> couponList = item.getCoupons().stream()
                        .map(coupon -> modelMapper.map(coupon, CreateBookingForm.Coupon.class))
                        .collect(Collectors.toSet());
                coupons.addAll(couponList);
            }

            totalAmount = order.getTickets().stream()
                    .map(t -> t.getPrice().multiply(BigDecimal.valueOf(t.getQuantity())))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }
        return totalAmount;
    }

    public Map<Key, List<Cart.Item>> findItemsDifferentPackageSameSlot(List<Cart.Item> items) {

        return items.stream()
                .map(item -> new AbstractMap.SimpleEntry<>(buildKey(item), item))
                .filter(entry -> entry.getKey() != null)
                .collect(Collectors.groupingBy(
                        Map.Entry::getKey,
                        Collectors.mapping(Map.Entry::getValue, Collectors.toList())
                ));
    }

    private Key buildKey(Cart.Item item) {
        Map<String, Object> data = item.getMoreInfo();
        if (data == null) return null;
        CreateBookingForm.Order order = modelMapper.map(data.get(Constant.KeyAvailable.ORDERS), CreateBookingForm.Order.class);
        Long productId = order.getProductId();
        String checkInDate = order.getCheckInDate();
        String hour = order.getHour();

        if (productId == null || checkInDate == null || hour == null) {
            return null;
        }

        return new Key(productId, checkInDate, hour);
    }

    static class Key {
        private final Long productId;
        private final String checkInDate;
        private final String hour;

        public Key(Long productId, String checkInDate, String hour) {
            this.productId = productId;
            this.checkInDate = checkInDate;
            this.hour = hour;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Key key)) return false;
            return Objects.equals(productId, key.productId)
                    && Objects.equals(checkInDate, key.checkInDate)
                    && Objects.equals(hour, key.hour);
        }

        @Override
        public int hashCode() {
            return Objects.hash(productId, checkInDate, hour);
        }
    }
}
