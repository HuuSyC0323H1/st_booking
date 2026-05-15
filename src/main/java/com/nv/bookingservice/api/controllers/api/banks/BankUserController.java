package com.nv.bookingservice.api.controllers.api.banks;

import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.service.BankService;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/v1/booking/banks")
@Tag(name = "Danh sách API về ngân hàng")
public class BankUserController {
    @Resource
    private BankService bankService;

    @GetMapping("")
    public ResponseObject getAllBankUser(@Parameter(description = "Ngôn ngữ hệ thống sử dụng", example = "vi") @RequestParam(value = "langCode", defaultValue = "vi") String langCode,
                                 @Parameter(description = "Search ngân hàng", example = "Tin | ACB") @RequestParam(value = "keyword", required = false) String keyword,
                                 Pageable pageable, HttpServletRequest request) {
        return new ResponseObject(bankService.getAll(keyword, langCode, pageable, request));
    }
}
