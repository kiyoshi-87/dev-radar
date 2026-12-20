# Domain Glossary

Canonical terms for `dev-radar`. Use these names consistently in code, tests, issues, and documentation.

- **Job**: A job posting collected from an external source and persisted as a `JobEntity` (with source, external ID, title, company, location, URL, timestamps, and delivery flag `postedToDiscord`).
- **Job Source**: The external platform or board from which a Job was collected (represented by `JobSource`, e.g., `GREENHOUSE`, `UNKNOWN`). Carries origin identity only — not presentation or channel-specific styling.
- **Job Notification**: A channel-agnostic value object (`JobNotification`) representing a persisted Job to be delivered to a notification channel, carrying `id`, `title`, `company`, `location`, `url`, `source`, and `postedAt`.
- **Job Notifier**: The outbound port (`JobNotifier`) that delivers a batch of `JobNotification` items to a notification provider and reports per-job outcomes via a `NotificationResult`.
- **Notification Result**: The outcome (`NotificationResult`) of delivering a batch of Job Notifications, recording `succeededIds` and `failures` keyed by job ID with a human-readable error reason.
