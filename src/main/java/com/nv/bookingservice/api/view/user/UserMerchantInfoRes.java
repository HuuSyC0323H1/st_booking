package com.nv.bookingservice.api.view.user;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserMerchantInfoRes {

    private String uuid;

    private String email;

    private String userName;

    private String fullName;

    private Integer typeRole;

    private MerchantRes merchant;
}
