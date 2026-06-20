package org.kiyoshi87.devradar.config;

import lombok.RequiredArgsConstructor;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import org.kiyoshi87.devradar.discord.DiscordProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class DiscordConfig {

    private final DiscordProperties properties;

    @Bean
    public JDA jda() throws InterruptedException {
        return JDABuilder.createDefault(properties.token())
                .build()
                .awaitReady();
    }
}
