-- PARADOX - Database Schema

-- Create and use dedicated database
CREATE DATABASE IF NOT EXISTS paradox_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE paradox_db;

DROP TABLE IF EXISTS integrity_reports;
DROP TABLE IF EXISTS attendance_records;
DROP TABLE IF EXISTS submissions;
DROP TABLE IF EXISTS assignments;
DROP TABLE IF EXISTS academic_records;
DROP TABLE IF EXISTS students;

-- Core student table
CREATE TABLE students (
    id            BIGINT PRIMARY KEY AUTO_INCREMENT,
    enrollment_no VARCHAR(50) NOT NULL UNIQUE,
    full_name     VARCHAR(150) NOT NULL,
    email         VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    program       VARCHAR(100),
    year_level    INT,
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Academic records (per-course / per-semester)
CREATE TABLE academic_records (
    id           BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_id   BIGINT NOT NULL,
    course_code  VARCHAR(50) NOT NULL,
    course_name  VARCHAR(150) NOT NULL,
    semester     VARCHAR(20),
    grade        VARCHAR(5),
    gpa_points   DECIMAL(3,2),
    created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_academic_student
        FOREIGN KEY (student_id) REFERENCES students(id)
        ON DELETE CASCADE
);

-- Assignments
CREATE TABLE assignments (
    id           BIGINT PRIMARY KEY AUTO_INCREMENT,
    course_code  VARCHAR(50) NOT NULL,
    title        VARCHAR(200) NOT NULL,
    description  TEXT,
    due_date     DATETIME NOT NULL,
    max_marks    INT NOT NULL
);

-- Submissions (student submission to assignment)
CREATE TABLE submissions (
    id               BIGINT PRIMARY KEY AUTO_INCREMENT,
    assignment_id    BIGINT NOT NULL,
    student_id       BIGINT NOT NULL,
    submitted_at     DATETIME,
    marks_obtained   INT,
    plagiarism_score DECIMAL(5,2), -- 0–100 %
    status           VARCHAR(30),  -- ON_TIME, LATE, MISSING
    CONSTRAINT fk_submission_assignment
        FOREIGN KEY (assignment_id) REFERENCES assignments(id)
        ON DELETE CASCADE,
    CONSTRAINT fk_submission_student
        FOREIGN KEY (student_id) REFERENCES students(id)
        ON DELETE CASCADE
);

-- Attendance (per day / per course)
CREATE TABLE attendance_records (
    id           BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_id   BIGINT NOT NULL,
    course_code  VARCHAR(50) NOT NULL,
    attendance_date DATE NOT NULL,
    status       VARCHAR(10) NOT NULL, -- PRESENT / ABSENT
    CONSTRAINT fk_attendance_student
        FOREIGN KEY (student_id) REFERENCES students(id)
        ON DELETE CASCADE
);

-- Integrity reports (optional persistence of analysis)
CREATE TABLE integrity_reports (
    id             BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_id     BIGINT NOT NULL,
    generated_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    risk_score     DECIMAL(4,1), -- 0–100
    risk_level     VARCHAR(20),  -- LOW / MEDIUM / HIGH
    summary        VARCHAR(255),
    details        TEXT,
    CONSTRAINT fk_report_student
        FOREIGN KEY (student_id) REFERENCES students(id)
        ON DELETE CASCADE
);

