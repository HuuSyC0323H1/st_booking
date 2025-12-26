package com.nv.bookingservice.api.forms.product;

import com.nv.bookingservice.infrastructure.constants.Message;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ApproveForm {
    @NotNull(message = Message.NOT_NULL)
    private Long id;
    @NotNull(message = Message.NOT_NULL)
    private Integer status;
    private String reason;
}
