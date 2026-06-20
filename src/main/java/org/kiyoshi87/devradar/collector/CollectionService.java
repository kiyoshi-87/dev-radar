package org.kiyoshi87.devradar.collector;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.kiyoshi87.devradar.discord.model.JobNotificationDto;
import org.kiyoshi87.devradar.job.dto.CollectedJobsDto;
import org.kiyoshi87.devradar.job.dto.JobSource;
import org.kiyoshi87.devradar.job.entity.JobEntity;
import org.kiyoshi87.devradar.job.mapper.JobMapper;
import org.kiyoshi87.devradar.job.repository.JobRepository;
import org.kiyoshi87.devradar.notification.NotificationService;
import org.kiyoshi87.devradar.notification.filter.JobNotificationFilter;
import org.kiyoshi87.devradar.notification.mapper.NotificationMapper;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class CollectionService {

    private final List<JobCollector> jobCollectors;
    private final JobRepository jobRepository;
    private final JobMapper jobMapper;
    private final NotificationService notificationService;
    private final NotificationMapper notificationMapper;

    @Transactional
    public void collectJobs() {
        jobCollectors.forEach(this::processCollector);
    }

    private void processCollector(JobCollector collector) {
        log.info("{} Starting collector", collector.source());
        List<CollectedJobsDto> jobs = collector.collect();

        saveNewJobs(jobs);
    }

    private void saveNewJobs(List<CollectedJobsDto> collectedJobs) {
        if (collectedJobs.isEmpty()) {
            return;
        }

        JobSource source = collectedJobs.getFirst().source();

        Map<String, CollectedJobsDto> uniqueJobs =
                collectedJobs.stream()
                        .collect(Collectors.toMap(
                                CollectedJobsDto::externalId,
                                Function.identity(),
                                (first, second) -> first
                        ));

        Collection<CollectedJobsDto> jobs = uniqueJobs.values();

        Set<String> incomingIds = jobs.stream()
                .map(CollectedJobsDto::externalId)
                .collect(Collectors.toSet());

        Set<String> existingIds = jobRepository.findExistingExternalIds(source, incomingIds);

        List<JobEntity> jobEntities = jobs.stream()
                .filter(job ->
                        !existingIds.contains(
                                job.externalId()
                        )
                )
                .map(jobMapper::toJobEntity)
                .toList();

        if (jobEntities.isEmpty()) {
            log.info("No new jobs found for {}", source);
            return;
        }

        log.info("[{}] Saved {} new jobs", source, jobEntities.size());

        List<JobEntity> savedJobs = jobRepository.saveAll(jobEntities);

        List<JobNotificationDto> jobNotifications = notificationMapper.toJobNotificationDto(savedJobs)
                .stream()
                .filter(JobNotificationFilter::isSdeJob)
                .toList();

        notificationService.notifyJobs(jobNotifications);
    }
}
