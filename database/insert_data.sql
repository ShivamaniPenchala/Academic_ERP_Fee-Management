-- =====================================================================
-- Academic ERP - Use Case 6.3 (Student View Bill History)
-- File   : insert_data.sql
-- Purpose: Sample (fictional) data for the demonstration.
-- Run this AFTER create_tables.sql and alter_tables.sql.
--
-- !!! BEFORE RUNNING: replace the two placeholder Gmail addresses below
-- !!! with YOUR OWN two Google accounts (one for Admin, one for Student):
-- !!!     your.admin.email@gmail.com    -> Admin Google account
-- !!!     your.student.email@gmail.com  -> Student Google account
-- The other students use @example.edu addresses. They cannot sign in with
-- Google, but their data is visible to the Admin.
--
-- Status of each bill (calculated by the backend from payments, assuming
-- the demo happens between December 2026 and June 2027):
--   PAID            : balance = 0
--   OVERDUE         : due date passed and balance > 0
--   PARTIALLY PAID  : some payment made, due date not passed
--   PENDING         : no payment yet, due date not passed
-- =====================================================================

USE academic_erp;

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE payments;
TRUNCATE TABLE bills;
TRUNCATE TABLE students;
TRUNCATE TABLE domains;
TRUNCATE TABLE users;
SET FOREIGN_KEY_CHECKS = 1;

-- ------------------------------ users --------------------------------
INSERT INTO users (user_id, email, full_name, role, is_active) VALUES
    (1, 'your.admin.email@gmail.com', 'Accounts Administrator', 'ADMIN', TRUE),
    (2, 'your.student.email@gmail.com', 'Aarav Sharma', 'STUDENT', TRUE),
    (3, 'priya.nair@example.edu', 'Priya Nair', 'STUDENT', TRUE),
    (4, 'rohan.verma@example.edu', 'Rohan Verma', 'STUDENT', TRUE),
    (5, 'sneha.iyer@example.edu', 'Sneha Iyer', 'STUDENT', TRUE),
    (6, 'karan.mehta@example.edu', 'Karan Mehta', 'STUDENT', TRUE),
    (7, 'ananya.reddy@example.edu', 'Ananya Reddy', 'STUDENT', TRUE);

-- ----------------------------- domains -------------------------------
INSERT INTO domains (domain_id, code, name) VALUES
    (1, 'MT-CSE', 'M.Tech CSE'),
    (2, 'IMT-CSE', 'iM.Tech CSE'),
    (3, 'MT-ECE', 'M.Tech ECE'),
    (4, 'IMT-ECE', 'iM.Tech ECE'),
    (5, 'MS-DS', 'M.Sc Digital Society');

-- ----------------------------- students ------------------------------
INSERT INTO students (student_id, user_id, roll_number, domain_id, admission_year) VALUES
    (1, 2, 'MT2025001', 1, 2025),
    (2, 3, 'IMT2023014', 2, 2023),
    (3, 4, 'MT2025027', 3, 2025),
    (4, 5, 'IMT2024008', 4, 2024),
    (5, 6, 'MS2025003', 5, 2025),
    (6, 7, 'IMT2023041', 2, 2023);

