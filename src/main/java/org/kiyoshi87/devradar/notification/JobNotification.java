package org.kiyoshi87.devradar.notification;

import lombok.Builder;
import org.kiyoshi87.devradar.job.dto.JobSource;
import org.kiyoshi87.devradar.job.entity.JobEntity;

import java.time.Instant;

@Builder
public record JobNotification(
        Long id,
        String title,
        String company,
        String location,
        String url,
        JobSource source,
        Instant postedAt
) {
    public static JobNotification from(JobEntity jobEntity) {
        return new JobNotification(
                jobEntity.getId(),
                jobEntity.getTitle(),
                jobEntity.getCompany(),
                jobEntity.getLocation(),
                jobEntity.getUrl(),
                jobEntity.getSource(),
                jobEntity.getPostedAt()
        );
    }
}
