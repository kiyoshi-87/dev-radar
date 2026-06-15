package org.kiyoshi87.devradar.job.dto;

import lombok.Builder;

import java.time.Instant;

@Builder
public record CollectedJobsDto(
        String title,
        String company,
        String location,
        String url,
        String externalId,
        JobSource source,
        Instant postedAt
) {
}
