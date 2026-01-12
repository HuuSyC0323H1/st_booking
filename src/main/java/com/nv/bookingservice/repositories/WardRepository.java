package com.nv.bookingservice.repositories;

import com.nv.bookingservice.model.Province;
import com.nv.bookingservice.model.Ward;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WardRepository extends JpaRepository<Ward, Long> {


    @Query(value = """
            SELECT * FROM wards w
            WHERE (:name IS NULL OR LOWER(w.name) LIKE LOWER(CONCAT('%', :name, '%')))
              AND w.province_id = :provinceId
            ORDER BY w.name COLLATE utf8mb4_vietnamese_ci ASC
            """, nativeQuery = true)
    List<Ward> getListWards(@Param("name") String name, @Param("provinceId") Integer provinceId, Pageable pageable);


}
