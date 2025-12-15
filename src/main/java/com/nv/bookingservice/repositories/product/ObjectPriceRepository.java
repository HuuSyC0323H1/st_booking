package com.nv.bookingservice.repositories.product;

import com.nv.bookingservice.model.product.ObjectPrice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ObjectPriceRepository extends JpaRepository<ObjectPrice, Long> {

    List<ObjectPrice> findAllByProductPackageProgramIdIn(List<Long> productPackageId);
}
