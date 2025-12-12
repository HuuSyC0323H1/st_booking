package com.nv.bookingservice.repositories;

import com.nv.bookingservice.model.TicketLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author Tieppv
 * @date 10/17/2025 - 11:23 PM
 * Description:
 */
@Repository
public interface TicketLocationRepository extends JpaRepository<TicketLocation, Long> {
    List<TicketLocation> findByType(Integer type);

    List<TicketLocation> findByIdIn(List<Long> ids);
}
