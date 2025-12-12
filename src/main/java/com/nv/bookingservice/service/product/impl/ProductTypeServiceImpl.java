package com.nv.bookingservice.service.product.impl;

import com.nv.bookingservice.model.product.ProductType;
import com.nv.bookingservice.repositories.product.ProductTypeRepository;
import com.nv.bookingservice.service.product.ProductTypeService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductTypeServiceImpl implements ProductTypeService {

    @Resource
    private ProductTypeRepository productTypeRepository;

    @Override
    public List<ProductType> getProductTypes() {
        return productTypeRepository.findAll();
    }
}
