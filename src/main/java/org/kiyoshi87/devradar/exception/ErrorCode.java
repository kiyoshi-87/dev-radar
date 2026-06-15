package org.kiyoshi87.devradar.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    INTERNAL_SERVER_ERROR("500", HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred"),
    JOB_NOT_FOUND("404", HttpStatus.NOT_FOUND, "Job not found"),
    COLLECTOR_FAILURE("501", HttpStatus.INTERNAL_SERVER_ERROR, "Failed to collect jobs"),
    DISCORD_NOTIFICATION_FAILED("02", HttpStatus.INTERNAL_SERVER_ERROR, "Failed to send Discord notification"),
    INVALID_REQUEST("400", HttpStatus.BAD_REQUEST, "Invalid request"),
    EXTERNAL_SERVICE_ERROR("503", HttpStatus.INTERNAL_SERVER_ERROR, "External service error");

    private final String code;
    private final HttpStatus status;
    private final String message;
}
