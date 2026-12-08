-- =====================================================================
-- Academic ERP - Use Case 6.3 (Student View Bill History)
-- File   : create_tables.sql
-- Purpose: Creates the database and all tables with primary keys,
--          data types and NOT NULL rules.
--          Foreign keys, UNIQUE constraints, CHECK constraints and
--          indexes are added separately in alter_tables.sql.
-- Run order: 1) create_tables.sql  2) alter_tables.sql  3) insert_data.sql
-- =====================================================================

CREATE DATABASE IF NOT EXISTS academic_erp
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE academic_erp;

-- Drop in reverse dependency order so the script can be re-run safely.
DROP TABLE IF EXISTS payments;
DROP TABLE IF EXISTS bills;
DROP TABLE IF EXISTS students;
DROP TABLE IF EXISTS domains;
DROP TABLE IF EXISTS users;

-- ---------------------------------------------------------------------
-- users : every person who can log in with Google (ADMIN or STUDENT).
-- The role is stored here, so the backend never trusts a role sent
-- by the browser.
-- ---------------------------------------------------------------------
CREATE TABLE users (
    user_id     BIGINT        NOT NULL AUTO_INCREMENT,
    email       VARCHAR(100)  NOT NULL,
    full_name   VARCHAR(100)  NOT NULL,
    role        VARCHAR(20)   NOT NULL,
    is_active   BOOLEAN       NOT NULL DEFAULT TRUE,
    CONSTRAINT pk_users PRIMARY KEY (user_id)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- domains : academic programmes such as M.Tech CSE, iM.Tech ECE.
-- Kept in its own table so the programme name is not repeated for
-- every student (normalisation).
-- ---------------------------------------------------------------------
CREATE TABLE domains (
    domain_id   BIGINT        NOT NULL AUTO_INCREMENT,
    code        VARCHAR(20)   NOT NULL,
    name        VARCHAR(100)  NOT NULL,
    CONSTRAINT pk_domains PRIMARY KEY (domain_id)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- students : academic details of a STUDENT user (1 user -> 1 student).
-- The student's name and email live in users (not repeated here).
-- ---------------------------------------------------------------------
CREATE TABLE students (
    student_id      BIGINT       NOT NULL AUTO_INCREMENT,
    user_id         BIGINT       NOT NULL,
    roll_number     VARCHAR(20)  NOT NULL,
    domain_id       BIGINT       NOT NULL,
    admission_year  INT          NOT NULL,
    CONSTRAINT pk_students PRIMARY KEY (student_id)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- bills : one fee bill raised for a student.
-- Total paid, remaining balance and status are NOT stored here.
-- They are calculated from the payments table every time.
-- ---------------------------------------------------------------------
CREATE TABLE bills (
    bill_id      BIGINT         NOT NULL AUTO_INCREMENT,
    student_id   BIGINT         NOT NULL,
    description  VARCHAR(200)   NOT NULL,
    bill_date    DATE           NOT NULL,
    due_date     DATE           NOT NULL,
    amount       DECIMAL(10,2)  NOT NULL,
    CONSTRAINT pk_bills PRIMARY KEY (bill_id)
) ENGINE = InnoDB AUTO_INCREMENT = 1001;

-- ---------------------------------------------------------------------
-- payments : one instalment paid towards a bill (1 bill -> many payments).
-- ---------------------------------------------------------------------
CREATE TABLE payments (
    payment_id             BIGINT         NOT NULL AUTO_INCREMENT,
    bill_id                BIGINT         NOT NULL,
    instalment_no          INT            NOT NULL,
    payment_date           DATE           NOT NULL,
    amount                 DECIMAL(10,2)  NOT NULL,
    payment_mode           VARCHAR(20)    NOT NULL,
    transaction_reference  VARCHAR(50)    NOT NULL,
    CONSTRAINT pk_payments PRIMARY KEY (payment_id)
) ENGINE = InnoDB AUTO_INCREMENT = 5001;
