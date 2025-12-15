package com.nv.bookingservice.model.document;

import jakarta.persistence.Id;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.io.Serial;
import java.io.Serializable;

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
}
