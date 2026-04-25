package com.nv.bookingservice.api.view.user;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class UsersInfoView {
    private String uuid;
    private String uuidMerchant;
    private String uuidParent;
    private String name;
    private String fullName;
    private Integer typeRole;
    private String userName;
    private String nameBank;
    private String branchBank;
    private String numberBank;
    private String userNameBank;
    private List<Integer> tourType;
}
