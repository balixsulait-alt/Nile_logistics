-- ============================================================
--  NILE LOGISTICS UGANDA  –  Full Setup Script
--  Run this on a fresh MySQL instance.
--  All table names use UPPERCASE throughout for consistency.
-- ============================================================

CREATE DATABASE IF NOT EXISTS NILE_LOGISTICS_UGANDA;
USE NILE_LOGISTICS_UGANDA;


--  TABLE: NILE_EMPLOYEE
--  (branch_id FK added later via ALTER after BRANCH exists)

CREATE TABLE NILE_EMPLOYEE (
    emp_id        VARCHAR(10)  PRIMARY KEY,
    first_name    VARCHAR(20),
    last_name     VARCHAR(20),
    birth_date    DATE,
    sex           VARCHAR(1),
    salary        INT,
    supervisor_id VARCHAR(10),
    branch_id     VARCHAR(10),
    FOREIGN KEY (supervisor_id) REFERENCES NILE_EMPLOYEE(emp_id) ON DELETE SET NULL
);

-- ────────────────────────────────────────────────────────────
--  TABLE: BRANCH
-- ────────────────────────────────────────────────────────────
CREATE TABLE BRANCH (
    branch_id   VARCHAR(10)  PRIMARY KEY,
    branch_name VARCHAR(20),
    manager_id  VARCHAR(10),
    FOREIGN KEY (manager_id) REFERENCES NILE_EMPLOYEE(emp_id) ON DELETE SET NULL
);

-- ────────────────────────────────────────────────────────────
--  Add branch_id FK to NILE_EMPLOYEE (now that BRANCH exists)
-- ────────────────────────────────────────────────────────────
ALTER TABLE NILE_EMPLOYEE
    ADD CONSTRAINT FK_branch_id
    FOREIGN KEY (branch_id) REFERENCES BRANCH(branch_id) ON DELETE SET NULL;

-- ────────────────────────────────────────────────────────────
--  TABLE: CLIENT
-- ────────────────────────────────────────────────────────────
CREATE TABLE CLIENT (
    client_id   VARCHAR(10)  PRIMARY KEY,
    client_name VARCHAR(20),
    branch_id   VARCHAR(10),
    FOREIGN KEY (branch_id) REFERENCES BRANCH(branch_id)
);

-- ────────────────────────────────────────────────────────────
--  TABLE: WORKS_WITH
-- ────────────────────────────────────────────────────────────
CREATE TABLE WORKS_WITH (
    emp_id      VARCHAR(10),
    client_id   VARCHAR(10),
    total_sales INT,
    PRIMARY KEY (emp_id, client_id),
    FOREIGN KEY (emp_id)    REFERENCES NILE_EMPLOYEE(emp_id) ON DELETE CASCADE,
    FOREIGN KEY (client_id) REFERENCES CLIENT(client_id)     ON DELETE CASCADE
);

-- ────────────────────────────────────────────────────────────
--  TABLE: BRANCH_SUPPLIER
-- ────────────────────────────────────────────────────────────
CREATE TABLE BRANCH_SUPPLIER (
    branch_id     VARCHAR(10),
    supplier_name VARCHAR(50),
    item_supplied VARCHAR(30),
    PRIMARY KEY (branch_id, supplier_name),
    FOREIGN KEY (branch_id) REFERENCES BRANCH(branch_id)
);

-- ============================================================
--  DATA POPULATION
--  Order: employees (no branch yet) → branches → update
--         branch_ids → clients → works_with → suppliers
-- ============================================================

-- ── Step 1: Insert top-level supervisor (EMP-001) first ─────
INSERT INTO NILE_EMPLOYEE (emp_id, first_name, last_name, birth_date, sex, salary, supervisor_id, branch_id)
VALUES ('EMP-001', 'Shalifu', 'Mutakubwa', '1997-04-12', 'M', 2990000, NULL, NULL);

-- ── Step 2: Insert second-level supervisors (report to EMP-001)
INSERT INTO NILE_EMPLOYEE (emp_id, first_name, last_name, birth_date, sex, salary, supervisor_id, branch_id)
VALUES
    ('EMP-002', 'Behaisa',  'Primo',    '2006-03-12', 'M', 300000, 'EMP-001', NULL),
    ('EMP-006', 'Orode',    'Paul',     '2008-07-11', 'M', 300000, 'EMP-001', NULL);

-- ── Step 3: Insert remaining staff ──────────────────────────
INSERT INTO NILE_EMPLOYEE (emp_id, first_name, last_name, birth_date, sex, salary, supervisor_id, branch_id)
VALUES
    ('EMP-003', 'Balikoowa', 'Sula',    '2004-04-29', 'M', 200000, 'EMP-006', NULL),
    ('EMP-004', 'Sana',      'Juliana', '2004-04-03', 'M', 200000, 'EMP-002', NULL),
    ('EMP-005', 'Tebajanga', 'Taibu',   '2009-05-12', 'M', 200000, 'EMP-002', NULL),
    ('EMP-007', 'Sean',      'Semei',   '2007-04-12', 'M', 200000, 'EMP-006', NULL),
    ('EMP-008', 'Asoni',     'Judith',  '2000-08-22', 'M', 200000, 'EMP-002', NULL),
    ('EMP-009', 'Lokello',   'Luke',    '2006-01-30', 'M', 200000, 'EMP-006', NULL),
    ('EMP-010', 'Nyende',    'Ashiraf', '2005-04-17', 'M', 200000, 'EMP-002', NULL);

