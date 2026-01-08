package com.nv.bookingservice.repositories;

import com.nv.bookingservice.model.Province;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProvinceRepository extends JpaRepository<Province, Long> {

    @Query("""
    SELECT p
        FROM Province p
            WHERE (
                 :name IS NULL
                 OR LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%'))
             )
                 ORDER BY p.name ASC
    """)
    List<Province> getListProvinces(String name, Pageable pageable);
}
