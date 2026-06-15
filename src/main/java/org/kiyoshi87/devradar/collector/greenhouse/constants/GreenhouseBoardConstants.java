package org.kiyoshi87.devradar.collector.greenhouse.constants;

import lombok.experimental.UtilityClass;
import org.kiyoshi87.devradar.collector.greenhouse.dto.GreenhouseBoardDto;

import java.util.List;

@UtilityClass
public class GreenhouseBoardConstants {
    public static final String GREENHOUSE_JOBS_ENDPOINT =
            "https://boards-api.greenhouse.io/v1/boards/{board}/jobs"; // todo: switch to env

    public final List<GreenhouseBoardDto> GREENHOUSE_BOARDS = List.of(
            GreenhouseBoardDto.builder()
                    .companyName("Stripe")
                    .boardToken("stripe")
                    .build(),
            GreenhouseBoardDto.builder()
                    .companyName("Airbnb")
                    .boardToken("airbnb")
                    .build(),
            GreenhouseBoardDto.builder()
                    .companyName("Databricks")
                    .boardToken("databricks")
                    .build()
    );
}
