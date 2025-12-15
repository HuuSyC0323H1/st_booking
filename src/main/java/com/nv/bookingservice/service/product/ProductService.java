package com.nv.bookingservice.service.product;

import com.nv.bookingservice.api.forms.product.ProductForm;
import com.nv.bookingservice.api.view.product.ProductCardView;
import com.nv.bookingservice.model.product.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ProductService {

    Product createProduct(ProductForm request);

    Page<ProductCardView> getPageProduct(String keyword, Long minPrice, Long maxPrice, Integer durationHours, String languageGuide, Double rate, String locationId, List<String> amenities, Integer filterSort, String langCode, Pageable pageable);
}
