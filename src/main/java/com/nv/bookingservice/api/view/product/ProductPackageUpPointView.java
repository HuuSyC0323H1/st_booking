package com.nv.bookingservice.api.view.product;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.nv.bookingservice.model.Province;
import com.nv.bookingservice.model.Ward;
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
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductPackageUpPointView {

    private Long id;

    private Province city;

    private Ward ward;

    private String address;

    @JsonFormat(pattern = "HH:mm")
    private LocalTime checkInTime;

    private BigDecimal latitude;

    private BigDecimal longitude;

    private String pickupMethod;
}
