package com.nv.bookingservice.api.view.product;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PackagePriceView {

    @JsonIgnore
    private Long productPackageId;

    private Long id;

    private List<TimeSlotDTO> dayTimeOfPackages;

    private List<ObjectPricesView> objectPrices;

    private LocalDate start;

    private LocalDate end;
}
