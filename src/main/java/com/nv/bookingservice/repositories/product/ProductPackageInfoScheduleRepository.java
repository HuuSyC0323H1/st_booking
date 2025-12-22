package com.nv.bookingservice.repositories.product;

import com.nv.bookingservice.model.product.ProductPackageInfoSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductPackageInfoScheduleRepository extends JpaRepository<ProductPackageInfoSchedule, Long> {
    void deleteByProductGroupPackageScheduleId(Long productGroupPackageScheduleId);
}
