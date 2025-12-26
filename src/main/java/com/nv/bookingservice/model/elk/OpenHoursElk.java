package com.nv.bookingservice.model.elk;

import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;

@Data
public class OpenHoursElk {

    @Field(value = "mon")
    private Time mon;

    @Field(value = "tue")
    private Time tue;

    @Field(value = "wed")
    private Time wed;

    @Field(value = "thu")
    private Time thu;

    @Field(value = "fri")
    private Time fri;

    @Field(value = "sat")
    private Time sat;

    @Field(value = "sun")
    private Time sun;
}
