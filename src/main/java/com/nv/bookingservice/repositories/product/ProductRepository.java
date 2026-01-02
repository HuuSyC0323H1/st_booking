package com.nv.bookingservice.repositories.product;

import com.nv.bookingservice.model.product.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
@SuppressWarnings({"java:S107"})
public interface ProductRepository extends JpaRepository<Product, Long> {

    Boolean existsByCode(String code);

    @Query(value = """
        SELECT DISTINCT p
        FROM Product p
        JOIN ProductType pt ON pt.id = p.productTypeId
        JOIN ProductPackageProgram ppp on ppp.productId = p.id
        LEFT JOIN ProductLocation pl on pl.productId = p.id
        WHERE p.status = 2
        AND (
            :keyword IS NULL
            OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(pl.nameLocation) LIKE LOWER(CONCAT('%', :keyword, '%'))
        )
        AND (
            :locationIds IS NULL
            OR pl.idLocation IN :locationIds
        )
        AND (
            :productTypes IS NULL
            OR pt.code IN :productTypes
        )
        AND (
            :rate IS NULL
            OR p.rate = :rate
        )
        AND ppp.status = 2 AND p.isHide = false
    """, countQuery = """
        SELECT COUNT(DISTINCT p.id)
        FROM Product p
        JOIN ProductPackageProgram ppp ON ppp.productId = p.id
        JOIN ProductType pt ON pt.id = p.productTypeId
        LEFT JOIN ProductLocation pl ON pl.productId = p.id
        WHERE p.status = 2
          AND p.isHide = false
          AND ppp.status = 2
    """)
    Page<Product> searchByNameOrLocation(
            @Param("keyword") String keyword,
            @Param("productTypes") List<String> productTypes,
            @Param("locationIds") List<String> locationIds,
            @Param("rate") Double rate,
            Pageable pageable
    );

    @Query("""
        SELECT p
        FROM Product p
        LEFT JOIN p.locations l
        WHERE p.status = 2 AND p.isHide = false
        ORDER BY function('RAND')
    """)
    Page<Product> searchRandom(Pageable pageable);

    @Query("""
                SELECT p
                FROM Product p
                WHERE
                         (
                             :name IS NULL
                             OR :name = ''
                             OR LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%'))
                         )
                         AND (
                             :code IS NULL
                             OR :code = ''
                             OR LOWER(p.code) LIKE LOWER(CONCAT('%', :code, '%'))
                         )
                         AND (
                             :serviceType IS NULL
                             OR p.productTypeId = :serviceType
                         )
                         AND (
                             :start IS NULL
                             OR (p.createdAt >= :start AND p.createdAt < :end)
                         )
                         AND (
                             :status IS NULL
                             OR p.status = :status
                         )
                         AND (
                             :supplier IS NULL
                             OR :supplier = ''
                             OR p.createdBy = :supplier
                         )
                         AND (
                             :start IS NULL OR :end IS NULL
                             OR p.createdAt BETWEEN :start AND :end
                         )
                            ORDER BY p.createdAt DESC 
            """)
    List<Product> searchProduct(
            String name,
            String code,
            Integer serviceType,
            LocalDateTime start,
            LocalDateTime end,
            Integer status,
            String supplier,
            Pageable pageable
    );
    @Query("""
SELECT DISTINCT p
FROM Product p
LEFT JOIN ProductType pt ON pt.id = p.productTypeId
LEFT JOIN ProductTypeLogic ptl ON ptl.id = pt.productTypeLogicId
WHERE
    (
        :keyword IS NULL
        OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
        OR LOWER(p.code) LIKE LOWER(CONCAT('%', :keyword, '%'))
    )
AND (:status IS NULL OR p.status = :status)
AND (
    (:startDate IS NULL OR p.createdAt >= :startDate)
    AND (:endDate IS NULL OR p.createdAt <= :endDate)
)
AND (:code IS NULL OR LOWER(pt.code) = LOWER(:code))
AND (:type IS NULL OR LOWER(ptl.type) = LOWER(:type))
AND (:uuidAccount IS NULL OR p.createdBy= :uuidAccount)
""")
    Page<Product> searchProductTool(
            @Param("keyword") String keyword,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("status") Integer status,
            @Param("code") String code,
            @Param("type") String type,
            @Param("uuidAccount") String uuidAccount,
            Pageable pageable
    );

    @Query("""
    SELECT MIN(ppo.listPrice)
    FROM ProductPackageObject ppo
    JOIN ppo.objectEntity oe
    WHERE oe.code = 'ADULT'
""")
    BigDecimal findMinAdultPrice();

    @Query("""
    select p from Product p
    
    Where p.id = :id
    """)
    Product getDetail(Integer id);

    @Query("""
    select p from Product p
    """)
    List<Product> getAll(Pageable pageable);

    @Query("""
    SELECT DISTINCT p FROM Product p JOIN ProductPackage pk ON pk.productId = p.id
         JOIN ProductPackageProgram ppp ON ppp.productId = p.id
    WHERE p.status = 2 ORDER BY RAND(:randomSeed)
    """)
    Page<Product> findRandomProductActive(
            @Param("randomSeed") Long randomSeed,
            Pageable pageable
    );

    @Query("""
    SELECT DISTINCT p FROM Product p JOIN ProductLocation pl ON pl.productId = p.id JOIN ProductType pt ON pt.id = p.productTypeId
    WHERE p.status = 2 AND pl.idLocation IN :contentIds AND pt.code IN :productTypeCodes
    """)
    List<Product> findProductByLocations(List<String> contentIds, List<String> productTypeCodes);
}
