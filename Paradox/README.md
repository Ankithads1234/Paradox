# PARADOX – Student Self-Consistency & Integrity Analyzer

PARADOX is a **console-based Java application** backed by **MySQL** that analyzes student data to evaluate:

- **Student authenticity**
- **Performance consistency**
- **Academic integrity risks**

It uses a **DAO (Data Access Object) architecture** to cleanly separate database access from business logic.

---

## Features

- **Student Registration**
- **Student Login Authentication**
- **Academic Record Management (CRUD)**
- **Assignment & Submission Tracking (CRUD)**
- **Attendance Monitoring (CRUD)**
- **Integrity Analysis & Consistency Report Generation**

Relational integrity is maintained via foreign keys. The integrity analysis module fetches student data via DAO interfaces (separate queries per entity) and aggregates it in the service layer to highlight **irregular academic patterns**.

---

## Tech Stack

- **Language**: Java 17 (plain console application)
- **Build Tool**: Maven
- **Database**: MySQL 8+
- **Persistence**: JDBC with DAO pattern

---

## Project Structure (High Level)

```text
paradox/
  pom.xml
  README.md
  schema.sql
  src/
    main/
      java/
        com/paradox/
          app/           # Console entry point & menus
          model/         # Entity/POJO classes
          dao/           # DAO interfaces
          dao/impl/      # JDBC-based DAO implementations
          service/       # Business logic & integrity analysis
          util/          # DB connection & helpers
      resources/
        db.properties    # MySQL connection configuration
```

---

## Database Setup

1. **Create a database** in MySQL (for example `paradox_db`):

```sql
CREATE DATABASE paradox_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. **Run the schema** from `schema.sql` in that database:

```bash
mysql -u your_user -p paradox_db < schema.sql
```

3. **Configure DB credentials** in `src/main/resources/db.properties`:

```properties
db.url=jdbc:mysql://localhost:3306/paradox_db
db.username=your_user
db.password=your_password
```

---

## Build & Run

From the project root:

```bash
mvn clean package
```

Then run the generated JAR:

```bash
java -jar target/paradox-1.0.0.jar
```

You will see a **console menu** that guides you through:

- Registering students
- Logging in
- Managing academic records, assignments, submissions, and attendance
- Generating integrity & consistency reports

---

## Integrity Analysis (Overview)

The integrity analysis module:

- Aggregates **GPA / grades** from academic records
- Aggregates **attendance percentage** from attendance records
- Aggregates **plagiarism and late submission patterns** from submissions
- Flags students when it detects inconsistencies, such as:
  - High grades but very low attendance
  - High plagiarism scores
  - Sudden unusual performance spikes

This logic is implemented in the **service layer**, which fetches student data via DAO interfaces (separate queries per entity) and aggregates it to compute risk scores and textual explanations.

---

## Extensibility

PARADOX is intentionally designed to be **extensible**:

- Add new DAOs for additional data sources
- Plug in an **AI-based anomaly detector** on top of the existing data aggregation layer
- Replace the console interface with a **web UI** or **desktop client** while keeping the same DAO and service layers

---

## Notes

- This project focuses on **clean DAO architecture** and **clear academic integrity workflows**.
- All core modules are implemented as **POJOs + DAOs + Services** for easier testing and maintenance.

