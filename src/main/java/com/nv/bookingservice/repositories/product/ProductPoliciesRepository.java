package com.nv.bookingservice.repositories.product;

import com.nv.bookingservice.model.product.ProductPolicies;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductPoliciesRepository extends JpaRepository<ProductPolicies, Long> {
    @Query("""
            select pp from ProductPolicies pp
            left join fetch pp.productTypePolicy
            Where pp.productId = :productId
            """)
    List<ProductPolicies> findByProductId(Long productId);
    void deleteByProductId(Long productId);
}
