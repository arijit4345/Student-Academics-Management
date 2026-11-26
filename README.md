<<<<<<< HEAD
# Student Academic Record Management System — MVC + MySQL

Desktop application built with Java 17, Swing, JDBC, MySQL and Maven.

## Architecture (MVC + DAO)
- `model/`: Student, Attendance and Mark domain objects.
- `view/`: Swing windows, panels, forms and tables only.
- `controller/`: UI event handling, validation and coordination.
- `dao/`: all SQL queries and persistence operations.
- `util/Database.java`: centralized JDBC connection and table initialization.

Views do not run SQL. Controllers do not contain SQL. Models do not depend on Swing or JDBC.

## Requirements
- JDK 17 or later
- Maven 3.8+
- MySQL Server 8.0+ (and optionally MySQL Workbench)

## 1. Create the database
Open MySQL Workbench, open `database/student_academic_records.sql`, and execute it.
This creates the `student_academic_records` database and all three tables.

Alternatively, in a MySQL command prompt:
```sql
SOURCE path/to/database/student_academic_records.sql;
```

## 2. Configure your MySQL credentials
Open `src/main/resources/database.properties` and update:
```properties
db.url=jdbc:mysql://localhost:3306/student_academic_records?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
db.username=root
db.password=YOUR_MYSQL_PASSWORD
```
Replace `YOUR_MYSQL_PASSWORD` with your actual MySQL password. If your MySQL user is not `root`, change the username too. Keep the database name and port aligned with your MySQL setup.

## 3. Build and run (Windows)
Open a terminal in the project root and run:
```bash
mvn clean package
java -jar target/student-academic-records-mvc-1.0.0.jar
```
Or double-click `run.bat`. The MySQL Connector/J dependency is downloaded automatically by Maven.

## Features
- Student registration, update, deletion and listing.
- Attendance entry (Present, Absent, Late); entering attendance again for the same student/date updates the status.
- Examination marks entry and automatic grade calculation.
- Individual student report with attendance percentage, subject/exam results, weighted overall average and grade.
- Export individual reports to TXT.

## Grade scale
A+ >= 90, A >= 80, B >= 70, C >= 60, D >= 50, F < 50. Attendance counts Present and Late as attended.

## Troubleshooting
- `Communications link failure`: start MySQL Server and verify host/port.
- `Access denied`: correct `db.username` and `db.password`.
- `Unknown database`: execute the provided SQL script first.
- `No suitable driver`: build with Maven; the project packages MySQL Connector/J in the executable JAR.
=======
# Student-Academics-Management
>>>>>>> 4a491cf9d40ae98d2fc90de540b7bcbb97074cf4
