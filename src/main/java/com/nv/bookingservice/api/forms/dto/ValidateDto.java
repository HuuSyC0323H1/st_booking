package com.nv.bookingservice.api.forms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValidateDto {

    private Boolean isTicketOrSpa;

    private String code;

    private String codePackage;
}
