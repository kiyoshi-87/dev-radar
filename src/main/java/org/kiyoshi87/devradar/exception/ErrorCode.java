package org.kiyoshi87.devradar.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {

    INTERNAL_SERVER_ERROR("500", HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred"),
    JOB_NOT_FOUND_ERROR("404", HttpStatus.NOT_FOUND, "Job not found"),
    COLLECTOR_FAILURE_ERROR("501", HttpStatus.INTERNAL_SERVER_ERROR, "Failed to collect jobs"),
    DISCORD_NOTIFICATION_ERROR("502", HttpStatus.INTERNAL_SERVER_ERROR, "Failed to send Discord notification"),
    DISCORD_CHANNEL_NOT_FOUND_ERROR("500", HttpStatus.INTERNAL_SERVER_ERROR, "Discord channel not found"),
    INVALID_REQUEST("400", HttpStatus.BAD_REQUEST, "Invalid request"),
    EXTERNAL_SERVICE_ERROR("503", HttpStatus.INTERNAL_SERVER_ERROR, "External service error"),
    DISCORD_BEAN_SERVICE_ERROR("503", HttpStatus.INTERNAL_SERVER_ERROR, "Error Creating Discord Bean");

    private final String code;
    private final HttpStatus status;
    private final String message;

    ErrorCode(String code, HttpStatus status, String message) {
        this.code = code;
        this.status = status;
        this.message = message;
    }
}
