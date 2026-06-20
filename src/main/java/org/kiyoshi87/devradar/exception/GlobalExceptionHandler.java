package org.kiyoshi87.devradar.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(ApplicationException.class)
    public ResponseEntity<ApiErrorResponseDto> handleApplicationException(ApplicationException ex) {
        ErrorCode errorCode = ex.getErrorCode();

        return ResponseEntity
                .status(errorCode.getStatus())
                .body(
                        ApiErrorResponseDto.builder()
                                .code(errorCode.getCode())
                                .message(ex.getMessage())
                                .timestamp(Instant.now())
                                .build()
                );
    }

    @ExceptionHandler(InterruptedException.class)
    public ResponseEntity<ApiErrorResponseDto> handleInterruptedException(InterruptedException ex) {
        log.error("Interrupted exception", ex);
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(
                        ApiErrorResponseDto.builder()
                                .code(ErrorCode.DISCORD_BEAN_SERVICE_ERROR.getCode())
                                .message(ErrorCode.DISCORD_BEAN_SERVICE_ERROR.getMessage())
                                .timestamp(Instant.now())
                                .build()
                );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponseDto> handleUnexpectedException(Exception ex) {
        log.error("Unexpected exception", ex);

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(
                        ApiErrorResponseDto.builder()
                                .code(ErrorCode.INTERNAL_SERVER_ERROR.getCode())
                                .message(ErrorCode.INTERNAL_SERVER_ERROR.getMessage())
                                .timestamp(Instant.now())
                                .build()
                );
    }
}
