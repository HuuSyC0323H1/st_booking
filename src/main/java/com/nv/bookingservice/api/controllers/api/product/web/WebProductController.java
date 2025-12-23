package com.nv.bookingservice.api.controllers.api.product.web;

import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.service.product.ProductService;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author Synh
 * @date 12/12/2025 - 8:28 AM
 * Description: Api for Product
 */
@RestController
@AllArgsConstructor
@RequestMapping(value = "/api/v1/booking/product")
@Tag(name = "Danh sách API về các dịch vụ")
public class WebProductController {

    @Resource
    private ProductService productService;

    @GetMapping("/search")
    public ResponseObject pageProduct(@Parameter(description = "Nội dung tìm kiếm tên dịch vụ hoặc địa điểm của dịch vụ", example = "Du lịch Nha Trang")
                                          @RequestParam(value = "keyword", required = false) String keyword,
                                      @Parameter(description = "Lọc dịch vụ theo giá tối thiểu (VNĐ)", example = "0")
                                          @RequestParam(value = "minPrice", required = false) Long minPrice,
                                      @Parameter(description = "Lọc dịch vụ theo giá tối đa (VNĐ)", example = "5000000")
                                          @RequestParam(value = "maxPrice", required = false) Long maxPrice,
                                      @Parameter(description = "Lọc dịch vụ theo thời lượng (giờ)", example = "4")
                                          @RequestParam(value = "durationHours", required = false) Integer durationHours,
                                      @Parameter(description = "Lọc dịch vụ theo ngôn ngữ hướng dẫn", example = "vi")
                                          @RequestParam(value = "languageGuide", required = false) String languageGuide,
                                      @Parameter(description = "Lọc dịch vụ theo hạng đánh giá (1: 1 sao, 2: 2 sao, 3: 3 sao, 4: 4 sao, 5: 5 sao)", example = "1")
                                          @RequestParam(value = "rate", required = false) Double rate,
                                      @Parameter(description = "Lọc dịch vụ địa điểm", example = "14fdsf345")
                                          @RequestParam(value = "locationId", required = false) String locationId,
                                      @Parameter(description = "Lọc dịch vụ tiện ích", example = "ăn ngon | trà sữa | bán tráng | món huê")
                                          @RequestParam(value = "amenities", required = false) List<String> amenities,
                                      @Parameter(description = "Sắp xếp dịch vụ (1: dược ưu chuộng, 2: giá thấp nhất trước, 3: xếp hạng cao nhất trước)", example = "1")
                                          @RequestParam(value = "filterSort", required = false) Integer filterSort,
                                      @Parameter(description = "Lấy danh sách có thể yêu thích", example = "true")
                                          @RequestParam(value = "isFavorite", defaultValue = "false") Boolean isFavorite,
                                      @Parameter(description = "Ngôn ngữ hệ thống sử dụng", example = "vi")
                                          @RequestParam(value = "langCode", defaultValue = "vi") String langCode,
                                      Pageable pageable, HttpServletRequest request) {
        String langCodeVariable = "vi";
        if (Boolean.TRUE.equals(StringUtils.isBlank(langCode))) langCode = langCodeVariable;
        return new ResponseObject(productService.getPageProduct(keyword, minPrice, maxPrice, durationHours, languageGuide, rate,
                locationId, amenities, filterSort, isFavorite, langCode, pageable, request));
    }

    @GetMapping("/detail")
    public ResponseObject pageProduct(@Parameter(description = "Id của dịch vụ", example = "1") @RequestParam(value = "id") Long id,
                                      @RequestParam(value = "langCode", defaultValue = "vi") String langCode,
                                      HttpServletRequest header) {
        String langCodeVariable = "vi";
        if (Boolean.TRUE.equals(StringUtils.isBlank(langCode))) langCode = langCodeVariable;
        return new ResponseObject(productService.getDetailProduct(id, langCode, header));
    }

    @GetMapping("/home/inspire")
    public ResponseObject getInspirationPlaces(@RequestParam(value = "locationId",required = false) String locationId,
                                               @RequestParam(value = "address", required = false) String address,
                                               @RequestParam(value = "isSmall") Boolean isSmall,
                                               Pageable pageable){
        return new ResponseObject(productService.getInpireationPlaces(locationId, address, isSmall, pageable));
    }

    @GetMapping("/home/top10")
    public ResponseObject getTopExperience(Pageable pageable){
        return new ResponseObject(productService.getTopExperience(pageable));
    }

    @GetMapping("/home/get-view-history")
    public ResponseObject getNearViewHome(@RequestParam(value = "userId") Long id,
                                          HttpServletRequest header,
                                          Pageable pageable){
        return new ResponseObject(productService.getHistoryProduct(id,header, pageable));
    }

    @GetMapping("/home/get-view-history-search")
    public ResponseObject getHistorySearch(HttpServletRequest header){
        return new ResponseObject(productService.getHistorySearch(header));
    }
}
