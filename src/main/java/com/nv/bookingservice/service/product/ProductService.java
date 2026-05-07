package com.nv.bookingservice.service.product;

import com.nv.bookingservice.api.forms.product.ApproveForm;
import com.nv.bookingservice.api.forms.product.MonthPriceForm;
import com.nv.bookingservice.api.forms.product.ProductForm;
import com.nv.bookingservice.api.forms.product.UpdateProductForm;
import com.nv.bookingservice.api.view.product.*;
import com.nv.bookingservice.api.view.productPackage.PackageInfoInDetailProduct;
import com.nv.bookingservice.infrastructure.rabbitmq.message.UpdateRateMessage;
import com.nv.bookingservice.model.product.Product;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@SuppressWarnings({"java:S107"})
public interface ProductService {

    Product createProduct(ProductForm request, HttpServletRequest httpServletRequest);

    DetailProductViewTool getDetailProductTool(Long id);
    DetailProductViewTool getDetailInfoProduct(Long id);

    void hideAllProductByMerchant(String uuidAccount, Integer status);

    void syncHideProductElkByMerchant(String uuidAccount, boolean isShow);

    ProductView updateProduct(Long id, UpdateProductForm request, HttpServletRequest httpServletRequest);

    Map<String, Object> toggleHide(Long productId);

    Map<String, Object> toggleHidePackage(Long packageId);

    List<ListPackageView> getListPackageByProduct(Long productId);

    Page<ProductListViewTool> searchProductTool(
            String keyword,
            String dateStart,
            String dateEnd,
            List<Integer> status,
            List<String> code,
            String type,
            Pageable pageable
    );

    Page<ProductTypeView> listProductTypeByCreator(String type, Pageable pageable);

    Page<ProductListItemSelect> listProductItemSelect(HttpServletRequest header, String name, Long type, Pageable pageable);

    Page<ProductTypeView> listProductType(String type, Pageable pageable);

    void deleteProduct(Long id);

    ProductStatusCountView countProductStatus(String type);

    Page<ProductCardView> getPageProduct(String keyword, List<String> productType, Long minPrice, Long maxPrice, List<Double> rate, String locationName,
                                         Integer filterSort, Boolean isFavorite, String langCode, Pageable pageable, HttpServletRequest request);

    DetailProductViewApp getDetailProduct(Long id, String langCode, HttpServletRequest header,Integer cityId,Integer wardId);

    Boolean approveProduct(@Valid ApproveForm request);


    void updateInfoProduct(UpdateRateMessage message);

    List<ProductInspirationPlaces> getInspirationPlaces(String address, Pageable pageable, HttpServletRequest request);

    List<ProductInspirationPlaces> getTopExperience(Pageable pageable, HttpServletRequest request);

    List<ProductInspirationPlaces> getHistoryProduct(HttpServletRequest header, Pageable pageable);

    List<Map<String, Object>> getHistorySearch(HttpServletRequest header);

    void deleteSearchHistory(Long id, HttpServletRequest request);

    Page<ProductCardView> pageTabProductSuggest(Double latitude, Double longitude, String langCode, Pageable pageable, HttpServletRequest request);

    List<Map<String, Object>> findPriceLocation(@NotEmpty List<String> contentIds);

    PackageInfoInDetailProduct getPackageInfo(Long id, LocalDate date, HttpServletRequest header);

    Page<ProductCardView> getPageAttractionsTop(Long id, String locationName, String langCode, HttpServletRequest header);

    List<Map<String, Object>> getMonthPriceProduct(MonthPriceForm monthPriceForm, HttpServletRequest header);

    Page<ProductCard> getFavoritesList(Pageable pageable, HttpServletRequest request);

    Page<UnratedProductView> getUnratedProduct(HttpServletRequest request, Pageable pageable);

    Page<RatedProductView> getRatedProduct(HttpServletRequest request, Pageable pageable);

    void findUserViewProduct(Long productId);
}
