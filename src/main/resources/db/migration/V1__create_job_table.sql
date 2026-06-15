CREATE TABLE job
(
    id UUID PRIMARY KEY,
    title VARCHAR(255),
    company VARCHAR(255),
    location VARCHAR(255),
    url TEXT NOT NULL,
    source VARCHAR(50),
    external_id VARCHAR(255),
    posted_at TIMESTAMP,
    discovered_at TIMESTAMP,
    posted_to_discord BOOLEAN NOT NULL
);

ALTER TABLE job
    ADD CONSTRAINT uk_job_source_external
        UNIQUE(source, external_id);
