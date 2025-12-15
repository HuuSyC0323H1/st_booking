package com.nv.bookingservice.infrastructure.exception;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ExceptionResponse<T> {

    private boolean success = false;
    private String errorCode;
    private String message;
    private List<T> errors;

    public ExceptionResponse() {}

    public ExceptionResponse(String errorCode, String message, List<T> errors) {
        this.errorCode = errorCode;
        this.message = message;
        this.errors = errors;
    }

}