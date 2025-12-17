package com.nv.bookingservice.service.product.impl;

import com.nv.bookingservice.api.forms.product.ApproveForm;
import com.nv.bookingservice.api.forms.product.ProductPackageProgramForm;
import com.nv.bookingservice.service.product.PackageProgramService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PackageProgramServiceImpl implements PackageProgramService {

    @Override
    public Boolean approveProgram(ApproveForm request) {
        return null;
    }

    @Override
    public Boolean approveUpdateProgram(List<ProductPackageProgramForm> request) {
        return null;
    }
}
