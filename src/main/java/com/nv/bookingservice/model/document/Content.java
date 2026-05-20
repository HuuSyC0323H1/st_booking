package com.nv.bookingservice.model.document;

import jakarta.persistence.Id;
import lombok.Data;
import org.springframework.data.mongodb.core.index.TextIndexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.List;

@Data
@Document(collection = "posts")
public class Content {

    @Id
    private String id;

    @Field(name = "lang_code")
    private String langCode;

    @Field(name = "name")
    private String name;

    @Field(name = "parent_id")
    private String parentId;

    @Field(name = "content_type")
    private String contentType;

    @Field(name = "logo")
    private String logo;

    @Field(name = "meta_data")
    private MetaData metaData;

    @Field(name = "comment_data")
    private CommentData commentData;

    @Field(name = "region")
    private List<String> region;

    @Field(name = "tags")
    private List<String> tags;

    @Field (name = "category_tree_id")
    private String categoryTreeId;

    @Data
    public static class MetaData {
        @TextIndexed
        private String address;

        private Loc loc;
    }

    @Data
    public static class CommentData {
        @Field(name = "comment_count")
        private Long commentCount;
        @Field(name = "count_1")
        private Long count1;
        @Field(name = "count_2")
        private Long count2;
        @Field(name = "count_3")
        private Long count3;
        @Field(name = "count_4")
        private Long count4;
        @Field(name = "count_5")
        private Long count5;
        @Field(name = "evaluate_point")
        private Long evaluatePoint;
    }

    @Data
    public static class Loc {
        private String type;
        @Field(value = "coordinates")
        private List<Double> coordinates;
    }
}
