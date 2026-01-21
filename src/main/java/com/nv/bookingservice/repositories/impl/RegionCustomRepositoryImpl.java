package com.nv.bookingservice.repositories.impl;

import com.nv.bookingservice.model.document.Region;
import com.nv.bookingservice.repositories.nosql.RegionCustomRepository;
import jakarta.annotation.Resource;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.text.Normalizer;
import java.util.List;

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
        Criteria langCodeCriteria = Criteria.where("lang_code").is(langCode);
        Criteria idCriteria = Criteria.where("_id").is(new ObjectId(id));
        Query query =  new Query(new Criteria().andOperator(langCodeCriteria, idCriteria));
        return mongoTemplate.findOne(query, Region.class);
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
}
