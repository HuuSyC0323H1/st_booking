package com.nv.bookingservice.api.forms.order;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookingOrderCustomerUpdateForm {

    @NotBlank()
    private String id;

    @NotBlank()
    private String nameBank;

    @NotBlank()
    private String branchBank;

    @NotBlank()
    private String numberBank;

    @NotBlank()
    private String userNameBank;
}
