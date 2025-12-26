package com.nv.bookingservice.api.controllers.api.product.app;

import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.service.product.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
@RequestMapping(value = "/api/v1/booking/product")
@Tag(name = "Danh sách API về các dịch vụ trên app Sentrip")
public class AppProductController {

    @Resource
    private ProductService productService;

    @GetMapping("/suggest")
    @Operation(summary = "API danh sách đề xuất dịch vụ")
    @ApiResponse(
            responseCode = "200",
            description = "Lấy danh sách đề xuất dịch vụ",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)
    )
    public ResponseObject pageTabProductSuggest(@Parameter(description = "Ngôn ngữ hệ thống sử dụng", example = "vi") @RequestParam(value = "langCode", defaultValue = "vi") String langCode,
                                                @RequestParam(value = "latitude", required = false) Double latitude,
                                                @RequestParam(value = "longitude", required = false) Double longitude,
                                      Pageable pageable, HttpServletRequest request) {
        String langCodeVariable = "vi";
        if (Boolean.TRUE.equals(StringUtils.isBlank(langCode))) langCode = langCodeVariable;
        return new ResponseObject(productService.pageTabProductSuggest(latitude, longitude, langCode, pageable, request));
    }
}