-- ------------------------------ bills --------------------------------
INSERT INTO bills (bill_id, student_id, description, bill_date, due_date, amount) VALUES
    (1001, 1, 'Semester 1 Tuition Fee (Aug-Dec 2025)', '2025-07-15', '2025-08-31', 50000.00),
    (1002, 1, 'Hostel Fee - Semester 1', '2025-07-15', '2025-08-31', 30000.00),
    (1003, 1, 'Semester 2 Tuition Fee (Jan-May 2026)', '2026-01-05', '2026-02-15', 50000.00),
    (1004, 1, 'Semester 3 Tuition Fee (Aug-Dec 2026)', '2026-07-15', '2026-09-30', 50000.00),
    (1005, 1, 'Library and Laboratory Fee 2026-27', '2026-11-01', '2027-06-30', 8000.00),
    (1006, 1, 'Semester 4 Tuition Fee (Jan-May 2027)', '2026-12-01', '2027-06-30', 50000.00),
    (1007, 1, 'End-Semester Examination Fee', '2026-09-01', '2026-10-15', 2500.00),
    (1008, 2, 'Semester 7 Tuition Fee (Aug-Dec 2026)', '2026-07-10', '2026-08-31', 60000.00),
    (1009, 2, 'Hostel Fee - Semester 7', '2026-07-10', '2026-08-31', 32000.00),
    (1010, 2, 'Convocation and Alumni Fee', '2026-11-20', '2027-06-30', 5000.00),
    (1011, 3, 'Semester 3 Tuition Fee (Aug-Dec 2026)', '2026-07-15', '2026-09-30', 50000.00),
    (1012, 3, 'Mess Advance - Semester 3', '2026-07-15', '2027-06-30', 18000.00),
    (1013, 3, 'Semester 4 Tuition Fee (Jan-May 2027)', '2026-12-01', '2027-06-30', 50000.00),
    (1014, 4, 'Semester 5 Tuition Fee (Aug-Dec 2026)', '2026-07-10', '2026-08-31', 55000.00),
    (1015, 4, 'Laboratory Fee 2026-27', '2026-07-10', '2027-06-30', 6000.00),
    (1016, 5, 'Semester 3 Tuition Fee (Aug-Dec 2026)', '2026-07-15', '2026-09-30', 45000.00),
    (1017, 5, 'Hostel Fee - Semester 3', '2026-07-15', '2026-09-30', 28000.00),
    (1018, 5, 'Field Study Fee', '2026-10-01', '2027-06-30', 4000.00),
    (1019, 6, 'Semester 7 Tuition Fee (Aug-Dec 2026)', '2026-07-10', '2026-08-31', 60000.00),
    (1020, 6, 'Hostel Fee - Semester 7', '2026-07-10', '2027-06-30', 32000.00);

-- ----------------------------- payments ------------------------------
INSERT INTO payments (payment_id, bill_id, instalment_no, payment_date, amount, payment_mode, transaction_reference) VALUES
    (5001, 1001, 1, '2025-08-01', 15000.00, 'UPI', 'TXN202508015001'),
    (5002, 1001, 2, '2025-08-15', 10000.00, 'NET_BANKING', 'TXN202508155002'),
    (5003, 1001, 3, '2025-08-30', 25000.00, 'UPI', 'TXN202508305003'),
    (5004, 1002, 1, '2025-08-05', 30000.00, 'CARD', 'TXN202508055004'),
    (5005, 1003, 1, '2026-01-20', 20000.00, 'UPI', 'TXN202601205005'),
    (5006, 1003, 2, '2026-02-10', 30000.00, 'NET_BANKING', 'TXN202602105006'),
    (5007, 1004, 1, '2026-08-01', 20000.00, 'UPI', 'TXN202608015007'),
    (5008, 1004, 2, '2026-09-10', 15000.00, 'UPI', 'TXN202609105008'),
    (5009, 1005, 1, '2026-11-15', 3000.00, 'CASH', 'TXN202611155009'),
    (5010, 1008, 1, '2026-07-25', 30000.00, 'NET_BANKING', 'TXN202607255010'),
    (5011, 1008, 2, '2026-08-20', 30000.00, 'NET_BANKING', 'TXN202608205011'),
    (5012, 1009, 1, '2026-08-01', 16000.00, 'UPI', 'TXN202608015012'),
    (5013, 1009, 2, '2026-08-28', 10000.00, 'UPI', 'TXN202608285013'),
    (5014, 1011, 1, '2026-08-12', 50000.00, 'CHEQUE', 'TXN202608125014'),
    (5015, 1012, 1, '2026-08-02', 6000.00, 'UPI', 'TXN202608025015'),
    (5016, 1012, 2, '2026-09-02', 6000.00, 'UPI', 'TXN202609025016'),
    (5017, 1012, 3, '2026-10-02', 6000.00, 'UPI', 'TXN202610025017'),
    (5018, 1013, 1, '2026-12-03', 10000.00, 'UPI', 'TXN202612035018'),
    (5019, 1014, 1, '2026-08-05', 20000.00, 'UPI', 'TXN202608055019'),
    (5020, 1014, 2, '2026-09-15', 15000.00, 'UPI', 'TXN202609155020'),
    (5021, 1014, 3, '2026-10-20', 10000.00, 'CARD', 'TXN202610205021'),
    (5022, 1016, 1, '2026-08-10', 45000.00, 'NET_BANKING', 'TXN202608105022'),
    (5023, 1018, 1, '2026-10-15', 4000.00, 'UPI', 'TXN202610155023'),
    (5024, 1019, 1, '2026-07-20', 20000.00, 'UPI', 'TXN202607205024'),
    (5025, 1019, 2, '2026-08-10', 20000.00, 'UPI', 'TXN202608105025'),
    (5026, 1019, 3, '2026-08-25', 20000.00, 'UPI', 'TXN202608255026'),
    (5027, 1020, 1, '2026-08-01', 12000.00, 'UPI', 'TXN202608015027');

