package com.nv.bookingservice.repositories;

import com.nv.bookingservice.model.PartnerMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author Tieppv
 * @date 10/17/2025 - 11:12 PM
 * Description:
 */
@Repository
public interface PartnerMappingRepository extends JpaRepository<PartnerMapping, Long> {
    PartnerMapping findByPartnerIdAndLocalEntityTypeAndPartnerEntityId(Long partnerMappingId,
                                                                       String localEntityType, Long partnerEntityId);

    PartnerMapping findByPartnerEntityIdAndLocalEntityType(Long partnerEntityId, String localEntityType);

    List<PartnerMapping> findByLocalEntityIdInAndLocalEntityType(List<Long> ids, String localEntityType);

    List<PartnerMapping> findAllByPartnerEntityIdInAndLocalEntityType(List<Long> ids, String localEntityType);
}
