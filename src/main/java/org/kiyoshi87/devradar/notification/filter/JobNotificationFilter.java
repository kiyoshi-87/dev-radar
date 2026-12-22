package org.kiyoshi87.devradar.notification.filter;

import io.micrometer.common.util.StringUtils;
import lombok.experimental.UtilityClass;
import org.kiyoshi87.devradar.notification.JobNotification;

import java.util.Locale;

import static org.kiyoshi87.devradar.job.constants.JobRolesKeywordConstants.ENGINEERING_KEYWORDS;

@UtilityClass
public class JobNotificationFilter {
    public static boolean isSdeJob(JobNotification jobNotification) {
        String title = jobNotification.title();

        if (StringUtils.isBlank(title)) {
            return false;
        }

        String normalizedTitle = title.toLowerCase(Locale.ROOT);
        for (int i = 0; i < ENGINEERING_KEYWORDS.size() - 1; i++) {
            String keyword = ENGINEERING_KEYWORDS.get(i).toLowerCase(Locale.ROOT);
            if (normalizedTitle.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    // NOTE: for future use case
    public static boolean isLocationJob(JobNotification jobNotification, String location) {
        String jobLocation = jobNotification.location();

        if (StringUtils.isBlank(jobLocation) || StringUtils.isBlank(location)) {
            return false;
        }

        return jobLocation.toLowerCase().contains(location.toLowerCase());
    }
}
