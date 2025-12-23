package com.nv.bookingservice.service.product.impl;

import com.nv.bookingservice.api.forms.product.ApproveForm;
import com.nv.bookingservice.api.forms.product.ProductPackageProgramForm;
import com.nv.bookingservice.api.forms.product.ProgramAdminApproveForm;
import com.nv.bookingservice.infrastructure.constants.ErrorCode;
import com.nv.bookingservice.infrastructure.constants.ProgramStatus;
import com.nv.bookingservice.infrastructure.exception.NVException;
import com.nv.bookingservice.model.product.ObjectPrice;
import com.nv.bookingservice.model.product.Product;
import com.nv.bookingservice.model.product.ProductPackage;
import com.nv.bookingservice.model.product.ProductPackageProgram;
import com.nv.bookingservice.repositories.product.ObjectPriceRepository;
import com.nv.bookingservice.repositories.product.ProductPackageRepository;
import com.nv.bookingservice.repositories.product.ProductRepository;
import com.nv.bookingservice.service.product.PackageProgramService;
import jakarta.annotation.Resource;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PackageProgramServiceImpl implements PackageProgramService {
    @Resource
    private ProductRepository productRepository;
    @Resource
    private ObjectPriceRepository objectPriceRepository;
    @Override
    public Boolean approveProgram(ApproveForm request) {
        return null;
    }

    @Override
    public Boolean approveUpdateProgram(List<ProductPackageProgramForm> request) {
        return null;
    }

    @Override
    @Transactional
    public Boolean openSale(ProgramAdminApproveForm request) {

        Product product = productRepository.getDetail(request.getId().intValue());
        if (product == null) {
            throw new NVException(ErrorCode.PRODUCT_NOT_FOUND);
        }

        ProgramStatus status = ProgramStatus.fromValue(product.getStatus());
        if (status != ProgramStatus.PENDING) {
            throw new NVException(ErrorCode.PROGRAM_NOT_IN_PENDING);
        }

        if (request.getObjectPrices() == null || request.getObjectPrices().isEmpty()) {
            throw new NVException(ErrorCode.OBJECT_PRICE_REQUIRED);
        }

        Long productId = product.getId();

        for (ProgramAdminApproveForm.PlatFormFeeForm feeForm : request.getObjectPrices()) {

            if (feeForm.getId() == null) {
                throw new NVException(ErrorCode.OBJECT_PRICE_NOT_FOUND);
            }

            if (feeForm.getPlatformFee() == null) {
                throw new NVException(ErrorCode.PLATFORM_FEE_REQUIRED);
            }

            int updated = objectPriceRepository.updatePlatformFeeByProduct(
                    feeForm.getId(),
                    productId,
                    feeForm.getPlatformFee(),
                    "admin"
            );

            if (updated == 0) {
                throw new NVException(ErrorCode.OBJECT_PRICE_NOT_FOUND);
            }
        }

        return true;
    }

    @Override
    @Transactional
    public Boolean verifyopenSale(Integer id) {
        Product product = productRepository.getDetail(id);
        if (product == null) {
            throw new NVException(ErrorCode.PRODUCT_NOT_FOUND);
        }
        ProgramStatus status = ProgramStatus.fromValue(product.getStatus());
        if (status != ProgramStatus.PENDING) {
            throw new NVException(ErrorCode.PROGRAM_NOT_IN_PENDING);
        }
        product.getProductPackages().forEach(productPackage ->
                productPackage.getPackagePrograms().forEach(program ->
                        program.getObjectPrices().forEach(objectPrice -> {
                            if (objectPrice.getPlatformFee() == null) {
                                throw new NVException(ErrorCode.PLATFORM_FEE_REQUIRED);
                            }
                        })
                )
        );

        product.setStatus(ProgramStatus.RUNNING.getValue());
        productRepository.save(product);

        return true;
    }

}
