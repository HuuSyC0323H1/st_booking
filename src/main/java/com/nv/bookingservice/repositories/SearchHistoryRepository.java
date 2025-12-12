package com.nv.bookingservice.repositories;

import com.nv.bookingservice.model.document.SearchHistory;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author Tieppv
 * @date 11/11/2025 - 4:22 PM
 * Description:
 */
@Repository
public interface SearchHistoryRepository extends MongoRepository<SearchHistory, String> {
    List<SearchHistory> findTop5ByUserIdAndSearchTypeOrderByCreatedAtDesc(Long userId, String searchType);

    void deleteAllByUserIdAndSearchType(Long userId, String searchType);
}
