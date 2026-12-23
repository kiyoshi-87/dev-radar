package org.kiyoshi87.devradar.notification.filter;

import io.micrometer.common.util.StringUtils;
import lombok.experimental.UtilityClass;
import org.kiyoshi87.devradar.notification.JobNotification;

import static org.kiyoshi87.devradar.job.constants.JobRolesKeywordConstants.ENGINEERING_KEYWORDS;

@UtilityClass
public class JobNotificationFilter {
    public static boolean isSdeJob(JobNotification jobNotification) {
        String title = jobNotification.title();

        if (StringUtils.isBlank(title)) {
            return false;
        }

        return ENGINEERING_KEYWORDS.stream()
                .map(String::toLowerCase)
                .anyMatch(title.toLowerCase()::contains);
    }

    // NOTE: for future use case
    public static boolean isLocationJob(JobNotification jobNotification, String location) {
        String jobLocation = jobNotification.location();

        if (StringUtils.isBlank(jobLocation) || StringUtils.isBlank(location)) {
            return false;
        }

        return jobLocation.toLowerCase().trim().equals(location.toLowerCase().trim());
    }
}
