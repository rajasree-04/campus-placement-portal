-- READ-ONLY PRE-FLIGHT: RUN BEFORE BASELINING AN EXISTING LESSON 14-16 DATABASE.
-- This query is a checklist, NOT a full proof of schema equivalence.
USE campus_placement_portal;
SELECT DATABASE() AS selected_database;
SELECT table_name FROM information_schema.tables
WHERE table_schema=DATABASE() AND table_name IN
('users','students','companies','jobs','applications','recruiter_profiles','placement_drives','interview_schedules')
ORDER BY table_name;
SELECT table_name, column_name, column_type, is_nullable
FROM information_schema.columns WHERE table_schema=DATABASE()
AND ((table_name='jobs' AND column_name='drive_id')
 OR (table_name='interview_schedules' AND column_name IN ('application_id','round_number','status','outcome')))
ORDER BY table_name,column_name;
SHOW INDEX FROM interview_schedules;
SHOW INDEX FROM applications;
SHOW CREATE TABLE interview_schedules;
SHOW CREATE TABLE jobs;
SELECT COUNT(*) AS student_records FROM students;
SELECT COUNT(*) AS job_records FROM jobs;
SELECT COUNT(*) AS application_records FROM applications;
-- Verify V2 index not already present before baseline:
SELECT index_name FROM information_schema.statistics
WHERE table_schema=DATABASE() AND table_name='jobs'
AND index_name='idx_jobs_status_deadline';
-- Also compare SHOW CREATE TABLE for ALL tables to V1 and review differences.
-- STOP if 8 tables are not present, index is already present, or schema differs.
