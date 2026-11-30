-- Forward-only additive migration, safe for both fresh V1 databases and
-- correctly verified, baselined pre-Flyway installations.
CREATE INDEX idx_jobs_status_deadline ON jobs (status, application_deadline);
