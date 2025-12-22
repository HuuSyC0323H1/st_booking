package com.nv.bookingservice.repositories.product;

import com.nv.bookingservice.model.product.ProductPackageObject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductPackageObjectRepository extends JpaRepository<ProductPackageObject, Long> {
    void deleteByProductPackageId(Long productPackageId);
}
