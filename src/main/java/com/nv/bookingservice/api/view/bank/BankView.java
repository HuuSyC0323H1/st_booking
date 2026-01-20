package com.nv.bookingservice.api.view.bank;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BankView {

    private Long id;

    private String name;

    private String code;

    private String shortName;

    private String logo;
}
