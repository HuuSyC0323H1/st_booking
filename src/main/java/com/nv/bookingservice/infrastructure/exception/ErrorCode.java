package com.nv.bookingservice.infrastructure.exception;

import org.springframework.http.HttpStatus;

/**
 * @author Tieppv
 * @date 10/9/2025 - 11:25 AM
 * Description:
 */
public interface ErrorCode {
    String getCode();
    String getMessage();
    HttpStatus getStatus();
}
