package com.nv.bookingservice.service.product;

import com.nv.bookingservice.api.forms.product.ApproveForm;
import com.nv.bookingservice.api.forms.product.ProgramAdminApproveForm;
import jakarta.validation.Valid;

public interface PackageProgramService {
    Boolean approveProgram(@Valid ApproveForm request);

    Boolean openSale(ProgramAdminApproveForm request);

    Boolean verifyopenSale(Integer id);

    Boolean stopProgram(@Valid ApproveForm request);
}
