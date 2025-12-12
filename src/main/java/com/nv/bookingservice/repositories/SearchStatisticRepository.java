package com.nv.bookingservice.repositories;

import com.nv.bookingservice.model.document.SearchStatistic;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author Tieppv
 * @date 11/11/2025 - 4:24 PM
 * Description:
 */
@Repository
public interface SearchStatisticRepository extends MongoRepository<SearchStatistic, String> {
    SearchStatistic findByItemIdAndSearchType(Long itemId, String searchType);

    List<SearchStatistic> findTop10BySearchTypeOrderBySearchCountDesc(String searchType);
}
