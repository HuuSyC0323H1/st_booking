package com.nv.bookingservice.api.view.ticket;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.nv.bookingservice.api.view.OrderView;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author Tieppv
 * @date 11/3/2025 - 2:39 AM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Data
public class OrderGroupView {
    private String groupId;
    private Double totalPrice;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    private String status;
    private List<OrderView> orders;
}
