package com.nv.bookingservice.repositories.elk;

import com.nv.bookingservice.model.elk.WardElk;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WardElkRepository extends ElasticsearchRepository<WardElk, Long> {
}
