package com.nv.bookingservice.repositories.elk.custom;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.FieldValue;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.FunctionBoostMode;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import com.nv.bookingservice.infrastructure.constants.Constant;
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
        if (StringUtils.isNotBlank(locationId)){
            boolQuery.filter(f -> f.nested(n -> n.path(Constant.KeyAvailable.FIELD_LOCATIONS)
                    .query(q -> q
                            .term(t -> t
                                    .field(Constant.KeyAvailable.FIELD_LOCATIONS_ID)
                                    .value(locationId)
                            )
                    )
            ));
        } else if (StringUtils.isNotBlank(address)){
            boolQuery.filter(f -> f.nested(n -> n.path(Constant.KeyAvailable.FIELD_LOCATIONS)
                    .query(q -> q.matchPhrasePrefix(m -> m
                            .field(Constant.KeyAvailable.FIELD_LOCATIONS_ADDRESS)
                            .query(address)
                    ))
            ));
        }
        boolQuery.must(m -> m.term(t -> t.field(Constant.KeyAvailable.FIELD_STATUS).value(2)));
        return queryElkRandomWithQuery(boolQuery.build(), pageable);
    }

    public List<ProductElk> getListProduct(Pageable pageable){
        BoolQuery.Builder boolQuery = new BoolQuery.Builder();
        boolQuery.must(m -> m.term(t -> t.field(Constant.KeyAvailable.FIELD_STATUS).value(2)));
        return queryElkRandomWithQuery(boolQuery.build(), pageable);
    }

    private List<ProductElk> queryElkRandomWithQuery(BoolQuery boolquery, Pageable pageable){
        SearchResponse<ProductElk> response = null;
        try {
            response = elasticsearchClient.search(s -> s.index(Constant.KeyAvailable.PRODUCT_SERVICE_INDEX)
                    .query(q -> q.functionScore(fs -> fs
                            .query(q2 -> q2.bool(boolquery))
                            .functions(fn -> fn
                                    .randomScore(rs -> rs)
                            )
                            .boostMode(FunctionBoostMode.Replace)
                    ))
                    .from((int) pageable.getOffset())
                    .size(pageable.getPageSize()), ProductElk.class);
        } catch (Exception e) {
            log.info("Error querying ELK: {}", e.getMessage());
        }
        return mapResultToProduct(response);
    }

    public List<ProductElk> getListProductByIds(List<Long> ids, Pageable pageable){
        BoolQuery.Builder query = new BoolQuery.Builder();
        query.filter(f -> f.terms(t -> t.field("id").terms(ts -> ts.value(ids.stream().map(FieldValue::of).toList()))));
        query.must(m -> m.term(t -> t.field(Constant.KeyAvailable.FIELD_STATUS).value(2)));
        return queryElkQuery(query.build(),pageable);
    }

    private List<ProductElk> queryElkQuery(BoolQuery boolquery, Pageable pageable){
        SearchResponse<ProductElk> response = null;
        try {
            response = elasticsearchClient.search(s -> s.index(Constant.KeyAvailable.PRODUCT_SERVICE_INDEX)
                    .query(boolquery)
                    .from((int) pageable.getOffset())
                    .size(pageable.getPageSize()), ProductElk.class);
        } catch (Exception e) {
            log.info(e.getMessage());
        }
        return mapResultToProduct(response);
    }

    private List<ProductElk> mapResultToProduct(SearchResponse<ProductElk> response) {
        List<ProductElk> productElkList = new ArrayList<>();
        if (response != null ) {
            productElkList = response.hits().hits().stream().map(hit->{
                ProductElk newsElk  = hit.source();
                if (newsElk!= null) {
                    assert hit.id() != null;
                    newsElk.setId(Long.valueOf(hit.id()));
                }
                return newsElk;
            }).filter(Objects::nonNull).toList();
        }
        return productElkList;
    }

}
