package com.nv.bookingservice.api.controllers.api.product;

import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.service.product.FaqConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/v1/booking/product")
@AllArgsConstructor
@Tag(name = "")
public class FaqConfigController {

    @Resource
    private FaqConfigService faqConfigService;

    @GetMapping("/faq-active")
    @Operation(
            summary = "API danh sách các câu hỏi - câu trả lời đã cấu hình",
            description = "API danh sách các câu hỏi - câu trả lời đã cấu hình"
    )
    public ResponseObject getFagActive(@RequestParam(value = "langCode", defaultValue = "vi") String langCode, HttpServletRequest header) {
        String langCodeVariable = "vi";
        if (Boolean.TRUE.equals(StringUtils.isBlank(langCode))) langCode = langCodeVariable;
        return new ResponseObject(faqConfigService.getFagActive(langCode, header));
    }
}
