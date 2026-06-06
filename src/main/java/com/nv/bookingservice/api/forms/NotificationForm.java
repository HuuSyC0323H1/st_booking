package com.nv.bookingservice.api.forms;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class NotificationForm {

    private String type;
    private Long userId;
    private List<Long> userIds;
    private List<Map<String, Object>> accounts;
    private String code;
    private String orderCode;
    private List<String> orderCodes;
    private String langCode;
    private String reason;
    private String info;
}
