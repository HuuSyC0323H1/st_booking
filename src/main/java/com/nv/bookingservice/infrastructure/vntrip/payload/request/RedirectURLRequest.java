package com.nv.bookingservice.infrastructure.vntrip.payload.request;

import com.nv.bookingservice.infrastructure.constants.Message;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * @author Tieppv
 * @date 4/23/2025 - 4:33 PM
 * Description: RedirectURL body request
 */
@Data
public class RedirectURLRequest {
    private Object data;

    private String partnerId;
    private String email;
    private String phoneNumber;

    @Schema(description = "Loại booking", example = "hotel")
    @NotBlank(message = Message.NOT_EMPTY)
    private String type;


}
