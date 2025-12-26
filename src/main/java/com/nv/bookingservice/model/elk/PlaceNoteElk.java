package com.nv.bookingservice.model.elk;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;

@Data
public class PlaceNoteElk {

    @JsonProperty("is_active")
    @Field(value = "is_active")
    private Boolean isActive;

    @JsonProperty("old_name")
    @Field(value = "old_name")
    private String oldName;

    @JsonProperty("new_name")
    @Field(value = "new_name")
    private String newName;

    @JsonProperty("old_region")
    @Field(value = "old_region")
    private String oldRegion;

    @JsonProperty("new_region")
    @Field(value = "new_region")
    private String newRegion;
}
