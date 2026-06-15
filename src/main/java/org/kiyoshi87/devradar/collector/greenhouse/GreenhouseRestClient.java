package org.kiyoshi87.devradar.collector.greenhouse;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.kiyoshi87.devradar.collector.greenhouse.dto.GreenhouseBoardResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import static org.kiyoshi87.devradar.collector.greenhouse.constants.GreenhouseBoardConstants.GREENHOUSE_JOBS_ENDPOINT;

@Service
@RequiredArgsConstructor
@Slf4j
public class GreenhouseRestClient {

    private final RestClient restClient;

    public GreenhouseBoardResponse getJobs(String boardToken) {
        return restClient.get()
                    .uri(GREENHOUSE_JOBS_ENDPOINT, boardToken)
                    .retrieve()
                    .body(GreenhouseBoardResponse.class);
    }
}
