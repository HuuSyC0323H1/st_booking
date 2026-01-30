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
    WHERE ppps.id IN :programStageIds
      AND pp.isShow = true
""")
    List<ProductPackageProgramStages> findAllByIdIn(Set<Long> programStageIds);

    @Transactional
    @Modifying
    @Query("DELETE FROM ProductPackageProgramStages e WHERE e.id IN :stagesToDelete")
    void deleteByProductPackageProgramStageIdIn(List<Long> stagesToDelete);

    @Query("""
       SELECT p.id FROM ProductPackageProgramStages p where p.productPackageId = :packageId
           
    """)
    List<Long> findStageIdsByPackageId(Long packageId);
}
