package org.kiyoshi87.devradar;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.dv8tion.jda.api.JDA;
import org.kiyoshi87.devradar.collector.CollectionService;
import org.kiyoshi87.devradar.discord.service.DiscordBotService;
import org.kiyoshi87.devradar.notification.NotificationService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class StartupRunner implements CommandLineRunner {

    private final CollectionService collectionService;
    private final JDA jda;

    @Override
    public void run(String... args) {

        log.info(
                "Logged in as {}",
                jda.getSelfUser().getName()
        );

        collectionService.collectJobs();
    }
}
