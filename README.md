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
2. In Students, register S1, Ana Cruz, BSCS, year 1. Search for S1 and select View to see the student's loans or edit their details. Try registering S1 again to check duplicate protection.
3. In Borrowed books, choose Issue book. Enter ISBN 101 and student ID S1 in the same form. Check the book's availability and the student's name. Today's date is filled in. Select Save to see the due date seven days later. Try the same ISBN again to check that the system prevents a second loan.
4. Choose Process return and find loan 101. Review the borrower and choose Good in the inspection window. Save today's return date. Check availability in Catalog and loan history in Students. Canceling before Save leaves the return unrecorded.
5. Issue 103 (Pride and Prejudice) to S1. Choose Process return, find 103 and select Damaged. Enter today's date, Torn page and 50, then Save. After collecting the money, type PAID and Save. To resume a canceled payment, open Borrowed books, filter by Returned and select the fee on that loan.
6. In Borrowed books, select Overdue. Juan Dela Cruz (261-00001) has 108 (Clean Code), borrowed nine days ago. Try issuing 101 to Juan. Clearance blocks borrowing. In Clearance, search for 261-00001 and choose Return book. Return it as Good with yesterday's date. Choose Assign hours and enter 4. Under Service hours, log 2 hours for yesterday. Check that Students shows Blocked and 2/4 hours. Try the same date again to check duplicate protection. Log 2 hours today. Check that 108 is available and Students shows Juan as Clear.
7. Log out and use admin / admin123. Open Reports & rules to see the current report. Try setting the daily minimum to 1, then choose Back up data. The backup identifies the librarian who registered each student and the admin who set the borrowing rules. It includes loan history, sessions and fees. Passwords are excluded. Exiting the program clears all changes and the backup.

Bob (251-00001) is the second sample student. Initial limits are 7 days, 3 open loans and a minimum of 2 hours per service day. The librarian assigns at least one day's minimum and verifies one session per date for each hold. A returned book awaiting service or payment counts as borrowed until closure. Only unreturned books past their due dates count as overdue. No late fee is charged.

## Buttons and storage

Dashboard and Catalog match words across title, author and ISBN as you type. For example, try `pride austen`. The pencil edits a book and the trash icon removes an available book after confirmation.

Save stores changes in memory and shows Successful Save. Recording damage and confirming payment are separate steps. Clearance shows the next action for each loan. The system automatically blocks overdue loans and restores student clearance when all holds are resolved.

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
