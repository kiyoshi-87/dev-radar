package org.kiyoshi87.devradar.job.dto;

import lombok.Getter;

@Getter
public enum JobSource {
    GREENHOUSE("greenhouse"),
    UNKNOWN("unknown");

    private final String source;

    JobSource(String source) {
        this.source = source;
    }
}
