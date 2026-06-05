package com.nv.bookingservice.repositories.product;

import com.nv.bookingservice.api.view.product.ProductStatusItemView;
import com.nv.bookingservice.model.product.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
@SuppressWarnings({"java:S107"})
public interface ProductRepository extends JpaRepository<Product, Long> {

    Boolean existsByCode(String code);

    @Query(value = """
                SELECT DISTINCT p
                FROM Product p
                JOIN ProductPackage pk ON p.id = pk.productId
                JOIN ProductType pt ON pt.id = p.productTypeId
                JOIN ProductPackageProgram ppp on ppp.productId = p.id
                LEFT JOIN ProductLocation pl on pl.productId = p.id
                WHERE p.status = 2
                AND (:keyword IS NULL
                    OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                    OR LOWER(pl.nameLocation) LIKE LOWER(CONCAT('%', :keyword, '%'))
                )
                AND (:locationIds IS NULL OR pl.idLocation IN :locationIds)
                AND (:productTypes IS NULL OR (pt.code IS NOT NULL AND pt.code IN :productTypes))
                AND (:rate IS NULL OR (p.rate IN :rate))
                AND ppp.status = 2 AND p.isShow = true AND pk.isShow = true
            ORDER BY
                CASE
                    WHEN (p.count1 + p.count2 + p.count3 + p.count4 + p.count5) > 0 THEN 0
                    ELSE 1
                END,
                (
                    (p.count1 * 1 + p.count2 * 2 + p.count3 * 3 + p.count4 * 4 + p.count5 * 5) * 1.0
                    / CASE
                        WHEN (p.count1 + p.count2 + p.count3 + p.count4 + p.count5) = 0
                           THEN 1
                        ELSE (p.count1 + p.count2 + p.count3 + p.count4 + p.count5)
                    END
                ) DESC,
                COALESCE(p.viewCount, 0) DESC,
                p.createdAt DESC
            """, countQuery = """
                SELECT COUNT(DISTINCT p.id)
                FROM Product p
                JOIN ProductPackage pk ON p.id = pk.productId
                JOIN ProductPackageProgram ppp ON ppp.productId = p.id
                JOIN ProductType pt ON pt.id = p.productTypeId
                LEFT JOIN ProductLocation pl ON pl.productId = p.id
                WHERE p.status = 2
                  AND p.isShow = true
                  AND ppp.status = 2
                  AND pk.isShow = true
                  AND ( :keyword IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(pl.nameLocation) LIKE LOWER(CONCAT('%', :keyword, '%')) )
                  AND ( :locationIds IS NULL OR pl.idLocation IN :locationIds )
                  AND ( :productTypes IS NULL OR (pt.code IS NOT NULL AND pt.code IN :productTypes) )
                  AND ( :rate IS NULL OR (p.rate IS NOT NULL AND p.rate >= :rate) )
            """)
    Page<Product> searchByNameOrLocation(
            @Param("keyword") String keyword,
            @Param("productTypes") List<String> productTypes,
            @Param("locationIds") List<String> locationIds,
            @Param("rate") List<Double> rate,
            Pageable pageable
    );

    @Query(value = """
                SELECT DISTINCT p
                FROM Product p
                JOIN ProductPackageProgram ppp on ppp.productId = p.id
                LEFT JOIN ProductLocation pl on pl.productId = p.id
                WHERE p.status = 2
                AND ((:locationIds IS NULL OR pl.idLocation IN :locationIds) OR (:locationIds IS NULL OR pl.idLargeLocation IN :locationIds))
                AND ppp.status = 2 AND p.isShow = true
                AND p.id <> :productId
            ORDER BY
                  CASE WHEN p.bookingCount IS NOT NULL AND p.bookingCount > 0 THEN 0 ELSE 1 END,
                              p.bookingCount DESC,
                  CASE WHEN p.viewCount IS NULL OR p.viewCount = 0 THEN 1 ELSE 0 END,
                              p.viewCount DESC,
                  p.createdAt DESC
            """, countQuery = """
                SELECT COUNT(DISTINCT p.id)
                FROM Product p
                JOIN ProductPackageProgram ppp ON ppp.productId = p.id
                LEFT JOIN ProductLocation pl ON pl.productId = p.id
                WHERE p.status = 2
                  AND p.isShow = true
                  AND ppp.status = 2
                  AND ((:locationIds IS NULL OR pl.idLocation IN :locationIds) OR (:locationIds IS NULL OR pl.idLargeLocation IN :locationIds))
                  AND p.id <> :productId
            """)
    Page<Product> getProductByRegionOrderByBookingCountDesc(
            Long productId,
            @Param("locationIds") List<String> locationIds,
            Pageable pageable
    );

