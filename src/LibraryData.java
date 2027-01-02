import java.time.LocalDate;
import java.util.ArrayList;

// Keeps the shared library records in memory.
public final class LibraryData {
    private final ArrayList<Admin> admins = new ArrayList<>();
    private final ArrayList<Librarian> librarians = new ArrayList<>();
    private final ArrayList<Student> students = new ArrayList<>();
    private final ArrayList<Book> books = new ArrayList<>();
    private final ArrayList<BorrowRecord> borrowRecords = new ArrayList<>();
    private final ArrayList<String[]> activity = new ArrayList<>();
    private final BorrowingPolicy policy;
    private String backup;
    private int nextUser = 2;

    // Initializes LibraryData.
    public LibraryData() {
        Admin alice = new Admin("A001", "Alice Garcia", "admin", "admin123", "University Librarian");
        admins.add(alice);
        policy = new BorrowingPolicy(alice, 7, 3, 2);
        Librarian carlo = new Librarian("L001", "Carlo Reyes", "lib", "lib123", "E001");
        librarians.add(carlo);
        carlo.registerStudent(this, "251-00001", "Bob", "BSCS", "2");
        carlo.registerStudent(this, "261-00001", "Juan Dela Cruz", "BSCS", "1");
        addBook("101", "Noli Me Tangere", "Jose Rizal");
        addBook("103", "Pride and Prejudice", "Jane Austen");
        addBook("108", "Clean Code", "Robert C. Martin");
        issueBook(carlo, "261-00001", "108", LocalDate.now().minusDays(9));
    }

    // Keep only the five most recent events for this session.
    private void recordActivity(String event, String detail) {
        activity.add(0, new String[]{event, detail});
        if (activity.size() > 5) activity.remove(5);
    }

    public ArrayList<String[]> getActivity() {
        ArrayList<String[]> events = new ArrayList<>();
        for (String[] event : activity) events.add(event.clone());
        return events;
    }

    // Supplies the catalog without allowing the screen to remove entries.
    public ArrayList<Book> getBooks() { return new ArrayList<>(books); }

    // Supplies the transactions in issue order.
    public ArrayList<BorrowRecord> getLoans() { return new ArrayList<>(borrowRecords); }

    // Supplies registered students for the desk list.
    public ArrayList<Student> getStudents() { return new ArrayList<>(students); }

    // Supplies the directory for the admin screen.
    public ArrayList<Librarian> getLibrarians() { return new ArrayList<>(librarians); }

