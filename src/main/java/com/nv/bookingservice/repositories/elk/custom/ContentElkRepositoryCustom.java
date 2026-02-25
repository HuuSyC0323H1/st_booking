package com.nv.bookingservice.repositories.elk.custom;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.ElasticsearchException;
import co.elastic.clients.elasticsearch._types.FieldValue;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Operator;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import com.nv.bookingservice.infrastructure.constants.Constant;
import com.nv.bookingservice.model.elk.ContentElk;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
@Slf4j
public class ContentElkRepositoryCustom {
    @Resource
    private ElasticsearchClient elasticsearchClient;

    public List<ContentElk> getListContentByListLocationInAddress(List<String> locationNames) {
        Pageable pageable = PageRequest.of(0, 8000);
        BoolQuery.Builder boolQuery = new BoolQuery.Builder();
        if (locationNames != null && !locationNames.isEmpty()) {
            boolQuery.filter(f -> f.bool(b -> {
                locationNames.forEach(location ->
                        b.should(s -> s.matchPhrase(m ->
                                m.field(Constant.KeyAvailable.FIELD_METADATA_ADDRESS)
                                        .query(location)
                                )
                        )
                );
                b.minimumShouldMatch("1");
                return b;
            }));
        }

        boolQuery.filter(f -> f.term(t -> t
                .field(Constant.KeyAvailable.FIELD_STATUS)
                .value(2)
        ));

        boolQuery.filter(f -> f.term(t -> t
                .field(Constant.KeyAvailable.FIELD_LANG_CODE)
                .value("vi")
        ));

        return queryElkRandomWithQuery(boolQuery.build(), pageable);
    }

    private List<ContentElk> queryElkRandomWithQuery(BoolQuery boolquery, Pageable pageable) {
        SearchResponse<ContentElk> response = null;
        try {
            response = elasticsearchClient.search(s -> s.index(Constant.KeyAvailable.CONTENT_INDEX)
                    .query(q2 -> q2.bool(boolquery))
                    .from((int) pageable.getOffset())
                    .size(pageable.getPageSize()), ContentElk.class);
        } catch (Exception e) {
            log.info("Error querying ELK: {}", e, e);
        }
        return mapResultToProduct(response);
    }

    private List<ContentElk> mapResultToProduct(SearchResponse<ContentElk> response) {
        List<ContentElk> productElkList = new ArrayList<>();
        if (response != null) {
            productElkList = response.hits().hits().stream().map(hit -> {
                ContentElk contentElk = hit.source();
                if (contentElk != null) {
                    assert hit.id() != null;
                    contentElk.setId(hit.id());
                }
                return contentElk;
            }).filter(Objects::nonNull).toList();
        }
        return productElkList;
    }

    public List<ContentElk> getListContentByIds(List<String> ids) {
        Pageable pageable = PageRequest.of(0, ids.size());
        BoolQuery.Builder boolQuery = new BoolQuery.Builder();
        if (ids != null && !ids.isEmpty()) {
            boolQuery.filter(f -> f.ids(t -> t.values(ids)));
        }

        boolQuery.filter(f -> f.term(t -> t
                .field(Constant.KeyAvailable.FIELD_STATUS)
                .value(2)
        ));

        boolQuery.filter(f -> f.term(t -> t
                .field(Constant.KeyAvailable.FIELD_LANG_CODE)
                .value("vi")
        ));

        return queryElkRandomWithQuery(boolQuery.build(), pageable);
    }

    public List<ContentElk> getListContentByRegionId(String regionId, String langCode) {
        Pageable pageable = PageRequest.of(0, 8000);
        BoolQuery.Builder boolQuery = new BoolQuery.Builder();
        boolQuery.filter(f -> f.term(t -> t
                .field(Constant.KeyAvailable.FIELD_STATUS)
                .value(2)
        ));

        boolQuery.filter(f -> f.term(t -> t
                .field(Constant.KeyAvailable.FIELD_LANG_CODE)
                .value("vi")
        ));
        List<FieldValue> regions = Stream.of(regionId)
                .map(FieldValue::of)
                .toList();
        boolQuery.filter(f -> f.terms(t -> t.field(Constant.KeyAvailable.FIELD_REGION)
                .terms(terms -> terms.value(regions))));

        return queryElkRandomWithQuery(boolQuery.build(), pageable);
    }
}
