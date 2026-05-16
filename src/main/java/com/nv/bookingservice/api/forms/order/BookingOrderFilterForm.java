package com.nv.bookingservice.api.forms.order;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class BookingOrderFilterForm {

    private List<String> code;

    private String transactionCode;

    private String orderCode;

    private String regionId;

    private String startDate;

    private String endDate;

    private List<String> orderStatus;

    private String nameProduct;

    private Integer productPackageId;

    private String peopleOrder;

    private String phone;

    private String email;

    private List<Integer> productType;

    private String channel;

    private List<Integer> paymentStatus;

    private Double minPrice;

    private Double maxPrice;

    private String nameMerchant;

    private List<String> nameStaff;

    private Boolean isRequestPayment;

    private String checkInDate;
}
