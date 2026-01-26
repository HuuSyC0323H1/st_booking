package com.nv.bookingservice.repositories.product;

import com.nv.bookingservice.model.product.ProductType;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductTypeRepository extends JpaRepository<ProductType, Long> {
    @Query("""
        SELECT pt 
        FROM ProductType pt
        LEFT JOIN ProductTypeLogic ptl ON pt.productTypeLogicId = ptl.id
        WHERE (:type IS NULL OR LOWER(ptl.type) = LOWER(:type))
    """)
    Page<ProductType> findAllByType(@Param("type") String type, Pageable pageable);
    @Query("""
    SELECT pt
    FROM ProductType pt
    LEFT JOIN ProductTypeLogic ptl ON ptl.id = pt.productTypeLogicId
    WHERE pt.id IN :ids
      AND (:type IS NULL OR LOWER(ptl.type) = LOWER(:type))
""")
    Page<ProductType> findByIdsAndType(
            @Param("ids") List<Long> ids,
            @Param("type") String type,
            Pageable pageable
    );

}
