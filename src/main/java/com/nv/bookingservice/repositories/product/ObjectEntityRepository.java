package com.nv.bookingservice.repositories.product;

import com.nv.bookingservice.model.product.ObjectEntity;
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

}
