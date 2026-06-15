package org.kiyoshi87.devradar.exception;

import lombok.Builder;

import java.time.Instant;

@Builder
public record ApiErrorResponseDto(
        String code,
        String message,
        Instant timestamp
) {
}
