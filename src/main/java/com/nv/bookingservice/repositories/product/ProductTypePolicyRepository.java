package com.nv.bookingservice.repositories.product;

import com.nv.bookingservice.model.product.ProductTypePolicy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductTypePolicyRepository extends JpaRepository<ProductTypePolicy, Long> {

    List<ProductTypePolicy> getProductTypePoliciesByProductTypeIdOrderByOrderAsc(Long id);

    ProductTypePolicy findByProductTypeIdAndCode(Long productTypeId, String code);
}
