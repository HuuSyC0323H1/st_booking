package com.nv.bookingservice.repositories.product;

import com.nv.bookingservice.model.product.ProductImagesDescription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductImagesDescriptionRepository extends JpaRepository<ProductImagesDescription, Long> {

    List<ProductImagesDescription> findAByProductId(Long productId);

    List<ProductImagesDescription> findByProductId(Long productId);
    void deleteByProductId(Long productId);

    @Query("""
            SELECT p FROM ProductImagesDescription p
            WHERE p.productId IN :productIds
                """)
    List<ProductImagesDescription> findAllByProductIds(List<Long> productIds);
}
