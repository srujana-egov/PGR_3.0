package org.egov.pgr.web;

import lombok.extern.slf4j.Slf4j;
import org.egov.pgr.util.ResponseInfoFactory;
import org.egov.pgr.web.models.ErrorRes;
import org.egov.pgr.web.models.ResponseInfo;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.ArrayList;
import java.util.List;

/**
 * Global exception handler for PGR service
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    private final ResponseInfoFactory responseInfoFactory;

    public GlobalExceptionHandler(ResponseInfoFactory responseInfoFactory) {
        this.responseInfoFactory = responseInfoFactory;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorRes> handleValidationExceptions(MethodArgumentNotValidException ex) {
        log.error("Validation error occurred", ex);
        
        List<String> errors = new ArrayList<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.add(fieldName + ": " + errorMessage);
        });

        ErrorRes errorRes = ErrorRes.builder()
                .responseInfo(ResponseInfo.builder()
                        .status("failed")
                        .build())
                .errors(errors)
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorRes);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorRes> handleRuntimeException(RuntimeException ex) {
        log.error("Runtime error occurred", ex);
        
        ErrorRes errorRes = ErrorRes.builder()
                .responseInfo(ResponseInfo.builder()
                        .status("failed")
                        .build())
                .errors(List.of(ex.getMessage()))
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorRes);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorRes> handleGenericException(Exception ex) {
        log.error("Unexpected error occurred", ex);
        
        ErrorRes errorRes = ErrorRes.builder()
                .responseInfo(ResponseInfo.builder()
                        .status("failed")
                        .build())
                .errors(List.of("An unexpected error occurred"))
                .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorRes);
    }
}
