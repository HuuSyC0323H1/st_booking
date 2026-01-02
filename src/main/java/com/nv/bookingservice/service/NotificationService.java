package com.nv.bookingservice.service;

import com.nv.bookingservice.model.product.Product;
import com.nv.bookingservice.model.product.ProductPackageProgram;
import jakarta.servlet.http.HttpServletRequest;

public interface NotificationService {
    void sendNotificationAndMail(Product product, ProductPackageProgram program, HttpServletRequest request, String typeMail);
}
