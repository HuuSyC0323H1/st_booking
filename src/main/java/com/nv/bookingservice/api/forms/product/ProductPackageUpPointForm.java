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

    @NotNull(message = Message.NOT_NULL)
    private Integer city;

    @NotNull(message = Message.NOT_NULL)
    private Integer ward;

    @NotBlank(message = Message.NOT_EMPTY)
    private String address;

    @NotNull(message = Message.NOT_EMPTY)
    @JsonFormat(pattern = "HH:mm")
    private LocalTime checkInTime;

    @NotNull(message = Message.NOT_EMPTY)
    private BigDecimal latitude;

    @NotNull(message = Message.NOT_EMPTY)
    private BigDecimal longitude;

    @NotBlank(message = Message.NOT_EMPTY)
    private String pickupMethod;
}
