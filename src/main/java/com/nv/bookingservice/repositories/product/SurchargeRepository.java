package com.nv.bookingservice.repositories.product;

import com.nv.bookingservice.model.product.Surcharge;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SurchargeRepository extends JpaRepository<Surcharge, Long> {
    boolean existsByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCaseAndCreatedBy(String name, String createdBy);
    @Query("""
    SELECT s
    FROM Surcharge s
    WHERE s.createdBy = :uuidAccount
    ORDER BY s.createdAt DESC
""")
        List<Surcharge> findByCreatedBy(@Param("uuidAccount") String uuidAccount);

}
