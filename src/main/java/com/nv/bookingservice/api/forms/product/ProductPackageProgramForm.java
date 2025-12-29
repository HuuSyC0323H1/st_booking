package com.nv.bookingservice.api.forms.product;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductPackageProgramForm {

    private Long id;

    private String name;

    private Integer type;

    private List<ProgramDayConfig> ignoreDate;

    @Valid
    private List<DayTimeOfPackageForm> dayTimeOfPackageForms;

    private List<CustomerPriceForm> customerPriceForms;

    @Data
    public static class ProgramDayConfig {
        private Long id;

        private String name;

        private Boolean isActive;

        private String startDate;

        private String endDate;

        private List<String> dates;

    }
}