    // Rejects a missing value.
    public static void require(String value, String label) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " is required.");
        }
    }

    // Checks the identifier before registration.
    private void checkId(String id) {
        require(id, "ID or ISBN");
        if (id.trim().startsWith("-")) {
            throw new IllegalArgumentException("IDs and ISBNs cannot be negative.");
        }
    }

    // Reads a positive whole number.
    public static int number(String value, String label) {
        try {
            int result = Integer.parseInt(value.trim());
            if (result > 0) return result;
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException(label + " must be a whole number.");
        }
        throw new IllegalArgumentException(label + " must be positive.");
    }

    // Reads a valid calendar date in YYYY-MM-DD format.
    public static LocalDate date(String value) {
        require(value, "Date");
        try {
            LocalDate result = LocalDate.parse(value);
            if (value.length() == 10 && result.getYear() > 0) return result;
        } catch (java.time.format.DateTimeParseException error) {
            throw new IllegalArgumentException("Enter a valid date in YYYY-MM-DD format.");
        }
        throw new IllegalArgumentException("Use YYYY-MM-DD with a positive year.");
    }

    // Checks staff accounts only.
    public User authenticate(String username, String password) {
        for (Admin a : admins) {
            if (a.login(username, password)) return a;
        }
        for (Librarian l : librarians) {
            if (l.login(username, password)) return l;
        }
        return null;
    }

    // Restricts sign-in to the selected staff portal role.
    public User authenticate(String username, String password, String expectedRole) {
        User staff = authenticate(username, password);
        if (staff != null && !staff.getRole().equalsIgnoreCase(expectedRole)) {
            staff.logout();
            throw new IllegalArgumentException("Access restricted. Use the " + staff.getRole() + " login portal.");
        }
        return staff;
    }

    // Registers a librarian account.
    public void addLibrarian(String id, String name, String username, String password) {
        checkId(id);
        require(name, "Name");
        require(username, "Username");
        require(password, "Password");
        for (Admin admin : admins) {
            if (admin.getUsername().equalsIgnoreCase(username.trim())) {
                throw new IllegalArgumentException("Username already taken.");
            }
        }
        for (Librarian staff : librarians) {
            if (staff.getEmployeeId().equalsIgnoreCase(id.trim())) {
                throw new IllegalArgumentException("Employee ID already registered.");
            }
            if (staff.getUsername().equalsIgnoreCase(username.trim())) {
                throw new IllegalArgumentException("Username already taken.");
            }
        }
        librarians.add(new Librarian("L" + nextUser, name.trim(), username.trim(), password, id.trim()));
        nextUser++;
    }

    // Removes an account by employee ID.
    public void removeLibrarian(String id) {
        for (int i = 0; i < librarians.size(); i++) {
            if (librarians.get(i).getEmployeeId().equalsIgnoreCase(id.trim())) {
                librarians.remove(i);
                return;
            }
        }
        throw new IllegalArgumentException("Employee ID not found.");
    }

    // Lists librarians without their passwords.
    public String staffList() {
        String result = "";
        for (Librarian staff : librarians) {
            result += staff.displayInfo() + " | " + staff.getUsername() + "\n";
        }
        return result;
    }

    // Returns the policy.
    public BorrowingPolicy getPolicy() { return policy; }

    // Looks up a book by ISBN.
    public Book findByIsbn(String isbn) {
        if (isbn == null) return null;
        String target = isbn.trim();
        for (Book b : books) {
            if (b.getIsbn().equalsIgnoreCase(target)) return b;
        }
        return null;
    }

    // Adds a book to the catalog.
    public void addBook(String isbn, String title, String author) {
        checkId(isbn);
        require(title, "Title");
        require(author, "Author");
        if (findByIsbn(isbn) != null) {
            throw new IllegalArgumentException("A book with ISBN '" + isbn.trim() + "' already exists.");
        }
        Book b = new Book(isbn.trim(), title.trim(), author.trim());
        books.add(0, b);
        recordActivity("Added " + b.getTitle(), "ISBN " + b.getIsbn());
    }

    // Edits a catalog entry by ISBN.
    public void updateBook(String isbn, String title, String author) {
        Book book = findByIsbn(isbn);
        if (book == null) throw new IllegalArgumentException("ISBN not found.");
        if (author == null) {
            book.updateDetails(title);
        } else {
            book.updateDetails(title, author);
        }
        recordActivity("Updated " + book.getTitle(), "ISBN " + book.getIsbn());
    }

    // Removes an available book.
    public void removeBook(String isbn) {
        Book book = findByIsbn(isbn);
        if (book == null) throw new IllegalArgumentException("ISBN not found.");
        if (!book.isAvailable()) throw new IllegalArgumentException("Cannot remove a borrowed book.");
        books.remove(book);
        recordActivity("Removed " + book.getTitle(), "ISBN " + book.getIsbn());
    }

    // Matches books by keyword or by title and author.
    public ArrayList<Book> search(String keyword, String author) {
        require(keyword, "Search term");
        String term = keyword.trim().toLowerCase();
        String[] words = term.split("\\s+");
        ArrayList<Book> matches = new ArrayList<>();
        for (Book book : books) {
            String title = book.getTitle().toLowerCase();
            String writer = book.getAuthor().toLowerCase();
            if (author != null) {
                if (title.contains(term) && writer.contains(author.trim().toLowerCase())) matches.add(book);
                continue;
            }
            String details = title + " " + writer + " " + book.getIsbn().toLowerCase();
            boolean found = true;
            for (String word : words) {
                if (!details.contains(word)) {
                    found = false;
                    break;
                }
            }
            if (found) matches.add(book);
        }
        return matches;
    }

    // Looks up a student by ID.
    public Student findStudent(String studentId) {
        if (studentId == null) return null;
        for (Student m : students) {
            if (m.getStudentId().equalsIgnoreCase(studentId.trim())) return m;
        }
        return null;
    }

    // Requires a registered student.
    public Student studentRecord(String id) {
        Student student = findStudent(id);
        if (student == null) throw new IllegalArgumentException("Student is not registered.");
        return student;
    }

    // Adds a new student record.
    public void registerStudent(Librarian staff, String id, String name, String course, String year) {
        checkId(id);
        if (findStudent(id) != null) throw new IllegalArgumentException("Student ID already registered.");
        students.add(new Student(id.trim(), name, course, year, staff));
    }

    // A student can have a separate hold on each overdue loan.
    public ArrayList<BorrowRecord> activeHolds(Student student) {
        ArrayList<BorrowRecord> holds = new ArrayList<>();
        for (BorrowRecord loan : borrowRecords) {
            if (loan.getStudent() == student && loan.hasHold()) holds.add(loan);
        }
        return holds;
    }

    public String studentSummary(Student student) {
        trackOverdue();
        ArrayList<BorrowRecord> holds = activeHolds(student);
        String result = student.displayInfo() + "\nClearance " + (holds.isEmpty() ? "Clear" : "Blocked");
        for (BorrowRecord loan : holds) {
            result += "\n" + loan.getBook().getTitle() + " - " + loan.serviceProgress();
        }
        return result;
    }

    // Shows loan history and current clearance.
    public String viewLoans(String id) {
        Student student = studentRecord(id);
        String summary = studentSummary(student);
        String result = "";
        for (BorrowRecord loan : borrowRecords) {
            if (loan.getStudent() == student) {
                result += "\n" + loan.summary() + "\n";
            }
        }
        return summary + "\n" + result;
    }

    // Recheck the exact ISBN before recording a loan.
    public Book availableBook(String isbn) {
        Book book = findByIsbn(isbn);
        if (book == null) throw new IllegalArgumentException("ISBN not found.");
        if (!book.isAvailable()) throw new IllegalArgumentException("Book is not available");
        return book;
    }

    // Checks registration, holds and the open loan limit.
    private Student eligibleStudent(String id) {
        trackOverdue();
        Student student = studentRecord(id);
        int count = 0;
        for (BorrowRecord loan : borrowRecords) {
            if (loan.getStudent() == student && loan.isOpen()) {
                if (loan.hasHold()) throw new IllegalArgumentException("Student clearance is blocked.");
                count++;
            }
        }
        if (count >= policy.getMaxBooks()) throw new IllegalArgumentException("Book limit reached.");
        return student;
    }

    // Rechecks the selected book and records the loan.
    public BorrowRecord issueBook(Librarian staff, String id, String isbn, LocalDate date) {
        Book book = availableBook(isbn);
        Student student = eligibleStudent(id);
        if (date == null || date.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Enter a borrow date no later than today.");
        }
        LocalDate due = date.plusDays(policy.getLoanDays());
        BorrowRecord loan = new BorrowRecord(student, book, staff, date, due);
        borrowRecords.add(loan);
        recordActivity(student.getName() + " borrowed " + book.getTitle(), "Student " + student.getStudentId());
        trackOverdue();
        return loan;
    }

    // Finds the current loan for an ISBN.
    public BorrowRecord openLoan(String isbn) {
        trackOverdue();
        Book book = findByIsbn(isbn);
        for (BorrowRecord loan : borrowRecords) {
            if (loan.getBook() == book && loan.isOpen()) return loan;
        }
        throw new IllegalArgumentException("No open loan for that ISBN.");
    }

    // Blocks overdue loans and lists them.
    public String trackOverdue() {
        String result = "";
        for (int i = 0; i < borrowRecords.size(); i++) {
            BorrowRecord loan = borrowRecords.get(i);
            if (loan.isOverdue()) {
                loan.blockClearance("H" + (i + 1));
                result += loan.summary() + "\n";
            }
        }
        return result.isEmpty() ? "No overdue books." : result;
    }

    // Checks and clears the hold for this loan.
    public String unblockClearance(String isbn) {
        trackOverdue();
        Book book = findByIsbn(isbn);
        for (int i = borrowRecords.size() - 1; i >= 0; i--) {
            BorrowRecord loan = borrowRecords.get(i);
            if (loan.getBook() == book) {
                if (!loan.isOpen()) return "Loan already closed.\n" + loan.summary();
                loan.unblockClearance();
                return loan.summary();
            }
        }
        throw new IllegalArgumentException("No loan found for that ISBN.");
    }

    // Finds an issued book that still needs a physical return.
    public BorrowRecord loanForReturn(String isbn) {
        BorrowRecord loan = openLoan(isbn);
        loan.checkNotReturned();
        return loan;
    }

    // Records the returned book and its condition.
    public BorrowRecord processReturn(String isbn, LocalDate date, String condition, String notes, double amount) {
        BorrowRecord loan = openLoan(isbn);
        String feeId = "F" + (borrowRecords.indexOf(loan) + 1);
        loan.markReturned(date, condition, notes, amount, feeId);
        recordActivity(loan.getStudent().getName() + " returned " + loan.getBook().getTitle(),
                "Student " + loan.getStudent().getStudentId());
        return loan;
    }

    // Counts books, students, holds and payments.
    public String generateReport() {
        trackOverdue();
        int available = 0;
        int overdue = 0;
        int active = 0;
        double collected = 0;
        for (Book book : books) {
            if (book.isAvailable()) available++;
        }
        for (BorrowRecord loan : borrowRecords) {
            if (loan.isOverdue()) overdue++;
            if (loan.hasHold()) active++;
            DamageFee fee = loan.getFee();
            if (fee != null && fee.isPaid()) collected += fee.getAmount();
        }
        return "Total books " + books.size() + "\nAvailable " + available
                + "\nBorrowed " + (books.size() - available) + "\nOverdue " + overdue
                + "\nRegistered students " + students.size() + "\nActive holds " + active
                + "\nDamage fees collected PHP " + String.format("%.2f", collected);
    }

    // Builds a text backup in memory.
    public String backupData() {
        backup = generateReport() + "\n" + policy + " | Set by " + policy.getSetBy().displayInfo() + "\n";
        for (Admin admin : admins) backup += admin.displayInfo() + " " + admin.getUsername() + "\n";
        backup += staffList();
        for (Student student : students) {
            backup += student.displayInfo() + " | Registered by " + student.getRegisteredBy().displayInfo() + "\n";
        }
        for (Book book : books) backup += book + "\n";
        for (BorrowRecord loan : borrowRecords) backup += loan.summary() + "\n";
        return backup;
    }
}
