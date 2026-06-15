package org.kiyoshi87.devradar.job.dto;

public enum JobSource {
    GREENHOUSE("greenhouse");

    final String value;

    JobSource(String value) {
        this.value = value;
    }
}
