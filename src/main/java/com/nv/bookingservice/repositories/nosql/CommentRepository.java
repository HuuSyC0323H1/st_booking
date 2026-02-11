/**
 *
 */
package com.nv.bookingservice.repositories.nosql;

import com.nv.bookingservice.model.document.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

/**
 * @author NV-Dev
 */
@Repository
public interface CommentRepository extends MongoRepository<Comment, String> {
    Page<Comment> findAllByUserIdAndContentType(String userId, String contentType, Pageable pageable);
}