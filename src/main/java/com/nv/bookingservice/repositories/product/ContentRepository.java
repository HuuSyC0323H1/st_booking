package com.nv.bookingservice.repositories.product;

import com.nv.bookingservice.model.document.Content;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ContentRepository extends MongoRepository<Content, String> {

    @Query(value = "{'parent_id': { $oid: ?0 }, 'lang_code': { $in : ?1}, 'content_type': ?2}")
    List<Content> findListContent(String parentId, List<String> langCode, String contentType);

    @Query(value = "{'parent_id': { $oid: ?0 }, 'lang_code': ?1, 'content_type': ?2}")
    Content findListCenterByParentIdAndLangCodeAndContentType(String parentId, String langCode, String contentType);

    @Query(value = "{'_id': { $oid: ?0 } }")
    Content findContentById(String id);
}
