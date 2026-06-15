package org.kiyoshi87.devradar.collector.greenhouse.dto;

import java.util.List;

public record GreenhouseBoardResponse(
        List<GreenhouseJobResponse> jobs,
        GreenhouseMetaData metaData
) {
}
