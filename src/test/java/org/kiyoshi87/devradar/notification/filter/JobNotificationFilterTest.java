package org.kiyoshi87.devradar.notification.filter;

import org.junit.jupiter.api.Test;
import org.kiyoshi87.devradar.discord.model.JobNotificationDto;

import static org.assertj.core.api.Assertions.assertThat;

class JobNotificationFilterTest {

    @Test
    void shouldReturnTrueWhenTitleContainsEngineeringKeyword() {
        JobNotificationDto job = JobNotificationDto.builder()
                .title("Senior Backend Engineer")
                .build();

        assertThat(JobNotificationFilter.isSdeJob(job)).isTrue();
    }

    @Test
    void shouldReturnFalseWhenTitleDoesNotContainEngineeringKeyword() {
        JobNotificationDto job = JobNotificationDto.builder()
                .title("Product Manager")
                .build();

        assertThat(JobNotificationFilter.isSdeJob(job)).isFalse();
    }

    @Test
    void shouldReturnFalseWhenTitleIsNull() {
        JobNotificationDto job = JobNotificationDto.builder()
                .title(null)
                .build();

        assertThat(JobNotificationFilter.isSdeJob(job)).isFalse();
    }
}
