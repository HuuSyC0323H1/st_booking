package com.nv.bookingservice.infrastructure.ezcloud.payload.response;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @author Tieppv
 * @date 10/22/2025 - 4:36 AM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Data
public class PaymentMethodResponse {
    private String code;
    private String logo;
    private String name;
    private String description;
    private List<Gateway> gateway;

    @Getter
    @Setter
    public static final class Gateway {
        private String code;
        private String logo;
        private String name;
        private String description;
    }
}
