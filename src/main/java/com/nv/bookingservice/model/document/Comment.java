package com.nv.bookingservice.model.document;

import jakarta.persistence.Id;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "comments")
@Data
@EqualsAndHashCode(callSuper = false)
@SuppressWarnings("java:S2160")
public class Comment implements Serializable{
    @Serial
    private static final long serialVersionUID = 3959206828801778641L;

    @Id
    private String id;

    @Field(value = "content_type")
    private String contentType;

    @Field(value = "content_id")
    private String contentId;

    @Field(value = "user_id")
    private String userId;

    @Field(value = "title")
    private String title;

    @Field(value = "content")
    private String content;

    @Field(value = "raw_content")
    private String rawContent;

    @Field(value = "galleryUris")
    private List<String> galleryUris;

    @Field(value = "created")
    private LocalDateTime createdAt;

    @Field(value = "updated")
    private LocalDateTime updatedAt;

    @Field(value = "post_rate")
    private Integer postRate;

    @Field(value = "user")
    private UserComment user;

    @Data
    public class UserComment {
        @Field(value = "id")
        private String id;

        @Field(value = "fullname")
        private String fullname;

        @Field(value = "email")
        private String email;

        @Field(value = "imageProfile")
        private String imageProfile;
    }
}
