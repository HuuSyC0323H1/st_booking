package com.nv.bookingservice.repositories.nosql;

import com.nv.bookingservice.api.view.PaymentTransactionView;

/**
 * @author Tieppv
 * @date 6/3/2025 - 5:05 PM
 * Description:
 */
public interface PaymentTransactionRepository {
    PaymentTransactionView getDetailPaymentTransaction(String token, String orderId);
}
