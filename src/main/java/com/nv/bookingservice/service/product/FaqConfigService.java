package com.nv.bookingservice.service.product;

import com.nv.bookingservice.api.view.product.FaqConfigActiveView;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

public interface FaqConfigService {
    List<FaqConfigActiveView> getFagActive(String langCode, HttpServletRequest header);
}
