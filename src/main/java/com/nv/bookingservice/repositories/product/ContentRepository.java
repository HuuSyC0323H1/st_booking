package com.nv.bookingservice.repositories.product;

import com.nv.bookingservice.model.document.Content;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ContentRepository extends MongoRepository<Content, String> {

    @Query(value = "{'_id': { $oid: ?0 } }")
    Content findContentById(String id);

    @Query(value = "{'parent_id': { $in: ?0 }, 'lang_code': ?1}")
    List<Content> findContentByParentIdInAndLangCode(List<ObjectId> parentIds, String langCode);

    Content findContentByRegion(List<String> region);
}
