package com.nv.bookingservice.service;


import com.nv.bookingservice.api.forms.CheckoutCartForm;
import com.nv.bookingservice.api.view.PaymentCartView;
import jakarta.servlet.http.HttpServletRequest;

/**
 * @author Tieppv
 * @date 11/1/2025 - 9:23 AM
 * Description:
 */
public interface CheckoutService {
    PaymentCartView checkoutCart(CheckoutCartForm form, HttpServletRequest request);
    PaymentCartView paymentCarts(String cartId, CheckoutCartForm checkoutCartForm, HttpServletRequest httpRequest);
}
