package com.nv.bookingservice.model.elk;

import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.List;

@Data
public class LocElk {

    @Field(value = "type")
    private String type;

    @Field(value = "coordinates")
    private List<Double> coordinates;

}
