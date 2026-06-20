package org.kiyoshi87.devradar.job.repository;

import org.kiyoshi87.devradar.job.dto.JobSource;
import org.kiyoshi87.devradar.job.entity.JobEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface JobRepository extends JpaRepository<JobEntity, UUID> {

    boolean existsBySourceAndExternalId(JobSource source, String externalId);

    List<JobEntity> findByPostedToDiscordFalse();

    @Query("""
                SELECT job.externalId
                FROM JobEntity job
                WHERE job.source = :source
                AND job.externalId IN :externalIds
            """)
    Set<String> findExistingExternalIds(@Param("source") JobSource source,
                                        @Param("externalIds") Collection<String> externalIds);
}
