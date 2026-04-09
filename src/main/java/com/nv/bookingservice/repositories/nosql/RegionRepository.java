package com.nv.bookingservice.repositories.nosql;

import com.nv.bookingservice.model.document.Region;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RegionRepository extends MongoRepository<Region, String> {
    @Query(value = "{ '_id': { $in: ?0 } }", fields = "{ 'header_home.postId': 1, '_id': 0 }")
    List<String> findPostIdsFromHeaderHomeByRegionId(List<String> regionIdsFromPost);

    @Query(value = "{ '_id': { $in: ?0 } }", fields = "{ 'vietnamDelta_code' : 1, '_id' : 0 }")
    List<VietnamDeltaCode> findVietnamDeltaCode(List<String> arrays);
    interface VietnamDeltaCode{
        String getVietnamDeltaCode();
    }

    @Query(value = "{ 'vietnamDelta_code': { $in: ?0 } }", fields = "{ '_id': 1 }")
    List<String> findRegionIdByvietnamDeltaCode(List<String> vietnamDeltaCodeFromRegion);

    @Query(value = "{ 'deleted_at': {$exists: null} }")
    List<Region> findByDeleteAtIsNullAndLangCodeIsVN();
}
