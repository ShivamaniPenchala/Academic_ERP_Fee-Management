-- =====================================================================
-- Academic ERP - Use Case 6.3 (Student View Bill History)
-- File   : alter_tables.sql
-- Purpose: Adds UNIQUE constraints, CHECK constraints, indexes and
--          foreign keys to the tables created by create_tables.sql.
-- Run this AFTER create_tables.sql and BEFORE insert_data.sql.
-- (CHECK constraints are enforced by MySQL 8.0.16 and newer.)
-- =====================================================================

USE academic_erp;

-- ------------------------------ users --------------------------------
ALTER TABLE users
    ADD CONSTRAINT uk_users_email UNIQUE (email),
    ADD CONSTRAINT chk_users_role CHECK (role IN ('ADMIN', 'STUDENT'));

-- ----------------------------- domains -------------------------------
ALTER TABLE domains
    ADD CONSTRAINT uk_domains_code UNIQUE (code),
    ADD CONSTRAINT uk_domains_name UNIQUE (name);

-- ----------------------------- students ------------------------------
-- uk_students_user makes users -> students a ONE-TO-ONE relationship.
ALTER TABLE students
    ADD CONSTRAINT uk_students_user UNIQUE (user_id),
    ADD CONSTRAINT uk_students_roll_number UNIQUE (roll_number),
    ADD CONSTRAINT chk_students_admission_year CHECK (admission_year BETWEEN 2000 AND 2100),
    ADD INDEX idx_students_domain (domain_id),
    ADD CONSTRAINT fk_students_user
        FOREIGN KEY (user_id) REFERENCES users (user_id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    ADD CONSTRAINT fk_students_domain
        FOREIGN KEY (domain_id) REFERENCES domains (domain_id)
        ON DELETE RESTRICT ON UPDATE CASCADE;

-- ------------------------------ bills --------------------------------
ALTER TABLE bills
    ADD CONSTRAINT chk_bills_amount_positive CHECK (amount > 0),
    ADD CONSTRAINT chk_bills_due_after_bill CHECK (due_date >= bill_date),
    ADD INDEX idx_bills_student (student_id),
    ADD INDEX idx_bills_due_date (due_date),
    ADD CONSTRAINT fk_bills_student
        FOREIGN KEY (student_id) REFERENCES students (student_id)
        ON DELETE RESTRICT ON UPDATE CASCADE;

-- ----------------------------- payments ------------------------------
-- uk_payments_bill_instalment : a bill cannot have two "instalment 2" rows.
-- uk_payments_txn_ref         : the same bank/UPI transaction cannot be
--                               recorded twice (prevents duplicate payments).
ALTER TABLE payments
    ADD CONSTRAINT uk_payments_bill_instalment UNIQUE (bill_id, instalment_no),
    ADD CONSTRAINT uk_payments_txn_ref UNIQUE (transaction_reference),
    ADD CONSTRAINT chk_payments_amount_positive CHECK (amount > 0),
    ADD CONSTRAINT chk_payments_instalment_no CHECK (instalment_no >= 1),
    ADD CONSTRAINT chk_payments_mode
        CHECK (payment_mode IN ('CASH', 'UPI', 'CARD', 'NET_BANKING', 'CHEQUE')),
    ADD INDEX idx_payments_payment_date (payment_date),
    ADD CONSTRAINT fk_payments_bill
        FOREIGN KEY (bill_id) REFERENCES bills (bill_id)
        ON DELETE RESTRICT ON UPDATE CASCADE;

-- Note: "total payments of a bill must not exceed the bill amount" cannot be
-- written as a simple CHECK constraint (it spans many rows). It is enforced
-- in the backend (PaymentService.addPayment) before every insert.
