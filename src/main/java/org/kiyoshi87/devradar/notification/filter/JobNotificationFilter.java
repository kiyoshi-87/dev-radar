package org.kiyoshi87.devradar.notification.filter;

import io.micrometer.common.util.StringUtils;
import lombok.experimental.UtilityClass;
import org.kiyoshi87.devradar.discord.model.JobNotificationDto;

import static org.kiyoshi87.devradar.job.constants.JobRolesKeywordConstants.ENGINEERING_KEYWORDS;

@UtilityClass
public class JobNotificationFilter {
    public static boolean isSdeJob(JobNotificationDto jobNotifications) {
        String title = jobNotifications.title();

        if (StringUtils.isBlank(title)) {
            return false;
        }

        return ENGINEERING_KEYWORDS.stream()
                .map(String::toLowerCase)
                .anyMatch(title.toLowerCase()::contains);
    }

    // NOTE: for future use case
    public static boolean isLocationJob(JobNotificationDto jobNotificationDto, String location) {
        String jobLocation = jobNotificationDto.location();

        if (StringUtils.isBlank(jobLocation) || StringUtils.isBlank(location)) {
            return false;
        }

        return jobLocation.toLowerCase().contains(location.toLowerCase());
    }
}
