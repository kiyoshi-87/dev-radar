package org.kiyoshi87.devradar.discord.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import org.kiyoshi87.devradar.discord.DiscordProperties;
import org.springframework.stereotype.Service;

import static org.kiyoshi87.devradar.exception.ApiExceptionSupplier.discordChannelNotFoundError;

@Service
@RequiredArgsConstructor
@Slf4j
public class DiscordBotService {

    private final JDA jda;
    private final DiscordProperties discordProperties;

    public void sendMessage(String message) {
        TextChannel channel = getChannel();

        channel.sendMessage(message)
                .queue(
                        success -> log.info(
                                "[DISCORD] Message sent successfully"
                        ),
                        error -> log.error(
                                "[DISCORD] Failed to send message",
                                error
                        )
                );
    }

    public void sendEmbed(MessageEmbed embed) {
        TextChannel channel = getChannel();

        channel.sendMessageEmbeds(embed)
                .queue(
                        success -> log.info(
                                "[DISCORD] Embed sent successfully"
                        ),
                        error -> log.error(
                                "[DISCORD] Failed to send embed",
                                error
                        )
                );
    }

    private TextChannel getChannel() {
        TextChannel channel = jda.getTextChannelById(discordProperties.channelId());

        if (channel == null) {
            throw discordChannelNotFoundError().get();
        }

        return channel;
    }
}
