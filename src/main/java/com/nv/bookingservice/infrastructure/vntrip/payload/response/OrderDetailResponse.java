package com.nv.bookingservice.infrastructure.vntrip.payload.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author Tieppv
 * @date 4/25/2025 - 4:57 PM
 * Description:
 */
@Data
public class OrderDetailResponse {
    @JsonProperty("status")
    private Integer status;

    @JsonProperty("message")
    private String message;

    @JsonProperty("token")
    private String token;

    @JsonProperty("transaction_id")
    private String transactionId;

    @JsonProperty("currency")
    private String currency;

    @JsonProperty("final_price")
    private Long finalPrice;

    @JsonProperty("expiry_time")
    private Long expiryTime;

    @JsonProperty("order_code")
    private String orderCode;

    @JsonProperty("order_status")
    private String orderStatus;

    @JsonProperty("rooms")
    private Integer rooms;

    @JsonProperty("nights")
    private Integer nights;

    @JsonProperty("check_in_date")
    private Date checkInDate;

    @JsonProperty("check_out_date")
    private Date checkOutDate;

    @JsonProperty("room_name")
    private String roomName;

    @JsonProperty("max_adult")
    private Integer maxAdult;

    @JsonProperty("max_children")
    private Integer maxChildren;

    public final class OrderData {
        private String token;
        private String transactionId;
    }
}
