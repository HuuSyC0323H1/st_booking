package com.nv.bookingservice.service.product.impl;

import com.nv.bookingservice.api.view.product.ProductTypePolicyView;
import com.nv.bookingservice.model.product.ProductTypePolicy;
import com.nv.bookingservice.repositories.product.ProductTypePolicyRepository;
import com.nv.bookingservice.service.product.ProductTypePolicyService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductTypePolicyServiceImpl implements ProductTypePolicyService {

    @Resource
    private ProductTypePolicyRepository policyRepository;

    @Override
    public List<ProductTypePolicyView> getProductTypePolicies(Long id) {
        return policyRepository.getProductTypePoliciesByProductTypeIdOrderByOrderAsc(id)
                .stream()
                .map(p -> ProductTypePolicyView.builder()
                        .id(p.getId())
                        .productTypeId(p.getProductTypeId())
                        .name(p.getName())
                        .isRequire(p.getIsRequire())
                        .build())
                .toList();
    }
}
