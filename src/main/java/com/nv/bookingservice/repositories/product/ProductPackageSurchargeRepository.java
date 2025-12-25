package com.nv.bookingservice.repositories.product;

import com.nv.bookingservice.model.product.ProductPackage;
import com.nv.bookingservice.model.product.ProductPackageSurcharge;
import com.nv.bookingservice.model.product.Surcharge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductPackageSurchargeRepository
        extends JpaRepository<ProductPackageSurcharge, Long> {

    void deleteByProductPackageId(Long productPackageId);
}
