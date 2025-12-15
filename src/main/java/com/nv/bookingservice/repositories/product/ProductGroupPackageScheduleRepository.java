package com.nv.bookingservice.repositories.product;

import com.nv.bookingservice.model.product.ProductGroupPackageSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductGroupPackageScheduleRepository extends JpaRepository<ProductGroupPackageSchedule, Long> {
}
