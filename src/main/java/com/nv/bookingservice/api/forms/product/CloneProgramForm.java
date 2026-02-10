package com.nv.bookingservice.api.forms.product;

import lombok.Data;

import java.util.List;

@Data
public class CloneProgramForm {
    private Long programId;
    private List<Long> packageIds;
}
