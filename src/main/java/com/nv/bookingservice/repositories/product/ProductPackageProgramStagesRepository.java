package com.nv.bookingservice.repositories.product;

import com.nv.bookingservice.model.product.ProductPackageProgramStages;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
public interface ProductPackageProgramStagesRepository extends JpaRepository<ProductPackageProgramStages, Long> {

    @Query(value = """
        SELECT DISTINCT ppps FROM ProductPackageProgramStages ppps WHERE ppps.id IN :programStageIds
    """)
    List<ProductPackageProgramStages> findAllByIdIn(Set<Long> programStageIds);
}
