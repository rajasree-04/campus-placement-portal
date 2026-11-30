-- Lesson 30. READ-ONLY investigation for a disposable/local MySQL database.
-- Inspect the public jobs listing query and its join to companies.
-- The actual Java repository uses @EntityGraph(attributePaths = "company").
EXPLAIN
SELECT j.job_id, j.job_title, j.minimum_cgpa, j.salary_lpa,
       j.application_deadline, j.status, c.company_name
FROM jobs AS j
LEFT JOIN companies AS c ON c.company_id = j.company_id
ORDER BY j.job_id ASC;

-- Inspect the index created in Flyway V2. Do not add or remove indexes blindly.
SHOW INDEX FROM jobs;

-- Optional representative selectivity investigation; this query is NOT
-- currently the exact endpoint query, so do not confuse the query plans.
EXPLAIN
SELECT job_id, status, application_deadline
FROM jobs
WHERE status = 'OPEN' AND application_deadline >= CURRENT_DATE()
ORDER BY application_deadline ASC;
