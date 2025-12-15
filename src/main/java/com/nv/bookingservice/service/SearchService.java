package com.nv.bookingservice.service;



import com.nv.bookingservice.api.view.SearchHistoryView;
import com.nv.bookingservice.api.view.SearchStatisticView;

import java.util.List;
import java.util.Map;

/**
 * @author Tieppv
 * @date 11/11/2025 - 8:05 PM
 * Description:
 */
public interface SearchService {
    void saveSearchHistory(String keyword, String searchType);

    void saveItemClick(Long itemId, String searchType, String itemName, Map<String, Object> moreInfo);

    List<SearchStatisticView> getTopItems(String searchType);

    List<SearchHistoryView> getUserSearchHistory(String searchType);

    void deleteSearchHistory(String id);

    void deleteAllSearchHistory(String searchType);
}
