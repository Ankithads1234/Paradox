# PARADOX Architecture

This document describes the system design and integrity analysis flow. For setup and run instructions, see [README.md](README.md).

---

## Layer Diagram

```mermaid
flowchart TB
    subgraph Presentation
        ParadoxApp[ParadoxApp - Console]
    end

    subgraph ServiceLayer
        StudentSvc[StudentService]
        AcademicSvc[AcademicRecordService]
        AssignmentSvc[AssignmentService]
        SubmissionSvc[SubmissionService]
        AttendanceSvc[AttendanceService]
        IntegritySvc[IntegrityAnalysisService]
    end

    subgraph DAOLayer
        StudentDao[StudentDao]
        AcademicDao[AcademicRecordDao]
        AssignmentDao[AssignmentDao]
        SubmissionDao[SubmissionDao]
        AttendanceDao[AttendanceDao]
        IntegrityReportDao[IntegrityReportDao]
    end

    subgraph Models
        Student[Student]
        AcademicRecord[AcademicRecord]
        Assignment[Assignment]
        Submission[Submission]
        AttendanceRecord[AttendanceRecord]
        IntegrityReport[IntegrityReport]
    end

    subgraph Database
        MySQL[(MySQL)]
    end

    ParadoxApp --> StudentSvc
    ParadoxApp --> AcademicSvc
    ParadoxApp --> AssignmentSvc
    ParadoxApp --> SubmissionSvc
    ParadoxApp --> AttendanceSvc
    ParadoxApp --> IntegritySvc

    StudentSvc --> StudentDao
    AcademicSvc --> AcademicDao
    AssignmentSvc --> AssignmentDao
    SubmissionSvc --> SubmissionDao
    AttendanceSvc --> AttendanceDao
    IntegritySvc --> StudentDao
    IntegritySvc --> AcademicDao
    IntegritySvc --> SubmissionDao
    IntegritySvc --> AttendanceDao
    IntegritySvc --> IntegrityReportDao

    StudentDao --> Student
    AcademicDao --> AcademicRecord
    AssignmentDao --> Assignment
    SubmissionDao --> Submission
    AttendanceDao --> AttendanceRecord
    IntegrityReportDao --> IntegrityReport

    StudentDao --> MySQL
    AcademicDao --> MySQL
    AssignmentDao --> MySQL
    SubmissionDao --> MySQL
    AttendanceDao --> MySQL
    IntegrityReportDao --> MySQL
```

---

## Integrity Analysis Flow

```mermaid
flowchart TB
    subgraph Input
        Enrollment[Enrollment No]
    end

    subgraph Load
        Student[Student]
        Records[Academic Records]
        Submissions[Submissions]
        Attendance[Attendance]
    end

    subgraph Compute
        AvgGPA[avgGPA]
        AvgPlag[avgPlagiarism]
        LateMiss[lateOrMissing count]
        AttendPct[attendancePct]
    end

    subgraph Risk
        Score[riskScore = 0]
        R1["+30 if attendancePct < 60 and GPA > 8"]
        R2["+30 if avgPlag > 30"]
        R3["+20 if lateOrMissing > 2"]
        Level["LOW (<30), MEDIUM (30-59), HIGH (>=60)"]
    end

    subgraph Output
        Report[IntegrityReport]
    end

    Enrollment --> Student
    Student --> Records
    Student --> Submissions
    Student --> Attendance
    Records --> AvgGPA
    Submissions --> AvgPlag
    Submissions --> LateMiss
    Attendance --> AttendPct
    AvgGPA --> R1
    AttendPct --> R1
    AvgPlag --> R2
    LateMiss --> R3
    R1 --> Score
    R2 --> Score
    R3 --> Score
    Score --> Level
    Level --> Report
```

---

## Risk Model

| Factor | Condition | Contribution |
|--------|-----------|--------------|
| GPA vs Attendance | attendance < 60% **and** GPA > 8.0 | +30 |
| Plagiarism | average plagiarism score > 30% | +30 |
| Late/Missing | count of LATE or MISSING submissions > 2 | +20 |

**Risk Level (derived from total score):**

| Score | Level |
|-------|-------|
| 0–29 | LOW |
| 30–59 | MEDIUM |
| 60+ | HIGH |

---

## Design Decisions

| Decision | Rationale |
|----------|-----------|
| **DAO pattern** | Clean separation of persistence from business logic; enables testing and swapping implementations |
| **PBKDF2 for passwords** | Salted, slow hashing; resists rainbow tables and brute force; legacy SHA-256 hashes migrated on login |
| **Single DAO instances** | One instance per DAO type shared across services; avoids redundant connections and state drift |
| **Enums for status** | `SubmissionStatus` (ON_TIME, LATE, MISSING) and `AttendanceStatus` (PRESENT, ABSENT) ensure valid values and reject typos |
| **Session / current user** | After login, enrollment can be reused via "Use logged-in student?" to reduce re-entry |
