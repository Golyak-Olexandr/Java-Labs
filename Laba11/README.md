# Company database lab (PostgreSQL)

A separate PostgreSQL 16 cluster for this lab is initialized in `.pgdata` and uses port `5434`, so it does not touch other project databases. Database `company_db` contains the tables and sample rows from `database/schema.sql`. The console menu can list employees and tasks, filter employees by department, assign tasks, view an employee's tasks, and delete an employee with their tasks.

## DBeaver

Create a PostgreSQL connection with host `127.0.0.1`, port `5434`, database `company_db`, and user `postgres`. The generated local password is stored in the ignored `db.properties` file.

## Console application

Run `.\run-console.ps1` from PowerShell. It compiles the Java source using the PostgreSQL JDBC driver cached by DBeaver and opens the interactive menu. To start the database manually if it is stopped, run `.\start-db.ps1` first.