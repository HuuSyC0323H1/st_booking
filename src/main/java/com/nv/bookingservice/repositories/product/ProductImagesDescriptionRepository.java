package com.nv.bookingservice.repositories.product;

import com.nv.bookingservice.model.product.ProductImagesDescription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductImagesDescriptionRepository extends JpaRepository<ProductImagesDescription, Long> {
}
