# LibraFlow: Campus Library System

## Overview

LibraFlow is a Java Swing application for the campus library counter. Librarians register students, look up books, and record loans and returns. Students transact at the counter without signing in.

## Problem

With handwritten logbooks, staff may need to check several entries to find out who borrowed a book, when it is due, or whether it came back damaged. These searches can delay students and lead to missed returns or incorrect clearance records.

## Objective

Help staff record transactions, monitor due dates, and track the damage payments and service hours needed to clear each loan.

## Main features

- **Books and students.** Manage the catalog, update student records, and view each student's loans and clearance status.
- **Borrowing.** Search for a book, check availability and eligibility, and show the due date when the librarian issues it.
- **Returns and damage.** Inspect returned books and record damage notes, charges, and payments. Overdue books carry no late fee.
- **Clearance and service.** An overdue loan blocks clearance. The librarian records the return, collects any damage fee, assigns service hours, and verifies each session. When the required hours are complete, the system clears that hold and makes the book available again.
- **Administration.** Manage librarian accounts, set borrowing rules, generate reports, and create an in-memory backup.

## Storage

All records and the backup stay in memory. Logging out keeps them available to the next staff member. Closing the application resets the demo.

## Project structure

The 16 Java classes share one source folder. The application keeps its records in memory and uses no database or external libraries.

```text
LibraFlow/
├── src/
│   ├── Main.java
│   ├── LibraryData.java
│   ├── Forms.java
│   ├── LoginScreen.java
│   ├── AdminScreen.java
│   ├── LibrarianScreen.java
│   ├── User.java
│   ├── Admin.java
│   ├── Librarian.java
│   ├── Student.java
│   ├── Book.java
│   ├── BorrowRecord.java
│   ├── BorrowingPolicy.java
│   ├── ClearanceHold.java
│   ├── ServiceSession.java
│   └── DamageFee.java
├── test/
│   ├── CatalogDisplayTest.java
│   └── LMSTest.java
├── assets/
│   └── csu_logo.png
├── diagrams/
├── .vscode/
│   └── settings.json
├── .gitignore
├── LMS-Review.md
├── README.md
├── run.bat
└── run.ps1
```

The launchers compile the app into `bin/`. Tests use `bin-test/`. Git ignores both output folders.

## Run on Windows

From the LMS folder, double-click run.bat or use PowerShell.

```powershell
.\run.ps1
```

The launcher looks for a JDK on PATH, in VS Code and in common installation folders.
To run the checks with a JDK on PATH, use PowerShell from the project root.

```powershell
.\run.ps1 -CompileOnly
javac -encoding UTF-8 -cp bin -d bin-test test\LMSTest.java test\CatalogDisplayTest.java
java -cp "bin;bin-test" LMSTest
java -cp "bin;bin-test" CatalogDisplayTest
java -cp bin Main
```

## Classroom walkthrough

1. Log in with lib / lib123. Students have no accounts. Logout preserves the shared data until the program closes.
2. Register student S1, Ana Cruz, BSCS, year 1. Search for S1. Try entering S1 again to check duplicate protection.
3. Choose Issue book and search for the exact ISBN 101 (Noli Me Tangere). The form title shows Available and the selected book. Enter S1 and today's date in YYYY-MM-DD format, then select Save. The due date is seven days later. Try the same ISBN again. The system stops before asking for a student ID.
4. Choose Process return, find loan 101 and review the borrower. Select Inspect book condition, then Good. Save today's return date. Check availability and loan history. Cancel at any step before Save to leave the return unrecorded.
5. Issue 103 (Pride and Prejudice) to S1. Use the Inspect book condition shortcut to look up 103 and go straight to inspection. Choose Damaged. Enter today's date, Torn page and 50, then Save. After collecting the money, type PAID and Save. If you cancel payment, use Collect damage fee to find and settle the unpaid charge.
6. Use Track overdue. Juan Dela Cruz (261-00001) has 108 (Clean Code), borrowed nine days ago. Try issuing 101 to Juan. Clearance blocks borrowing. Return 108 as Good with yesterday's date. In Clearance, use student ID 261-00001 to assign 4 hours and log 2 hours for yesterday. Check that Students shows Blocked and 2/4 hours. Try the same date again and try early unblocking. Both should fail. Log 2 hours today. Check that 108 is available and Students shows Juan as Clear.
7. Log out and use admin / admin123. Generate a report, try changing the minimum to 1, and back up data. The backup identifies the librarian who registered each student and the admin who set the borrowing rules. It includes loan history, sessions and fees. Passwords are excluded. Exiting the program clears all changes and the backup.

Bob (251-00001) is the second sample student. Initial limits are 7 days, 3 open loans and a minimum of 2 hours per service day. The librarian assigns at least one day's minimum and verifies one session per date for each hold. A returned book awaiting service or payment counts as borrowed until closure. Only unreturned books past their due dates count as overdue. No late fee is charged.

## Buttons and storage

Search, Check and View show information. Find loan and Find fee open the next step. Save confirms a record change and shows Successful Save. The payment step is separate from recording the damage. Block and Unblock check the same clearance rules that the program applies automatically.

## Lecture 6

| Topic | Example |
| --- | --- |
| Classes and objects | Main.main creates one LibraryData and passes it to LoginScreen |
| Attributes and methods | Book.available and Book.isAvailable |
| Constructors and this | User and BorrowRecord constructors |
| Encapsulation | Private fields, Student.update and BorrowingPolicy.updatePolicy |
| Inheritance | Admin and Librarian extend User. Student stands alone |
| super | Both staff constructors and displayInfo methods |
| Overriding | Admin and Librarian implement getRole and displayInfo |
| Overloading | Librarian.searchBook and Book.updateDetails |
