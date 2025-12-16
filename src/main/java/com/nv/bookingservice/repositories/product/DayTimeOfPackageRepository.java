package com.nv.bookingservice.repositories.product;

import com.nv.bookingservice.model.product.DayTimeOfPackage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface DayTimeOfPackageRepository extends JpaRepository<DayTimeOfPackage, Long> {

    @Query("""
        SELECT d
        FROM DayTimeOfPackage d
        WHERE d.productPackageProgram.id in :programId
          AND d.startDate >= :time
          AND d.endDate <= :time
    """)
    List<DayTimeOfPackage> findInRange(
            @Param("programId") List<Long> programId,
            @Param("time") LocalDate time
    );}
