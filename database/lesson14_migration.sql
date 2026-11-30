USE campus_placement_portal;
-- BACK UP FIRST. Execute ONCE after Lesson 13. Preserve all existing interview rows.
-- Run SHOW INDEX FROM interview_schedules first; Lesson 13 normally named the unique index application_id.
ALTER TABLE interview_schedules
 ADD COLUMN round_number INT NOT NULL DEFAULT 1,
 ADD COLUMN status ENUM('SCHEDULED','COMPLETED','CANCELLED') NOT NULL DEFAULT 'SCHEDULED',
 ADD COLUMN outcome ENUM('PENDING','PASSED','FAILED') NOT NULL DEFAULT 'PENDING';
ALTER TABLE interview_schedules ADD UNIQUE KEY uq_interview_application_round (application_id, round_number);
-- If your old unique index has a different name, replace application_id below with the actual index name.
ALTER TABLE interview_schedules DROP INDEX application_id;
-- Existing rows become Round 1, SCHEDULED, PENDING. Review those before recording outcomes.
