package com.nv.bookingservice.model.document;

import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;

/**
 * @author Tieppv
 * @date 11/11/2025 - 1:34 PM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Data
@Document("search_histories")
public class SearchHistory {

    @Id
    private String id;

    @Field(name = "user_id")
    private Long userId;

    @Field(name = "keyword")
    private String keyword;

    @Field(name = "search_type")
    private String searchType;

    @CreatedDate
    @Field(name = "created_at")
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Field(name = "updated_at")
    private LocalDateTime updatedAt;
}
