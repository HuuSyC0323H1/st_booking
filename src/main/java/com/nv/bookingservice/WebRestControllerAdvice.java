package com.nv.bookingservice;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.infrastructure.exception.*;
import com.nv.bookingservice.service.MessageTemplateService;
import jakarta.annotation.Resource;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.crossstore.ChangeSetPersister;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.TransactionSystemException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * @author dupd
 */
@RestControllerAdvice
@Slf4j
public class WebRestControllerAdvice {

    @Resource
    private MessageTemplateService messageTemplateService;

    @ExceptionHandler
    public ResponseEntity<ExceptionResponse> badRequest(ResourceViolation ex) {
        List<String> errors = new ArrayList<>();
        errors.add(ex.getMessage());
        ExceptionResponse result = new ExceptionResponse();
        result.setErrors(errors);
        log.error(ex.getMessage(), ex);
        return new ResponseEntity(result, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(NVException.class)
    public ResponseEntity<ResponseObject> nvExceptionHandle(NVException ex) {
        ResponseObject result = new ResponseObject();
        result.setErrorCode(ex.getMessage());
        result.setMessage(messageTemplateService.messageTemplate(ex.getMessage()));
        log.error(ex.getMessage(), ex);
        return new ResponseEntity(result, HttpStatus.BAD_REQUEST);
    }

    /**
     * Throw error message with ResourceNotFound
     * @param ex
     * @return Http status and error message
     */
    @ExceptionHandler
    public ResponseEntity<ExceptionResponse> notFound(ResourceNotFound ex) {
        List<String> errors = new ArrayList<>();
        errors.add(ex.getMessage());
        ExceptionResponse result = new ExceptionResponse();
        result.setErrors(errors);
        log.error(ex.getMessage(), ex);
        return new ResponseEntity(result, HttpStatus.BAD_REQUEST);
    }


    /**
     * Throw error message with JsonMappingException
     * @param ex
     * @return Http status and error message
     */
    @ExceptionHandler(JsonMappingException.class)
    public ResponseEntity<ExceptionResponse> validationFailedResponse(JsonMappingException ex) {
        List<String> errors = new ArrayList<>();
        errors.add(ex.getMessage());
        ExceptionResponse result = new ExceptionResponse();
        result.setErrors(errors);
        log.error(ex.getMessage(), ex);
        return new ResponseEntity(result, HttpStatus.BAD_REQUEST);
    }

    /**
     * Throw error message with MethodArgumentNotValidException
     * @param ex
     * @return Http status and error message
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ExceptionResponse> validationFailedResponse(MethodArgumentNotValidException ex) {
        List<KeyValuePair> errors = new ArrayList<>();

        for (org.springframework.validation.FieldError fieldError: ex.getBindingResult().getFieldErrors()) {
            errors.add(new KeyValuePair(fieldError.getField(), fieldError.getDefaultMessage()));
        }
        ExceptionResponse result = new ExceptionResponse();
        result.setErrors(errors);
        log.error(ex.getMessage(), ex);
        return new ResponseEntity(result, HttpStatus.BAD_REQUEST);
    }

    /**
     * Throw error message with MethodArgumentTypeMismatchException
     * @param ex
     * @return Http status and error message
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ExceptionResponse> validationFailedResponse(MethodArgumentTypeMismatchException ex) {
        List<String> errors = new ArrayList<>();
        errors.add(ex.getLocalizedMessage());
        ExceptionResponse result = new ExceptionResponse();
        result.setErrors(errors);
        log.error(ex.getMessage(), ex);
        return new ResponseEntity(result, HttpStatus.BAD_REQUEST);
    }

    /**
     * Throw error message with internal server error
     * @param ex
     * @return Http status and error message
     */
    @ExceptionHandler
    public ResponseEntity<ExceptionResponse> internalServerError(Exception ex) {
        List<String> errors = new ArrayList<>();
        errors.add("Internal server error");
        ExceptionResponse result = new ExceptionResponse();
        result.setErrors(errors);
        log.error(ex.getMessage(), ex);
        return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Throw error message with IllegalArgumentException
     * @param ex
     * @return Http status and error message
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ExceptionResponse> illegalArgumentResponse(IllegalArgumentException ex) {
        List<String> errors = new ArrayList<>();
        errors.add("Illegal Argument Exception");
        ExceptionResponse result = new ExceptionResponse();
        result.setErrors(errors);
        log.error(ex.getMessage(), ex);
        return new ResponseEntity(result, HttpStatus.BAD_REQUEST);
    }

    /**
     * This is method that it will be return for client when file not found on server
     * @return Http status and error message
     */
    @ExceptionHandler(ChangeSetPersister.NotFoundException.class)
    public ResponseEntity<ExceptionResponse> fileNotFoundExceptionHandler(ChangeSetPersister.NotFoundException ex) {
        List<String> errors = new ArrayList<>();
        errors.add("NOT FOUND");
        ExceptionResponse result = new ExceptionResponse();
        result.setErrors(errors);
        log.error(ex.getMessage() , ex);
        return new ResponseEntity(result, HttpStatus.NOT_FOUND);
    }

    /**
     * This is method that it will be return for client when null pointer exception
     * @param ex
     * @return Http status and error message
     */
    @ExceptionHandler(NullPointerException.class)
    public ResponseEntity<ExceptionResponse> nullPointerExceptionHandler(NullPointerException ex) {
        List<String> errors = new ArrayList<>();
        errors.add("Missing params");
        ExceptionResponse result = new ExceptionResponse();
        result.setErrors(errors);
        log.error(ex.getMessage() , ex);
        return new ResponseEntity(result, HttpStatus.BAD_REQUEST);
    }

    /**
     * This is method that it will be return for client when file than more size allow
     * @param ex
     * @return Http status and error message
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ExceptionResponse> maxUploadSizeExceededExceptionHandler(MaxUploadSizeExceededException ex) {
        List<String> errors = new ArrayList<>();
        errors.add("Max Upload Size Exceeded Exception");
        ExceptionResponse result = new ExceptionResponse();
        result.setErrors(errors);
        log.error(ex.getMessage() , ex);
        return new ResponseEntity(result, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ServletRequestBindingException.class)
    public ResponseEntity<ExceptionResponse> servletRequestBindingExceptionHandler(ServletRequestBindingException ex) {
        List<String> errors = new ArrayList<>();
        errors.add("Missing request header");
        ExceptionResponse result = new ExceptionResponse();
        result.setErrors(errors);
        return new ResponseEntity(result, HttpStatus.BAD_REQUEST);
    }

    /**
     * This is method that it will be return for client when can not commit data into database
     * @param ex
     * @return Http status and error message
     */
    @ExceptionHandler(TransactionSystemException.class)
    public ResponseEntity<ExceptionResponse> commitExceptionHandler(TransactionSystemException ex) {
        List<String> errors = new ArrayList<>();
        errors.add(ex.getMessage());
        ExceptionResponse result = new ExceptionResponse();
        result.setErrors(errors);
        return new ResponseEntity(result, HttpStatus.BAD_REQUEST);
    }

    /**
     * This is method that it will be return for client when not found data in database
     * @return
     */
    @ExceptionHandler(EntityNotFoundException.class)
    public static ResponseEntity<ExceptionResponse> entityNotFoundExceptionHandler() {
        List<String> errors = new ArrayList<>();
        errors.add("BAD_REQUEST");
        ExceptionResponse result = new ExceptionResponse();
        result.setErrors(errors);
        return new ResponseEntity(result, HttpStatus.BAD_REQUEST);
    }

    /**
     * This is method that it will be return for client when io exception
     * @return
     */
    @ExceptionHandler(IOException.class)
    public static ResponseEntity<ExceptionResponse> ioExceptionHandler(IOException ex) {
        List<String> errors = new ArrayList<>();
        errors.add(ex.getMessage());
        ExceptionResponse result = new ExceptionResponse();
        result.setErrors(errors);
        return new ResponseEntity(result, HttpStatus.BAD_REQUEST);
    }

    /**
     * This is method that it will be return for client when business exception
     * @return
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ResponseObject> BusinessExceptionHandle(BusinessException ex) {
        ResponseObject result = new ResponseObject();
        result.setErrorCode(ex.getMessage());
        result.setMessage(messageTemplateService.getMessageTemplate(ex.getMessage(), "vi"));
        log.error(ex.getMessage(), ex);
        return new ResponseEntity(result, HttpStatus.BAD_REQUEST);
    }
}
