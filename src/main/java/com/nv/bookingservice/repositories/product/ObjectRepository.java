package com.nv.bookingservice.repositories.product;

import com.nv.bookingservice.model.product.ObjectEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ObjectRepository extends JpaRepository<ObjectEntity, Long> {

    ObjectEntity findByCode(String objectCode);

    List<ObjectEntity> findObjectEntitiesByIdIn(List<Long> objectIds);
}
