package com.nv.bookingservice.api.forms;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author Tieppv
 * @date 6/9/2025 - 11:43 AM
 * Description:
 */
@Data
@Accessors(chain = true)
public class PaymentRequestForm {
    private Long userId;

    private String username;

    private String mobile;

    private String email;

    private String fullname;

    private String orderCode;

    private String orderType;

    private String vnpOrderTypeCode;

    private String orderInfo;

    private Long amount;

    private String paymentGWCode;

    private String paymentMethodCode;

    private String langCode;

    private Long discount;
}
