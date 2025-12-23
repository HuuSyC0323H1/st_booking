package com.nv.bookingservice.repositories.product;

import com.nv.bookingservice.model.product.FaqConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FaqConfigRepository extends JpaRepository<FaqConfig, Long> {
    List<FaqConfig> findFaqConfigByIsActiveOrderByDisplayOrderAsc(Integer isActive);
}
