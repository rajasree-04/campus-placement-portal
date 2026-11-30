-- LESSON 17: Complete baseline for a NEW, EMPTY MySQL database only.
-- Existing Lesson 14-16 installations must be verified and BASELINED at version 1,
-- not have this script executed on their already-populated schema.
CREATE TABLE users (
 user_id BIGINT AUTO_INCREMENT PRIMARY KEY,
 full_name VARCHAR(100) NOT NULL,
 email VARCHAR(150) NOT NULL UNIQUE,
 password_hash VARCHAR(255) NOT NULL,
 role ENUM('STUDENT','RECRUITER','OFFICER') NOT NULL,
 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE students (
 student_id BIGINT AUTO_INCREMENT PRIMARY KEY,
 user_id BIGINT NOT NULL UNIQUE,
 roll_number VARCHAR(30) NOT NULL UNIQUE,
 branch VARCHAR(50) NOT NULL,
 cgpa DECIMAL(4,2) NOT NULL,
 graduation_year INT NOT NULL,
 resume_url VARCHAR(500),
 CONSTRAINT chk_student_cgpa CHECK (cgpa>=0 AND cgpa<=10),
 CONSTRAINT fk_student_user FOREIGN KEY(user_id) REFERENCES users(user_id)
) ENGINE=InnoDB;

CREATE TABLE companies (
 company_id BIGINT AUTO_INCREMENT PRIMARY KEY,
 company_name VARCHAR(150) NOT NULL,
 industry VARCHAR(100),
 website VARCHAR(255),
 description TEXT,
 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE placement_drives (
 drive_id BIGINT AUTO_INCREMENT PRIMARY KEY,
 company_id BIGINT NOT NULL,
 drive_title VARCHAR(150) NOT NULL,
 drive_date DATE NOT NULL,
 status ENUM('PLANNED','ACTIVE','COMPLETED','CANCELLED') NOT NULL DEFAULT 'PLANNED',
 CONSTRAINT fk_placement_drive_company FOREIGN KEY(company_id) REFERENCES companies(company_id)
) ENGINE=InnoDB;

CREATE TABLE jobs (
 job_id BIGINT AUTO_INCREMENT PRIMARY KEY,
 company_id BIGINT NOT NULL,
 drive_id BIGINT NULL,
 job_title VARCHAR(150) NOT NULL,
 job_description TEXT,
 minimum_cgpa DECIMAL(4,2) NOT NULL,
 salary_lpa DECIMAL(10,2),
 application_deadline DATE NOT NULL,
 status ENUM('OPEN','CLOSED') NOT NULL DEFAULT 'OPEN',
 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
 CONSTRAINT chk_job_cgpa CHECK (minimum_cgpa>=0 AND minimum_cgpa<=10),
 CONSTRAINT fk_job_company FOREIGN KEY(company_id) REFERENCES companies(company_id),
 CONSTRAINT fk_jobs_drive FOREIGN KEY(drive_id) REFERENCES placement_drives(drive_id)
) ENGINE=InnoDB;

CREATE TABLE recruiter_profiles (
 recruiter_id BIGINT AUTO_INCREMENT PRIMARY KEY,
 user_id BIGINT NOT NULL UNIQUE,
 company_id BIGINT NOT NULL,
 CONSTRAINT fk_recruiter_user FOREIGN KEY(user_id) REFERENCES users(user_id),
 CONSTRAINT fk_recruiter_company FOREIGN KEY(company_id) REFERENCES companies(company_id)
) ENGINE=InnoDB;

CREATE TABLE applications (
 application_id BIGINT AUTO_INCREMENT PRIMARY KEY,
 student_id BIGINT NOT NULL,
 job_id BIGINT NOT NULL,
 status ENUM('APPLIED','SHORTLISTED','REJECTED','SELECTED') NOT NULL DEFAULT 'APPLIED',
 applied_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
 CONSTRAINT uq_student_job UNIQUE(student_id,job_id),
 CONSTRAINT fk_application_student FOREIGN KEY(student_id) REFERENCES students(student_id),
 CONSTRAINT fk_application_job FOREIGN KEY(job_id) REFERENCES jobs(job_id)
) ENGINE=InnoDB;

CREATE TABLE interview_schedules (
 interview_id BIGINT AUTO_INCREMENT PRIMARY KEY,
 application_id BIGINT NOT NULL,
 round_number INT NOT NULL DEFAULT 1,
 round_name VARCHAR(100) NOT NULL,
 scheduled_at DATETIME(6) NOT NULL,
 mode ENUM('ONLINE','IN_PERSON') NOT NULL,
 meeting_details VARCHAR(500) NOT NULL,
 status ENUM('SCHEDULED','COMPLETED','CANCELLED') NOT NULL DEFAULT 'SCHEDULED',
 outcome ENUM('PENDING','PASSED','FAILED') NOT NULL DEFAULT 'PENDING',
 CONSTRAINT uq_interview_application_round UNIQUE(application_id,round_number),
 CONSTRAINT fk_interview_application FOREIGN KEY(application_id) REFERENCES applications(application_id)
) ENGINE=InnoDB;
