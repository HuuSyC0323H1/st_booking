package com.nv.bookingservice.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nv.bookingservice.api.forms.CheckoutCartForm;
import com.nv.bookingservice.api.forms.ticket.CreateBookingForm;
import com.nv.bookingservice.api.forms.CreatePaymentForm;
import com.nv.bookingservice.api.forms.DeleteCartTicketItemForm;
import com.nv.bookingservice.api.view.ticket.CreateBookingView;
import com.nv.bookingservice.api.view.PaymentCartView;
import com.nv.bookingservice.infrastructure.constants.PaymentStatus;
import com.nv.bookingservice.infrastructure.object.JwtUser;
import com.nv.bookingservice.infrastructure.proxy.PaymentProxy;
import com.nv.bookingservice.infrastructure.vntrip.constants.BookingType;
import com.nv.bookingservice.model.document.Cart;
import com.nv.bookingservice.model.document.PaymentLog;
import com.nv.bookingservice.repositories.PaymentLogRepository;
import com.nv.bookingservice.service.CartService;
import com.nv.bookingservice.service.CheckoutService;
import com.nv.bookingservice.service.JwtUserService;
import com.nv.bookingservice.service.TicketBookingService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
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
    private final PaymentProxy paymentProxy;
    private final PaymentLogRepository paymentLogRepository;
    private final JwtUserService jwtUserService;
    private final CartService cartService;

    @Override
    public PaymentCartView checkoutCart(CheckoutCartForm form, HttpServletRequest request) {
        JwtUser user = jwtUserService.getUser();
        PaymentCartView paymentCartView = new PaymentCartView();
        PaymentLog paymentLog = new PaymentLog();
        List<String> orderCodes = new ArrayList<>();

        String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        String group = "G" + timestamp + "_" + random;

        double totalAmount = 0.0;
        List<DeleteCartTicketItemForm> ticketItemsDelete = new ArrayList<>();

        for (Cart.Item item : form.getItems()) {
            CreateBookingForm bookingForm = new CreateBookingForm();
            if (item.getType().equals(BookingType.TICKET.getValue())) {
                Map<String, Object> data = item.getMoreInfo();

                bookingForm.setBookingName(data.get("siteName").toString());
                bookingForm.setCheckInDate(data.get("checkInDate").toString());
                bookingForm.setSiteId(Integer.parseInt(data.get("siteId").toString()));

                List<CreateBookingForm.Ticket> tickets = mapper.convertValue(
                        data.get("tickets"),
                        new TypeReference<>() {
                        }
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
                totalAmount += item.getPrice();
            }
            if (BookingType.PRODUCT.getValue().equals(item.getType())) {
                Map<String, Object> data = item.getMoreInfo();
                bookingForm.setCheckInDate(data.get("checkInDate").toString());
                List<CreateBookingForm.Order> orders = mapper.convertValue(data.get("orders"), new TypeReference<>() {});
                bookingForm.setOrders(orders);

                DeleteCartTicketItemForm deleteCartTicketItemForm = new DeleteCartTicketItemForm();
                deleteCartTicketItemForm.setItemId(item.getItemId());
                ticketItemsDelete.add(deleteCartTicketItemForm);

                if (!CollectionUtils.isEmpty(item.getCoupons())) {
                    List<CreateBookingForm.Coupon> couponList = item.getCoupons().stream()
                            .map(coupon -> modelMapper.map(coupon, CreateBookingForm.Coupon.class))
                            .toList();
                    bookingForm.setCoupons(couponList);
                }
                totalAmount = orders.stream()
                        .flatMap(order -> order.getTickets().stream())
                        .toList()
                        .stream()
                        .mapToDouble(t -> t.getPrice() * t.getQuantity())
                        .sum();
            }
            bookingForm.setCustomer(form.getCustomer());
            bookingForm.setInvoice(form.getInvoice());
            bookingForm.setRequestInvoice(form.getRequestInvoice());
            bookingForm.setChannel(form.getChannel());
            bookingForm.setTotalAmount(item.getPrice());
            bookingForm.setPaymentAmount(item.getPrice());
            bookingForm.setNote(form.getNote());
            bookingForm.setCurrency(form.getCurrency());
            bookingForm.setPaymentGatewayCode(form.getPaymentGatewayCode());
            bookingForm.setPaymentMethod(form.getPaymentMethod());
            bookingForm.setGroup(group);
            CreateBookingView createBookingView = ticketBookingService.createBooking(bookingForm, true, request);
            orderCodes.add(createBookingView.getOrderCode());
        }
        form.setPaymentAmount(totalAmount);
        form.setTotalAmount(totalAmount);

        String orderCode = "CART_" + timestamp + "_" + random;
        paymentLog.setOrders(orderCodes);
        paymentLog.setStatus(PaymentStatus.PENDING.getValue());
        paymentLog.setUserId(user.getId());
        paymentLog.setTotalPrice(totalAmount);
        paymentLog.setOrderCode(orderCode);
        paymentLogRepository.save(paymentLog);

        paymentCartView.setPaymentData(createPaymentInfo(form, orderCode, user.getId(), user.getUsername()));

        if (paymentLog.getOrders() != null && paymentLog.getOrders().size() < 2) {
            paymentCartView.setOrderCode(paymentLog.getOrders().getFirst());
        } else {
            paymentCartView.setOrderCode(orderCode);
        }

        cartService.deleteTicketItem(ticketItemsDelete);

        return paymentCartView;
    }

    private String createPaymentInfo(CheckoutCartForm form, String orderCode, Long userId,
                                     String username) {
        CreatePaymentForm createPaymentForm = new CreatePaymentForm();
        createPaymentForm.setUsername(username);
        createPaymentForm.setUserId(userId);
        if (form.getPaymentGatewayCode().equals("VNP")) {
            createPaymentForm.setPaymentGWCode("VNPV2");
        }
        createPaymentForm.setPaymentMethodCode(form.getPaymentMethod());
        createPaymentForm.setOrderType("TICKET");
        createPaymentForm.setEmail(form.getCustomer().getEmail());
        createPaymentForm.setAmount(form.getPaymentAmount().longValue());
        createPaymentForm.setDiscount(0L);
        createPaymentForm.setMobile(form.getCustomer().getPhone());
        createPaymentForm.setFullname(form.getCustomer().getName());
        createPaymentForm.setLangCode(form.getLang() == null ? "vi" : form.getLang());
        createPaymentForm.setOrderInfo("Đơn hàng " + orderCode);
        createPaymentForm.setOrderCode(orderCode);
        createPaymentForm.setChannel(form.getChannel());

        return paymentProxy.createPayment(createPaymentForm);
    }

    @Override
    public PaymentCartView paymentCarts(String cartId, CheckoutCartForm form, HttpServletRequest httpRequest) {
        PaymentCartView paymentCartView = new PaymentCartView();
        Map<String, List<Cart.Item>> groupedItems =
                form.getItems().stream()
                        .collect(Collectors.groupingBy(item -> {
                            Map<String, Object> moreInfo = item.getMoreInfo();

                            String checkinDate = moreInfo != null
                                    ? String.valueOf(moreInfo.get("checkinDate"))
                                    : "";

                            String productId = moreInfo != null
                                    ? String.valueOf(moreInfo.get("productId"))
                                    : "";

                            return productId + "_" + checkinDate;
                        }));

        return null;
    }
}
