package org.kiyoshi87.devradar.collector;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class JobCollectionScheduler {

    private final CollectionService collectionService;

    @Scheduled(
            initialDelay = 60_000,
            fixedDelay = 15 * 60 * 1000
    )
    public void scheduleCollectJobs() {
        log.info("Starting job collection scheduler");

        collectionService.collectJobs();
    }
}
