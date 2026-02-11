package com.nv.bookingservice.repositories.nosql;

import com.nv.bookingservice.model.document.Comment;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class CommentRepositoryCustom {
    @Resource
    private final MongoTemplate mongoTemplate;


    public Page<Comment> findRatedProduct(String userId, Pageable pageable) {
        Query query = new Query();
        query.addCriteria(Criteria.where("user_id").is(userId));
        query.addCriteria(Criteria.where("content_type").is("services"));
        long total = mongoTemplate.count(query, Comment.class);
        query.with(pageable);
        List<Comment> comments = mongoTemplate.find(query, Comment.class);

        return new PageImpl<>(comments, pageable, total);
    }
}
