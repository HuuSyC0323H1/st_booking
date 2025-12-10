package com.nv.bookingservice.infrastructure.exception;

import com.nv.bookingservice.infrastructure.constants.ErrorCode;

/**
 * @author Tieppv
 * @date 3/11/2025
 * Description:
 */
public class BusinessException extends BaseException {

    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(ErrorCode errorCode) {
        super(errorCode.toString());
    }

    public BusinessException(String message, Object... arrs) {
        super(message, arrs);
    }

    public BusinessException(String message, Throwable t) {
        super(message, t);
    }

    public BusinessException(String message, Throwable t, Object... arrs) {
        super(message, t, arrs);
    }
}
