package com.nv.bookingservice.repositories.product;

import com.nv.bookingservice.model.product.ObjectEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ObjectRepository extends JpaRepository<ObjectEntity, Long> {

    ObjectEntity findByCode(String objectCode);
}
