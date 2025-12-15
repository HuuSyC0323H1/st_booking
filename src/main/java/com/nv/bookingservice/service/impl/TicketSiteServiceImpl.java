package com.nv.bookingservice.service.impl;

import com.nv.bookingservice.api.view.ticket.TicketSiteSearchSuggestView;
import com.nv.bookingservice.api.view.ticket.TicketSiteSearchView;
import com.nv.bookingservice.infrastructure.ezcloud.payload.request.SearchAvailabilitySiteRequest;
import com.nv.bookingservice.infrastructure.ezcloud.payload.response.AvailabilitySiteResponse;
import com.nv.bookingservice.infrastructure.ezcloud.payload.response.ContentSiteResponse;
import com.nv.bookingservice.infrastructure.proxy.EzCloudProxy;
import com.nv.bookingservice.infrastructure.vntrip.constants.BookingType;
import com.nv.bookingservice.model.*;
import com.nv.bookingservice.repositories.*;
import com.nv.bookingservice.service.SearchService;
import com.nv.bookingservice.service.TicketSiteService;
import com.nv.bookingservice.utils.PriceUtils;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author Tieppv
 * @date 10/21/2025 - 1:46 PM
 * Description:
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class TicketSiteServiceImpl implements TicketSiteService {
    private final TicketSiteRepository ticketSiteRepository;
    private final TicketLocationRepository ticketLocationRepository;
    private final TicketSiteTypeRepository ticketSiteTypeRepository;
    private final PartnerRepository partnerRepository;
    private final PartnerMappingRepository partnerMappingRepository;
    private final EzCloudProxy ezCloudProxy;
    private final ModelMapper mapper;
    private static final String MAPPING_TYPE = "TICKET_SITE";
    private final SearchService searchService;

    @Value("${ezcloud.markup.price.percent}")
    private String ezMarkupPricePercent;

    @Transactional
    @Override
    public void syncTicketSiteEzCloud() {
        Partner partner = partnerRepository.findByCodeAndStatus("EZCLOUD", 1);
        if (partner == null || partner.getActiveSync() == 0) return;
        try {
            log.info("Start sync site from EZ Cloud...");
            mapper.typeMap(ContentSiteResponse.SiteItem.class, TicketSite.class)
                    .addMappings(m -> m.skip(TicketSite::setId));


            List<ContentSiteResponse.SiteItem> siteResponses = ezCloudProxy.getAllSites("vi");
            //Get avatar size
            List<Integer> siteIds = siteResponses.stream().map(e -> e.getId().intValue()).toList();
            SearchAvailabilitySiteRequest request = new SearchAvailabilitySiteRequest();
            request.setSiteIds(siteIds);
            AvailabilitySiteResponse availabilitySiteList = ezCloudProxy.searchAvailabilitySite(request);

            Map<Long, String> avatarSites = availabilitySiteList.getSites().stream()
                    .collect(Collectors.toMap(AvailabilitySiteResponse.SiteItem::getId, s -> s.getImage()));

            for (ContentSiteResponse.SiteItem res : siteResponses) {
                long partnerSiteId = res.getId();

                PartnerMapping mapping = Optional.ofNullable(
                                partnerMappingRepository.findByPartnerIdAndLocalEntityTypeAndPartnerEntityId(
                                        partner.getId(), MAPPING_TYPE, partnerSiteId))
                        .orElseGet(PartnerMapping::new);

                TicketSite ticketSite = Optional.ofNullable(mapping.getLocalEntityId())
                        .flatMap(ticketSiteRepository::findById)
                        .orElseGet(TicketSite::new);

                // cập nhật dữ liệu
                mapper.map(res, ticketSite);
                ticketSite.setImageList(res.getImages());
                ticketSite.setThumbList(res.getThumbs());
                ticketSite.setTypeName(res.getType());

                String avatarSite = avatarSites.get(partnerSiteId);
                if (avatarSite != null) {
                    ticketSite.setAvatar(avatarSite);
                    ticketSite.setAvailable(Boolean.TRUE);
                } else {
                    ticketSite.setAvailable(Boolean.FALSE);
                }

                TicketSite ticketSiteSaved = ticketSiteRepository.save(ticketSite);

                if (mapping.getId() == null) {
                    mapping.setPartnerId(partner.getId());
                    mapping.setLocalEntityType(MAPPING_TYPE);
                    mapping.setLocalEntityId(ticketSiteSaved.getId());
                    mapping.setPartnerEntityId(partnerSiteId);
                }
                mapping.setSyncStatus(1);
                mapping.setLastSyncAt(new Date());
                partnerMappingRepository.save(mapping);
            }
            log.info("Sync site from EzCloud Completed!!! ({} record)", siteResponses.size());
        } catch (Exception e) {
            log.error("Error sync site from EzCloud", e);
        }
    }

    @Override
    @SuppressWarnings("java:S6541")
    public Page<TicketSiteSearchView> search(String keyword, Long[] locationIds, Double[] prices, Long[] types, String langCode,
                                             Integer size, Integer page, Integer orderBy) {
        Pageable pageable = PageRequest.of(page, size);
        if (StringUtils.isNotBlank(keyword)) {
            keyword = keyword.trim();
            searchService.saveSearchHistory(keyword, BookingType.TICKET.getValue());
        } else {
            keyword = null;
        }

        List<String> locationNames = null;

        List<String> typeNames = null;

        if (ArrayUtils.isNotEmpty(locationIds)) {
            locationNames = ticketLocationRepository.findByIdIn(Arrays.asList(locationIds))
                    .stream().map(TicketLocation::getName).toList();
        }

        if (ArrayUtils.isNotEmpty(types)) {
            typeNames = ticketSiteTypeRepository.findByIdIn(Arrays.asList(types))
                    .stream().map(TicketSiteType::getName).toList();
        }

        Page<TicketSite> searchResult = ticketSiteRepository.searchSite(keyword, locationNames, typeNames, pageable);
        if (!CollectionUtils.isEmpty(searchResult.getContent())) {
            List<TicketSite> ticketSiteList =  searchResult.getContent();
            SearchAvailabilitySiteRequest request = new SearchAvailabilitySiteRequest();
            request.setLang(langCode);
            request.setSize(size);
            request.setPage(page == 0 ? 1 : page);

            List<Integer> siteSearchEz = new ArrayList<>();
            List<PartnerMapping> partnerMappingList = partnerMappingRepository
                    .findByLocalEntityIdInAndLocalEntityType(ticketSiteList.stream().map(TicketSite::getId).toList()
                            , MAPPING_TYPE);
            partnerMappingList.forEach(partnerMapping -> siteSearchEz.add(partnerMapping.getPartnerEntityId().intValue()));

            request.setSiteIds(siteSearchEz);

            AvailabilitySiteResponse response = ezCloudProxy.searchAvailabilitySite(request);

            List<TicketSiteSearchView> list = new ArrayList<>();

            if (response != null) {
                Map<Long, TicketSite> ticketSiteMap = ticketSiteList.stream()
                        .collect(Collectors.toMap(TicketSite::getId, ts -> ts));

                Map<Long, PartnerMapping> mappingMap = partnerMappingList.stream()
                        .collect(Collectors.toMap(PartnerMapping::getPartnerEntityId, m -> m));

                for (AvailabilitySiteResponse.SiteItem e : response.getSites()) {
                    TicketSiteSearchView ticketSiteSearchView = new TicketSiteSearchView();
                    mapper.map(e, ticketSiteSearchView);
                    Long ticketSiteId = ticketSiteSearchView.getId().longValue();

                    PartnerMapping mapping = mappingMap.get(ticketSiteId);
                    TicketSite ticketSite = (mapping != null) ? ticketSiteMap.get(mapping.getLocalEntityId()) : null;

                    if (mapping == null || ticketSite == null) {
                        continue;
                    }

                    ticketSiteSearchView.setDescription(ticketSite.getDescription());

                    ticketSiteSearchView.setPaymentPolicy(ticketSite.getPaymentPolicy());
                    ticketSiteSearchView.setCancellationPolicy(ticketSite.getCancellationPolicy());
                    ticketSiteSearchView.setSitePolicy(ticketSite.getSitePolicy());
                    ticketSiteSearchView.setOpeningTime(ticketSite.getOpeningTime());
                    ticketSiteSearchView.setClosingTime(ticketSite.getClosingTime());
                    ticketSiteSearchView.setImages(ticketSite.getImageList());
                    ticketSiteSearchView.setThumbs(ticketSite.getThumbList());
                    ticketSiteSearchView.setBookingCount(ObjectUtils.defaultIfNull(ticketSite.getBookingCount(), 0L));

                    float markUpPrice = Float.parseFloat(ezMarkupPricePercent);
                    if (markUpPrice > 0) {
                        double defaultPriceFrom = ticketSiteSearchView.getDefaultPriceFrom();
                        double priceFrom = ticketSiteSearchView.getPriceFrom();
                        defaultPriceFrom = PriceUtils.addMakeupPrice(defaultPriceFrom, ezMarkupPricePercent);
                        priceFrom =  PriceUtils.addMakeupPrice(priceFrom, ezMarkupPricePercent);
                        ticketSiteSearchView.setDefaultPriceFrom(defaultPriceFrom);
                        ticketSiteSearchView.setPriceFrom(priceFrom);
                    }
                    list.add(ticketSiteSearchView);
                }

                if (prices != null && prices.length == 2) {
                    Double priceFromFilter = prices[0];
                    Double priceToFilter = prices[1];
                    list = list.stream()
                            .filter(s -> priceFromFilter == null || s.getPriceFrom() >= priceFromFilter)
                            .filter(s -> priceToFilter == null || s.getPriceFrom() <= priceToFilter)
                            .toList();
                }

                if (orderBy != null) {
                    if (orderBy == 1) {
                        list = list.stream()
                                .sorted(Comparator.comparing(TicketSiteSearchView::getPriceFrom))
                                .toList();
                    } else if (orderBy == 2) {
                        list = list.stream()
                                .sorted(Comparator.comparing(TicketSiteSearchView::getPriceFrom).reversed())
                                .toList();
                    }
                }

                return new PageImpl<>(list, pageable, response.getTotal());
            }
        }

        return new PageImpl<>(new ArrayList<>(), pageable, 0);
    }

    @Override
    public TicketSiteSearchView getDetail(Integer siteId, String langCode) {
        SearchAvailabilitySiteRequest request = new SearchAvailabilitySiteRequest();
            request.setSiteIds(List.of(siteId));
        TicketSiteSearchView ticketSiteSearchView = new TicketSiteSearchView();

        AvailabilitySiteResponse response = ezCloudProxy.searchAvailabilitySite(request);
        if (response != null && !CollectionUtils.isEmpty(response.getSites())) {
            AvailabilitySiteResponse.SiteItem siteItem = response.getSites().getFirst();

            mapper.map(siteItem, ticketSiteSearchView);

            float markUpPrice = Float.parseFloat(ezMarkupPricePercent);
            if (markUpPrice > 0) {
                double defaultPriceFrom = ticketSiteSearchView.getDefaultPriceFrom();
                double priceFrom = ticketSiteSearchView.getPriceFrom();
                defaultPriceFrom = PriceUtils.addMakeupPrice(defaultPriceFrom, ezMarkupPricePercent);
                priceFrom =  PriceUtils.addMakeupPrice(priceFrom, ezMarkupPricePercent);
                ticketSiteSearchView.setDefaultPriceFrom(defaultPriceFrom);
                ticketSiteSearchView.setPriceFrom(priceFrom);
            }

            PartnerMapping mapping = partnerMappingRepository
                    .findByPartnerEntityIdAndLocalEntityType(siteItem.getId(), MAPPING_TYPE);

            Long localEntityId = Optional.ofNullable(mapping)
                    .map(PartnerMapping::getLocalEntityId)
                    .orElse(null);

            if (localEntityId != null) {
                TicketSite ticketSite = ticketSiteRepository.findById(localEntityId).orElse(null);
                if (ticketSite != null) {
                    ticketSiteSearchView.setChain(ticketSite.getChain());
                    ticketSiteSearchView.setDescription(ticketSite.getDescription());
                    ticketSiteSearchView.setPaymentPolicy(ticketSite.getPaymentPolicy());
                    ticketSiteSearchView.setCancellationPolicy(ticketSite.getCancellationPolicy());
                    ticketSiteSearchView.setSitePolicy(ticketSite.getSitePolicy());
                    ticketSiteSearchView.setOpeningTime(ticketSite.getOpeningTime());
                    ticketSiteSearchView.setClosingTime(ticketSite.getClosingTime());
                    ticketSiteSearchView.setImages(ticketSite.getImageList());
                    ticketSiteSearchView.setThumbs(ticketSite.getThumbList());
                    ticketSiteSearchView.setBookingCount(ObjectUtils.defaultIfNull(ticketSite.getBookingCount(), 0L));
                }
            }
        }

        return ticketSiteSearchView;
    }

    @Cacheable(value = "tiketsitesearch", key = "#keyword.toLowerCase()")
    @Override
    public Page<TicketSiteSearchSuggestView> suggestSearch(String keyword, Integer page, Integer size) {
        Pageable pageable = PageRequest.of(page, size);
        if (StringUtils.isNotEmpty(keyword)) {
            Page<TicketSite> suggestPage = ticketSiteRepository.searchSuggest(keyword, pageable);
            if (!CollectionUtils.isEmpty(suggestPage.getContent())) {
                List<Long> siteLocalIds = suggestPage.getContent().stream().map(TicketSite::getId).toList();

                List<PartnerMapping> partnerMappingList = partnerMappingRepository
                        .findByLocalEntityIdInAndLocalEntityType(siteLocalIds, MAPPING_TYPE);

                Map<Long, Long> mapId = partnerMappingList.stream()
                        .collect(Collectors.toMap(PartnerMapping::getLocalEntityId, PartnerMapping::getPartnerEntityId));

                return new PageImpl<>(suggestPage.getContent().stream()
                        .map(s -> new TicketSiteSearchSuggestView(s.getId(),  mapId.get(s.getId()), s.getName(),
                                s.getAddress() + ", " + s.getDistrict() + ", " + s.getCity() + ", " + s.getCountry()))
                        .toList(), suggestPage.getPageable(), suggestPage.getTotalElements());
            }
        }
        return new PageImpl<>(new ArrayList<>(), pageable, 0);
    }
}
