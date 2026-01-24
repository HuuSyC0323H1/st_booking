package com.nv.bookingservice.api.controllers.sys.product;

import com.nv.bookingservice.api.forms.product.ObjectEntityForm;
import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.service.object.ObjectEntityService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/sys/v1/booking/product/object")
@Tag(name = "Danh sách API cấu hình địa điểm")
public class ObjectController {

    @Resource
    private ObjectEntityService objectEntityService;

    @GetMapping
    public ResponseObject getListObjectEntity(
            @PageableDefault(page = 0, size = 999, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable
    ) {
        return new ResponseObject(objectEntityService.findAllObjectEntities(pageable));
    }

    @PostMapping("/create")
    public ResponseObject createObject(@Valid @RequestBody ObjectEntityForm form) {
        return new ResponseObject(objectEntityService.create(form));
    }
}
