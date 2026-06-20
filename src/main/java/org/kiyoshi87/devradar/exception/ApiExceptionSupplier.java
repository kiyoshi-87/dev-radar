package org.kiyoshi87.devradar.exception;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.function.Supplier;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ApiExceptionSupplier {

    public static Supplier<ApplicationException> jobNotFoundException() {
        return () -> new ApplicationException(ErrorCode.JOB_NOT_FOUND_ERROR);
    }

    public static Supplier<ApplicationException> collectorFailureException() {
        return () -> new ApplicationException(ErrorCode.COLLECTOR_FAILURE_ERROR);
    }

    public static Supplier<ApplicationException> greenhouseApiError() {
        return () -> new ApplicationException(ErrorCode.EXTERNAL_SERVICE_ERROR);
    }

    public static Supplier<ApplicationException> discordChannelNotFoundError() {
        return () -> new ApplicationException(ErrorCode.DISCORD_CHANNEL_NOT_FOUND_ERROR);
    }
}