    @Query(value = """
                SELECT DISTINCT p
                FROM Product p
                JOIN ProductPackageProgram ppp on ppp.productId = p.id
                LEFT JOIN ProductLocation pl on pl.productId = p.id
                WHERE p.status = 2
                AND (:locationIds IS NULL OR pl.idLocation IN :locationIds)
                AND ppp.status = 2 AND p.isShow = true
                AND p.id <> :productId
            ORDER BY
                CASE
                      WHEN p.viewCount IS NULL OR p.viewCount = 0 THEN 1
                      ELSE 0
                END,
                p.viewCount DESC,
                p.createdAt DESC
            """, countQuery = """
                SELECT COUNT(DISTINCT p.id)
                FROM Product p
                JOIN ProductPackageProgram ppp ON ppp.productId = p.id
                LEFT JOIN ProductLocation pl ON pl.productId = p.id
                WHERE p.status = 2
                  AND p.isShow = true
                  AND ppp.status = 2
                  AND ( :locationIds IS NULL OR pl.idLocation IN :locationIds )
                  AND p.id <> :productId
            """)
    Page<Product> getProductByRegionOrderByViewCountOrCreatedDesc(
            Long productId,
            @Param("locationIds") List<String> locationIds,
            Pageable pageable
    );

    @Query("""
                SELECT p
                FROM Product p
                JOIN ProductPackage pk ON p.id = pk.productId
                JOIN ProductPackageProgram ppp ON ppp.productId = p.id
                WHERE p.status = 2 AND p.isShow = true AND ppp.status = 2 AND pk.isShow = true
                ORDER BY function('RAND')
            """)
    Page<Product> searchRandom(Pageable pageable);

    @Query("""
            SELECT DISTINCT p
            FROM Product p
            LEFT JOIN ProductType pt ON pt.id = p.productTypeId
            LEFT JOIN ProductTypeLogic ptl ON ptl.id = pt.productTypeLogicId
            WHERE
            (
                :keyword IS NULL
                OR (
                    LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                    OR LOWER(p.code) LIKE LOWER(CONCAT('%', :keyword, '%'))
                    OR (
                        :merchantUuids IS NOT NULL
                        AND p.createdBy IN :merchantUuids
                    )
                )
            )
            AND (:status IS NULL OR p.status IN :status)
            AND p.status <> 4
            AND (
                (:startDate IS NULL OR p.createdAt >= :startDate)
                AND (:endDate IS NULL OR p.createdAt <= :endDate)
            )
            AND (:code IS NULL OR LOWER(pt.code) IN :code)
            AND (:type IS NULL OR LOWER(ptl.type) = LOWER(:type))
            AND
            (
                (
                    :isAdmin = false
                    AND p.createdBy = :uuidAccount
                )
                OR
                (
                    :isAdmin = true
                    AND
                    (
                        p.status <> 0  OR p.createdBy = :uuidAccount  )
                )
            )
            """)
    Page<Product> searchProductTool(
            @Param("keyword") String keyword,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("status") List<Integer> status,
            @Param("code") List<String> code,
            @Param("type") String type,
            @Param("uuidAccount") String uuidAccount,
            @Param("isAdmin") boolean isAdmin,
            @Param("merchantUuids") List<String> merchantUuids,
            Pageable pageable
    );



    @Query("""
            SELECT new com.nv.bookingservice.api.view.product.ProductStatusItemView(
                p.status,
                COUNT(p.id)
            )
            FROM Product p
            LEFT JOIN ProductType pt ON pt.id = p.productTypeId
            LEFT JOIN ProductTypeLogic ptl ON ptl.id = pt.productTypeLogicId
            WHERE (:type IS NULL OR LOWER(ptl.type) = LOWER(:type))
            GROUP BY p.status
            """)
    List<ProductStatusItemView> countByStatus(@Param("type") String type);

    @Query("""
    SELECT MIN(ppo.listPrice)
    FROM Product p
    JOIN p.productPackages pp
    JOIN pp.productPackageObjects ppo
    WHERE p.id = :productId
""")
    BigDecimal findMinAnyPrice(@Param("productId") Long productId);

    @Query("""
    SELECT MIN(ppo.listPrice)
    FROM Product p
    JOIN p.productPackages pp
    JOIN pp.productPackageObjects ppo
    JOIN ObjectEntity o ON o.id = ppo.objectId
    WHERE p.id = :productId
      AND LOWER(o.name) = 'người lớn'
""")
    BigDecimal findMinAdultPrice(@Param("productId") Long productId);

    @Modifying
    @Query("""
            UPDATE Product p
            SET p.isShow = :isShow
            WHERE p.createdBy = :uuidAccount
            """)
    int hideAllByCreatedBy(@Param("uuidAccount") String uuidAccount,
                           @Param("isShow") boolean isShow);

    @Query("""
            select p from Product p
            left join fetch p.productPolicies pp
            left join fetch pp.productTypePolicy
            Where p.id = :id
            """)
    Product getDetail(Long id);

