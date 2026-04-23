package com.nv.bookingservice.repositories.elk;

import com.nv.bookingservice.model.elk.ProductElk;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductServiceElkRepository extends ElasticsearchRepository<ProductElk, Long> {

}
