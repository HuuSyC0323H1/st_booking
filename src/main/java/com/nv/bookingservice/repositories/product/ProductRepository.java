package com.nv.bookingservice.repositories.product;

import com.nv.bookingservice.model.product.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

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

    @Query("""
        SELECT p FROM Product p
        WHERE (:keyword IS NULL OR
               LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
               LOWER(p.code) LIKE LOWER(CONCAT('%', :keyword, '%')))
          AND (:status IS NULL OR p.status = :status)
          AND (:createdAt IS NULL OR p.createdAt >= :createdAt)
    """)
    Page<Product> searchProductTool(
            @Param("keyword") String keyword,
            @Param("createdAt") LocalDateTime createdAt,
            @Param("status") Integer status,
            Pageable pageable
    );

    @Query("""
    select p from Product p
    
    Where p.id = :id
    """)
    Product getDetail(Integer id);

    @Query("""
    select p from Product p
    """)
    List<Product> getAll(Pageable pageable);

}
