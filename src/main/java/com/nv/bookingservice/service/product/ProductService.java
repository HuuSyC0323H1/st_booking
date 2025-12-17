package com.nv.bookingservice.service.product;

import com.nv.bookingservice.api.forms.product.ApproveForm;
import com.nv.bookingservice.api.forms.product.ProductForm;
import com.nv.bookingservice.api.forms.product.UpdateProductForm;
import com.nv.bookingservice.api.view.product.DetailProductViewApp;
import com.nv.bookingservice.api.view.product.DetailProductViewTool;
import com.nv.bookingservice.api.view.product.ProductCardView;
import com.nv.bookingservice.api.view.product.ProductListViewTool;
import com.nv.bookingservice.model.product.Product;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

@SuppressWarnings({"java:S107"})
public interface ProductService {

    Product createProduct(ProductForm request);

    DetailProductViewTool getDetailProductTool(Long id);

    Product updateProduct(Long id, UpdateProductForm request);

    Page<ProductListViewTool> searchProductTool(
            String keyword,
            String createdAt,
            Integer status,
            Pageable pageable
    );

    Page<ProductCardView> getPageProduct(String keyword, Long minPrice, Long maxPrice, Integer durationHours, String languageGuide, Double rate, String locationId, List<String> amenities, Integer filterSort, Boolean isFavorite, String langCode, Pageable pageable);

    DetailProductViewApp getDetailProduct(Long id, String langCode);

    Boolean approveProduct(@Valid ApproveForm request);
}
