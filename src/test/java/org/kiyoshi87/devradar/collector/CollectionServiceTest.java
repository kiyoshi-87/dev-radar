package org.kiyoshi87.devradar.collector;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.kiyoshi87.devradar.job.dto.CollectedJobsDto;
import org.kiyoshi87.devradar.job.dto.JobSource;
import org.kiyoshi87.devradar.job.entity.JobEntity;
import org.kiyoshi87.devradar.job.mapper.JobMapper;
import org.kiyoshi87.devradar.job.repository.JobRepository;
import org.kiyoshi87.devradar.notification.JobNotification;
import org.kiyoshi87.devradar.notification.JobNotifier;
import org.kiyoshi87.devradar.notification.NotificationResult;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CollectionServiceTest {

    @Mock
    private JobRepository jobRepository;

    @Test
    void shouldFilterNonSdeJobsAndMarkOnlySucceededIdsAsPostedToDiscord() {
        CollectedJobsDto sdeSuccess = collectedJob("ext-1", "Senior Software Engineer");
        CollectedJobsDto sdeFailure = collectedJob("ext-2", "Backend Developer");
        CollectedJobsDto nonSde = collectedJob("ext-3", "Product Manager");

        JobCollector collector = new JobCollector() {
            @Override
            public JobSource source() {
                return JobSource.GREENHOUSE;
            }

            @Override
            public List<CollectedJobsDto> collect() {
                return List.of(sdeSuccess, sdeFailure, nonSde);
            }
        };

        JobEntity savedSuccess = savedEntity(10L, "ext-1", "Senior Software Engineer");
        JobEntity savedFailure = savedEntity(20L, "ext-2", "Backend Developer");
        JobEntity savedNonSde = savedEntity(30L, "ext-3", "Product Manager");

        when(jobRepository.findExistingExternalIds(eq(JobSource.GREENHOUSE), anyCollection()))
                .thenReturn(Set.of());
        when(jobRepository.saveAll(org.mockito.ArgumentMatchers.anyList()))
                .thenReturn(List.of(savedSuccess, savedFailure, savedNonSde))
                .thenAnswer(invocation -> invocation.getArgument(0));

        RecordingJobNotifier fakeNotifier = new RecordingJobNotifier(
                new NotificationResult(List.of(10L), Map.of(20L, "Discord rate limited"))
        );

        CollectionService service = new CollectionService(
                List.of(collector),
                jobRepository,
                new JobMapper(),
                fakeNotifier
        );

        service.collectJobs();

        assertThat(fakeNotifier.receivedJobs)
                .extracting(JobNotification::id)
                .containsExactly(10L, 20L);

        assertThat(savedSuccess.isPostedToDiscord()).isTrue();
        assertThat(savedFailure.isPostedToDiscord()).isFalse();
        assertThat(savedNonSde.isPostedToDiscord()).isFalse();

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<JobEntity>> savedCaptor = ArgumentCaptor.forClass(List.class);
        verify(jobRepository, times(2)).saveAll(savedCaptor.capture());
        assertThat(savedCaptor.getAllValues().get(1))
                .extracting(JobEntity::getId)
                .containsExactly(10L);
    }

    private CollectedJobsDto collectedJob(String externalId, String title) {
        return CollectedJobsDto.builder()
                .externalId(externalId)
                .title(title)
                .company("Acme Corp")
                .location("Remote")
                .url("https://example.com/jobs/" + externalId)
                .source(JobSource.GREENHOUSE)
                .postedAt(Instant.parse("2026-01-01T00:00:00Z"))
                .build();
    }

    private JobEntity savedEntity(Long id, String externalId, String title) {
        return JobEntity.builder()
                .id(id)
                .externalId(externalId)
                .title(title)
                .company("Acme Corp")
                .location("Remote")
                .url("https://example.com/jobs/" + externalId)
                .source(JobSource.GREENHOUSE)
                .postedAt(Instant.parse("2026-01-01T00:00:00Z"))
                .postedToDiscord(false)
                .build();
    }

    private static final class RecordingJobNotifier implements JobNotifier {
        private final List<JobNotification> receivedJobs = new ArrayList<>();
        private final NotificationResult resultToReturn;

        private RecordingJobNotifier(NotificationResult resultToReturn) {
            this.resultToReturn = resultToReturn;
        }

        @Override
        public NotificationResult notifyJobs(List<JobNotification> jobs) {
            receivedJobs.addAll(jobs);
            return resultToReturn;
        }
    }
}
