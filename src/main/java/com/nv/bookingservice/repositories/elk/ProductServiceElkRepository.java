package com.nv.bookingservice.repositories.elk;

import com.nv.bookingservice.model.elk.ProductService;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductServiceElkRepository extends ElasticsearchRepository<ProductService, Long> {
}
