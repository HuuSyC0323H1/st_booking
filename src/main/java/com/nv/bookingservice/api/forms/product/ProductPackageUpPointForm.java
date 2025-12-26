package com.nv.bookingservice.api.forms.product;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.nv.bookingservice.infrastructure.constants.Message;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductPackageUpPointForm {
    private Long id;

    private Integer city;

    private Integer ward;

    private String address;

    @JsonFormat(pattern = "HH:mm")
    private LocalTime checkInTime;

    private BigDecimal latitude;

    private BigDecimal longitude;

    private String pickupMethod;
}
