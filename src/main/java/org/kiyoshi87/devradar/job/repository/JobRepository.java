package org.kiyoshi87.devradar.job.repository;

import org.kiyoshi87.devradar.job.dto.JobSource;
import org.kiyoshi87.devradar.job.entity.JobEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface JobRepository extends JpaRepository<JobEntity, UUID> {

    boolean existsBySourceAndExternalId(JobSource source, String externalId);

    List<JobEntity> findByPostedToDiscordFalse();
}
