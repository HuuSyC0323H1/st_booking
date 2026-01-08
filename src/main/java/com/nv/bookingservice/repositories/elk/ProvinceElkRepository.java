package com.nv.bookingservice.repositories.elk;

import com.nv.bookingservice.model.elk.ProvinceElk;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProvinceElkRepository extends ElasticsearchRepository<ProvinceElk, Long> {
}
