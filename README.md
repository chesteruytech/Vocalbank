# VocalBank Java Database Application

A complete Java Swing + MySQL JDBC desktop application built from the `vocalbank` database schema (`Users.sql`, `entry.sql`) and Django application specifications (`models.py`, `views.py`).

## Features
- **Authentication (`app_user`)**: Login using either `userid` (e.g., `0001`) or `username` (e.g., `Lazerboi`, `Cagutech`, `Alexboi`, `TJPogi`) and password.
- **Dashboard**: Live record counts for Producers, Vocaloids, Songs, Concerts, and Setlist entries.
- **Producers (`producer`)**: Full CRUD, search by ID/name, filter by Active/Inactive status, FK delete protection, and **Producer Activity Report** (by Year & Month).
- **Vocaloids (`vocaloid`)**: Full CRUD, search by ID/name, filter by Company, FK delete protection, and **Vocaloid Usage Report** (by Year).
- **Songs (`song`)**: Full CRUD with relational joins to Producer & Vocaloid, search by ID/title, filter by Producer, automatic `mm:ss` -> `HH:mm:ss` time formatting, and FK delete protection.
- **Concerts (`concert`)**: Full CRUD powered by the MySQL Stored Procedures in `entry.sql` (`AddConcert`, `UpdateConcert`, `DeleteConcert`, `ViewConcert`, `ListConcertsByDate`).
- **Setlists (`setlist`)**: Full CRUD managing composite keys `(concertid, songid)`, Set code, and Track order, with search and concert filters.

## Setup Instructions
1. **Database Setup**:
   Run `sql/vocalbank_complete.sql` in MySQL Workbench or the MySQL CLI:
   ```bash
   mysql -u root -p < sql/vocalbank_complete.sql
   ```
2. **Configure Database Credentials**:
   Edit `db.properties` in the project root (or set environment variables `VOCALBANK_DB_URL`, `VOCALBANK_DB_USER`, `VOCALBANK_DB_PASS`).
3. **Build & Run**:
   - **With Maven**:
     ```bash
     mvn clean compile exec:java -Dexec.mainClass="com.vocalbank.Main"
     ```
   - **Without Maven (Standard JDK + MySQL Connector JAR)**:
     Download `mysql-connector-j-9.x.x.jar`, place it in `lib/`, and run:
     ```bash
     javac -cp "lib/*" -d out $(find src/main/java -name "*.java")
     java -cp "out:lib/*" com.vocalbank.Main
     ```
     *(On Windows, replace `:` with `;` in `-cp`.)*
