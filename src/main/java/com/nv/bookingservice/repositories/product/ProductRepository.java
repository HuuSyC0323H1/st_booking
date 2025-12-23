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
public interface ProductRepository extends JpaRepository<Product, Long> {

    Boolean existsByCode(String code);

    @Query("""
        SELECT DISTINCT p
        FROM Product p
        LEFT JOIN p.locations pl
        WHERE (:keyword IS NULL OR
            (LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(pl.nameLocation) LIKE LOWER(CONCAT('%', :keyword, '%')))
                OR (:locationIds IS NULL OR pl.idLocation IN :locationIds)
        )
        AND (:rate IS NULL OR p.rate = :rate)
    """)
    Page<Product> searchByNameOrLocation(
            @Param("keyword") String keyword,
            @Param("locationIds") List<String> locationIds,
            @Param("rate") Double rate,
            Pageable pageable
    );

    @Query("""
        SELECT p
        FROM Product p
        LEFT JOIN p.locations l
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
                             :from IS NULL
                             OR (p.createdAt >= :from AND p.createdAt < :to)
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
            
            """)
    List<Product> searchProduct(
            String name,
            String code,
            Integer serviceType,
            LocalDateTime from,
            LocalDateTime to,
            Integer status,
            String supplier,
            Pageable pageable
    );

    @Query(
            value = """
        SELECT p.*
        FROM product p
        LEFT JOIN product_type pt ON pt.id = p.product_type_id
        WHERE (:keyword IS NULL 
               OR LOWER(p.name) LIKE CONCAT('%', LOWER(:keyword), '%')
               OR LOWER(p.code) LIKE CONCAT('%', LOWER(:keyword), '%'))
          AND (:status IS NULL OR p.status = :status)
          AND (:createdAt IS NULL OR p.created_at >= :createdAt)
          AND (:type IS NULL OR LOWER(pt.code) = LOWER(:type))
        """,
            countQuery = """
        SELECT COUNT(*)
        FROM product p
        LEFT JOIN product_type pt ON pt.id = p.product_type_id
        WHERE (:keyword IS NULL 
               OR LOWER(p.name) LIKE CONCAT('%', LOWER(:keyword), '%')
               OR LOWER(p.code) LIKE CONCAT('%', LOWER(:keyword), '%'))
          AND (:status IS NULL OR p.status = :status)
          AND (:createdAt IS NULL OR p.created_at >= :createdAt)
          AND (:type IS NULL OR LOWER(pt.code) = LOWER(:type))
        """,
            nativeQuery = true
    )
    Page<Product> searchProductTool(
            @Param("keyword") String keyword,
            @Param("createdAt") LocalDateTime createdAt,
            @Param("status") Integer status,
            @Param("type") String type,
            Pageable pageable
    );

    @Query("""
        SELECT MIN(op.price) FROM ProductPackage pkg
        JOIN pkg.packagePrograms prog
        JOIN prog.objectPrices op
        JOIN op.objectEntity oe
        WHERE pkg.product.id = :productId
          AND LOWER(oe.code) = 'adult'
    """)
    BigDecimal findMinAdultPriceByProductId(@Param("productId") Long productId);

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
    SELECT DISTINCT p FROM Product p JOIN ProductType pt ON pt.id = p.productTypeId WHERE pt.code IN :codeList
    """)
    Page<Product> findProductByProductTypeAndLangCode(
            @Param("codeList") List<String> codeList,
            Pageable pageable
    );
}
