package com.nv.bookingservice.repositories.product;
import com.nv.bookingservice.model.product.ProductPackageSurcharge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProductPackageSurchargeRepository extends JpaRepository<ProductPackageSurcharge, Long> {
    void deleteByProductPackageId(Long productPackageId);
    List<ProductPackageSurcharge> findByProductPackageId(Long productPackageId);
}
