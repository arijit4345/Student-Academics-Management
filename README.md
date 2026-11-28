# Student Academic Records

A Java Swing application for student details, subject attendance, exam marks and performance reports. It uses MySQL and follows the Model–View–Controller (MVC) pattern. Database operations are part of the Model layer; there is no separate DAO layer.

## Requirements

- JDK 17 or later
- MySQL Server 8.0 or later

The MySQL Connector/J driver is included in `lib/`.

## Set up the database

Run `database/student_academic_records.sql` in MySQL Workbench or from the MySQL command line. It creates the database and all required tables.

Set your MySQL username and password in `src/main/resources/database.properties`. The application checks the connection when it starts.

## Build and run on Windows

Double-click `run.bat` or run it from a terminal in the project folder. It compiles the Java files and starts the application.

## Features

- Register, update, delete and list students.
- Search for a student by name in academic records and performance reports.
- Save attendance by student and subject; calculate classes absent and attendance percentage.
- Save exam marks and calculate letter grades.
- Generate and export individual performance reports as TXT files.
