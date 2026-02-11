package com.nv.bookingservice.model.document;
import jakarta.persistence.Id;
import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "countries")
@Data
public class Country {
    @Id
    private String id;
    private String name;
    private String code;
    private Integer rank;
    private String phoneCode;
    private String langCode;
    private String nameNoAccent;
    private Integer status;
    private String longitude;
    private String latitude;
    private String detailDesc;
    private Instant created;
    private Instant updated;
}