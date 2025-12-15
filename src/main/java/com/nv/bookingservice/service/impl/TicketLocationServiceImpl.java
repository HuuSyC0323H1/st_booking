package com.nv.bookingservice.service.impl;

import com.nv.bookingservice.api.view.ticket.TicketLocationView;
import com.nv.bookingservice.infrastructure.ezcloud.payload.response.ContentLocationResponse;
import com.nv.bookingservice.infrastructure.proxy.EzCloudProxy;
import com.nv.bookingservice.model.Partner;
import com.nv.bookingservice.model.PartnerMapping;
import com.nv.bookingservice.model.TicketLocation;
import com.nv.bookingservice.repositories.PartnerMappingRepository;
import com.nv.bookingservice.repositories.PartnerRepository;
import com.nv.bookingservice.repositories.TicketLocationRepository;
import com.nv.bookingservice.service.TicketLocationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * @author Tieppv
 * @date 10/21/2025 - 9:44 AM
 * Description:
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class TicketLocationServiceImpl implements TicketLocationService {
    private final TicketLocationRepository ticketLocationRepository;
    private final PartnerMappingRepository partnerMappingRepository;
    private final PartnerRepository partnerRepository;
    private final EzCloudProxy ezCloudProxy;
    private final ModelMapper mapper;
    private static final String MAPPING_TYPE = "TICKET_LOCATION";

    @Override
    public List<TicketLocationView> getAll(String langCode) {
        List<TicketLocation> result = ticketLocationRepository.findByType(1);
        if (!CollectionUtils.isEmpty(result)) {
            return result.stream().map(e -> mapper.map(e, TicketLocationView.class)).toList();
        }
        return new ArrayList<>();
    }

    @Transactional
    @Override
    public void syncTicketLocationEzCloud() {
        Partner partner = partnerRepository.findByCodeAndStatus("EZCLOUD", 1);
        if (partner == null || partner.getActiveSync() == 0) return;
        try {
            log.info("Start sync site location from EZ Cloud...");
            mapper.typeMap(ContentLocationResponse.class, TicketLocation.class)
                    .addMappings(m -> m.skip(TicketLocation::setId));

            List<ContentLocationResponse> locationResponses = ezCloudProxy.getAllContentLocation("vi");

            for (ContentLocationResponse locationRes : locationResponses) {
                long partnerLocationId = locationRes.getId();

                PartnerMapping locationMapping = Optional.ofNullable(
                                partnerMappingRepository.findByPartnerIdAndLocalEntityTypeAndPartnerEntityId(
                                        partner.getId(), MAPPING_TYPE, partnerLocationId))
                        .orElseGet(PartnerMapping::new);

                TicketLocation ticketLocationLocal = Optional.ofNullable(locationMapping.getLocalEntityId())
                        .flatMap(ticketLocationRepository::findById)
                        .orElseGet(TicketLocation::new);

                // cập nhật dữ liệu
                mapper.map(locationRes, ticketLocationLocal);
                TicketLocation ticketLocationSaved = ticketLocationRepository.save(ticketLocationLocal);

                if (locationMapping.getId() == null) {
                    locationMapping.setPartnerId(partner.getId());
                    locationMapping.setLocalEntityType(MAPPING_TYPE);
                    locationMapping.setLocalEntityId(ticketLocationSaved.getId());
                    locationMapping.setPartnerEntityId(partnerLocationId);
                }
                locationMapping.setSyncStatus(1);
                locationMapping.setLastSyncAt(new Date());
                partnerMappingRepository.save(locationMapping);
            }
            log.info("Sync site location from EzCloud Completed!!! ({} record)", locationResponses.size());
        } catch (Exception e) {
            log.error("Error sync site location from EzCloud", e);
        }
    }
}
