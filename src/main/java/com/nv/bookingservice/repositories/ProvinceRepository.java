package com.nv.bookingservice.repositories;

import com.nv.bookingservice.model.Province;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProvinceRepository extends JpaRepository<Province, Long> {
    @Query(value = """
            SELECT * FROM provinces p
            WHERE (:name IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%')))
            ORDER BY p.name COLLATE utf8mb4_vietnamese_ci ASC
            """, nativeQuery = true)
    List<Province> getListProvinces(@Param("name") String name, Pageable pageable);

    @Query("""
    SELECT p FROM Province p where p.code = :code
    """)
    Province findByCodeRegion( List<String> code);

}
