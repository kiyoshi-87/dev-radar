package org.kiyoshi87.devradar.job.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.kiyoshi87.devradar.job.dto.JobSource;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "job", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"source", "external_id"})
})
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class JobEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String title;
    private String company;
    private String location;

    @Column(nullable = false)
    private String url;

    @Enumerated(EnumType.STRING)
    private JobSource source;

    @Column(name = "external_id")
    private String externalId;

    private Instant postedAt;

    @CreatedDate
    private Instant discoveredAt;

    private boolean postedToDiscord;
}
