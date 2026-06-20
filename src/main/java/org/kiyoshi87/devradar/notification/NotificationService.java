package org.kiyoshi87.devradar.notification;

import org.kiyoshi87.devradar.discord.model.JobNotificationDto;

import java.util.List;

public interface NotificationService {

    void notifyJobs(List<JobNotificationDto> jobs);
}
