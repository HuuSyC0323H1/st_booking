package com.nv.bookingservice.api.controllers.sys.bank;

import com.nv.bookingservice.api.forms.product.ProductForm;
import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.service.BankService;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/sys/v1/booking/banks")
@Tag(name = "Danh sách API về ngân hàng")
public class BankController {

    @Resource
    private BankService bankService;


    @GetMapping("")
    public ResponseObject getAll(@Parameter(description = "Ngôn ngữ hệ thống sử dụng", example = "vi") @RequestParam(value = "langCode", defaultValue = "vi") String langCode,
                                 @Parameter(description = "Search ngân hàng", example = "Tin | ACB") @RequestParam(value = "keyword", required = false) String keyword,
                                 Pageable pageable, HttpServletRequest request) {
        return new ResponseObject(bankService.getAll(keyword, langCode, pageable, request));
    }


}