    @Query("""
                select p from Product p
                where (:name is null or lower(p.name) like lower(concat('%', :name, '%')))
                and (:type is null or p.productTypeId = :type)
                and (:status is null or p.status = :status)
                and (:uuid is null or p.createdBy = :uuid)
                            AND (
                          :exclude IS NULL
                          OR p.status <> :exclude
                      )
            """)
    List<Product> getAll(@Param("name") String name,
                         @Param("type") Long type,
                         @Param("status") Integer status,
                         @Param("uuid") String uuid,
                         Integer exclude,
                         Pageable pageable);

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

    Long countProductByStatus(Integer status);

    @Query("SELECT p FROM Product p ORDER BY FUNCTION('RAND')")
    Page<Product> findRandomTrendProducts(Pageable pageable);

    @Query("""
                SELECT DISTINCT p
                FROM Product p
                JOIN p.locations pl
                JOIN p.productType pt
                WHERE pl.idLocation IN :contentsIdFromRegionsAndTags
                AND pt.code IN :productTypeCodes
                AND p.id NOT IN :productIds
                ORDER BY FUNCTION('RAND')
            """)
    Page<Product> findByLocationId(@Param("contentsIdFromRegionsAndTags") Set<String> contentsIdFromRegionsAndTags, @Param("productTypeCodes") Set<String> productTypeCodes, @Param("productIds") List<Long> productIds, Pageable pageable);

    @Query("""
                SELECT p.createdBy
                FROM Product p
                LEFT JOIN ProductType pt ON pt.id = p.productTypeId
                LEFT JOIN ProductTypeLogic ptl ON ptl.id = pt.productTypeLogicId
                WHERE p.status = :status
                  AND (:type IS NULL OR LOWER(ptl.type) = LOWER(:type))
            """)
    List<String> findCreatedByByStatus(
            @Param("type") String type,
            @Param("status") Integer status
    );

    @Query("""
                SELECT DISTINCT p
                FROM Product p
                WHERE p.id IN :productIds
                ORDER BY FUNCTION('RAND')
            """)
    Page<Product> findByProductIds(@Param("productIds") List<Long> productIds, Pageable pageable);

    @Query("""
                SELECT p
                FROM Product p
                WHERE p.id IN :listId
            """)
    List<Product> findByIds(List<Long> listId);

    @Query("""
    SELECT p FROM Product p
    LEFT JOIN FETCH p.productType
    WHERE p.id = :id
""")
    Optional<Product> findDetailById(Long id);

    @Query(value = """
    SELECT DISTINCT p FROM Product p
        WHERE p.id IN :listIds AND p.status = 2 AND p.isShow = true
            AND EXISTS (
                SELECT 1 FROM ProductPackageProgram ppp WHERE p.id = ppp.productId AND ppp.status = 2
                )""")
    Page<Product> findByProductId(@Param("listIds") List<Long> listIds, Pageable pageable);

    @Query(value = """
    SELECT DISTINCT p FROM Product p JOIN HistoryUserProduct hp ON hp.productId = p.id
        LEFT JOIN FETCH p.productType pt
        WHERE hp.userId = :userId AND p.status = 2 AND p.isShow = true AND hp.isSearch = 1
            AND EXISTS (
                SELECT 1 FROM ProductPackageProgram ppp WHERE p.id = ppp.productId AND ppp.status = 2
                )
        ORDER BY hp.created DESC
    """)
    Page<Product> findProductUserView(@Param("userId") Long userId, Pageable pageable);

    @Query("""
    SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END
    FROM Product p
    WHERE p.id = :id
       AND p.status = 2
       AND p.isShow = true
       AND EXISTS (
           SELECT 1 FROM ProductPackageProgram ppp
           WHERE ppp.productId = p.id
             AND ppp.status = 2
    )
    """)
    Boolean existsProductActiveWithProgramRunningById(@Param("id") Long id);

    @Query(value = """
    SELECT DISTINCT p FROM Product p LEFT JOIN FETCH p.productType
        JOIN ProductPackage pp ON p.id = pp.productId
    WHERE p.status = 2
        AND p.isShow = true
        AND pp.isShow = true
        AND EXISTS (
            SELECT 1 FROM ProductPackageProgram ppp
            WHERE p.id = ppp.productId
                AND ppp.status = 2
        )
    ORDER BY function('RAND')
    """,
            countQuery = """
    SELECT COUNT(DISTINCT p.id) FROM Product p
        JOIN ProductPackage pp ON p.id = pp.productId
    WHERE p.status = 2
        AND p.isShow = true
        AND pp.isShow = true
        AND EXISTS (
            SELECT 1 FROM ProductPackageProgram ppp
            WHERE p.id = ppp.productId
                AND ppp.status = 2
        )
    """)
    Page<Product> findByRandom10Product(Pageable pageable);
}
