package org.kiyoshi87.devradar.discord;

import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.requests.restaction.MessageCreateAction;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.kiyoshi87.devradar.exception.ApplicationException;
import org.kiyoshi87.devradar.exception.ErrorCode;
import org.kiyoshi87.devradar.job.dto.JobSource;
import org.kiyoshi87.devradar.notification.JobNotification;
import org.kiyoshi87.devradar.notification.NotificationResult;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.awt.Color;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DiscordJobNotifierTest {

    private static final String CHANNEL_ID = "123456789";
    private static final String EXPECTED_IMAGE_URL =
            "https://media.npr.org/assets/img/2013/12/23/c05--2284150f7ee83e21f1664e2b3f9fd2a053e82a14.jpg";

    @Mock
    private JDA jda;

    @Mock
    private TextChannel textChannel;

    @Mock
    private MessageCreateAction messageCreateAction;

    @Mock
    private Message message;

    private DiscordJobNotifier notifier;

    @BeforeEach
    void setUp() {
        notifier = new DiscordJobNotifier(jda, new DiscordProperties("test-token", CHANNEL_ID));
    }

    @AfterEach
    void clearInterruptFlag() {
        Thread.interrupted();
    }

    @Test
    void shouldBuildExpectedEmbedWithGreenhouseColorAndReturnSucceededId() {
        JobNotification job = JobNotification.builder()
                .id(1L)
                .title("Senior Backend Engineer")
                .company("Acme Corp")
                .location("Remote")
                .url("https://example.com/jobs/1")
                .source(JobSource.GREENHOUSE)
                .postedAt(Instant.parse("2026-01-01T00:00:00Z"))
                .build();

        when(jda.getTextChannelById(CHANNEL_ID)).thenReturn(textChannel);
        when(textChannel.sendMessageEmbeds(any(MessageEmbed.class))).thenReturn(messageCreateAction);
        when(messageCreateAction.submit()).thenReturn(CompletableFuture.completedFuture(message));

        NotificationResult result = notifier.notifyJobs(List.of(job));

        ArgumentCaptor<MessageEmbed> embedCaptor = ArgumentCaptor.forClass(MessageEmbed.class);
        verify(textChannel).sendMessageEmbeds(embedCaptor.capture());

        MessageEmbed embed = embedCaptor.getValue();
        assertThat(embed.getTitle()).isEqualTo("🖥️ Senior Backend Engineer");
        assertThat(embed.getUrl()).isEqualTo("https://example.com/jobs/1");
        assertThat(embed.getDescription()).isEqualTo("🏢 **Acme Corp**\n📍 Remote");
        assertThat(embed.getImage()).isNotNull();
        assertThat(embed.getImage().getUrl()).isEqualTo(EXPECTED_IMAGE_URL);
        assertThat(embed.getFooter()).isNotNull();
        assertThat(embed.getFooter().getText()).isEqualTo("Source: greenhouse");
        assertThat(embed.getTimestamp()).isNotNull();
        assertThat(embed.getColor()).isEqualTo(new Color(-16755968));

        assertThat(result.succeededIds()).containsExactly(1L);
        assertThat(result.failures()).isEmpty();
    }

    @Test
    void shouldUseDefaultColorForUnknownAndNullSources() {
        JobNotification unknownJob = JobNotification.builder()
                .id(1L)
                .title("Platform Engineer")
                .company("Acme Corp")
                .location("Remote")
                .url("https://example.com/jobs/1")
                .source(JobSource.UNKNOWN)
                .build();
        JobNotification nullSourceJob = JobNotification.builder()
                .id(2L)
                .title("Site Reliability Engineer")
                .company("Beta Inc")
                .location("Hybrid")
                .url("https://example.com/jobs/2")
                .source(null)
                .build();

        when(jda.getTextChannelById(CHANNEL_ID)).thenReturn(textChannel);
        when(textChannel.sendMessageEmbeds(any(MessageEmbed.class))).thenReturn(messageCreateAction);
        when(messageCreateAction.submit()).thenReturn(CompletableFuture.completedFuture(message));

        NotificationResult result = notifier.notifyJobs(List.of(unknownJob, nullSourceJob));

        ArgumentCaptor<MessageEmbed> embedCaptor = ArgumentCaptor.forClass(MessageEmbed.class);
        verify(textChannel, times(2)).sendMessageEmbeds(embedCaptor.capture());

        for (MessageEmbed embed : embedCaptor.getAllValues()) {
            assertThat(embed.getColor()).isEqualTo(new Color(-8355712));
            assertThat(embed.getFooter()).isNotNull();
            assertThat(embed.getFooter().getText()).isEqualTo("Source: unknown");
        }
        assertThat(result.succeededIds()).containsExactly(1L, 2L);
        assertThat(result.failures()).isEmpty();
    }

    @Test
    void shouldReturnEmptyResultWithoutLookingUpChannelWhenBatchIsEmpty() {
        NotificationResult result = notifier.notifyJobs(List.of());

        assertThat(result.succeededIds()).isEmpty();
        assertThat(result.failures()).isEmpty();
        verifyNoInteractions(jda);
    }

    @Test
    void shouldFailFastBeforeSendingWhenChannelIsMissing() {
        JobNotification job = job(1L, JobSource.GREENHOUSE);
        when(jda.getTextChannelById(CHANNEL_ID)).thenReturn(null);

        assertThatThrownBy(() -> notifier.notifyJobs(List.of(job)))
                .isInstanceOf(ApplicationException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.DISCORD_CHANNEL_NOT_FOUND_ERROR);

        verifyNoInteractions(textChannel);
    }

    @Test
    void shouldContinueBatchWhenOneEmbedFails() {
        JobNotification first = job(1L, JobSource.GREENHOUSE);
        JobNotification second = job(2L, JobSource.GREENHOUSE);

        CompletableFuture<Message> failedFuture = CompletableFuture.failedFuture(
                new RuntimeException("Discord API 500")
        );
        CompletableFuture<Message> succeededFuture = CompletableFuture.completedFuture(message);

        when(jda.getTextChannelById(CHANNEL_ID)).thenReturn(textChannel);
        when(textChannel.sendMessageEmbeds(any(MessageEmbed.class))).thenReturn(messageCreateAction);
        when(messageCreateAction.submit()).thenReturn(failedFuture, succeededFuture);

        NotificationResult result = notifier.notifyJobs(List.of(first, second));

        verify(textChannel, times(2)).sendMessageEmbeds(any(MessageEmbed.class));
        assertThat(result.succeededIds()).containsExactly(2L);
        assertThat(result.failures()).containsEntry(1L, "Discord API 500");
    }

    @Test
    void shouldRecordFailureAndContinueBatchWhenBuildJobEmbedThrows() {
        JobNotification invalidJob = JobNotification.builder()
                .id(1L)
                .title("Software Engineer 1")
                .company("Acme Corp")
                .location("Remote")
                .url("not-a-valid-url")
                .source(JobSource.GREENHOUSE)
                .postedAt(Instant.parse("2026-01-01T00:00:00Z"))
                .build();
        JobNotification validJob = job(2L, JobSource.GREENHOUSE);

        when(jda.getTextChannelById(CHANNEL_ID)).thenReturn(textChannel);
        when(textChannel.sendMessageEmbeds(any(MessageEmbed.class))).thenReturn(messageCreateAction);
        when(messageCreateAction.submit()).thenReturn(CompletableFuture.completedFuture(message));

        NotificationResult result = notifier.notifyJobs(List.of(invalidJob, validJob));

        ArgumentCaptor<MessageEmbed> embedCaptor = ArgumentCaptor.forClass(MessageEmbed.class);
        verify(textChannel, times(1)).sendMessageEmbeds(embedCaptor.capture());
        assertThat(embedCaptor.getValue().getUrl()).isEqualTo("https://example.com/jobs/2");
        assertThat(result.succeededIds()).containsExactly(2L);
        assertThat(result.failures()).containsKey(1L);
    }

    @Test
    @SuppressWarnings("unchecked")
    void shouldRecordTimeoutAndContinueRemainingJobs() throws Exception {
        JobNotification first = job(1L, JobSource.GREENHOUSE);
        JobNotification second = job(2L, JobSource.GREENHOUSE);

        CompletableFuture<Message> timedOutFuture = mock(CompletableFuture.class);
        when(timedOutFuture.get(10L, TimeUnit.SECONDS)).thenThrow(new TimeoutException("too slow"));
        CompletableFuture<Message> succeededFuture = CompletableFuture.completedFuture(message);

        when(jda.getTextChannelById(CHANNEL_ID)).thenReturn(textChannel);
        when(textChannel.sendMessageEmbeds(any(MessageEmbed.class))).thenReturn(messageCreateAction);
        when(messageCreateAction.submit()).thenReturn(timedOutFuture, succeededFuture);

        NotificationResult result = notifier.notifyJobs(List.of(first, second));

        verify(timedOutFuture).get(10L, TimeUnit.SECONDS);
        verify(timedOutFuture).cancel(true);
        verify(textChannel, times(2)).sendMessageEmbeds(any(MessageEmbed.class));
        assertThat(result.succeededIds()).containsExactly(2L);
        assertThat(result.failures()).containsKey(1L);
        assertThat(result.failures().get(1L)).contains("Timed out");
    }

    @Test
    @SuppressWarnings("unchecked")
    void shouldRestoreInterruptFlagAndStopBatchOnInterruptedException() throws Exception {
        JobNotification first = job(1L, JobSource.GREENHOUSE);
        JobNotification second = job(2L, JobSource.GREENHOUSE);

        CompletableFuture<Message> interruptedFuture = mock(CompletableFuture.class);
        when(interruptedFuture.get(10L, TimeUnit.SECONDS))
                .thenThrow(new InterruptedException("thread interrupted"));

        when(jda.getTextChannelById(CHANNEL_ID)).thenReturn(textChannel);
        when(textChannel.sendMessageEmbeds(any(MessageEmbed.class))).thenReturn(messageCreateAction);
        when(messageCreateAction.submit()).thenReturn(interruptedFuture);

        NotificationResult result = notifier.notifyJobs(List.of(first, second));

        assertThat(Thread.currentThread().isInterrupted()).isTrue();
        verify(textChannel, times(1)).sendMessageEmbeds(any(MessageEmbed.class));
        verify(messageCreateAction, never()).queue();
        assertThat(result.succeededIds()).isEmpty();
        assertThat(result.failures()).containsEntry(1L, "thread interrupted");
    }

    private JobNotification job(Long id, JobSource source) {
        return JobNotification.builder()
                .id(id)
                .title("Software Engineer " + id)
                .company("Acme Corp")
                .location("Remote")
                .url("https://example.com/jobs/" + id)
                .source(source)
                .postedAt(Instant.parse("2026-01-01T00:00:00Z"))
                .build();
    }
}
