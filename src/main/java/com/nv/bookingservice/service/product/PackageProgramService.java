package com.nv.bookingservice.service.product;

import com.nv.bookingservice.api.forms.product.ApproveForm;
import com.nv.bookingservice.api.forms.product.ProductPackageProgramForm;
import jakarta.validation.Valid;

import java.util.List;

public interface PackageProgramService {
    Boolean approveProgram(@Valid ApproveForm request);

    Boolean approveUpdateProgram(@Valid List<ProductPackageProgramForm> request);
}
