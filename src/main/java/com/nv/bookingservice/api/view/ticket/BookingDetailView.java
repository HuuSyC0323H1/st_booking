package com.nv.bookingservice.api.view.ticket;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.nv.bookingservice.api.view.product.PackageSurchargeView;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@SuppressWarnings("java:S1068")
@Data
@JsonInclude(JsonInclude.Include.ALWAYS)
public class BookingDetailView {
    private List<OrderCard> orders;
    private BigDecimal          paymentAmount;

    @Getter
    @Setter
    @JsonIgnoreProperties(ignoreUnknown = true)
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class OrderCard {
        private Long         productId;
        private String       productName;
        private String       thumbnail;
        private String       orderCode;
        private String       productPackageName;
        private Long         productPackageId;
        private String       checkInDate;
        private List<PackageSurchargeView.SurchargeChildView> surcharges;
        private List<Ticket> tickets;
        private Double       discountAmount;
        private BigDecimal       totalAmount;
    }

    @Getter
    @Setter
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Ticket {
        private Integer quantity;
        private Long    idClassify;
        private String  classify;
        private BigDecimal price;
    }
}
