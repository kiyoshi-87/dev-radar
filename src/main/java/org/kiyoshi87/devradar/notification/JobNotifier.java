package org.kiyoshi87.devradar.notification;

import java.util.List;

public interface JobNotifier {

    NotificationResult notifyJobs(List<JobNotification> jobs);
}