-- Summary of sample bills (for testing):
--   Bill 1001 | Aarav Sharma   | amount  50000 | paid  50000 | balance      0 | instalments 3 | PAID
--   Bill 1002 | Aarav Sharma   | amount  30000 | paid  30000 | balance      0 | instalments 1 | PAID
--   Bill 1003 | Aarav Sharma   | amount  50000 | paid  50000 | balance      0 | instalments 2 | PAID
--   Bill 1004 | Aarav Sharma   | amount  50000 | paid  35000 | balance  15000 | instalments 2 | OVERDUE
--   Bill 1005 | Aarav Sharma   | amount   8000 | paid   3000 | balance   5000 | instalments 1 | PARTIALLY_PAID
--   Bill 1006 | Aarav Sharma   | amount  50000 | paid      0 | balance  50000 | instalments 0 | PENDING
--   Bill 1007 | Aarav Sharma   | amount   2500 | paid      0 | balance   2500 | instalments 0 | OVERDUE
--   Bill 1008 | Priya Nair     | amount  60000 | paid  60000 | balance      0 | instalments 2 | PAID
--   Bill 1009 | Priya Nair     | amount  32000 | paid  26000 | balance   6000 | instalments 2 | OVERDUE
--   Bill 1010 | Priya Nair     | amount   5000 | paid      0 | balance   5000 | instalments 0 | PENDING
--   Bill 1011 | Rohan Verma    | amount  50000 | paid  50000 | balance      0 | instalments 1 | PAID
--   Bill 1012 | Rohan Verma    | amount  18000 | paid  18000 | balance      0 | instalments 3 | PAID
--   Bill 1013 | Rohan Verma    | amount  50000 | paid  10000 | balance  40000 | instalments 1 | PARTIALLY_PAID
--   Bill 1014 | Sneha Iyer     | amount  55000 | paid  45000 | balance  10000 | instalments 3 | OVERDUE
--   Bill 1015 | Sneha Iyer     | amount   6000 | paid      0 | balance   6000 | instalments 0 | PENDING
--   Bill 1016 | Karan Mehta    | amount  45000 | paid  45000 | balance      0 | instalments 1 | PAID
--   Bill 1017 | Karan Mehta    | amount  28000 | paid      0 | balance  28000 | instalments 0 | OVERDUE
--   Bill 1018 | Karan Mehta    | amount   4000 | paid   4000 | balance      0 | instalments 1 | PAID
--   Bill 1019 | Ananya Reddy   | amount  60000 | paid  60000 | balance      0 | instalments 3 | PAID
--   Bill 1020 | Ananya Reddy   | amount  32000 | paid  12000 | balance  20000 | instalments 1 | PARTIALLY_PAID
