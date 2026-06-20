package org.kiyoshi87.devradar.job.mapper;

import org.kiyoshi87.devradar.job.dto.CollectedJobsDto;
import org.kiyoshi87.devradar.job.dto.JobSource;
import org.kiyoshi87.devradar.job.entity.JobEntity;
import org.springframework.stereotype.Component;

@Component
public class JobMapper {

    public JobEntity toJobEntity(CollectedJobsDto collectedJob) {
        return JobEntity.builder()
                .title(collectedJob.title())
                .company(collectedJob.company())
                .location(collectedJob.location())
                .url(collectedJob.url())
                .source(collectedJob.source() != null ? collectedJob.source() : JobSource.UNKNOWN)
                .externalId(collectedJob.externalId())
                .postedAt(collectedJob.postedAt())
                .postedToDiscord(false)
                .build();
    }
}
