# 📚 Library Management System

A full Java desktop application built using **Java Swing + JDBC** with a **dual-database architecture** (SQLite + SQL Server). Developed as a team Agile/Scrum project for the Software Engineering course at FAST University NUCES, Spring 2026.

> **Team:** [Abdullah-07s](https://github.com/Abdullah-07s) · [HuzM1001](https://github.com/HuzM1001) · [Hasni08](https://github.com/Hasni08)
> **Methodology:** Agile / Scrum — 3 sprints, full SRS, deliverables, and test documentation

---

## ✨ Features

### Member Management *(Huzaifa + Hasnain — SQL Server)*
- Register new library members (Name, Email, Phone, Address)
- View all members in a sortable table
- Delete members with confirmation dialog
- Persistent storage in SQL Server (`Members` table)

### Book Issue System *(Abdullah — SQLite)*
- Dropdown of all registered members (loaded from SQL Server)
- Dropdown of only **available** books (loaded from SQLite)
- Issue date auto-set to today; due date defaults to **+14 days**
- On issue: inserts `IssuedBooks` record + marks book unavailable (atomic transaction with rollback)

### Book Return & Fines *(Abdullah — SQLite)*
- Table of all currently issued books
- **Live fine preview** on row selection — shows overdue days and Rs. amount before confirming
- Fine rate: **Rs. 10 per overdue day**
- On return: updates `IssuedBooks`, restores book availability, inserts `Fines` record (all in one transaction)
- **View All Fines** popup showing full fine history with paid/unpaid status

### Database Architecture
```
SQL Server (LibraryDB)          SQLite (library.db — auto-created)
├── Members                     ├── Books
│     MemberID (PK)             │     BookID, Title, Author, Genre, Available
│     Name, Email, Phone        ├── IssuedBooks
│     Address, RegistDate       │     IssueID, MemberID, BookTitle, IssueDate
                                │     DueDate, ReturnDate, Status
                                └── Fines
                                      FineID, IssueID, MemberName, BookTitle
                                      OverdueDays, FineAmount, PaidStatus
```

---

## 📁 Project Structure

```
library-management-system/
├── src/
│   ├── MainMenu.java       # Entry point — dashboard with navigation buttons
│   ├── DBConnection.java   # Centralized DB router (SQLite + SQL Server)
│   ├── MemberForm.java     # Add new member (SQL Server)
│   ├── MemberList.java     # View/delete members (SQL Server)
│   ├── IssueBook.java      # Issue book to member (SQLite)
│   ├── ReturnBook.java     # Return book + fine calculation (SQLite)
│   └── DBTest.java         # SQL Server connection test utility
├── lib/
│   ├── sqlite-jdbc-3.28.0.jar       # SQLite JDBC driver
│   └── mssql-jdbc-13.4.0.jre11.jar # SQL Server JDBC driver
└── README.md
```

---

## ⚙️ Setup & How to Run

### Prerequisites
- **Java 11+**
- **SQL Server Express** (for Member Management) — [Download here](https://www.microsoft.com/en-us/sql-server/sql-server-downloads)
- No setup needed for SQLite — `library.db` is created automatically on first run

### SQL Server Setup
1. Create a database named `LibraryDB`
2. Create the `Members` table:
```sql
CREATE TABLE Members (
    MemberID         INT PRIMARY KEY IDENTITY(1,1),
    Name             VARCHAR(100) NOT NULL,
    Email            VARCHAR(100),
    Phone            VARCHAR(20),
    Address          VARCHAR(200),
    RegistrationDate DATETIME DEFAULT GETDATE()
);
```
3. Update the connection string in `DBConnection.java` and `MemberForm.java` / `MemberList.java` with your SQL Server instance name

### Compile
```bash
javac -cp "lib/sqlite-jdbc-3.28.0.jar;lib/mssql-jdbc-13.4.0.jre11.jar" -d bin src/*.java
```
*(Use `:` instead of `;` on Mac/Linux)*

### Run
```bash
java -cp "bin;lib/sqlite-jdbc-3.28.0.jar;lib/mssql-jdbc-13.4.0.jre11.jar" MainMenu
```

> **Note:** If SQL Server is not available, Member Management will show a warning but the rest of the app (Issue/Return/Fines via SQLite) will still work normally.

---

## 🖥️ Screenshots

| Screen | Description |
|--------|-------------|
| Main Menu | Dashboard with 5 navigation buttons |
| Member Management | Table view with Add/Delete |
| Issue Book | Dropdowns + due date + status label |
| Return Book | Issued books table + live fine preview |
| View Fines | Full fine history popup |

---

## 🛠️ Tech Stack

![Java](https://img.shields.io/badge/Java-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![SQLite](https://img.shields.io/badge/SQLite-003B57?style=flat-square&logo=sqlite&logoColor=white)
![SQL Server](https://img.shields.io/badge/SQL_Server-CC2927?style=flat-square&logo=microsoftsqlserver&logoColor=white)
![Swing](https://img.shields.io/badge/Java_Swing-GUI-blue?style=flat-square)
![Agile](https://img.shields.io/badge/Agile-Scrum-27AE60?style=flat-square)

---

## 👥 Team & Contributions

| Member | GitHub | Contribution |
|--------|--------|-------------|
| Abdullah Manzoor Mallick | [@Abdullah-07s](https://github.com/Abdullah-07s) | Scrum Master & PO · `DBConnection.java` · `IssueBook.java` · `ReturnBook.java` · `MainMenu.java` · SQLite architecture |
| Huzaifa | [@HuzM1001](https://github.com/HuzM1001) | `MemberForm.java` · `MemberList.java` · SQL Server integration |
| Hasnain | [@Hasni08](https://github.com/Hasni08) | Requirements · SRS · Testing |

---
