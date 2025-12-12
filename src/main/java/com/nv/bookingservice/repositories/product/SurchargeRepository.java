package com.nv.bookingservice.repositories.product;

import com.nv.bookingservice.model.product.Surcharge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SurchargeRepository extends JpaRepository<Surcharge, Long> {
}
