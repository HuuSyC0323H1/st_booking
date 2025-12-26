package com.nv.bookingservice.model.elk;

import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;

@Data
public class Time {

    @Field(value = "start")
    private String start;

    @Field(value = "end")
    private String end;
}