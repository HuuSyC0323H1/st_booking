package com.nv.bookingservice.repositories.elk;

import com.nv.bookingservice.model.elk.ContentElk;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

public interface ContentElkRepository extends ElasticsearchRepository<ContentElk, String> {
}
