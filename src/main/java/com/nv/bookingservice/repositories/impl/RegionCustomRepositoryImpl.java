package com.nv.bookingservice.repositories.impl;

import com.nv.bookingservice.api.view.region.RegionView;
import com.nv.bookingservice.model.document.Region;
import com.nv.bookingservice.repositories.nosql.RegionCustomRepository;
import jakarta.annotation.Resource;
import org.bson.types.ObjectId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Repository
public class RegionCustomRepositoryImpl implements RegionCustomRepository {

    @Resource
    private MongoTemplate mongoTemplate;

    private static final String FIELD_DELETED = "deleted_at";

    @Override
    public List<Region> getRegionCustom(String text, String langCode) {
        Query query;
        Criteria langCodeCriteria = Criteria.where("lang_code").is(langCode);
        Criteria deletedAtCriteria = new Criteria().orOperator(Criteria.where(FIELD_DELETED).exists(false), Criteria.where(FIELD_DELETED).isNull());
        if (text != null && !text.trim().isEmpty()) {
            String normalized = Normalizer.normalize(text, Normalizer.Form.NFD);
            String textAscii = normalized.replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                    .replace('đ', 'd')
                    .replace('Đ', 'D');
            Criteria name = Criteria.where("name").regex(".*" + text + ".*", "i");
            Criteria nameAscii = Criteria.where("name_ascii").regex(".*" + textAscii + ".*", "i");
            query =  new Query(new Criteria().andOperator(new Criteria().orOperator(name, nameAscii), langCodeCriteria, deletedAtCriteria));
        } else {
            query =  new Query(new Criteria().andOperator(langCodeCriteria, deletedAtCriteria));
        }
        return mongoTemplate.find(query, Region.class);
    }

    @Override
    public List<Region> getAllRegionCustom(String langCode) {
        Criteria langCodeCriteria = Criteria.where("lang_code").is(langCode);
        Criteria deletedAtCriteria = new Criteria().orOperator(Criteria.where(FIELD_DELETED).exists(false), Criteria.where(FIELD_DELETED).isNull());
        Query query =  new Query(new Criteria().andOperator(langCodeCriteria, deletedAtCriteria));
        return mongoTemplate.find(query, Region.class);
    }

    @Override
    public Region getRegionSingle(String id, String langCode) {
        Query query = null;
        Region region = null;
        if ("vi".equals(langCode)) {
            Criteria langCodeCriteria = Criteria.where("lang_code").is(langCode);
            Criteria idCriteria = Criteria.where("_id").is(new ObjectId(id));
            query = new Query(new Criteria().andOperator(langCodeCriteria, idCriteria));
            region = mongoTemplate.findOne(query, Region.class);
        } else {
            Criteria langCodeCriteria = Criteria.where("lang_code").is("vi");
            Criteria idCriteria = Criteria.where("_id").is(new ObjectId(id));
            query = new Query(new Criteria().andOperator(langCodeCriteria, idCriteria));
            region = mongoTemplate.findOne(query, Region.class);
            Criteria langCodeCriterias = Criteria.where("lang_code").is(langCode);
            Criteria idCriterias = Criteria.where("code_name").is(region.getCodeName());
            query = new Query(new Criteria().andOperator(langCodeCriterias, idCriterias));
            region = mongoTemplate.findOne(query, Region.class);
        }
        return region;
    }

    @Override
    public List<Region> getRegionList(List<String> id, String langCode) {
        List<ObjectId> objectIds = id.stream()
                .map(ObjectId::new)
                .toList();
        Query query = new Query(
                Criteria.where("_id").in(objectIds)
                        .and("lang_code").is(langCode)
        );

        return mongoTemplate.find(query, Region.class);
    }

    @Override
    public Page<RegionView> getPageRegion(String langCode, String keyword, Pageable pageable) {
        List<Criteria> criteriaList = new ArrayList<>();
        /* ===== lang_code ===== */
        if (StringUtils.hasText(langCode)) {
            criteriaList.add(Criteria.where("lang_code").is(langCode));
        }
        /* ===== deleted ===== */
        criteriaList.add(
                new Criteria().orOperator(
                        Criteria.where(FIELD_DELETED).exists(false),
                        Criteria.where(FIELD_DELETED).isNull()
                )
        );
        /* ===== search by name ===== */
        if (StringUtils.hasText(keyword)) {
            criteriaList.add(
                    Criteria.where("name")
                            .regex(Pattern.compile(
                                    Pattern.quote(keyword),
                                    Pattern.CASE_INSENSITIVE
                            ))
            );
        }
        Criteria criteria = new Criteria().andOperator(
                criteriaList.toArray(new Criteria[0])
        );
        Query query = new Query(criteria).with(pageable);
        List<Region> regions = mongoTemplate.find(query, Region.class);
        /* ===== total count ===== */
        long total = mongoTemplate.count(
                Query.of(query).limit(-1).skip(-1),
                Region.class
        );
        List<RegionView> response = regions.stream()
                .map(region -> {
                    RegionView regionView = new RegionView();
                    regionView.setId(region.getId());
                    regionView.setName(region.getName());
                    return regionView;
                })
                .toList();
        return new PageImpl<>(response, pageable, total);

    }
}
