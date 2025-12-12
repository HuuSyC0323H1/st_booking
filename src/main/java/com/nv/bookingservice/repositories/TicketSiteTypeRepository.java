package com.nv.bookingservice.repositories;

import com.nv.bookingservice.model.TicketSiteType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author Tieppv
 * @date 10/17/2025 - 11:14 PM
 * Description:
 */
@Repository
public interface TicketSiteTypeRepository extends JpaRepository<TicketSiteType, Long> {
    List<TicketSiteType> findByIdIn(List<Long> ids);
}
