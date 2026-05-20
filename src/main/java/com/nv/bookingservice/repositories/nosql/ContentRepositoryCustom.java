package com.nv.bookingservice.repositories.nosql;

import com.nv.bookingservice.model.document.Content;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.convert.MongoConverter;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.TextCriteria;
import org.springframework.data.mongodb.core.query.TextQuery;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.text.Normalizer;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @author Tieppv
 * @date 10/31/2025 - 5:19 AM
 *       Description:
 */
@Repository
@RequiredArgsConstructor
@Slf4j
public class ContentRepositoryCustom {

    @Resource
    private MongoConverter mongoConverter;
    private final MongoTemplate mongoTemplate;

    private static final Pattern DIACRITICS_PATTERN = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");

    private String normalizeForSearch(String text) {
        if (text == null) return "";
        String normalized = Normalizer.normalize(text, Normalizer.Form.NFD);
        String withoutAccents = DIACRITICS_PATTERN.matcher(normalized).replaceAll("");
        withoutAccents = withoutAccents.replace('đ', 'd').replace('Đ', 'D');
        return withoutAccents.toLowerCase(Locale.ROOT).replaceAll("\\s+", "");
    }

    public List<String> getListContentIdsInRegion(String regionName) {
        if (!StringUtils.hasText(regionName)) {
            return Collections.emptyList();
        }

        // 1. Find Region ObjectIds by name or code_name
        String normalizedRegionName = normalizeForSearch(regionName);
        Query regionQuery = new Query(
            new Criteria().orOperator(
                Criteria.where("name").is(regionName),
                Criteria.where("code_name").is(normalizedRegionName)
            )
        );
        regionQuery.fields().include("_id");
        List<ObjectId> regionIds = mongoTemplate.find(regionQuery, Document.class, "region")
                                                .stream()
                                                .map(doc -> doc.getObjectId("_id"))
                                                .collect(Collectors.toList());

        if (regionIds.isEmpty()) {
            return Collections.emptyList();
        }

        // 2. Find Content IDs that are in any of these regions
        Query contentQuery = new Query();
        contentQuery.addCriteria(Criteria.where("status").is(2));
        contentQuery.addCriteria(Criteria.where("lang_code").is("vi"));
        contentQuery.addCriteria(Criteria.where("region").in(regionIds));
        contentQuery.fields().include("_id"); // Chỉ lấy field _id

        return mongoTemplate.find(contentQuery, Document.class, "posts")
                            .stream()
                            .map(doc -> doc.getObjectId("_id").toString())
                            .collect(Collectors.toList());
    }

    public List<Content> getListContentInRegion(String regionName, Pageable pageable) {
        List<String> contentIds = getListContentIdsInRegion(regionName);
        if (contentIds.isEmpty()) {
            return Collections.emptyList();
        }

        Query contentQuery = new Query();
        contentQuery.addCriteria(Criteria.where("_id").in(contentIds.stream().map(ObjectId::new).collect(Collectors.toList())));
        contentQuery.with(pageable);
        contentQuery.with(Sort.by(Sort.Direction.DESC, "createdAt"));

        return mongoTemplate.find(contentQuery, Content.class, "posts");
    }

    public List<Content> searchByText(String keyword) {
        TextCriteria criteria = TextCriteria.forDefaultLanguage()
                .matchingAny(keyword)
                .diacriticSensitive(false);

        Query query = TextQuery.queryText(criteria);
        return mongoTemplate.find(query, Content.class);
    }
}
