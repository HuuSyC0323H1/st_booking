package com.nv.bookingservice.repositories.product;

import com.nv.bookingservice.model.product.ObjectEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ObjectEntityRepository extends JpaRepository<ObjectEntity, Long> {
    List<ObjectEntity> findByCreatedBy(String createdBy);
}
