package com.nv.bookingservice.repositories.product;

import com.nv.bookingservice.model.product.ObjectPrice;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;


@Repository
public interface ObjectPriceRepository extends JpaRepository<ObjectPrice, Long> {
    @Modifying
    @Query(value = """
        UPDATE object_price op
        JOIN product_package_program ppp 
            ON op.id_product_package_program = ppp.id
        JOIN product_package pp 
            ON ppp.id_product_package = pp.id
        JOIN product p 
            ON pp.id_product = p.id
        SET op.platform_fee = :fee,
            op.updated_at = NOW(),
            op.updated_by = :updatedBy
        WHERE op.id = :objectPriceId
          AND p.id = :productId
    """, nativeQuery = true)
    int updatePlatformFeeByProduct(
            @Param("objectPriceId") Long objectPriceId,
            @Param("productId") Long productId,
            @Param("fee") BigDecimal fee,
            @Param("updatedBy") String updatedBy
    );

    @Query("""
    SELECT COUNT(op)
    FROM ObjectPrice op
    JOIN op.productPackageProgramStage ppps
    JOIN ppps.productPackage pp
    JOIN pp.product p
    WHERE p.id = :productId
      AND op.platformFee IS NULL
    """)
    long countObjectPriceMissingPlatformFee(@Param("productId") Long productId);

    List<ObjectPrice> findObjectPricesByProductPackageProgramStageIdIn(List<Long> productPackageProgramStageIds);

    @Query("""
    select count (op)
        from ObjectPrice op
            where op.productPackageProgramStageId In :productPackageProgramStageIds
              and op.platformFee is null
    """)
    Long countObjectPriceMissingPlatformFeeByProgramStageIds(@Param("productPackageProgramStageIds") List<Long> productPackageProgramStageIds);
}
