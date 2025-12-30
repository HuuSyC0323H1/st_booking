package com.nv.bookingservice.api.forms.product;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.nv.bookingservice.infrastructure.constants.Message;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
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

    @NotEmpty(message = Message.NOT_EMPTY)
    private List<ProgramDayConfig> ignoreDate;

    @Valid
    private List<DaytimePrice> daytimePrices;

    @Data
    public static class ProgramDayConfig {
        private Long id;

        @NotBlank
        private String name;

        private Boolean isActive;

        private String startDate;

        private String endDate;

        private List<String> dates;
    }

    @Data
    public static class DaytimePrice{
        @Valid
        @NotEmpty(message = Message.NOT_EMPTY)
        private List<DayTimeOfPackageForm> dayTimeOfPackageForms;

        @NotEmpty(message = Message.NOT_EMPTY)
        private List<CustomerPriceForm> customerPriceForms;
    }

    @Data
    public static class DaytimePrice{
        @Valid
        @NotEmpty(message = Message.NOT_EMPTY)
        private List<DayTimeOfPackageForm> dayTimeOfPackageForms;

        @NotEmpty(message = Message.NOT_EMPTY)
        private List<CustomerPriceForm> customerPriceForms;
    }
}
