package com.nv.bookingservice.repositories.product;

import com.nv.bookingservice.model.product.ObjectEntity;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ObjectEntityRepository extends JpaRepository<ObjectEntity, Long> {

    @Query("""
    select o.name From ObjectEntity o
        WHERE o.id In :ids
    """)
    List<ObjectEntity> getObjectByIds(List<Long> ids);

    @Query("""
        SELECT o
        FROM ObjectEntity o
        WHERE o.code = :code
          OR o.createdBy = :createdBy
    """)
    List<ObjectEntity> findByCodeAndCreatedBy(
            @Param("code") String code,
            @Param("createdBy") String createdBy
    );

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndCreatedBy(String name, String createdBy);
}
