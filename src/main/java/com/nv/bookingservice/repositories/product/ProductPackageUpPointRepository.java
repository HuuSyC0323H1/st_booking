package com.nv.bookingservice.repositories.product;

import com.nv.bookingservice.model.product.ProductPackageUpPoint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductPackageUpPointRepository extends JpaRepository<ProductPackageUpPoint, Long> {
    void deleteByProductPackageId(Long productPackageId);
    List<ProductPackageUpPoint> findByProductPackageId(Long productPackageId);
    List<ProductPackageUpPoint> findByProductPackageIdIn(List<Long> packageIds);
}
