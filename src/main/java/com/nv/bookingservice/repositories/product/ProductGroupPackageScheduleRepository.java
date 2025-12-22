package com.nv.bookingservice.repositories.product;

import com.nv.bookingservice.model.product.ProductGroupPackageSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductGroupPackageScheduleRepository extends JpaRepository<ProductGroupPackageSchedule, Long> {
    List<ProductGroupPackageSchedule> findByProductPackageId(Long productPackageId);
    void deleteByProductPackageId(Long productPackageId);
}
