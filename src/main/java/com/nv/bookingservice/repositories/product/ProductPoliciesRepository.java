package com.nv.bookingservice.repositories.product;

import com.nv.bookingservice.model.product.ProductPolicies;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductPoliciesRepository extends JpaRepository<ProductPolicies, Long> {
}
