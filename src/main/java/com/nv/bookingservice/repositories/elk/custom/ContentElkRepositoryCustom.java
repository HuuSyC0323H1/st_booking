package com.nv.bookingservice.repositories.elk.custom;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class ContentElkRepositoryCustom {
    @Resource
    private ElasticsearchClient elasticsearchClient;


}
