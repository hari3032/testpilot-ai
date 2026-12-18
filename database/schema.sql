-- TestPilot AI v2 - MySQL schema
-- Note: Hibernate (spring.jpa.hibernate.ddl-auto=update) can also create these
-- tables automatically. This script is provided so the database design can be
-- reviewed and created manually, as in a real project.

CREATE DATABASE IF NOT EXISTS testpilot_ai;
USE testpilot_ai;

-- Users with role-based access. password_hash stores a PBKDF2 hash in the
-- format iterations:base64Salt:base64Hash - never a plain-text password.
CREATE TABLE IF NOT EXISTS users (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    email         VARCHAR(160) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role          VARCHAR(20)  NOT NULL DEFAULT 'TESTER', -- ADMIN/QA_LEAD/TESTER/DEVELOPER
    created_at    DATETIME
);

CREATE TABLE IF NOT EXISTS projects (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(120) NOT NULL,
    description VARCHAR(500),
    owner       VARCHAR(80),
    status      VARCHAR(30)  NOT NULL DEFAULT 'Active',
    created_at  DATETIME,
    updated_at  DATETIME
);

CREATE TABLE IF NOT EXISTS test_cases (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    title           VARCHAR(160) NOT NULL,
    module          VARCHAR(80),
    priority        VARCHAR(20) DEFAULT 'Medium',
    type            VARCHAR(30) DEFAULT 'Functional',
    steps           VARCHAR(2000),
    expected_result VARCHAR(1000),
    status          VARCHAR(20) NOT NULL DEFAULT 'Not Run',
    project_id      BIGINT,
    created_at      DATETIME,
    updated_at      DATETIME,
    CONSTRAINT fk_testcase_project FOREIGN KEY (project_id) REFERENCES projects (id)
);

CREATE TABLE IF NOT EXISTS defects (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    title          VARCHAR(160) NOT NULL,
    description    VARCHAR(2000),
    module         VARCHAR(80),
    severity       VARCHAR(20) DEFAULT 'Major',
    priority       VARCHAR(20) DEFAULT 'Medium',
    status         VARCHAR(20) NOT NULL DEFAULT 'New',
    reported_by    VARCHAR(80),
    found_in_phase VARCHAR(20) DEFAULT 'Testing', -- Testing/UAT/Production (leakage)
    test_case_id   BIGINT,
    created_at     DATETIME,
    updated_at     DATETIME,
    CONSTRAINT fk_defect_testcase FOREIGN KEY (test_case_id) REFERENCES test_cases (id)
);

-- Agile sprint board
CREATE TABLE IF NOT EXISTS sprints (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(120) NOT NULL,
    goal       VARCHAR(500),
    start_date DATE,
    end_date   DATE,
    status     VARCHAR(20) NOT NULL DEFAULT 'PLANNED', -- PLANNED/ACTIVE/COMPLETED
    created_at DATETIME,
    updated_at DATETIME
);

CREATE TABLE IF NOT EXISTS stories (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    title        VARCHAR(160) NOT NULL,
    description  VARCHAR(2000),
    type         VARCHAR(20) NOT NULL DEFAULT 'STORY', -- STORY/TASK/BUG
    story_points INT DEFAULT 0,
    priority     VARCHAR(20) DEFAULT 'Medium',
    assignee     VARCHAR(160),
    status       VARCHAR(20) NOT NULL DEFAULT 'TODO', -- TODO/IN_PROGRESS/IN_REVIEW/DONE
    sprint_id    BIGINT,
    project_id   BIGINT,
    created_at   DATETIME,
    updated_at   DATETIME
);

-- Audit trail: who changed what, from what, to what, and when.
CREATE TABLE IF NOT EXISTS audit_logs (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    entity_type VARCHAR(30) NOT NULL, -- PROJECT/TEST_CASE/DEFECT/STORY/SPRINT
    entity_id   BIGINT NOT NULL,
    action      VARCHAR(30) NOT NULL, -- CREATED/UPDATED/DELETED/STATUS_CHANGED/MOVED
    old_value   VARCHAR(255),
    new_value   VARCHAR(255),
    changed_by  VARCHAR(160),
    changed_at  DATETIME,
    details     VARCHAR(500)
);

-- Test execution history (one row per test-case status change).
CREATE TABLE IF NOT EXISTS test_executions (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    test_case_id BIGINT NOT NULL,
    status       VARCHAR(20) NOT NULL, -- Pass/Fail/Blocked/Not Run
    executed_by  VARCHAR(160),
    executed_at  DATETIME,
    remarks      VARCHAR(500)
);

-- Useful verification queries (SQL practice):
-- SELECT status, COUNT(*) FROM test_cases GROUP BY status;
-- SELECT severity, COUNT(*) FROM defects WHERE status <> 'Closed' GROUP BY severity;
-- SELECT p.name, COUNT(t.id) AS total_cases
--   FROM projects p LEFT JOIN test_cases t ON t.project_id = p.id
--  GROUP BY p.name;
-- SELECT role, COUNT(*) FROM users GROUP BY role;
-- SELECT status, COUNT(*) AS cards, SUM(story_points) AS points
--   FROM stories GROUP BY status;
-- SELECT DATE(executed_at) AS day, status, COUNT(*)
--   FROM test_executions GROUP BY day, status ORDER BY day;
-- SELECT * FROM audit_logs ORDER BY changed_at DESC LIMIT 20;
