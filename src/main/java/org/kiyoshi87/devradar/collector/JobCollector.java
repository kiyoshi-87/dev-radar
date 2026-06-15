package org.kiyoshi87.devradar.collector;

import org.kiyoshi87.devradar.job.dto.CollectedJobsDto;
import org.kiyoshi87.devradar.job.dto.JobSource;

import java.util.List;

public interface JobCollector {

    JobSource source();

    List<CollectedJobsDto> collect();
}
