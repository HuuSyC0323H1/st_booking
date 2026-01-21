package com.nv.bookingservice.repositories.product;

import com.nv.bookingservice.model.product.DayTimeOfPackage;
import com.nv.bookingservice.model.product.ProductPackageProgram;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Repository
public interface ProductPackageProgramRepository extends JpaRepository<ProductPackageProgram, Long> {

    @Query("""
                SELECT ppp
                                           FROM ProductPackageProgram ppp
                                           JOIN Product p ON ppp.productId = p.id
                                           WHERE
                                               ppp.createdBy = :uuidAccount
                                               AND ( 
                                                   :exclude IS NULL
                                                   OR ppp.status <> :exclude
                                               )
                                               AND (
                                                   :name IS NULL
                                                   OR :name = ''
                                                   OR LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%'))
                                               )
                                               AND (
                                                   :code IS NULL
                                                   OR :code = ''
                                                   OR LOWER(ppp.code) LIKE LOWER(CONCAT('%', :code, '%'))
                                               )
                                               AND (
                                                   :serviceType IS NULL
                                                   OR p.productTypeId = :serviceType
                                               )
                                               AND (
                                                   :status IS NULL
                                                   OR ppp.status = :status
                                               )
                                               AND (
                                                   (:start IS NULL OR ppp.createdAt >= :start)
                                                   AND
                                                   (:end IS NULL OR ppp.createdAt < :end)
                                               )
                                           ORDER BY ppp.createdAt DESC
            """)
    Page<ProductPackageProgram> searchProgram(
            String name,
            String code,
            Integer serviceType,
            LocalDateTime start,
            LocalDateTime end,
            Integer status,
            String uuidAccount,
            Pageable pageable,
            Integer exclude
    );

    @Query("""
            SELECT ppp.code FROM  ProductPackageProgram ppp WHERE ppp.code LIKE :prefix% ORDER BY ppp.code DESC LIMIT 1
            """)
    String findMaxCodeByPrefix(String prefix);

    @Query(value = """
                SELECT DISTINCT dtop.*
                FROM product_package_program ppp
                JOIN product_package_program_stages ppps
                    ON ppps.id_product_package_program = ppp.id
                JOIN product_package pp
                    ON pp.id = ppps.id_product_package
                JOIN day_time_of_package dtop
                    ON dtop.id_product_package_program_stage = ppps.id
                WHERE ppp.status = 2
                  AND pp.is_show = true
                  AND ppp.id_product = :productId
                  AND :date BETWEEN dtop.start_date AND dtop.end_date
            """, nativeQuery = true)
    List<DayTimeOfPackage> findProgramByProductAndDate(
            @Param("productId") Long productId,
            @Param("date") LocalDate date
    );


    @Query(value = """
            SELECT DISTINCT ppp FROM ProductPackageProgram ppp WHERE ppp.id IN :productPackageProgramIds
            """)
    List<ProductPackageProgram> findAllByIdInDayTimeOfPackage(Set<Long> productPackageProgramIds);

    Boolean existsProductPackageProgramsByProductIdAndStatus(Long productId, Integer status);

    Long countProductPackageProgramByStatus(int i);

    @Query("""
                SELECT COUNT(p)
                FROM ProductPackageProgram p
                WHERE p.product.id = :productId
                  AND p.status = 2
            """)
    long countRunningProgramByProduct(@Param("productId") Long productId);


    @Query("SELECT p FROM ProductPackageProgram p WHERE p.endDate < :today AND p.status in :status")
    List<ProductPackageProgram> findByEndDateBeforeAndStatusNot(List<Integer> status, @Param("today") LocalDate today);


    Boolean existsByProductIdAndStatus(Long productId, Integer status);
}
