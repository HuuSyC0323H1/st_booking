package com.nv.bookingservice.service.impl;

import com.nv.bookingservice.api.view.ticket.TicketSiteTypeView;
import com.nv.bookingservice.infrastructure.ezcloud.payload.response.ContentTypeResponse;
import com.nv.bookingservice.infrastructure.proxy.EzCloudProxy;
import com.nv.bookingservice.model.Partner;
import com.nv.bookingservice.model.PartnerMapping;
import com.nv.bookingservice.model.TicketSiteType;
import com.nv.bookingservice.repositories.PartnerMappingRepository;
import com.nv.bookingservice.repositories.PartnerRepository;
import com.nv.bookingservice.repositories.TicketSiteTypeRepository;
import com.nv.bookingservice.service.TicketSiteTypeService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * @author Tieppv
 * @date 10/21/2025 - 3:11 PM
 * Description:
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class TicketSiteTypeServiceImpl implements TicketSiteTypeService {
    private final TicketSiteTypeRepository ticketSiteTypeRepository;
    private final PartnerRepository partnerRepository;
    private final PartnerMappingRepository partnerMappingRepository;
    private final EzCloudProxy ezCloudProxy;
    private final ModelMapper mapper;
    private static final String MAPPING_TYPE = "TICKET_SITE_TYPE";

    @Transactional
    @Override
    public void syncTicketTypeEzCloud() {
        Partner partner = partnerRepository.findByCodeAndStatus("EZCLOUD", 1);
        if (partner == null || partner.getActiveSync() == 0) return;
        try {
            log.info("Start sync site type from EZ Cloud...");
            mapper.typeMap(ContentTypeResponse.class, TicketSiteType.class)
                    .addMappings(m -> m.skip(TicketSiteType::setId));


            List<ContentTypeResponse> typeResponses = ezCloudProxy.getAllContentType("vi");

            for (ContentTypeResponse res : typeResponses) {
                long partnerTypeId = res.getId();

                PartnerMapping mapping = Optional.ofNullable(
                                partnerMappingRepository.findByPartnerIdAndLocalEntityTypeAndPartnerEntityId(
                                        partner.getId(), MAPPING_TYPE, partnerTypeId))
                        .orElseGet(PartnerMapping::new);

                TicketSiteType ticketSiteType = Optional.ofNullable(mapping.getLocalEntityId())
                        .flatMap(ticketSiteTypeRepository::findById)
                        .orElseGet(TicketSiteType::new);

                // cập nhật dữ liệu
                mapper.map(res, ticketSiteType);
                TicketSiteType ticketSiteTypeSaved = ticketSiteTypeRepository.save(ticketSiteType);

                if (mapping.getId() == null) {
                    mapping.setPartnerId(partner.getId());
                    mapping.setLocalEntityType(MAPPING_TYPE);
                    mapping.setLocalEntityId(ticketSiteTypeSaved.getId());
                    mapping.setPartnerEntityId(partnerTypeId);
                }
                mapping.setSyncStatus(1);
                mapping.setLastSyncAt(new Date());
                partnerMappingRepository.save(mapping);
            }
            log.info("Sync site type from EzCloud Completed!!! ({} record)", typeResponses.size());
        } catch (Exception e) {
            log.error("Error sync site type from EzCloud", e);
        }
    }

    @Override
    public List<TicketSiteTypeView> getListTicketSiteType(String langCode) {
        List<TicketSiteType> list = ticketSiteTypeRepository.findAll();
        if (!CollectionUtils.isEmpty(list)) {
            return list.stream().map(e -> mapper.map(e, TicketSiteTypeView.class)).toList();
        }
        return List.of();
    }
}
