package com.nv.bookingservice.service.impl;

import com.nv.bookingservice.api.view.SearchHistoryView;
import com.nv.bookingservice.api.view.SearchStatisticView;
import com.nv.bookingservice.infrastructure.object.JwtUser;
import com.nv.bookingservice.infrastructure.vntrip.constants.BookingType;
import com.nv.bookingservice.model.PartnerMapping;
import com.nv.bookingservice.model.TicketSite;
import com.nv.bookingservice.model.document.SearchHistory;
import com.nv.bookingservice.model.document.SearchStatistic;
import com.nv.bookingservice.repositories.PartnerMappingRepository;
import com.nv.bookingservice.repositories.SearchHistoryRepository;
import com.nv.bookingservice.repositories.SearchStatisticRepository;
import com.nv.bookingservice.repositories.TicketSiteRepository;
import com.nv.bookingservice.service.JwtUserService;
import com.nv.bookingservice.service.SearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * @author Tieppv
 * @date 11/11/2025 - 8:05 PM
 * Description:
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class SearchServiceImpl implements SearchService {
    private final SearchHistoryRepository searchHistoryRepository;
    private final JwtUserService jwtUserService;
    private final ModelMapper modelMapper;
    private final SearchStatisticRepository searchStatisticRepository;
    private final PartnerMappingRepository partnerMappingRepository;
    private final TicketSiteRepository ticketSiteRepository;


    @Override
    public void saveSearchHistory(String keyword, String searchType) {
        SearchHistory searchHistory = new SearchHistory();
        searchHistory.setKeyword(keyword);
        searchHistory.setSearchType(searchType);
        searchHistory.setUserId(getCurrentUserId());
        searchHistoryRepository.save(searchHistory);
    }

    @Override
    public void saveItemClick(Long itemId, String searchType, String itemName, Map<String, Object> moreInfo) {
        SearchStatistic stat = searchStatisticRepository.findByItemIdAndSearchType(itemId, searchType);
        if (stat == null) {
            stat = new SearchStatistic();
            stat.setItemId(itemId);
            stat.setSearchType(searchType);
            stat.setSearchCount(1L);
            stat.setItemName(itemName);
            stat.setMoreInfo(moreInfo);
        } else {
            stat.setSearchCount(stat.getSearchCount() + 1);
            stat.setMoreInfo(moreInfo);
            stat.setItemName(itemName);
        }
        searchStatisticRepository.save(stat);
    }

    @Override
    public List<SearchStatisticView> getTopItems(String searchType) {
        List<SearchStatistic> searchStatisticList = searchStatisticRepository.findTop10BySearchTypeOrderBySearchCountDesc(searchType);
        if (!CollectionUtils.isEmpty(searchStatisticList)) {
            List<SearchStatisticView> searchStatisticViewList = new ArrayList<>();
            searchStatisticList.forEach(e -> {
                if (e.getSearchType().equals(BookingType.TICKET.getValue())) {
                    PartnerMapping mapping = partnerMappingRepository
                            .findByPartnerEntityIdAndLocalEntityType(e.getItemId(), "TICKET_SITE");

                    Long localEntityId = Optional.ofNullable(mapping)
                            .map(PartnerMapping::getLocalEntityId)
                            .orElse(null);

                    if (localEntityId != null) {
                        TicketSite ticketSite = ticketSiteRepository.findById(localEntityId).orElse(null);
                        if (ticketSite != null && !CollectionUtils.isEmpty(ticketSite.getThumbList())) {
                            Map<String, Object> moreInfo = e.getMoreInfo();
                            moreInfo.put("image", ticketSite.getAvatar() != null ?
                                    ticketSite.getAvatar() : ticketSite.getThumbList().getFirst());
                            e.setMoreInfo(moreInfo);
                        }
                    }
                }
                searchStatisticViewList.add(modelMapper.map(e, SearchStatisticView.class));
            });
            return searchStatisticViewList;
        }


        return List.of();
    }

    @Override
    public List<SearchHistoryView> getUserSearchHistory(String searchType) {
        List<SearchHistory> searchHistoryList = searchHistoryRepository.findTop5ByUserIdAndSearchTypeOrderByCreatedAtDesc(getCurrentUserId(), searchType);
        if (!CollectionUtils.isEmpty(searchHistoryList)) {
            return searchHistoryList.stream()
                    .map(e -> modelMapper.map(e, SearchHistoryView.class)).toList();
        }

        return List.of();
    }

    @Override
    public void deleteSearchHistory(String id) {
        searchHistoryRepository.deleteById(id);
    }

    @Override
    public void deleteAllSearchHistory(String searchType) {
        searchHistoryRepository.deleteAllByUserIdAndSearchType(getCurrentUserId(), searchType);
    }

    private Long getCurrentUserId() {
        JwtUser user = jwtUserService.getUser();
        return user.getId();
    }
}
