package com.nv.bookingservice.repositories.product;

import com.nv.bookingservice.model.product.ProductPackage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductPackageRepository extends JpaRepository<ProductPackage, Long> {

    Boolean existsByCode(String code);
}
