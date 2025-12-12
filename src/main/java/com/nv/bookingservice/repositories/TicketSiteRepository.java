package com.nv.bookingservice.repositories;

import com.nv.bookingservice.model.TicketSite;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author Tieppv
 * @date 10/17/2025 - 11:13 PM
 * Description:
 */
@Repository
public interface TicketSiteRepository extends JpaRepository<TicketSite, Long> {
    @Query("""
            SELECT ts FROM TicketSite ts
            WHERE 
                 (
                     :keyword IS NULL 
                     OR :keyword = '' 
                     OR LOWER(ts.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                     OR LOWER(ts.city) LIKE LOWER(CONCAT('%', :keyword, '%'))
                     OR LOWER(ts.district) LIKE LOWER(CONCAT('%', :keyword, '%'))
                 )
            AND (
                     :locations IS NULL 
                     OR ts.city IN :locations
                )
            AND (
                     :types IS NULL 
                     OR ts.typeName IN :types
                )
            """)
    Page<TicketSite> searchSite(
            @Param("keyword") String keyword,
            @Param("locations") List<String> locations,
            @Param("types") List<String> types,
            Pageable pageable
    );

    @Query("SELECT s FROM TicketSite s " +
            "WHERE (LOWER(s.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(s.district) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(s.city) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
            "AND s.available = TRUE ")
    Page<TicketSite> searchSuggest(@Param("keyword") String keyword, Pageable pageable);
}
