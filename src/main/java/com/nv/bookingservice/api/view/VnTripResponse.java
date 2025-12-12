package com.nv.bookingservice.api.view;


import com.nv.bookingservice.infrastructure.vntrip.constants.VnTripResponseCode;
import lombok.Getter;
import lombok.Setter;


/**
 * @author Tieppv
 * @date 10/9/2025 - 9:58 AM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Getter
@Setter
public class VnTripResponse {
    private String code;
    private String message;

    public VnTripResponse(VnTripResponseCode codeEnum) {
        this.code = codeEnum.getCode();
        this.message = codeEnum.getMessage();
    }
}
