package com.nv.bookingservice.model.elk;

import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;

import java.math.BigDecimal;

@Data
public class PriceElk {

    @Field(value = "from")
    private BigDecimal from;

    @Field(value = "to")
    private BigDecimal to;

}
