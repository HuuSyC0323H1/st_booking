package com.nv.bookingservice.repositories.product;

import com.nv.bookingservice.model.product.ProductPackageObject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Repository
public interface ProductPackageObjectRepository extends JpaRepository<ProductPackageObject, Long> {
    void deleteByProductPackageId(Long productPackageId);

    @Query("""
                    SELECT ppo FROM ProductPackageObject ppo
                    WHERE ppo.productPackageId = :productPackageId AND ppo.objectId = :objectId
            """)
    List<ProductPackageObject> findByProductPackageIdAndObjectId(Long productPackageId, Long objectId);

    @Query("""
            select ppo from ProductPackageObject ppo
            where ppo.productPackageId in :productPackageId
            """)
    List<ProductPackageObject> findByProductPackageId(List<Long> productPackageId);

    List<ProductPackageObject> findByProductPackageId(Long productPackageId);

    List<ProductPackageObject> findByProductPackageIdIn(Collection<Long> packageIds);
}
