package com.nv.bookingservice.repositories.product;

import com.nv.bookingservice.model.product.HistoryUserProduct;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HistoryUserProductRepository extends JpaRepository<HistoryUserProduct, Long> {
    @Query("""
    select hp FROM HistoryUserProduct hp
        where hp.userId = :userId and hp.isSearch = 1
            ORDER BY hp.created DESC
                limit 10
    """)
    List<HistoryUserProduct> listProductHistory(Long userId);

    @Query("""
    select hp FROM HistoryUserProduct hp
        where hp.userId = :userId and hp.isSearch = 0
            ORDER BY hp.created DESC
                LIMIT 5
    """)
    List<HistoryUserProduct> listSearchHistory(Long userId);

    @Query("""
    select hp FROM HistoryUserProduct hp
        where hp.userId = :userId and hp.isSearch = 1 and hp.productId = :productId
            ORDER BY hp.created DESC
                limit 10
    """)
    HistoryUserProduct listProductHistoryCheck(Long userId, Long productId);

    @Query("""
    select hp FROM HistoryUserProduct hp
        where hp.userId = :id and hp.isSearch = 0 and LOWER(hp.keySearch) LIKE LOWER(CONCAT('%', :keyword, '%'))
    """)
    HistoryUserProduct existSearchPrefix(Long id, String keyword);

    void deleteByIdAndUserIdAndIsSearch(Long id, Long userId, Integer isSearch);

    void deleteByUserIdAndIsSearch(Long userId, Integer isSearch);
}
