package org.kiyoshi87.devradar.collector.greenhouse.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

public record GreenhouseJobResponse(
        Long id,
        String title,
        GreenhouseJobLocationDto location,

        @JsonProperty("company_name")
        String companyName,

        @JsonProperty("absolute_url")
        String absoluteUrl,

        @JsonProperty("updated_at")
        Instant updatedAt,

        @JsonProperty("first_published")
        Instant firstPublished
) {
    /**
     * {
     * "absolute_url": "https://stripe.com/jobs/search?gh_jid=7954688",
     * "data_compliance": [
     * {6 items}
     * ],
     * "internal_job_id": 3453698,
     * "location": {
     * "name": "San Francisco, CA"
     * },
     * "metadata": null,
     * "id": 7954688,
     * "updated_at": "2026-06-02T08:58:57-04:00",
     * "requisition_id": "See Opening ID",
     * "title": "Account Executive, AI Sales (Grower)",
     * "company_name": "Stripe",
     * "first_published": "2026-06-02T08:58:57-04:00",
     * "language": "en",
     * "application_deadline": null
     * },
     */
}
