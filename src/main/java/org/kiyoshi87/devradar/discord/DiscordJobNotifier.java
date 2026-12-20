package org.kiyoshi87.devradar.discord;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import org.kiyoshi87.devradar.job.dto.JobSource;
import org.kiyoshi87.devradar.notification.JobNotification;
import org.kiyoshi87.devradar.notification.JobNotifier;
import org.kiyoshi87.devradar.notification.NotificationResult;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static org.kiyoshi87.devradar.exception.ApiExceptionSupplier.discordChannelNotFoundError;

@Service
@RequiredArgsConstructor
@Slf4j
public class DiscordJobNotifier implements JobNotifier {

    private static final long SEND_TIMEOUT_SECONDS = 10L;
    private static final String DEFAULT_EMBED_IMAGE_URL =
            "https://media.npr.org/assets/img/2013/12/23/c05--2284150f7ee83e21f1664e2b3f9fd2a053e82a14.jpg";
    private static final int GREENHOUSE_COLOR = -16755968;
    private static final int DEFAULT_COLOR = -8355712;

    private final JDA jda;
    private final DiscordProperties discordProperties;

    @Override
    public NotificationResult notifyJobs(List<JobNotification> jobs) {
        if (jobs.isEmpty()) {
            log.info("[DISCORD] No new jobs to notify");
            return NotificationResult.empty();
        }

        TextChannel channel = getChannel();
        log.info("[DISCORD] Notifying {} new jobs", jobs.size());

        List<Long> succeededIds = new ArrayList<>();
        Map<Long, String> failures = new LinkedHashMap<>();

        for (JobNotification job : jobs) {
            MessageEmbed embed = buildJobEmbed(job);
            CompletableFuture<?> future = null;

            try {
                future = channel.sendMessageEmbeds(embed).submit();
                future.get(SEND_TIMEOUT_SECONDS, TimeUnit.SECONDS);
                succeededIds.add(job.id());
                log.info("[DISCORD] Embed sent successfully for job {}", job.id());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                failures.put(job.id(), errorReason(e));
                log.error("[DISCORD] Interrupted while sending embed for job {}; stopping batch", job.id(), e);
                break;
            } catch (TimeoutException e) {
                if (future != null) {
                    future.cancel(true);
                }
                failures.put(job.id(), "Timed out after " + SEND_TIMEOUT_SECONDS + "s");
                log.error("[DISCORD] Timed out sending embed for job {}", job.id(), e);
            } catch (ExecutionException e) {
                Throwable cause = e.getCause() != null ? e.getCause() : e;
                failures.put(job.id(), errorReason(cause));
                log.error("[DISCORD] Failed to send embed for job {}", job.id(), cause);
            } catch (RuntimeException e) {
                failures.put(job.id(), errorReason(e));
                log.error("[DISCORD] Failed to send embed for job {}", job.id(), e);
            }
        }

        return new NotificationResult(succeededIds, failures);
    }

    private TextChannel getChannel() {
        TextChannel channel = jda.getTextChannelById(discordProperties.channelId());

        if (channel == null) {
            throw discordChannelNotFoundError().get();
        }

        return channel;
    }

    private MessageEmbed buildJobEmbed(JobNotification job) {
        JobSource source = job.source() != null ? job.source() : JobSource.UNKNOWN;

        EmbedBuilder builder = new EmbedBuilder();
        builder.setTitle("🖥️ " + job.title(), job.url());
        builder.setDescription("🏢 **" + job.company() + "**\n" + "📍 " + job.location());
        builder.setImage(DEFAULT_EMBED_IMAGE_URL);
        builder.setColor(colorFor(source));
        builder.setFooter("Source: " + source.getSource());
        builder.setTimestamp(OffsetDateTime.now());

        return builder.build();
    }

    private int colorFor(JobSource source) {
        return switch (source) {
            case GREENHOUSE -> GREENHOUSE_COLOR;
            case UNKNOWN -> DEFAULT_COLOR;
        };
    }

    private String errorReason(Throwable error) {
        String message = error.getMessage();
        return message != null && !message.isBlank() ? message : error.getClass().getSimpleName();
    }
}
