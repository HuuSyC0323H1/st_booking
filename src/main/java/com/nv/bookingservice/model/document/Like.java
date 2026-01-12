package com.nv.bookingservice.model.document;
import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.Date;

/**
 * @author NguyenVV
 */
@Data
@Document(collection = "likes")
public class Like {

    @Id
    private String id;

    @Field(value = "user_id")
    private Long userId;

    @Field(value = "content_id")
    private String contentId;

    @Field(value = "comment_id")
    private String commentId;

    private Integer status = 1;

    private String type;

    private Date created = new Date();

    @Transient
    private String channel;
}
