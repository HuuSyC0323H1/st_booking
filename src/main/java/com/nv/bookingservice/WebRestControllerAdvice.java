package com.nv.bookingservice;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.infrastructure.constants.ErrorCode;
import com.nv.bookingservice.infrastructure.exception.*;
import com.nv.bookingservice.service.MessageTemplateService;
import com.nv.bookingservice.utils.Utils;
import jakarta.annotation.Resource;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.crossstore.ChangeSetPersister;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.transaction.TransactionSystemException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author dupd
 */
@RestControllerAdvice
@Slf4j
public class WebRestControllerAdvice {

    @Resource
    private MessageTemplateService messageTemplateService;

    private static final String LANGCODE = "langCode";
    private static final String LANGCODE_DB = "lang_code";

    @ExceptionHandler
    public ResponseEntity<ResponseObject> badRequest(ResourceViolation ex, WebRequest webRequest) {
        return new ResponseEntity<>(getExceptionResponse(ex, ex.getMessage(), webRequest), HttpStatus.BAD_REQUEST);
    }

    private <T extends Exception> ResponseObject getExceptionResponse(T t, String error, WebRequest webRequest) {
        ResponseObject response = new ResponseObject();
        response.setErrorCode(error);
        response.setMessage(messageTemplateService.getMessageTemplate(error, getLangCode(webRequest)));
        logError(t, error);
        return response;
    }

    private String getLangCode(WebRequest webRequest) {
        String langCode = "vi";
        if (webRequest != null) {
            if (webRequest.getParameter(LANGCODE_DB) != null) {
                langCode = webRequest.getParameter(LANGCODE_DB);
            }

            if (webRequest.getHeader(LANGCODE) != null) {
                langCode = webRequest.getHeader(LANGCODE);
            }
        }
        return langCode;
    }

