package com.nv.bookingservice.repositories.elk.custom;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.FieldValue;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.FunctionBoostMode;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import com.nv.bookingservice.model.elk.ProductElk;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Slf4j
@Component
public class ProductServiceElkRepositoryCustom {
    @Resource
    private ElasticsearchClient elasticsearchClient;

    public List<ProductElk> getListProductWithFilter(String locationId, String address, Pageable pageable){
        BoolQuery.Builder boolQuery = new BoolQuery.Builder();
        if(StringUtils.isBlank(locationId)){
            boolQuery.filter(f -> f.term(t -> t.field("locationId.keyword").value(locationId)));
        }else if(StringUtils.isBlank(address)){
            boolQuery.filter(f -> f.matchPhrasePrefix(t -> t.field("address").query(address)));
        }
        return queryElkRandomWithQuery(boolQuery.build(), pageable);
    }

    public List<ProductElk> getListProduct(Pageable pageable){
        BoolQuery.Builder boolQuery = new BoolQuery.Builder();
        return queryElkRandomWithQuery(boolQuery.build(), pageable);
    }

    private List<ProductElk> queryElkRandomWithQuery(BoolQuery boolquery, Pageable pageable){
        SearchResponse<ProductElk> response = null;
        try {
            response = elasticsearchClient.search(s -> {
                return s.index("product_service")
                        .query(q -> q.functionScore(fs -> fs
                                .query(q2 -> q2.bool(boolquery))
                                .functions(fn -> fn
                                        .randomScore(rs -> rs)
                                )
                                .boostMode(FunctionBoostMode.Replace)
                        ))
                        .from((int) pageable.getOffset())
                        .size(pageable.getPageSize());
            }, ProductElk.class);
        } catch (Exception e) {
            log.info("Error querying ELK: {}", e.getMessage());
        }
        return mapResultToProduct(response);
    }

    public List<ProductElk> getListProductByIds(List<Long> ids, Pageable pageable){
        BoolQuery.Builder query = new BoolQuery.Builder();
        query.filter(f -> f.terms(t -> t.field("id").terms(ts -> ts.value(ids.stream().map(FieldValue::of).toList()))));
        return queryElkQuery(query.build(),pageable);
    }

    private List<ProductElk> queryElkQuery(BoolQuery boolquery, Pageable pageable){
        SearchResponse<ProductElk> response = null;
        try {
            response = elasticsearchClient.search(s -> {
                return s.index("product_service")
                        .query(boolquery)
                        .from((int) pageable.getOffset())
                        .size(pageable.getPageSize());
            }, ProductElk.class);
        } catch (Exception e) {
            log.info("Error querying ELK: {}", e.getMessage());
        }
        return mapResultToProduct(response);
    }

    private List<ProductElk> mapResultToProduct(SearchResponse<ProductElk> response) {
        List<ProductElk> productElkList = new ArrayList<>();
        if (response != null ) {
            productElkList = response.hits().hits().stream().map(hit->{
                ProductElk newsElk  = hit.source();
                if (newsElk!= null) {
                    newsElk.setId(Long.valueOf(hit.id()));
                }
                return newsElk;
            }).filter(Objects::nonNull).toList();
        }
        return productElkList;
    }

}
