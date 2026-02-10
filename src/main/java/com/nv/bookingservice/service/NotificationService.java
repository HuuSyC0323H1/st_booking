package com.nv.bookingservice.service;

import com.nv.bookingservice.api.forms.NotificationForm;
import com.nv.bookingservice.model.product.Product;
import com.nv.bookingservice.model.product.ProductPackageProgram;
import jakarta.servlet.http.HttpServletRequest;

public interface NotificationService {
    void sendInternalNotification(Product product, ProductPackageProgram program, HttpServletRequest request, String typeMail, String info);
    void sendExternalNotification(NotificationForm notificationForm);
}
