USE campus_placement_portal;
-- Run only once after Lesson 12 migration; retain existing jobs.
ALTER TABLE jobs ADD COLUMN drive_id BIGINT NULL;
ALTER TABLE jobs ADD CONSTRAINT fk_jobs_drive FOREIGN KEY (drive_id) REFERENCES placement_drives(drive_id);
CREATE TABLE interview_schedules (
 interview_id BIGINT AUTO_INCREMENT PRIMARY KEY,
 application_id BIGINT NOT NULL UNIQUE,
 round_name VARCHAR(100) NOT NULL,
 scheduled_at DATETIME(6) NOT NULL,
 mode ENUM('ONLINE','IN_PERSON') NOT NULL,
 meeting_details VARCHAR(500) NOT NULL,
 CONSTRAINT fk_interview_application FOREIGN KEY(application_id) REFERENCES applications(application_id)
) ENGINE=InnoDB;
