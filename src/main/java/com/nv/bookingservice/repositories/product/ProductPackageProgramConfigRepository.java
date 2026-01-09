package com.nv.bookingservice.repositories.product;

import com.nv.bookingservice.model.product.ProductPackageProgramConfig;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ProductPackageProgramConfigRepository extends JpaRepository<ProductPackageProgramConfig, Long> {
    @Transactional
    @Modifying
    @Query("DELETE FROM ProductPackageProgramConfig e WHERE e.productPackageProgramStage.id IN :stagesToDelete")
    void deleteByProductPackageProgramStageIdIn(List<Long> stagesToDelete);
}
