package com.nv.bookingservice.repositories.product;

import com.nv.bookingservice.model.product.ProductPackageProgram;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ProductPackageProgramRepository extends JpaRepository<ProductPackageProgram, Long> {

    @Query("""
                SELECT ppp
                FROM ProductPackageProgram ppp
                JOIN ProductPackage pp ON ppp.productPackageId = pp.id
                JOIN Product p ON pp.productId = p.id
                WHERE
                    (
                        :name IS NULL 
                        OR :name = '' 
                        OR LOWER(ppp.name) LIKE LOWER(CONCAT('%', :name, '%'))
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
                        OR p.status = :status
                    )
                    AND (
                        :supplier IS NULL 
                        OR :supplier = '' 
                        OR ppp.createdBy = :supplier
                    )
                    AND (
                        (:start IS NULL AND :end IS NULL)
                        OR (ppp.createdAt >= :start AND ppp.createdAt < :end)
                    )
                                ORDER BY ppp.createdAt DESC 
            """)
    List<ProductPackageProgram> searchProgram(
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
    SELECT DISTINCT p.createdBy
    FROM ProductPackageProgram ppp
    JOIN ProductPackage pp ON ppp.productPackageId = pp.id
    JOIN Product p ON pp.productId = p.id
""")
    List<String> findUserIdsByProgramCriteria();


    @Query("""
            SELECT ppp.code FROM  ProductPackageProgram ppp WHERE ppp.code LIKE :prefix% ORDER BY ppp.code DESC LIMIT 1
            """)
    String findMaxCodeByPrefix(String prefix);
}
