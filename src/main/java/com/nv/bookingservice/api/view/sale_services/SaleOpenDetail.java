package com.nv.bookingservice.api.view.sale_services;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.nv.bookingservice.model.product.ObjectEntity;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
@JsonInclude(JsonInclude.Include.ALWAYS)
@Data
public class SaleOpenDetail {
    private Long id;
    private String name;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate startHour;
    private Integer status;
    private List<DetailPackage> productPackages;

    @JsonInclude(JsonInclude.Include.ALWAYS)
    @Data
    public static class DetailPackage{
        private Long id;
        private String name;
        private List<DetailProgram> packagePrograms;
    }

    @JsonInclude(JsonInclude.Include.ALWAYS)
    @Data
    public static class DetailProgram{
        private Long id;
        private String name;
        private Integer type;
        List<ProgramTime> dayTimeOfPackages;
        List<Object> objectPrices;
        List<IgnoreDateConfig> ignoreDate;

    }

    @JsonInclude(JsonInclude.Include.ALWAYS)
    @Data
    public static class ProgramTime{
        private Long id;
        @JsonProperty("programId")
        private Long productPackageProgramId;
        private LocalDate startDate;
        private LocalDate endDate;
        private String hour;
    }

    @JsonInclude(JsonInclude.Include.ALWAYS)
    @Data
    public static class Object{
        private Long id;
        private String name;
        private BigDecimal price;
        private Integer quantity;
        private BigDecimal platformFee;
        private Integer unit;
        @JsonIgnore
        private ObjectEntity objectEntity;

        @JsonProperty
        public String getName() {
            return objectEntity.getName();
        }
    }

    @Data
    public static class IgnoreDateConfig{
        private String name;

        private Boolean isActive;

        private String startDate;

        private String endDate;

        public void setDate(String date) {
            if (date == null || date.isEmpty()) {
                return;
            }
            if (date.contains(",")) {
                String[] parts = date.split(",");
                this.startDate = parts[0].trim();
                if (parts.length > 1) {
                    this.endDate = parts[1].trim();
                }
            } else {
                this.startDate = date;
            }
        }
    }

}
