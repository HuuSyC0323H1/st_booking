package com.nv.bookingservice.api.view.user;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class MerchantRes {

    private String uuid;

    private String uuidAccount;

    private String code;

    private String nameBusiness;

    private String nation;

    private Integer city;

    private String cityName;

    private Integer ward;

    private String wardName;

    private String address;

    private String phone;

    private String name;

    private List<Integer> tourType;
}
