package org.kiyoshi87.devradar.discord.model;

import lombok.Builder;
import org.kiyoshi87.devradar.job.dto.JobSource;

import java.time.Instant;

@Builder
public record JobNotificationDto(
        String title,
        String company,
        String location,
        String url,
        JobSource source,
        Instant postedAt
) {
}
