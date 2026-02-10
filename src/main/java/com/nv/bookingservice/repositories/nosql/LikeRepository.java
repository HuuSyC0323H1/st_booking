package com.nv.bookingservice.repositories.nosql;

import com.nv.bookingservice.model.document.Like;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author NguyenVV
 */
@Repository
public interface LikeRepository extends MongoRepository<Like, String> {

    Like findByUserIdAndContentIdAndStatusAndType(Long userId, String contentId, Integer status, String type);

    Like findByUserIdAndContentId(Long userId, String contentId);

    List<Like> findByStatusAndContentIdInAndUserIdAndType(Integer status, List<String> contentId, Long userId, String type);

    Like findByStatusAndContentIdAndUserIdAndType(Integer status, String contentId, Long userId, String type);

    List<Like> findByUserIdAndType(Long userId, String type);
}
