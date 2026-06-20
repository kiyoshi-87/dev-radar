package org.kiyoshi87.devradar.job.dto;

import lombok.Getter;

@Getter
public enum JobSource {
    GREENHOUSE("greenhouse", "green", -16755968),
    UNKNOWN("unknown", "gray", -8355712);

    private final String source;
    private final String colorName;
    private final int colorValue;

    JobSource(String source, String colorName, int colorValue) {
        this.source = source;
        this.colorName = colorName;
        this.colorValue = colorValue;
    }

    public static int getColor(String source) {
        if (source == null) {
            return UNKNOWN.colorValue;
        }

        String s = source.trim().toLowerCase();

        if (s.isEmpty()) {
            return UNKNOWN.colorValue;
        }

        for (JobSource value : JobSource.values()) {
            if (value.source.equalsIgnoreCase(s) || value.colorName.equalsIgnoreCase(s)) {
                return value.colorValue;
            }
        }

        return UNKNOWN.colorValue;
    }
}
