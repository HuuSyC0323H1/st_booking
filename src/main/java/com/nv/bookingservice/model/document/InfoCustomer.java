package com.nv.bookingservice.model.document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.mapping.Field;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InfoCustomer {

    @Field("name_bank")
    private String nameBank;

    @Field("branch_bank")
    private String branchBank;

    @Field("number_bank")
    private String numberBank;

    @Field("user_name_bank")
    private String userNameBank;
}
