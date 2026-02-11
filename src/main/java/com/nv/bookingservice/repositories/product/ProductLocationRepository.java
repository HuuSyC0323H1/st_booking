package com.nv.bookingservice.repositories.product;

import com.nv.bookingservice.model.product.ProductLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductLocationRepository extends JpaRepository<ProductLocation, Long> {
    List<ProductLocation> findByProduct_Id(Long productId);
    void deleteByProductId(Long productId);

    ProductLocation findByProductId(Long productId);

    @Query("""
    SELECT pl FROM ProductLocation pl
        WHERE pl.product.id IN :productIds
    """)
    List<ProductLocation> findAllByProductIds(List<Long> productIds);
}
