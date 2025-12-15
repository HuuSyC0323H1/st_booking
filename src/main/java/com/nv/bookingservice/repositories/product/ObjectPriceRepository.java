package com.nv.bookingservice.repositories.product;

import com.nv.bookingservice.model.product.ObjectPrice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ObjectPriceRepository extends JpaRepository<ObjectPrice, Long> {
}
