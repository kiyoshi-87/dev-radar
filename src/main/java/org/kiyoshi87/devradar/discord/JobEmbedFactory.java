package org.kiyoshi87.devradar.discord;

import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.MessageEmbed;
import org.kiyoshi87.devradar.discord.model.JobNotificationDto;
import org.kiyoshi87.devradar.job.dto.JobSource;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;

@Component
public class JobEmbedFactory {

    // + NOTE to self: Later we can convert this class into an interface and can have different implementations
    // + if I decide to move to other providers like Telegram, whatsapp or slack
    public MessageEmbed createJobEmbed(JobNotificationDto job) {

        EmbedBuilder builder = new EmbedBuilder();

        builder.setTitle("🖥️ " + job.title(), job.url());
        builder.setDescription("🏢 **" + job.company() + "**\n" + "📍 " + job.location());
        builder.setImage("https://media.npr.org/assets/img/2013/12/23/c05--2284150f7ee83e21f1664e2b3f9fd2a053e82a14.jpg"); // generic image
        builder.setColor(JobSource.getColor(job.source().getSource()));
        builder.setFooter("Source: " + job.source().getSource());
        builder.setTimestamp(OffsetDateTime.now());

        return builder.build();
    }
}
