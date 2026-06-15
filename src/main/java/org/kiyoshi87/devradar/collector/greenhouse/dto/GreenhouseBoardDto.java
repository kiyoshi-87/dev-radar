package org.kiyoshi87.devradar.collector.greenhouse.dto;

import lombok.Builder;

@Builder
public record GreenhouseBoardDto(
        String companyName,
        String boardToken
) {
}
