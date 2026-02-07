package com.nv.bookingservice.service;

import com.nv.bookingservice.model.product.Product;
import com.nv.bookingservice.model.product.ProductPackageProgram;
import jakarta.servlet.http.HttpServletRequest;

public interface NotificationService {
    void sendNotification(Product product, ProductPackageProgram program, HttpServletRequest request, String typeMail, String info);
    void sendNotificationUpdateUIPayment(Long userId, String orderCode);
}
