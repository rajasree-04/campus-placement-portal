-- Run once, using an administrator connection in MySQL Workbench.
-- Back up your schema before migrations. Do not DROP existing tables.
USE campus_placement_portal;

CREATE TABLE IF NOT EXISTS recruiter_profiles (
    recruiter_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    company_id BIGINT NOT NULL,
    CONSTRAINT fk_recruiter_user FOREIGN KEY (user_id) REFERENCES users(user_id),
    CONSTRAINT fk_recruiter_company FOREIGN KEY (company_id) REFERENCES companies(company_id)
) ENGINE=InnoDB;

SHOW TABLES;
SELECT company_id, company_name FROM companies ORDER BY company_id;
