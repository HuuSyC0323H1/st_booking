package com.nv.bookingservice.repositories.product;

import com.nv.bookingservice.model.product.DayTimeOfPackage;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

@Repository
public interface DayTimeOfPackageRepository extends JpaRepository<DayTimeOfPackage, Long>, JpaSpecificationExecutor<DayTimeOfPackage> {

    @Query("""
    SELECT d
    FROM ProductPackageProgram ppp
        JOIN Product p ON ppp.productId = p.id
        JOIN ProductPackageProgramStages ppps ON ppps.productPackageProgramId = ppp.id
        JOIN DayTimeOfPackage d ON d.productPackageProgramStageId = ppps.id
        JOIN FETCH d.productPackageProgramStage stage
        LEFT JOIN FETCH stage.productPackage
    WHERE p.id = :id
      AND p.status = 2
      AND p.isShow = true
      AND ppp.status = 2
      AND d.endDate >= :date
    ORDER BY
      CASE
        WHEN :date BETWEEN d.startDate AND d.endDate THEN 0
        ELSE ABS(DATEDIFF(d.startDate, :date))
      END
""")
    List<DayTimeOfPackage> findNearestDayTime(
            @Param("id") Long id,
            @Param("date") LocalDate date,
            Pageable pageable
    );

    List<DayTimeOfPackage> findDayTimeOfPackageByProductPackageProgramStageIdIn(Collection<Long> productPackageProgramStageIds);

    @Transactional
    @Modifying
    @Query("DELETE FROM DayTimeOfPackage e WHERE e.productPackageProgramStage.id IN :stagesToDelete")
    void deleteByProductPackageProgramStage_IdIn(List<Long> stagesToDelete);

    @Transactional
    @Modifying
    @Query("DELETE FROM DayTimeOfPackage e WHERE e.id IN :idToDelete")
    void deleteByIdIn(List<Long> idToDelete);

    @Query("SELECT d FROM DayTimeOfPackage d WHERE d.productPackageProgramStageId IN :stageIds")
    List<DayTimeOfPackage> findDayTimeByStageIds(@Param("stageIds") List<Long> stageIds);
}
