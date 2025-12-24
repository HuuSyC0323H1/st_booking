package com.nv.bookingservice.model.elk;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Locations {
    private String id;

    private String name;

    private String address;
}
