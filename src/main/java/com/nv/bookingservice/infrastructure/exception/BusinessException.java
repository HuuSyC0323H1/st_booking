package com.nv.bookingservice.infrastructure.exception;


/**
 * @author Tieppv
 * @date 3/11/2025
 * Description:
 */
public class BusinessException extends BaseException {

    private final transient ErrorCode errorCode;

    public BusinessException(String message) {
        super(message);
        this.errorCode = null;
    }

    public BusinessException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }

    public BusinessException(String message, Object... arrs) {
        super(message, arrs);
        this.errorCode = null;
    }

    public BusinessException(String message, Throwable t) {
        super(message, t);
        this.errorCode = null;
    }

    public BusinessException(String message, Throwable t, Object... arrs) {
        super(message, t, arrs);
        this.errorCode = null;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }
}
