package com.nv.bookingservice.repositories.product;

import com.nv.bookingservice.model.product.ProductPackageProgramStages;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Repository
public interface ProductPackageProgramStagesRepository extends JpaRepository<ProductPackageProgramStages, Long> {

    @Query("""
    SELECT DISTINCT ppps
    FROM ProductPackageProgramStages ppps
    JOIN ppps.productPackage pp
    LEFT JOIN FETCH ppps.objectPrices op
    LEFT JOIN FETCH op.objectEntity oe
    WHERE ppps.id IN :programStageIds
      AND pp.isShow = true
""")
    List<ProductPackageProgramStages> findAllByIdIn(Set<Long> programStageIds);

    @Transactional
    @Modifying
    @Query("DELETE FROM ProductPackageProgramStages e WHERE e.id IN :stagesToDelete")
    void deleteByProductPackageProgramStageIdIn(List<Long> stagesToDelete);

    @Query("""
   SELECT p.id 
   FROM ProductPackageProgramStages p 
   WHERE p.productPackageId = :packageId
   AND (:excludeIds IS NULL OR p.id NOT IN :excludeIds)
""")
    List<Long> findStageIdsByPackageId( Long packageId, List<Long> excludeIds);

    @Query("""
    SELECT DISTINCT ppps
    FROM ProductPackageProgramStages ppps
        JOIN ProductPackageProgram ppp ON ppp.id = ppps.productPackageProgramId
        LEFT JOIN FETCH ppps.dayTimeOfPackages dt
    WHERE ppp.productId = :productId
      AND ppp.productPackageId IN :packageIds
    """)
    List<ProductPackageProgramStages> findByProgramIdAndPackageStageId(Long productId, List<Long> packageIds);
}
