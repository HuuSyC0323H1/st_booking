package com.nv.bookingservice.repositories.product;

import com.nv.bookingservice.api.forms.dto.ObjectPriceDto;
import com.nv.bookingservice.model.product.DayTimeOfPackage;
import com.nv.bookingservice.model.product.ProductPackageProgram;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

@Repository
public interface ProductPackageProgramRepository extends JpaRepository<ProductPackageProgram, Long> {

    @Query("""
                SELECT DISTINCT ppp
                FROM ProductPackageProgram ppp
                JOIN Product p ON ppp.productId = p.id
                JOIN ProductType pt ON p.productTypeId = pt.id
                WHERE
                    ppp.status <> 6
            
                    AND ( 
                        :uuidAccount IS NULL 
                        OR ppp.createdBy = :uuidAccount
                    ) 
                    AND (
                        :exclude IS NULL
                        OR ppp.status <> :exclude
                        OR ppp.createdBy = :viewerUuid  
                    )
            
                    AND (
                        :name IS NULL
                        OR (
                            LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%'))
                            OR LOWER(ppp.code) LIKE LOWER(CONCAT('%', :name, '%'))
                            OR (
                                :merchantUuids IS NOT NULL
                                AND ppp.createdBy IN :merchantUuids
                            )
                        )
                    )
                    AND (
                        :serviceType IS NULL
                        OR pt.code in :serviceType
                    )
                    AND (
                        :status IS NULL
                        OR ppp.status in :status
                    )
                    AND (
                        (:start IS NULL OR ppp.startDate >= :start)
                        AND
                        (:end IS NULL OR ppp.endDate <= :end)
                    )
                ORDER BY COALESCE(ppp.updatedAt, ppp.createdAt) DESC
            """)
    Page<ProductPackageProgram> searchProgram(
            @Param("name") String name,
            @Param("serviceType") List<String> serviceType,
            @Param("start") LocalDate start,
            @Param("end") LocalDate end,
            @Param("status") List<Integer> status,
            @Param("uuidAccount") String uuidAccount,
            Pageable pageable,
            @Param("exclude") Integer exclude,
            @Param("merchantUuids") List<String> merchantUuids,
            @Param("viewerUuid") String viewerUuid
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


    @Query("""
                SELECT CASE WHEN COUNT(p) > 0 THEN TRUE ELSE FALSE END
                FROM ProductPackageProgram p
                WHERE p.productId = :productId
                  AND p.status = :activeStatus
                  AND p.endDate >= :today
            """)
    boolean existsActualRunningProgram(
            @Param("productId") Long productId,
            @Param("activeStatus") Integer activeStatus,
            @Param("today") LocalDate today
    );

    @Query("""
                SELECT p 
                FROM ProductPackageProgram p 
                WHERE p.startDate = :today 
                  AND p.status = :activeStatus
            """)
    List<ProductPackageProgram> findStartingPrograms(@Param("today") LocalDate today, @Param("activeStatus") Integer activeStatus);

    List<ProductPackageProgram> findByProductIdAndStatusNot(Long productId, int i);

    @Query("""
                SELECT CASE WHEN COUNT(p) > 0 THEN TRUE ELSE FALSE END
                FROM ProductPackageProgram p
                WHERE p.startDate = :startDate
                    AND p.status=2
                    AND p.productId = :productId
            """)
    Boolean checkStartDate(LocalDate startDate, Long productId);

    List<ProductPackageProgram> findByProductIdAndStatus(Long productId, int i);

    List<ProductPackageProgram> findByProductIdAndStatusIn(Long productId, Collection<Integer> statuses);

    List<ProductPackageProgram> findByProductIdInAndStatus(List<Long> productIds, int i);

    // Trong ProductPackageProgramRepository.java

    @Query("SELECT p.status, COUNT(p) " +
            "FROM ProductPackageProgram p " +
            "WHERE (:createdBy IS NULL OR p.createdBy = :createdBy) " +
            "AND p.status <> 6 " +
            "GROUP BY p.status")
    List<Object[]> countTotalStatus(@Param("createdBy") String createdBy);

    @Query(value = """
        WITH RawData AS (
            SELECT 
                ppo.list_price AS base_price,
                oe.code AS object_code,
                op.price AS adj_value,      
                op.unit AS adj_unit,        
                op.pricing_method,          
                op.platform_fee,
                op.platform_unit            
            FROM product_package_program ppp
            JOIN product_package_program_stages ppps ON ppp.id = ppps.id_product_package_program 
            JOIN product_package_object ppo ON ppps.id_product_package = ppo.id_product_package 
            LEFT JOIN `object` oe ON ppo.id_object = oe.id
            LEFT JOIN object_price op 
                ON ppps.id = op.id_product_package_program_stage  
                AND ppo.id_object = op.id_object 
            WHERE 
                ppp.id_product = :productId 
                AND ppp.status = 2 
        ),
        CalculatedStep1 AS (
            SELECT 
                object_code,
                platform_fee,
                platform_unit,
                CASE 
                    WHEN pricing_method IS NULL THEN COALESCE(base_price, 0)
                    WHEN adj_unit = 0 AND pricing_method = 0 THEN 
                        COALESCE(base_price, 0) + COALESCE(adj_value, 0)
                    WHEN adj_unit = 0 AND pricing_method <> 0 THEN 
                        COALESCE(base_price, 0) - COALESCE(adj_value, 0)
                    WHEN adj_unit = 1 AND pricing_method = 0 THEN 
                        COALESCE(base_price, 0) + (COALESCE(base_price, 0) * COALESCE(adj_value, 0) / 100)
                    ELSE 
                        COALESCE(base_price, 0) - (COALESCE(base_price, 0) * COALESCE(adj_value, 0) / 100)
                END AS price_after_adj
            FROM RawData
        ),
        CalculatedStep2 AS (
            SELECT 
                object_code,
                CASE 
                    WHEN platform_fee IS NULL THEN price_after_adj
                    WHEN platform_unit = 0 THEN price_after_adj + platform_fee
                    ELSE price_after_adj + (price_after_adj * platform_fee / 100)
                END AS final_price
            FROM CalculatedStep1
        )
        SELECT 
            COALESCE(
                MIN(CASE WHEN object_code = 'ADULT' THEN final_price END),
                MIN(final_price),
                0
            )
        FROM CalculatedStep2
        WHERE final_price > 0
    """, nativeQuery = true)
    BigDecimal calculateMinPriceByProductId(@Param("productId") Long productId);

    @Query(value = """
    SELECT new com.nv.bookingservice.api.forms.dto.ObjectPriceDto(op.id, op.productPackageProgramStageId, op.objectId, oe.name,
        op.price, op.platformFee, op.quantity, op.unit, op.platformUnit, op.pricingMethod, op.isEdit) from ProductPackageProgram ppp
    join ProductPackageProgramStages ppps on ppp.id = ppps.productPackageProgramId
    JOIN ProductPackage pp on pp.id = ppps.productPackageId
    JOIN ObjectPrice op on op.productPackageProgramStageId = ppps.id
    JOIN DayTimeOfPackage dtop on dtop.productPackageProgramStageId = ppps.id
    JOIN ObjectEntity oe on oe.id = op.objectId
    where ppps.productPackageId = :productPackageId and ppp.status in :status and ppp.productId  = :productId and pp.isShow = true
        and :checkInDate between dtop.startDate and dtop.endDate
        and (:hour IS NULL OR dtop.hour LIKE CONCAT('%', :hour, '%'))
    """)
    List<ObjectPriceDto> findByProductIdAndProductPackageIdContainingAndStatus(Long productId, Long productPackageId, LocalDate checkInDate, List<Integer> status, String hour);
}
