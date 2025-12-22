package com.nv.bookingservice.repositories.product;

import com.nv.bookingservice.model.product.ProductPackageSurcharge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductPackageSurchargeRepository extends JpaRepository<ProductPackageSurcharge, Long> {
    void deleteByProductPackageId(Long productPackageId);
}
