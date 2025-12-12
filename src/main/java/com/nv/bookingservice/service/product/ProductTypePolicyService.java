package com.nv.bookingservice.service.product;

import com.nv.bookingservice.api.view.product.ProductTypePolicyView;

import java.util.List;

public interface ProductTypePolicyService {

    List<ProductTypePolicyView> getProductTypePolicies(Long id);
}
