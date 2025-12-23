package com.nv.bookingservice.repositories.product;

import com.nv.bookingservice.model.product.ProductType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductTypeRepository extends JpaRepository<ProductType, Long> {
    Page<ProductType> findAll(Pageable pageable);
}
