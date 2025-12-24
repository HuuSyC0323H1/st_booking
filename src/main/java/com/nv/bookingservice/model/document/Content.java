package com.nv.bookingservice.model.document;

import jakarta.persistence.Id;
import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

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

    @Field(name = "meta_data")
    private MetaData metaData;

    @Data
    public static class MetaData {
        private String address;
    }
}
