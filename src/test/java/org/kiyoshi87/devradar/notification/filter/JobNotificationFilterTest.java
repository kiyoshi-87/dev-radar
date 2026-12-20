package org.kiyoshi87.devradar.notification.filter;

import org.junit.jupiter.api.Test;
import org.kiyoshi87.devradar.notification.JobNotification;

import static org.assertj.core.api.Assertions.assertThat;

class JobNotificationFilterTest {

    @Test
    void shouldReturnTrueWhenTitleContainsEngineeringKeyword() {
        JobNotification job = JobNotification.builder()
                .title("Senior Backend Engineer")
                .build();

        assertThat(JobNotificationFilter.isSdeJob(job)).isTrue();
    }

    @Test
    void shouldReturnFalseWhenTitleDoesNotContainEngineeringKeyword() {
        JobNotification job = JobNotification.builder()
                .title("Product Manager")
                .build();

        assertThat(JobNotificationFilter.isSdeJob(job)).isFalse();
    }

    @Test
    void shouldReturnFalseWhenTitleIsNull() {
        JobNotification job = JobNotification.builder()
                .title(null)
                .build();

        assertThat(JobNotificationFilter.isSdeJob(job)).isFalse();
    }
}
