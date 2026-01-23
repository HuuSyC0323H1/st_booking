package com.nv.bookingservice.repositories.product;

import com.nv.bookingservice.model.product.Surcharge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SurchargeRepository extends JpaRepository<Surcharge, Long> {
    boolean existsByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCaseAndCreatedBy(String name, String createdBy);
    List<Surcharge> findByCreatedBy(String createdBy);

}
