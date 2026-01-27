package com.nv.bookingservice.repositories.product;

import com.nv.bookingservice.model.product.ProductPackageInfoSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductPackageInfoScheduleRepository extends JpaRepository<ProductPackageInfoSchedule, Long> {
    void deleteByProductGroupPackageScheduleId(Long productGroupPackageScheduleId);
    List<ProductPackageInfoSchedule> findByProductGroupPackageScheduleId(Long productGroupPackageScheduleId);
}
