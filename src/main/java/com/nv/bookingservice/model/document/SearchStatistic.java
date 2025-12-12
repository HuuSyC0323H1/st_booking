package com.nv.bookingservice.model.document;

import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * @author Tieppv
 * @date 11/11/2025 - 2:05 PM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Data
@Document("search_statistics")
public class SearchStatistic {
    @Id
    private String id;

    @Field(name = "item_id")
    private Long itemId;

    @Field(name = "search_type")
    private String searchType;

    @Field(name = "search_count")
    private Long searchCount = 0L;

    @Field(name = "item_name")
    private String itemName;

    @Field(name = "more_info")
    private Map<String, Object> moreInfo;

    @CreatedDate
    @Field(name = "created_at")
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Field(name = "updated_at")
    private LocalDateTime updatedAt;

    public void increase() {
        this.searchCount++;
        this.updatedAt = LocalDateTime.now();
    }
}
