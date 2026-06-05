package com.nv.bookingservice.model.document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FileBookingOrder {

    @Field(name = "url")
    private String url;

    @Field(name = "name")
    private String name;

    @Field(name = "uuid_account")
    private String uuidAccount;

    @Field(name = "created_at")
    private LocalDateTime createdAt;

    @Field(name = "size")
    private String size;
}
