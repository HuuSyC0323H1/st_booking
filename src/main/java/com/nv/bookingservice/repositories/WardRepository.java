package com.nv.bookingservice.repositories;

import com.nv.bookingservice.model.Province;
import com.nv.bookingservice.model.Ward;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WardRepository extends JpaRepository<Ward, Long> {

    @Query("""
    SELECT w
        FROM Ward w
            WHERE (
                 :name IS NULL
                 OR LOWER(w.name) LIKE LOWER(CONCAT('%', :name, '%'))
             )
                 AND w.provinceId=:provinceId
                 ORDER BY w.name ASC
    """)
    List<Ward> getListWards(String name,Integer provinceId, Pageable pageable);

}