-- ── Step 4: Insert branches (manager FKs now satisfy NILE_EMPLOYEE)
INSERT INTO BRANCH VALUES ('BR-01', 'MASESE',     'EMP-001');
INSERT INTO BRANCH VALUES ('BR-02', 'LUBAS ROAD', 'EMP-002');
INSERT INTO BRANCH VALUES ('BR-03', 'JINJA CITY', 'EMP-006');

-- ── Step 5: Assign branch_ids to employees ──────────────────
-- EMP-001 is at MASESE (BR-01)
UPDATE NILE_EMPLOYEE SET branch_id = 'BR-01' WHERE emp_id = 'EMP-001';

-- Employees supervised by EMP-002 → LUBAS ROAD (BR-02)
UPDATE NILE_EMPLOYEE SET branch_id = 'BR-02' WHERE supervisor_id = 'EMP-002';

-- EMP-002 herself is also at BR-02
UPDATE NILE_EMPLOYEE SET branch_id = 'BR-02' WHERE emp_id = 'EMP-002';

-- EMP-006 and employees supervised by EMP-006 → JINJA CITY (BR-03)
UPDATE NILE_EMPLOYEE SET branch_id = 'BR-03' WHERE emp_id = 'EMP-006';
UPDATE NILE_EMPLOYEE SET branch_id = 'BR-03' WHERE supervisor_id = 'EMP-006';

SELECT * FROM BRANCH;
SELECT * FROM NILE_EMPLOYEE;

-- ── Step 6: Clients ─────────────────────────────────────────
INSERT INTO CLIENT VALUES
    ('CL-001', 'NILE TRAVELS',        'BR-02'),
    ('CL-002', 'TRAVEL SPECIALISTS',  'BR-01'),
    ('CL-003', 'RESORT TRAVELS JJA',  'BR-01'),
    ('CL-004', 'BUNJAKO BEACH TOURS', 'BR-03');

SELECT * FROM CLIENT;

-- ── Step 7: Branch suppliers ────────────────────────────────
INSERT INTO BRANCH_SUPPLIER VALUES
    ('BR-01', 'RWENZORI BOTTLERS',    'SODA AND WATER'),
    ('BR-02', 'TOTAL ENERGIES',       'FUEL'),
    ('BR-03', 'MAAMA AKRAM CATERING', 'FOOD LOGISTICS'),
    ('BR-02', 'BIN SULA AUTOPARTS',   'TYRES');

SELECT * FROM BRANCH_SUPPLIER;

-- ── Step 8: Works-with records ──────────────────────────────
INSERT INTO WORKS_WITH VALUES
    ('EMP-001', 'CL-001', 60000),
    ('EMP-005', 'CL-002', 230000),
    ('EMP-004', 'CL-003', 40000),
    ('EMP-003', 'CL-004', 55000),
    ('EMP-010', 'CL-001', 6000),
    ('EMP-007', 'CL-002', 230000),
    ('EMP-009', 'CL-003', 40000),
    ('EMP-006', 'CL-004', 20000);

SELECT * FROM WORKS_WITH;

-- ============================================================
--  ADD password & role COLUMNS for UI login
-- ============================================================
ALTER TABLE NILE_EMPLOYEE
    ADD COLUMN password VARCHAR(255),
    ADD COLUMN role     VARCHAR(20);   -- 'BIG BOSS' | 'MANAGER' | 'STAFF'

-- ── Assign roles ────────────────────────────────────────────
-- Super Manager
UPDATE NILE_EMPLOYEE SET role = 'BIG BOSS' WHERE emp_id = 'EMP-001';

-- Branch Managers
UPDATE NILE_EMPLOYEE SET role = 'MANAGER'  WHERE emp_id IN ('EMP-002', 'EMP-006');

-- All other staff
UPDATE NILE_EMPLOYEE SET role = 'STAFF'
WHERE emp_id NOT IN ('EMP-001', 'EMP-002', 'EMP-006');

-- ── Set default passwords (password = emp_id for dev/testing)
-- TODO: replace with hashed values before going to production!
UPDATE NILE_EMPLOYEE SET password = 'EMP-001' WHERE emp_id = 'EMP-001';
UPDATE NILE_EMPLOYEE SET password = 'EMP-002' WHERE emp_id = 'EMP-002';
UPDATE NILE_EMPLOYEE SET password = 'EMP-003' WHERE emp_id = 'EMP-003';
UPDATE NILE_EMPLOYEE SET password = 'EMP-004' WHERE emp_id = 'EMP-004';
UPDATE NILE_EMPLOYEE SET password = 'EMP-005' WHERE emp_id = 'EMP-005';
UPDATE NILE_EMPLOYEE SET password = 'EMP-006' WHERE emp_id = 'EMP-006';
UPDATE NILE_EMPLOYEE SET password = 'EMP-007' WHERE emp_id = 'EMP-007';
UPDATE NILE_EMPLOYEE SET password = 'EMP-008' WHERE emp_id = 'EMP-008';
UPDATE NILE_EMPLOYEE SET password = 'EMP-009' WHERE emp_id = 'EMP-009';
UPDATE NILE_EMPLOYEE SET password = 'EMP-010' WHERE emp_id = 'EMP-010';

SELECT * FROM NILE_EMPLOYEE;
DESCRIBE NILE_EMPLOYEE;
