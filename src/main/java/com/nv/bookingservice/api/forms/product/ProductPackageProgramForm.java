package com.nv.bookingservice.api.forms.product;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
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
@JsonInclude(JsonInclude.Include.ALWAYS)
public class ProductPackageProgramForm {

    private Long id;

    private String name;

    private Integer isEdit;

    private Boolean isAdmin;

    private Integer type;

    private List<ProgramDayConfig> ignoreDate;

    private List<DayTimeOfPackageForm> dayTimeOfPackageForms;

    private List<CustomerPriceForm> customerPriceForms;

    @Data
    @JsonInclude(JsonInclude.Include.ALWAYS)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ProgramDayConfig {
        private Long id;

        private String name;

        @JsonIgnore
        private String configName;

        @JsonIgnore
        private Integer type;


        private Boolean isActive;

        private String startDate;

        private String endDate;

        private List<String> dates;

    }
}

