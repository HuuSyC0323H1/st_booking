package com.nv.bookingservice.repositories.product;
import com.nv.bookingservice.api.view.productPackage.BookingDeadline;
import com.nv.bookingservice.model.product.ProductPackage;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProductPackageRepository extends JpaRepository<ProductPackage, Long> {
    List<ProductPackage> findByProduct_Id(Long productId);
    @Query("""
        select p
        from ProductPackage p
        where p.product.id = :productId
    """)
    List<ProductPackage> findAllByProductId(@Param("productId") Long productId);
    Boolean existsByCode(String code);
    void deleteByIdIn(List<Long> ids);
    List<ProductPackage> findByProductId(Long productId);
    @Query("""
        select distinct pp
        from ProductPackage pp
        left join fetch pp.productPackageObjects ppo
        where pp.product.id = :productId
    """)
    List<ProductPackage> findByProductIdFetchObjects(
            @Param("productId") Long productId
    );

    Boolean existsByProductIdAndIsShowTrue(Long id);

    @Query("SELECT p.product.id FROM ProductPackage p WHERE p.id in :packageId")
    Long findProductIdByPackageId(@Param("packageId") Long packageId);

    @Query(value = """
    SELECT p FROM ProductPackage p WHERE p.name LIKE %:name%
    """,
        countQuery = """
        SELECT count(p) FROM ProductPackage p WHERE p.name LIKE %:name%
        """)
    Page<ProductPackage> findAllByName(String name, Pageable pageable);

    @Query(value = """
    Select distinct new com.nv.bookingservice.api.view.productPackage.BookingDeadline(p.id, p.ticketBookingDeadline) FROM ProductPackage p WHERE p.id IN :ids
    """)
    List<BookingDeadline> findDeadlineBookingById(List<Long> ids);
}
