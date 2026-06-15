package org.kiyoshi87.devradar;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.kiyoshi87.devradar.collector.JobCollector;
import org.kiyoshi87.devradar.job.dto.CollectedJobsDto;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class StartupRunner
        implements CommandLineRunner {

    private final JobCollector collector;

    @Override
    public void run(String... args) {

        List<CollectedJobsDto> jobs =
                collector.collect();

        log.info(
                "Collected {} jobs",
                jobs.size()
        );

        jobs.stream()
                .limit(5)
                .forEach(job ->
                        log.info(
                                "{} | {}",
                                job.company(),
                                job.title()
                        )
                );
    }
}
