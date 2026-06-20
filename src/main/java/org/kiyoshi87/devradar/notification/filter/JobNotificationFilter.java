package org.kiyoshi87.devradar.notification.filter;

import lombok.experimental.UtilityClass;
import org.kiyoshi87.devradar.discord.model.JobNotificationDto;

import static org.kiyoshi87.devradar.job.constants.JobRolesKeywordConstants.ENGINEERING_KEYWORDS;

@UtilityClass
public class JobNotificationFilter {
    public static boolean isSdeJob(JobNotificationDto jobNotifications) {
        return ENGINEERING_KEYWORDS.contains(jobNotifications.title().toLowerCase());
    }
}
