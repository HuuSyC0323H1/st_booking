package com.nv.bookingservice.repositories;

import com.nv.bookingservice.model.Partner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author Tieppv
 * @date 8/8/2025 - 10:36 AM
 * Description:
 */
@Repository
public interface PartnerRepository extends JpaRepository<Partner, Long> {
    List<Partner> findByTypeAndStatus(String type, Integer status);
    Partner findByCodeAndStatus(String code, Integer status);
}
