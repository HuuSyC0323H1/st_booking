package com.nv.bookingservice.api.controllers.api.product.web;

import com.nv.bookingservice.api.forms.product.MonthPriceForm;
import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.service.product.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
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
    @Operation(
            summary = "API danh sách các dịch vụ có tìm kiếm và filter theo value",
            description = "API danh sách các dịch vụ có tìm kiếm và filter theo value"
    )
    public ResponseObject pageProduct(@Parameter(description = "Nội dung tìm kiếm tên dịch vụ hoặc địa điểm của dịch vụ", example = "Du lịch Nha Trang")
                                          @RequestParam(value = "keyword", required = false) String keyword,
                                      @Parameter(description = "Loại dịch vụ", example = "[TICKET,SPA]")
                                      @RequestParam(value = "productType", required = false) List<String> productType,
                                      @Parameter(description = "Lọc dịch vụ theo giá tối thiểu (VNĐ)", example = "0")
                                          @RequestParam(value = "minPrice", required = false) Long minPrice,
                                      @Parameter(description = "Lọc dịch vụ theo giá tối đa (VNĐ)", example = "5000000")
                                          @RequestParam(value = "maxPrice", required = false) Long maxPrice,
                                      @Parameter(description = "Lọc dịch vụ theo hạng đánh giá (1: 1 sao, 2: 2 sao, 3: 3 sao, 4: 4 sao, 5: 5 sao)", example = "[1,2]")
                                          @RequestParam(value = "rate", required = false) List<Double> rate,
                                      @Parameter(description = "Lọc dịch vụ địa điểm", example = "Hà Nội")
                                          @RequestParam(value = "locationName", required = false) String locationName,
                                      @Parameter(description = "Sắp xếp dịch vụ (1: dược ưu chuộng, 2: giá thấp nhất trước, 3: xếp hạng cao nhất trước)", example = "1")
                                          @RequestParam(value = "filterSort", required = false) Integer filterSort,
                                      @Parameter(description = "Lấy danh sách có thể yêu thích", example = "true")
                                          @RequestParam(value = "isFavorite", defaultValue = "false") Boolean isFavorite,
                                      @Parameter(description = "Ngôn ngữ hệ thống sử dụng", example = "vi")
                                          @RequestParam(value = "langCode", defaultValue = "vi") String langCode,
                                      Pageable pageable, HttpServletRequest request) {
        String langCodeVariable = "vi";
        if (StringUtils.isBlank(langCode)) langCode = langCodeVariable;
        return new ResponseObject(productService.getPageProduct(keyword, productType, minPrice, maxPrice, rate,
                locationName, filterSort, isFavorite, langCode, pageable, request));
    }

    @GetMapping("/detail")
    @Operation(
            summary = "API thông tin chi tiết dịch vụ",
            description = "API thông tin chi tiết dịch vụ"
    )
    public ResponseObject getDetailProduct(@Parameter(description = "Id của dịch vụ", example = "1") @RequestParam(value = "id") Long id,
                                           @RequestParam(value = "langCode", defaultValue = "vi") String langCode,
                                           HttpServletRequest header, @RequestParam(value = "city", required = false) Integer cityId, @RequestParam(value = "ward", required = false) Integer wardId) {
        String langCodeVariable = "vi";
        if (StringUtils.isBlank(langCode)) langCode = langCodeVariable;
        return new ResponseObject(productService.getDetailProduct(id, langCode, header, cityId, wardId));
    }

    @GetMapping("/home/inspiration")
    @Operation(
            summary = "API danh sách các dịch vụ tại các điểm theo địa điểm",
            description = "API danh sách các dịch vụ tại các điểm theo địa điểm"
    )
    public ResponseObject getInspirationPlaces(@RequestParam(value = "address", required = false) String address, HttpServletRequest request){
        Pageable pageable = PageRequest.of(0, 12);
        return new ResponseObject(productService.getInspirationPlaces(address, pageable, request));
    }

    @GetMapping("/home/top10")
    @Operation(
            summary = "API danh sách top 10 trải nghiệm hot nhất",
            description = "API danh sách top 10 trải nghiệm hot nhất"
    )
    public ResponseObject getTopExperience(Pageable pageable, HttpServletRequest request) {
        pageable = PageRequest.of(0, 10);
        return new ResponseObject(productService.getTopExperience(pageable, request));
    }

    @GetMapping("/home/get-view-history")
    public ResponseObject getNearViewHome(HttpServletRequest header) {
        Pageable pageable = PageRequest.of(0, 10);
        return new ResponseObject(productService.getHistoryProduct(header, pageable));
    }

    @GetMapping("/home/get-view-history-search")
    @Operation(
            summary = "API danh sách gợi ý lịch sử tìm kiếm điểm đến",
            description = "API danh sách gợi ý lịch sử tìm kiếm điểm đến"
    )
    public ResponseObject getHistorySearch(HttpServletRequest header){
        return new ResponseObject(productService.getHistorySearch(header));
    }
    @PostMapping("/delete-search-history")
    @Operation(summary = "Xoá lịch sử tìm kiếm của người dùng")
    public ResponseObject deleteSearchHistory(
            @RequestParam(value = "id", required = false) Long id,
            HttpServletRequest request
    ) {
        productService.deleteSearchHistory(id, request);
        return new ResponseObject(true);
    }

    @GetMapping("/detail/package-info")
    @Operation(
            summary = "API danh sách gói dịch vụ theo ngày và giờ",
            description = "API danh sách gói dịch vụ theo ngày và giờ"
    )
    public ResponseObject getPackageInfo(@Parameter(description = "Id của dịch vụ", example = "1") @RequestParam(value = "id") Long id,
                                         @Parameter(description = "Ngày tìm kiếm gói dịch vụ", example = "23-12-2025") @RequestParam("date") @DateTimeFormat(pattern = "dd-MM-yyyy") LocalDate date,
                                         HttpServletRequest header){
        return new ResponseObject(productService.getPackageInfo(id, date, header));
    }

    @GetMapping("/attractions-top")
    @Operation(
            summary = "API danh sách gói dịch vụ theo ngày và giờ",
            description = "API danh sách gói dịch vụ theo ngày và giờ"
    )
    public ResponseObject getPageAttractionsTop(@Parameter(description = "Id của dịch vụ đang xem", example = "1") @RequestParam(value = "id") Long id,
                                                @Parameter(description = "Lọc dịch vụ địa điểm", example = "Hà Nội")
                                                @RequestParam(value = "locationName", required = false) String locationName,
                                                @RequestParam(value = "langCode", required = false, defaultValue = "vi") String langCode,
                                                HttpServletRequest header){
        return new ResponseObject(productService.getPageAttractionsTop(id, locationName, langCode, header));
    }

    @PostMapping("/month-price")
    @Operation(
            summary = "API giá vé gói dịch vụ theo tháng",
            description = "API giá vé gói dịch vụ theo tháng"
    )
    public ResponseObject getMonthPriceProduct(@RequestBody MonthPriceForm monthPriceForm, HttpServletRequest header){
        return new ResponseObject(productService.getMonthPriceProduct(monthPriceForm, header));
    }

    @GetMapping("/favorites-list")
    @Operation(
            summary = "API danh sách dịch vụ được yêu thích theo user",
            description = "API danh sách dịch vụ được yêu thích theo user"
    )
    public ResponseObject getFavoritesList(Pageable pageable, HttpServletRequest request){
        return new ResponseObject(productService.getFavoritesList(pageable, request));
    }

    @GetMapping("/unrated-product")
    @Operation(
            summary = "API danh sách dịch vụ chưa đánh giá",
            description = "API danh sách dịch vụ chưa đánh giá"
    )
    public ResponseObject getUnratedProduct(Pageable pageable, HttpServletRequest request){
        return new ResponseObject(productService.getUnratedProduct(request,pageable));
    }

    @GetMapping("/rated-product")
    @Operation(
            summary = "API danh sách dịch vụ đã đánh giá",
            description = "API danh sách dịch vụ đã đánh giá"
    )
    public ResponseObject getRatedProduct(Pageable pageable, HttpServletRequest request){
        return new ResponseObject(productService.getRatedProduct(request,pageable));
    }
}
