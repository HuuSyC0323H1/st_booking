package com.nv.bookingservice.model.elk;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(indexName = "provinces")
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProvinceElk {

    @Id
    @JsonProperty("id")
    @Field(name = "id",type = FieldType.Long)
    private Long id;

    @Field(name = "country_id",type = FieldType.Long)
    private Long countryId;

    @Field(name = "name",type = FieldType.Text)
    private String name;

    @Field(name = "code",type = FieldType.Text)
    private String code;

    @Field(name = "status",type = FieldType.Integer)
    private Integer status;
}
