package com.nv.bookingservice.repositories.product;

import com.nv.bookingservice.model.product.ProductGroupPackageSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductGroupPackageScheduleRepository extends JpaRepository<ProductGroupPackageSchedule, Long> {
    List<ProductGroupPackageSchedule> findByProductPackageId(Long productPackageId);
    void deleteByProductPackageId(Long productPackageId);

    @Query("""
    SELECT DISTINCT pgp FROM ProductGroupPackageSchedule pgp
    LEFT JOIN FETCH pgp.productPackage ppk
    LEFT JOIN FETCH pgp.infoSchedules isc
    WHERE pgp.productPackageId in :ids
    """)
    List<ProductGroupPackageSchedule> findProductGroupPackageScheduleByIdIn(List<Long> ids);
}
