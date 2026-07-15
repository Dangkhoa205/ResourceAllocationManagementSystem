-- ============================================================
-- KhoaHD19 - Project Resource Allocation Management System
-- PostgreSQL schema script
-- Note: the application is CODE-FIRST (Hibernate ddl-auto: update
-- generates these tables from @Entity classes). This script is a
-- deliverable reference and can also be used to create the schema
-- manually.
-- ============================================================

-- CREATE DATABASE khoahd19;

CREATE TABLE IF NOT EXISTS employee (
    employee_id   BIGSERIAL PRIMARY KEY,
    employee_code VARCHAR(20)  NOT NULL UNIQUE,
    full_name     VARCHAR(100) NOT NULL,
    email         VARCHAR(100) NOT NULL,
    role          VARCHAR(50)  NOT NULL,
    department    VARCHAR(50)  NOT NULL
);

CREATE TABLE IF NOT EXISTS project (
    project_id   BIGSERIAL PRIMARY KEY,
    project_code VARCHAR(20)  NOT NULL UNIQUE,
    project_name VARCHAR(200) NOT NULL,
    customer     VARCHAR(100),
    start_date   DATE,
    end_date     DATE,
    status       VARCHAR(20)  NOT NULL
        CHECK (status IN ('PLANNING', 'ACTIVE', 'COMPLETED'))
);

CREATE TABLE IF NOT EXISTS allocation (
    allocation_id      BIGSERIAL PRIMARY KEY,
    employee_id        BIGINT NOT NULL REFERENCES employee (employee_id),
    project_id         BIGINT NOT NULL REFERENCES project (project_id),
    allocation_percent INTEGER NOT NULL
        CHECK (allocation_percent > 0 AND allocation_percent <= 100),
    role_in_project    VARCHAR(100),
    start_date         DATE,
    end_date           DATE
);

CREATE INDEX IF NOT EXISTS idx_allocation_employee ON allocation (employee_id);
CREATE INDEX IF NOT EXISTS idx_allocation_project ON allocation (project_id);

-- ============================================================
-- Sample data
-- ============================================================

INSERT INTO employee (employee_code, full_name, email, role, department) VALUES
    ('EMP001', 'Tuan Ho Anh',    'tuanha@company.com',  'Senior Java Developer', 'FSOFT-Q1'),
    ('EMP002', 'Nguyen Van A',   'anv@company.com',     'Java Developer',        'FSOFT-Q1'),
    ('EMP003', 'Tran Thi B',     'btt@company.com',     'React Developer',       'FSOFT-Q2'),
    ('EMP004', 'Le Van Nam',     'namlv@company.com',   'Java Developer',        'FSOFT-Q1'),
    ('EMP005', 'Pham Thi C',     'cpt@company.com',     'Tester',                'FSOFT-Q3')
ON CONFLICT (employee_code) DO NOTHING;

INSERT INTO project (project_code, project_name, customer, start_date, end_date, status) VALUES
    ('NCG',      'NCG Banking Platform',   'NCG Corp',     '2026-01-01', '2026-12-31', 'ACTIVE'),
    ('GRID',     'Smart Grid Monitoring',  'GridEnergy',   '2026-03-01', '2026-09-30', 'ACTIVE'),
    ('AI-INT',   'Internal AI Assistant',  'Internal',     '2026-05-01', NULL,         'PLANNING'),
    ('LEGACY',   'Legacy Migration',       'OldBank',      '2025-01-01', '2025-12-31', 'COMPLETED')
ON CONFLICT (project_code) DO NOTHING;

INSERT INTO allocation (employee_id, project_id, allocation_percent, role_in_project, start_date, end_date) VALUES
    (1, 1, 50, 'Backend Developer',  '2026-01-01', '2026-12-31'),
    (1, 2, 30, 'Tech Lead',          '2026-03-01', '2026-09-30'),
    (1, 3, 15, 'Consultant',         '2026-05-01', NULL),
    (2, 1, 60, 'Backend Developer',  '2026-01-01', '2026-12-31'),
    (3, 2, 80, 'Frontend Developer', '2026-03-01', '2026-09-30'),
    (4, 1, 40, 'Backend Developer',  '2026-02-01', '2026-12-31'),
    (5, 2, 100, 'QA Engineer',       '2026-03-01', '2026-09-30');

-- ============================================================
-- Reference report queries (JOIN + GROUP BY + aggregate)
-- ============================================================

-- 4.1 Employee Utilization Report
-- SELECT e.employee_code, e.full_name, COALESCE(SUM(a.allocation_percent), 0) AS total_allocation
-- FROM employee e
-- LEFT JOIN allocation a ON a.employee_id = e.employee_id
-- GROUP BY e.employee_id, e.employee_code, e.full_name
-- ORDER BY e.employee_id;

-- 4.2 Available Resource Report (allocation < 100%)
-- SELECT e.employee_code, e.full_name,
--        100 - COALESCE(SUM(a.allocation_percent), 0) AS available
-- FROM employee e
-- LEFT JOIN allocation a ON a.employee_id = e.employee_id
-- GROUP BY e.employee_id, e.employee_code, e.full_name
-- HAVING COALESCE(SUM(a.allocation_percent), 0) < 100;

-- 4.3 Overloaded Employee Report (allocation > 90%)
-- SELECT e.employee_code, e.full_name, SUM(a.allocation_percent) AS total_allocation
-- FROM employee e
-- JOIN allocation a ON a.employee_id = e.employee_id
-- GROUP BY e.employee_id, e.employee_code, e.full_name
-- HAVING SUM(a.allocation_percent) > 90;
