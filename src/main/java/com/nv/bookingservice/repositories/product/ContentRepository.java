package com.nv.bookingservice.repositories.product;

import com.nv.bookingservice.model.document.Content;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface ContentRepository extends MongoRepository<Content, String> {

    @Query(value = "{'parent_id': { $oid: ?0 }, 'lang_code': { $in : ?1}, 'content_type': ?2}")
    List<Content> findListContent(String parentId, List<String> langCode, String contentType);

    @Query(value = "{'parent_id': { $oid: ?0 }, 'lang_code': ?1, 'content_type': ?2}")
    Content findListCenterByParentIdAndLangCodeAndContentType(String parentId, String langCode, String contentType);

    @Query(value = "{'_id': { $oid: ?0 } }")
    Content findContentById(String id);

    @Query(value = "{ '_id': { $in: ?0 } }", fields = "{ 'meta_data.address' : 1, '_id' : 0 }")
    List<contentProjection> findAddressByIds(List<String> arrays);

     interface contentProjection {
        Content.MetaData getMetaData();
        List<String> getTags();
    }

    List<Content> findAllByIdIn(List<String> baseLocationIds);

    @Query(value = "{ 'meta_data.address': { $in: ?0 } }", fields = "{ '_id': 1 }")
    List<String> findPostIdByAddress(List<String>addresses );

    @Query(value = "{ '_id': { $in: ?0 } }", fields = "{ 'region' : 1 }")
    List<String> findRegionByIds(List<String> arrays);

    @Query(value = "{ '_id': { $in: ?0 } }", fields = "{ 'tags' : 1, '_id': 0 }")
    List<contentProjection> findTagsByIdIn(List<String> arrays);


    @Query(value = "{ 'tags': { $in: ?0  } }", fields = "{ '_id': 1 }")
    List<String> findIdByTags(List<String> tags);

    @Query(value = "{'parent_id': { $in: ?0 }, 'lang_code': ?1}")
    List<Content> findContentByParentIdInAndLangCode(List<ObjectId> parentIds, String langCode);
}
