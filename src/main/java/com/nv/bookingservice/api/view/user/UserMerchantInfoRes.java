package com.nv.bookingservice.api.view.user;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserMerchantInfoRes {

    private String uuid;

    private String email;

    private MerchantRes merchant;
}
