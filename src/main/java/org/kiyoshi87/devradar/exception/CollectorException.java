package org.kiyoshi87.devradar.exception;

public class CollectorException extends ApplicationException {
    public CollectorException(String source, Throwable cause) {
        super(ErrorCode.COLLECTOR_FAILURE_ERROR, cause);
    }
}
