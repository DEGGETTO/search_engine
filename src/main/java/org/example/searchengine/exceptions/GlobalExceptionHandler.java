package org.example.searchengine.exceptions;

import lombok.extern.slf4j.Slf4j;
import org.example.searchengine.dto.ApiControllerResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiControllerResponse> IllegalArgumentExceptionResponse(IllegalArgumentException e) {
        log.info(e.getMessage());
        return ResponseEntity.
                status(HttpStatus.BAD_REQUEST)
                .body(ApiControllerResponse.failure(e.getMessage()));
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApiControllerResponse> runtimeExceptionResponse(RuntimeException e) {
        log.info(e.getMessage());
        return ResponseEntity.
                status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiControllerResponse.failure(e.getMessage()));
    }

}
