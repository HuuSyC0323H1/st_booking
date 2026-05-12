package com.nv.bookingservice.api.view.order;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class InfoMerchantBankView {

    private String nameBank;

    private String branchBank;

    private String numberBank;

    private String userNameBank;
}
