package org.kiyoshi87.devradar.collector;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.kiyoshi87.devradar.job.dto.CollectedJobsDto;
import org.kiyoshi87.devradar.job.entity.JobEntity;
import org.kiyoshi87.devradar.job.mapper.JobMapper;
import org.kiyoshi87.devradar.job.repository.JobRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class CollectionService {

    private final List<JobCollector> jobCollectors;
    private final JobRepository jobRepository;
    private final JobMapper jobMapper;

    @Transactional
    public void collectJobs() {
        jobCollectors.forEach(this::processCollector);
    }

    private void processCollector(JobCollector collector) {
        log.info("{} Starting collector", collector.source());

        List<CollectedJobsDto> jobs = collector.collect();

        log.info("Collector {} returned {} jobs", collector.source(), jobs.size());

        jobs.forEach(this::saveIfNew);
    }

    private void saveIfNew(CollectedJobsDto collectedJob) {
        boolean exists = jobRepository
                .existsBySourceAndExternalId(collectedJob.source(), collectedJob.externalId()); // TODO: Think of a better way to do this

        if (exists) {
            log.debug("Skipping duplicate job {}", collectedJob.externalId());
            return;
        }

        JobEntity entity = jobMapper.toJobEntity(collectedJob);
        jobRepository.save(entity);

        log.info("Saved new job {} - {}", collectedJob.company(), collectedJob.title());
    }
}
