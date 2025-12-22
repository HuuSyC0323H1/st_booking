package com.nv.bookingservice.repositories.product;

import com.nv.bookingservice.model.product.ProductPackageUpPoint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductPackageUpPointRepository extends JpaRepository<ProductPackageUpPoint, Long> {
    void deleteByProductPackageId(Long productPackageId);
}
