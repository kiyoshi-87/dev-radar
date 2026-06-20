package org.kiyoshi87.devradar.collector.greenhouse;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.kiyoshi87.devradar.collector.JobCollector;
import org.kiyoshi87.devradar.collector.greenhouse.dto.GreenhouseBoardDto;
import org.kiyoshi87.devradar.collector.greenhouse.dto.GreenhouseBoardResponse;
import org.kiyoshi87.devradar.collector.greenhouse.dto.GreenhouseJobResponse;
import org.kiyoshi87.devradar.job.dto.CollectedJobsDto;
import org.kiyoshi87.devradar.job.dto.JobSource;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

import static org.kiyoshi87.devradar.collector.greenhouse.constants.GreenhouseBoardConstants.GREENHOUSE_BOARDS;
import static org.kiyoshi87.devradar.job.dto.JobSource.GREENHOUSE;

@Component
@Slf4j
@RequiredArgsConstructor
public class GreenhouseCollector
        implements JobCollector {

    private final GreenhouseRestClient restClient;

    @Override
    public JobSource source() {
        return GREENHOUSE;
    }

    @Override
    public List<CollectedJobsDto> collect() {
        log.info("[GREENHOUSE] Collecting jobs...");

        List<CollectedJobsDto> collectedJobs = new ArrayList<>();

        for (GreenhouseBoardDto board : GREENHOUSE_BOARDS) {
            try {
                GreenhouseBoardResponse response = restClient.getJobs(board.boardToken());
                collectedJobs.addAll(
                        response.jobs().stream()
                                .map(this::toCollectedJob)
                                .toList()
                );
            } catch (Exception e) {
                log.error("Failed to process board {}", board.boardToken(), e);
            }
        }

        log.info("[GREENHOUSE] Collection completed");

        return collectedJobs;
    }

    private CollectedJobsDto toCollectedJob(GreenhouseJobResponse job) {
        return CollectedJobsDto.builder()
                .title(job.title())
                .company(job.companyName())
                .location(job.location() != null ? job.location().name() : null)
                .url(job.absoluteUrl())
                .externalId(String.valueOf(job.id()))
                .source(JobSource.GREENHOUSE)
                .postedAt(job.updatedAt())
                .build();
    }
}