    @ExceptionHandler(NVException.class)
    public ResponseEntity<ResponseObject> nvExceptionHandle(NVException ex, WebRequest webRequest) {
        String langCode = getLangCode(webRequest);

        ResponseObject result = new ResponseObject();
        if (ex.isResolvedMessage()) {
            result.setMessage(ex.getMessage());
            return new ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
        }
        result.setErrorCode(ex.getMessage() != null && !ex.getMessage().equals(ex.getMessage().toUpperCase()) ? null : ex.getMessage());
        String message;
        if (List.of("EXPIRED_JWT", "SC_UNAUTHORIZED").contains(ex.getMessage())) {
            message = messageTemplateService.getMessageTemplate(ex.getMessage(), langCode);
            result.setMessage(message);
            logError(ex, message);
            return new ResponseEntity<>(result, HttpStatus.UNAUTHORIZED);
        }
        message = messageTemplateService.getMessageTemplate(ex.getMessage(), langCode);
        result.setMessage(message);
        logError(ex, message);
        return new ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(AuthorizationDeniedException.class)
    public ResponseEntity<ResponseObject> nvExceptionHandle(AuthorizationDeniedException ex, HttpServletRequest request) {
        String langCode = Utils.getLangCode(request);

        ResponseObject result = new ResponseObject();
        result.setErrorCode("ACCESS_DENIED");
        String message = messageTemplateService.getMessageTemplate(ex.getMessage(), langCode);
        result.setMessage(message);
        logError(ex, message);
        return new ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
    }

    /**
     * Throw error message with ResourceNotFound
     * @param ex the exception thrown when the requested resource does not exist
     * @return Http status and error message
     */
    @ExceptionHandler
    public ResponseEntity<ResponseObject> notFound(ResourceNotFound ex, WebRequest webRequest) {
        return new ResponseEntity<>(getExceptionResponse(ex, ex.getMessage(), webRequest), HttpStatus.BAD_REQUEST);
    }


    /**
     * Throw error message with JsonMappingException
     * @param ex the JsonMappingException thrown when JSON cannot be mapped to the target object
     * @return Http status and error message
     */
    @ExceptionHandler(JsonMappingException.class)
    public ResponseEntity<ResponseObject> validationFailedResponse(JsonMappingException ex, WebRequest webRequest) {
        return new ResponseEntity<>(getExceptionResponse(ex, ex.getMessage(), webRequest), HttpStatus.BAD_REQUEST);
    }

    /**
     * Throw error message with MethodArgumentNotValidException
     * @param ex the MethodArgumentNotValidException thrown when request validation fails
     * @return Http status and error message
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ResponseObject> validationFailedResponse(MethodArgumentNotValidException ex, WebRequest webRequest) {
        FieldError firstError = ex.getBindingResult().getFieldError();
        List<Map<String, String>> errors = new ArrayList<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.add(Map.of(
                        "field", error.getField(),
                        "message", error.getDefaultMessage() != null ? error.getDefaultMessage() : "Invalid value"
                ))
        );
        ResponseObject response = getExceptionResponse(ex, firstError != null ? firstError.getDefaultMessage() : "VALIDATE_FAILED", webRequest);
        response.setData(errors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    /**
     * Throw error message with MethodArgumentTypeMismatchException
     * @param ex the MethodArgumentTypeMismatchException thrown when a request parameter has an invalid type
     * @return Http status and error message
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ResponseObject> validationFailedResponse(MethodArgumentTypeMismatchException ex, WebRequest webRequest) {
        String paramName = ex.getName();
        String requiredType = ex.getRequiredType() != null ? ex.getRequiredType().getSimpleName() : "unknown";
        List<String> errors = List.of("Parameter '" + paramName + "' must be of type " + requiredType);
        ResponseObject response = getExceptionResponse(ex, ErrorCode.INVALID_PARAMETER_TYPE.toString(), webRequest);
        response.setData(errors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    /**
     * Throw error message with internal server error
     * @param ex the exception that caused the internal server error
     * @return Http status and error message
     */
    @ExceptionHandler
    public ResponseEntity<ResponseObject> internalServerError(Exception ex, WebRequest webRequest) {
        ResponseObject response = getExceptionResponse(ex, ex.getMessage(), webRequest);
        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Throw error message with IllegalArgumentException
     * @param ex the IllegalArgumentException thrown when an illegal or invalid argument is provided
     * @return Http status and error message
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ResponseObject> illegalArgumentResponse(IllegalArgumentException ex, WebRequest webRequest) {
        List<String> errors = new ArrayList<>();
        errors.add("Illegal Argument Exception");
        ResponseObject response = getExceptionResponse(ex, ex.getMessage(), webRequest);
        response.setData(errors);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    /**
     * This is method that it will be return for client when file not found on server
     * @return Http status and error message
     */
    @ExceptionHandler(ChangeSetPersister.NotFoundException.class)
    public ResponseEntity<ResponseObject> fileNotFoundExceptionHandler(ChangeSetPersister.NotFoundException ex, WebRequest webRequest) {
        List<String> errors = new ArrayList<>();
        errors.add("NOT FOUND");
        ResponseObject responseObject = getExceptionResponse(ex, ex.getMessage(), webRequest);
        responseObject.setData(errors);
        return new ResponseEntity<>(responseObject, HttpStatus.NOT_FOUND);
    }

    /**
     * This is method that it will be return for client when null pointer exception
     * @param ex the NullPointerException that occurred during request processing
     * @return Http status and error message
     */
    @ExceptionHandler(NullPointerException.class)
    public ResponseEntity<ResponseObject> nullPointerExceptionHandler(NullPointerException ex, WebRequest webRequest) {
        List<String> errors = new ArrayList<>();
        errors.add("Missing params");
        ResponseObject responseObject = getExceptionResponse(ex, ex.getMessage(), webRequest);
        responseObject.setData(errors);
        return new ResponseEntity<>(responseObject, HttpStatus.BAD_REQUEST);
    }

    /**
     * This is method that it will be return for client when file than more size allow
     * @param ex exception thrown when file size limit is exceeded
     * @return Http status and error message
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ResponseObject> maxUploadSizeExceededExceptionHandler(MaxUploadSizeExceededException ex, WebRequest webRequest) {
        List<String> errors = new ArrayList<>();
        errors.add("Max Upload Size Exceeded Exception");
        ResponseObject responseObject = getExceptionResponse(ex, ex.getMessage(), webRequest);
        responseObject.setData(errors);
        return new ResponseEntity<>(responseObject, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ServletRequestBindingException.class)
    public ResponseEntity<ResponseObject> servletRequestBindingExceptionHandler(ServletRequestBindingException ex, WebRequest webRequest) {
        List<String> errors = new ArrayList<>();
        errors.add("Missing request header");
        ResponseObject responseObject = getExceptionResponse(ex, ex.getMessage(), webRequest);
        responseObject.setData(errors);
        return new ResponseEntity<>(responseObject, HttpStatus.BAD_REQUEST);
    }

    /**
     * This is method that it will be return for client when can not commit data into database
     * @param ex the exception thrown when data cannot be committed to the database
     * @return Http status and error message
     */
    @ExceptionHandler(TransactionSystemException.class)
    public ResponseEntity<ResponseObject> commitExceptionHandler(TransactionSystemException ex, WebRequest webRequest) {
        List<String> errors = new ArrayList<>();
        errors.add(ex.getMessage());
        ResponseObject responseObject = getExceptionResponse(ex, ex.getMessage(), webRequest);
        responseObject.setData(errors);
        return new ResponseEntity<>(responseObject, HttpStatus.BAD_REQUEST);
    }

    /**
     * This is method that it will be return for client when not found data in database
     * @return message error
     */
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ResponseObject> entityNotFoundExceptionHandler(WebRequest webRequest) {
        List<String> errors = new ArrayList<>();
        errors.add("BAD_REQUEST");
        ResponseObject responseObject = getExceptionResponse(new Exception("BAD_REQUEST"), "", webRequest);
        responseObject.setData(errors);
        return new ResponseEntity<>(responseObject, HttpStatus.BAD_REQUEST);
    }

    /**
     * This is method that it will be return for client when io exception
     * @return message error
     */
    @ExceptionHandler(IOException.class)
    public ResponseEntity<ResponseObject> ioExceptionHandler(IOException ex, WebRequest webRequest) {
        List<String> errors = new ArrayList<>();
        errors.add(ex.getMessage());
        ResponseObject responseObject = getExceptionResponse(ex, ex.getMessage(), webRequest);
        responseObject.setData(errors);
        return new ResponseEntity<>(responseObject, HttpStatus.BAD_REQUEST);
    }

    /**
     * This is method that it will be return for client when business exception
     * @return message error
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ResponseObject> businessExceptionHandle(BusinessException ex) {
        ResponseObject result = new ResponseObject();
        result.setErrorCode(ex.getMessage());
        result.setMessage(messageTemplateService.getMessageTemplate(ex.getMessage(), "vi"));
        logError(ex, null);
        return new ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ResponseObject> handleMissingParams(MissingServletRequestParameterException ex) {
        ResponseObject result = new ResponseObject();
        Map<String, String> messages = Map.of(
                "accommodationId", "Chưa có cơ sở lưu trú, hãy tạo cơ sở trước"
        );
        String msg = messages.getOrDefault(ex.getParameterName(), "Thiếu tham số bắt buộc: " + ex.getParameterName());
        result.setErrorCode("MISSING_PARAMETER");
        result.setMessage(msg);
        return new ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ResponseObject> handleMissingParams(HttpRequestMethodNotSupportedException ex, WebRequest webRequest) {
        ResponseObject result = new ResponseObject();
        String message = getMessageTemplate(ex.getMessage(), webRequest);
        result.setErrorCode("METHOD_NOT_ALLOWED");
        result.setMessage(message);
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(result);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ResponseObject> handleDataIntegrityViolationException(DataIntegrityViolationException ex, WebRequest webRequest) {
        ResponseObject result = new ResponseObject();
        String message;
        Throwable cause = ex;
        while (cause.getCause() != null && cause.getCause() != cause) {
            cause = cause.getCause();
        }

        if (cause.getMessage() != null && cause.getMessage().contains("Data too long for column 'name'")) {
            message = getMessageTemplate(ex.getMessage(), webRequest);
            result.setErrorCode("DATA_INVALID");
            result.setMessage(message);
        }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(result);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ResponseObject> handleBodyMissing(HttpMessageNotReadableException ex) {
        ResponseObject response = new ResponseObject();

        Throwable root = ex.getMostSpecificCause();
        String message;

        if (root instanceof com.fasterxml.jackson.databind.exc.InvalidFormatException ife) {
            message = String.format(
                    "Invalid value '%s' for field '%s' in field '%s'",
                    ife.getValue(),
                    ife.getPath().getLast().getFieldName(),
                    ife.getPath().getFirst().getFieldName()
            );
            log.warn("Invalid JSON format: {}", root.getMessage());
        } else if (root instanceof com.fasterxml.jackson.core.JsonParseException) {
            message = "Malformed JSON request";
            log.warn("Malformed JSON: {}", root.getMessage());
        } else {
            message = "Request body is missing or unreadable";
            log.warn("Request body unreadable: {}", ex.getMessage());
        }

        response.setMessage(message);
        return ResponseEntity.badRequest().body(response);
    }

    private String getMessageTemplate(String code, WebRequest webRequest) {
        String langCode = "vi";
        if (webRequest.getParameter(LANGCODE_DB) != null) {
            langCode = webRequest.getParameter(LANGCODE_DB);
        }

        if (webRequest.getHeader(LANGCODE) != null) {
            langCode = webRequest.getHeader(LANGCODE);
        }
        return messageTemplateService.getMessageTemplate(code, langCode);
    }

    private <T extends Exception> void logError(T t, String message) {
        log.error(message, t);
    }
}
