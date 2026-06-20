package org.kiyoshi87.devradar.notification.mapper;

import org.kiyoshi87.devradar.discord.model.JobNotificationDto;
import org.kiyoshi87.devradar.job.entity.JobEntity;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class NotificationMapper {

    public List<JobNotificationDto> toJobNotificationDto(List<JobEntity> jobEntities) {
        return jobEntities.stream()
                .map(this::toJobNotificationDto)
                .toList();
    }

    private JobNotificationDto toJobNotificationDto(JobEntity jobEntity) {
        return JobNotificationDto.builder()
                .title(jobEntity.getTitle())
                .company(jobEntity.getCompany())
                .location(jobEntity.getLocation())
                .url(jobEntity.getUrl())
                .source(jobEntity.getSource())
                .postedAt(jobEntity.getPostedAt())
                .build();
    }
}
