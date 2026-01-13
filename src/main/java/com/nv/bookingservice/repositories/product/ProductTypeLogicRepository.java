package com.nv.bookingservice.repositories.product;

import com.nv.bookingservice.model.product.ProductTypeLogic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductTypeLogicRepository extends JpaRepository<ProductTypeLogic, Long> {

    @Query("""
        SELECT ptl.type
        FROM ProductType pt
        JOIN ProductTypeLogic ptl ON ptl.id = pt.productTypeLogicId
        WHERE pt.id = :productTypeId
    """)
    String findTypeByProductTypeId(@Param("productTypeId") Long productTypeId);
}
