USE campus_placement_portal;
-- Run once BEFORE starting the Lesson 12 backend. Existing tables and data stay untouched.
CREATE TABLE IF NOT EXISTS placement_drives (
 drive_id BIGINT AUTO_INCREMENT PRIMARY KEY,
 company_id BIGINT NOT NULL,
 drive_title VARCHAR(150) NOT NULL,
 drive_date DATE NOT NULL,
 status ENUM('PLANNED','ACTIVE','COMPLETED','CANCELLED') NOT NULL DEFAULT 'PLANNED',
 CONSTRAINT fk_placement_drive_company FOREIGN KEY(company_id) REFERENCES companies(company_id)
) ENGINE=InnoDB;
SHOW TABLES;
DESCRIBE placement_drives;
