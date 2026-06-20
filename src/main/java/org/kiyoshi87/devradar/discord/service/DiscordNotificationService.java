package org.kiyoshi87.devradar.discord.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.dv8tion.jda.api.entities.MessageEmbed;
import org.kiyoshi87.devradar.discord.JobEmbedFactory;
import org.kiyoshi87.devradar.discord.model.JobNotificationDto;
import org.kiyoshi87.devradar.notification.NotificationService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class DiscordNotificationService implements NotificationService {

    private final DiscordBotService botService;
    private final JobEmbedFactory embedFactory;

    @Override
    public void notifyJobs(List<JobNotificationDto> jobs) {
        if (jobs.isEmpty()) {
            log.info("[DISCORD] No new jobs to notify");
            return;
        }

        log.info("[DISCORD] Notifying {} new jobs", jobs.size());

        for (JobNotificationDto job : jobs) {
            MessageEmbed message = embedFactory.createJobEmbed(job);
            botService.sendEmbed(message);
        }
    }
}
