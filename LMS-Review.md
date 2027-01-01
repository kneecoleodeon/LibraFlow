# LibraFlow review and complete listing

## 1. Review of the original

| Original behavior | Change |
| --- | --- |
| Staff inherited User, called super, and overrode getRole and displayInfo. Students were separate. | Kept these relationships and added the two requested sets of overloads. |
| Backup wrote a file. The preview test wrote screenshots. | Backup now stores a String in LibraryData. Removed screenshot output. |
| Returns removed the loan and made the book available immediately. The issuing librarian was missing. | Retain loan history and issuer. BorrowRecord creates its own fee and closes only after return, payment if needed, and clearance. |
| One hold per student, automatic hour estimates, one-hour sessions, and repeat dates were possible. | Track holds per loan. Staff assign hours after return. Check the minimum and one session per date per hold, then clear automatically. |
| The project used packages and custom Swing controls. | Put the 16 classes in src and use Forms for both staff menus. LibraryData shares the catalog and policy. |

Read all four pages of CSC104_Diagram.pdf and all thirteen slides of Lecture 6.pdf. The prompt resolves the two different assignments of catalog permissions by giving both roles access.

The issue form now checks the exact ISBN before asking for a borrower. The return workflow separates loan review, inspection, and the final save. Lookup buttons state their purpose. The shared form helper reserves Save for record changes.

## 2. Updated project structure

- src/
  - Main.java, LibraryData.java, Forms.java
  - LoginScreen.java, AdminScreen.java, LibrarianScreen.java
  - User.java, Admin.java, Librarian.java, Student.java
  - Book.java, BorrowRecord.java, BorrowingPolicy.java
  - ClearanceHold.java, ServiceSession.java, DamageFee.java
- test/LMSTest.java
- README.md, LMS-Review.md, run.ps1, run.bat
- assets/csu_logo.png, diagrams/, .vscode/settings.json, .gitignore
- bin/ and bin-test/ contain generated output.

## 3. Full files

Each listing below is the complete file as installed. This report is a separate snapshot. Edit your Java files directly when making changes.


### src/Main.java

~~~java
import javax.swing.SwingUtilities;

// Starts LibraFlow.
public class Main {
    // Starts the program.
    public static void main(String[] args) {
        LibraryData data = new LibraryData();
        SwingUtilities.invokeLater(() -> new LoginScreen(data));
    }
}
~~~

### src/LibraryData.java

~~~java
import java.time.LocalDate;
import java.util.ArrayList;

// Keeps the shared library records in memory.
public final class LibraryData {
    private final ArrayList<Admin> admins = new ArrayList<>();
    private final ArrayList<Librarian> librarians = new ArrayList<>();
    private final ArrayList<Student> students = new ArrayList<>();
    private final ArrayList<Book> books = new ArrayList<>();
    private final ArrayList<BorrowRecord> borrowRecords = new ArrayList<>();
    private BorrowingPolicy policy = new BorrowingPolicy(7, 3, 2);
    private String backup;
    private int nextUser = 2;

    // Initializes LibraryData.
    public LibraryData() {
        admins.add(new Admin("A001", "Alice Garcia", "admin", "admin123", "University Librarian"));
        Librarian carlo = new Librarian("L001", "Carlo Reyes", "lib", "lib123", "E001");
        librarians.add(carlo);
        registerStudent("251-00001", "Bob", "BSCS", "2");
        registerStudent("261-00001", "Juan Dela Cruz", "BSCS", "1");
        addBook("101", "Noli Me Tangere", "Jose Rizal");
        addBook("103", "Pride and Prejudice", "Jane Austen");
        addBook("108", "Clean Code", "Robert C. Martin");
        issueBook(carlo, "261-00001", "108", LocalDate.now().minusDays(9));
    }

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
    }

    // Removes an available book.
    public void removeBook(String isbn) {
        Book book = findByIsbn(isbn);
        if (book == null) throw new IllegalArgumentException("ISBN not found.");
        if (!book.isAvailable()) throw new IllegalArgumentException("Cannot remove a borrowed book.");
        books.remove(book);
    }

    // Matches books by keyword or by title and author.
    public ArrayList<Book> search(String keyword, String author) {
        require(keyword, "Search term");
        String term = keyword.trim().toLowerCase();
        ArrayList<Book> matches = new ArrayList<>();
        for (Book book : books) {
            boolean titleMatch = book.getTitle().toLowerCase().contains(term);
            if (author == null) {
                if (titleMatch || book.getAuthor().toLowerCase().contains(term)
                        || book.getIsbn().toLowerCase().contains(term)) {
                    matches.add(book);
                }
            } else if (titleMatch && book.getAuthor().toLowerCase().contains(author.trim().toLowerCase())) {
                matches.add(book);
            }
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
    public void registerStudent(String id, String name, String course, String year) {
        checkId(id);
        if (findStudent(id) != null) throw new IllegalArgumentException("Student ID already registered.");
        students.add(new Student(id.trim(), name, course, year));
    }

    // Shows loan history and current clearance.
    public String viewLoans(String id) {
        trackOverdue();
        Student student = studentRecord(id);
        boolean blocked = false;
        String result = "";
        for (BorrowRecord loan : borrowRecords) {
            if (loan.getStudent() == student) {
                result += "\n" + loan.summary() + "\n";
                if (loan.hasHold()) blocked = true;
            }
        }
        return student.displayInfo() + "\nClearance " + (blocked ? "Blocked" : "Clear") + "\n" + result;
    }

    // Finds the exact catalog entry before asking for a student ID.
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
        backup = generateReport() + "\n" + policy + "\n";
        for (Admin admin : admins) backup += admin.displayInfo() + " " + admin.getUsername() + "\n";
        backup += staffList();
        for (Student student : students) backup += student.displayInfo() + "\n";
        for (Book book : books) backup += book + "\n";
        for (BorrowRecord loan : borrowRecords) backup += loan.summary() + "\n";
        return backup;
    }
}
~~~

### src/Forms.java

~~~java
import java.awt.GridLayout;
import java.time.LocalDate;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

// Shares plain Swing forms between both staff screens.
public class Forms {
    private JFrame window;
    private JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));

    // Initializes Forms.
    public Forms(String title) {
        window = new JFrame("LibraFlow - " + title);
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.add(panel);
    }

    // Adds a menu button.
    public JButton button(String label) {
        JButton button = new JButton(label);
        panel.add(button);
        return button;
    }

    // Displays the staff window.
    public void show() {
        window.pack();
        window.setLocationRelativeTo(null);
        window.setVisible(true);
    }

    // Ends the current staff session.
    public void logout(User staff, LibraryData data) {
        staff.logout();
        window.dispose();
        new LoginScreen(data);
    }

    // Uses Save for forms that change a record.
    public String[] input(String title, String... labels) {
        return ask(title, "Save", labels);
    }

    // Collects required fields and leaves Cancel available at every step.
    public String[] ask(String title, String action, String... labels) {
        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        JTextField[] fields = new JTextField[labels.length];
        for (int i = 0; i < labels.length; i++) {
            form.add(new JLabel(labels[i]));
            if (labels[i].equals("Password")) {
                fields[i] = new JPasswordField(18);
            } else {
                fields[i] = new JTextField(18);
            }
            if (labels[i].contains("YYYY-MM-DD")) {
                fields[i].setText(LocalDate.now().toString());
            }
            form.add(fields[i]);
        }
        String[] options = {action, "Cancel"};
        int choice = JOptionPane.showOptionDialog(window, form, title, JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
        if (choice != 0) return null;
        return readFields(fields, labels);
    }

    // Reads each value and checks for empty fields.
    private String[] readFields(JTextField[] fields, String[] labels) {
        String[] values = new String[fields.length];
        for (int i = 0; i < fields.length; i++) {
            if (fields[i] instanceof JPasswordField) {
                values[i] = new String(((JPasswordField) fields[i]).getPassword());
            } else {
                values[i] = fields[i].getText().trim();
            }
            LibraryData.require(values[i], labels[i]);
        }
        return values;
    }

    // Shows the loan before the librarian starts the inspection.
    public boolean reviewReturn(BorrowRecord loan) {
        String[] options = {"Inspect book condition", "Cancel"};
        int choice = JOptionPane.showOptionDialog(window, loan.summary(), "Process return",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
        return choice == 0;
    }

    // Asks the librarian to choose the physical condition of the book.
    public String condition(Book book) {
        String[] options = {"Good", "Damaged", "Cancel"};
        String details = book.getIsbn() + " - " + book.getTitle();
        int choice = JOptionPane.showOptionDialog(window, details, "Inspect book condition",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, options[2]);
        if (choice == 0 || choice == 1) return options[choice];
        return null;
    }

    // Shows a scrollable result.
    public void message(String text) {
        JTextArea area = new JTextArea(text);
        area.setEditable(false);
        area.setRows(Math.min(16, area.getLineCount()));
        area.setColumns(48);
        area.setCaretPosition(0);
        JOptionPane.showMessageDialog(window, new JScrollPane(area), "LibraFlow",
                JOptionPane.PLAIN_MESSAGE);
    }

    // Confirms a successful save.
    public void saved(String result) {
        message("Successful Save\n" + result);
    }

    // Collects the details for a catalog change.
    public void editCatalog(User staff, LibraryData data, String action) {
        String[] values;
        if (action.equals("Remove book")) {
            values = input(action, "ISBN");
        } else if (action.equals("Edit title")) {
            values = input(action, "ISBN", "Title");
        } else {
            values = input(action, "ISBN", "Title", "Author");
        }
        if (values == null) return;
        String isbn = values[0];
        String author = values.length == 3 ? values[2] : null;
        if (staff instanceof Admin) {
            Admin admin = (Admin) staff;
            if (action.equals("Remove book")) admin.removeBook(data, isbn);
            else if (action.equals("Add book")) admin.addBook(data, isbn, values[1], author);
            else admin.updateBook(data, isbn, values[1], author);
        } else {
            Librarian lib = (Librarian) staff;
            if (action.equals("Remove book")) lib.removeBook(data, isbn);
            else if (action.equals("Add book")) lib.addBook(data, isbn, values[1], author);
            else lib.updateBook(data, isbn, values[1], author);
        }
        saved(isbn);
    }
}
~~~

### src/LoginScreen.java

~~~java
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

// Checks staff credentials and opens the correct menu.
public class LoginScreen {
    private LibraryData data;
    private JFrame window = new JFrame("LibraFlow");
    private JTextField username = new JTextField(16);
    private JPasswordField password = new JPasswordField(16);

    // Initializes LoginScreen.
    public LoginScreen(LibraryData data) {
        this.data = data;
        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("Username"));
        panel.add(username);
        panel.add(new JLabel("Password"));
        panel.add(password);
        JButton login = new JButton("Login");
        login.addActionListener(e -> signIn());
        panel.add(login);
        window.add(panel);
        window.getRootPane().setDefaultButton(login);
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.pack();
        window.setLocationRelativeTo(null);
        window.setVisible(true);
    }

    // Checks credentials before opening a staff screen.
    private void signIn() {
        String name = username.getText().trim();
        String secret = new String(password.getPassword());
        password.setText("");
        if (name.isEmpty() || secret.trim().isEmpty()) {
            JOptionPane.showMessageDialog(window, "Enter username and password.");
            return;
        }
        User staff = data.authenticate(name, secret);
        if (staff == null) {
            JOptionPane.showMessageDialog(window, "Incorrect username or password.");
            return;
        }
        window.dispose();
        if (staff instanceof Admin) {
            new AdminScreen(data, (Admin) staff);
        } else {
            new LibrarianScreen(data, (Librarian) staff);
        }
    }
}
~~~

### src/AdminScreen.java

~~~java
// Shows the admin menu.
public class AdminScreen {
    private LibraryData data;
    private Admin staff;
    private Forms forms;

    // Initializes AdminScreen.
    public AdminScreen(LibraryData data, Admin staff) {
        this.data = data;
        this.staff = staff;
        forms = new Forms(staff.getRole() + " - " + staff.displayInfo());
        String[] actions = {
            "List librarians", "Add librarian", "Remove librarian",
            "Set borrowing rules", "Generate report", "Back up data",
            "Add book", "Edit title", "Edit book", "Remove book"
        };
        for (String action : actions) {
            forms.button(action).addActionListener(e -> handle(action));
        }
        forms.button("Logout").addActionListener(e -> forms.logout(staff, data));
        forms.show();
    }

    // Routes a click and displays input errors.
    private void handle(String action) {
        try {
            if (action.equals("Add book") || action.equals("Edit title")
                    || action.equals("Edit book") || action.equals("Remove book")) {
                forms.editCatalog(staff, data, action);
            } else {
                choose(action);
            }
        } catch (IllegalArgumentException error) {
            forms.message(error.getMessage());
        }
    }

    // Opens the selected staff task.
    private void choose(String action) {
        if (action.equals("Generate report")) {
            forms.message(staff.generateReport(data));
        } else if (action.equals("Back up data")) {
            forms.saved("Backup in memory\n" + staff.backupData(data));
        } else if (action.equals("List librarians")) {
            forms.message("Librarians\n" + data.staffList());
        } else if (action.equals("Add librarian")) {
            String[] v = forms.input(action, "Employee ID", "Name", "Username", "Password");
            if (v == null) return;
            staff.addLibrarian(data, v[0], v[1], v[2], v[3]);
            forms.saved(v[1]);
        } else if (action.equals("Remove librarian")) {
            String[] v = forms.input(action, "Employee ID");
            if (v == null) return;
            staff.removeLibrarian(data, v[0]);
            forms.saved(v[0]);
        } else if (action.equals("Set borrowing rules")) {
            String[] v = forms.input("Current rules - " + data.getPolicy(),
                    "Loan days", "Max books", "Minimum hours per day");
            if (v == null) return;
            staff.setBorrowingRules(data, LibraryData.number(v[0], "Loan days"),
                    LibraryData.number(v[1], "Max books"), LibraryData.number(v[2], "Hours"));
            forms.saved(data.getPolicy().toString());
        }
    }
}
~~~

### src/LibrarianScreen.java

~~~java
import java.time.LocalDate;
import java.util.ArrayList;

// Shows the circulation desk menu.
public class LibrarianScreen {
    private LibraryData data;
    private Librarian staff;
    private Forms forms;

    // Initializes LibrarianScreen.
    public LibrarianScreen(LibraryData data, Librarian staff) {
        this.data = data;
        this.staff = staff;
        forms = new Forms(staff.getRole() + " - " + staff.displayInfo());
        String[] actions = {
            "Search books", "Search by title and author", "Check availability",
            "Issue book", "Process return", "Inspect book condition", "Collect damage fee",
            "Track overdue", "Block clearance", "Assign service hours", "Log service hours", "Unblock clearance",
            "Register student", "Search student", "View loans and clearance", "Update student",
            "Add book", "Edit title", "Edit book", "Remove book"
        };
        for (String action : actions) {
            forms.button(action).addActionListener(e -> handle(action));
        }
        forms.button("Logout").addActionListener(e -> forms.logout(staff, data));
        forms.show();
    }

    // Routes a click and displays input errors.
    private void handle(String action) {
        try {
            if (action.equals("Add book") || action.equals("Edit title")
                    || action.equals("Edit book") || action.equals("Remove book")) {
                forms.editCatalog(staff, data, action);
            } else {
                choose(action);
            }
        } catch (IllegalArgumentException error) {
            forms.message(error.getMessage());
        }
    }

    // Opens the selected staff task.
    private void choose(String action) {
        if (action.equals("Search books") || action.equals("Search by title and author")) {
            search(action);
        } else if (action.equals("Issue book")) {
            issue();
        } else if (action.equals("Process return")) {
            startReturn(true);
        } else if (action.equals("Inspect book condition")) {
            startReturn(false);
        } else if (action.equals("Collect damage fee")) {
            String[] fields = forms.ask(action, "Find fee", "ISBN");
            if (fields != null) collect(fields[0]);
        } else if (action.equals("Track overdue")) {
            forms.message(staff.trackOverdue(data));
        } else if (action.equals("Check availability")) {
            String[] fields = forms.ask(action, "Check", "ISBN");
            if (fields != null) forms.message(staff.checkAvailability(data, fields[0]));
        } else if (action.equals("Register student") || action.equals("Update student")
                || action.equals("Search student") || action.equals("View loans and clearance")) {
            studentAction(action);
        } else {
            clearanceAction(action);
        }
    }

    // Matches books by keyword or by title and author.
    private void search(String action) {
        ArrayList<Book> books;
        if (action.equals("Search books")) {
            String[] v = forms.ask(action, "Search", "Title, author or ISBN");
            if (v == null) return;
            books = staff.searchBook(data, v[0]);
        } else {
            String[] v = forms.ask(action, "Search", "Title", "Author");
            if (v == null) return;
            books = staff.searchBook(data, v[0], v[1]);
        }
        String result = "";
        for (Book book : books) result += book + "\n";
        forms.message(books.isEmpty() ? "No matching books." : result);
    }

    // Checks the selected ISBN before opening the loan form.
    private void issue() {
        String[] search = forms.ask("Find book to issue", "Search", "ISBN");
        if (search == null) return;
        Book book = data.availableBook(search[0]);
        String title = book.getStatus() + " - " + book.getIsbn() + " - " + book.getTitle();
        String[] fields = forms.input(title, "Student ID", "Borrow date YYYY-MM-DD");
        if (fields == null) return;
        LocalDate date = LibraryData.date(fields[1]);
        BorrowRecord loan = staff.issueBook(data, fields[0], book.getIsbn(), date);
        forms.saved("Due date " + loan.getDueDate() + "\n" + loan.summary());
    }

    // Finds the loan and lets the librarian review it or go straight to inspection.
    private void startReturn(boolean reviewLoan) {
        String[] search = forms.ask("Find borrowed book", "Find loan", "ISBN");
        if (search == null) return;
        BorrowRecord loan = data.loanForReturn(search[0]);
        if (reviewLoan && !forms.reviewReturn(loan)) return;
        Book book = loan.getBook();
        String condition = forms.condition(book);
        if (condition != null) saveReturn(book.getIsbn(), condition);
    }

    // Saves the completed inspection and asks for payment only if needed.
    private void saveReturn(String isbn, String condition) {
        String title = "Return " + isbn + " - " + condition;
        String[] fields;
        String notes = "";
        double amount = 0;
        if (condition.equals("Damaged")) {
            fields = forms.input(title, "Return date YYYY-MM-DD", "Damage notes", "Amount in PHP");
            if (fields == null) return;
            notes = fields[1];
            amount = DamageFee.readAmount(fields[2]);
        } else {
            fields = forms.input(title, "Return date YYYY-MM-DD");
            if (fields == null) return;
        }
        LocalDate date = LibraryData.date(fields[0]);
        BorrowRecord loan = staff.processReturn(data, isbn, date, condition, notes, amount);
        forms.saved(loan.summary());
        if (loan.getFee() != null) collect(isbn);
    }

    // Confirms receipt of the damage fee.
    private void collect(String isbn) {
        BorrowRecord loan = data.openLoan(isbn);
        DamageFee fee = loan.unpaidFee();

        String[] v = forms.input("Collect PHP " + fee.getAmount(), "Type PAID to confirm");
        if (v == null) return;
        if (!v[0].equalsIgnoreCase("PAID")) {
            forms.message("Payment unconfirmed. Use Collect damage fee to retry.");
            return;
        }
        staff.collectDamageFee(data, isbn);
        forms.saved(loan.summary());
    }

    // Saves a student record or opens a lookup.
    private void studentAction(String action) {
        if (action.equals("Search student") || action.equals("View loans and clearance")) {
            viewStudent(action);
            return;
        }
        String[] fields = forms.input(action, "Student ID", "Name", "Course", "Year level");
        if (fields == null) return;
        if (action.equals("Register student")) {
            staff.registerStudent(data, fields[0], fields[1], fields[2], fields[3]);
        } else {
            staff.updateStudent(data, fields[0], fields[1], fields[2], fields[3]);
        }
        forms.saved(staff.searchStudent(data, fields[0]));
    }

    // Looks up a student without saving a change.
    private void viewStudent(String action) {
        if (action.equals("Search student")) {
            String[] fields = forms.ask(action, "Search", "Student ID");
            if (fields != null) forms.message(staff.searchStudent(data, fields[0]));
        } else {
            String[] fields = forms.ask(action, "View", "Student ID");
            if (fields != null) forms.message(staff.viewLoans(data, fields[0]));
        }
    }

    // Collects hold or service details.
    private void clearanceAction(String action) {
        if (action.equals("Assign service hours")) {
            String[] v = forms.input(action, "ISBN", "Required hours");
            if (v == null) return;
            staff.assignServiceHours(data, v[0], LibraryData.number(v[1], "Hours"));
            forms.saved(data.openLoan(v[0]).summary());
        } else if (action.equals("Log service hours")) {
            String[] v = forms.input("Verify and log service", "ISBN", "Service date YYYY-MM-DD", "Hours");
            if (v == null) return;
            forms.saved(staff.logServiceHours(data, v[0], LibraryData.date(v[1]),
                    LibraryData.number(v[2], "Hours")));
        } else if (action.equals("Block clearance")) {
            String[] fields = forms.ask(action, "Block", "ISBN");
            if (fields != null) forms.message(staff.blockClearance(data, fields[0]));
        } else if (action.equals("Unblock clearance")) {
            String[] fields = forms.ask(action, "Unblock", "ISBN");
            if (fields != null) forms.message(staff.unblockClearance(data, fields[0]));
        }
    }
}
~~~

### src/User.java

~~~java
// Stores the login details shared by staff.
public class User {
    private String userId;
    private String name;
    private String username;
    private String password;
    private boolean loggedIn;

    // Initializes User.
    public User(String userId, String name, String username, String password) {
        this.userId = userId;
        this.name = name;
        this.username = username;
        this.password = password;
    }

    // Returns the user id.
    public String getUserId() { return userId; }

    // Returns the name.
    public String getName() { return name; }

    // Returns the username.
    public String getUsername() { return username; }

    // Checks the staff login.
    public boolean login() {
        return loggedIn;
    }

    // Checks the staff login.
    public boolean login(String username, String password) {
        if (username == null || password == null) {
            loggedIn = false;
            return false;
        }
        loggedIn = this.username.equalsIgnoreCase(username.trim()) && this.password.equals(password);
        return login();
    }

    // Ends the current staff session.
    public void logout() {
        loggedIn = false;
    }

    // Identifies the account type.
    public String getRole() {
        return "User";
    }

    // Shows identifying details.
    public String displayInfo() {
        return getName() + " (" + getUserId() + ")";
    }
}
~~~

### src/Admin.java

~~~java
// Manages staff, rules, reports and books.
public class Admin extends User {
    private String title;

    // Initializes Admin.
    public Admin(String userId, String name, String username, String password, String title) {
        super(userId, name, username, password);
        this.title = title;
    }

    // Identifies the account type.
    @Override
    public String getRole() {
        return "Admin";
    }

    // Shows identifying details.
    @Override
    public String displayInfo() {
        return super.displayInfo() + " - " + title;
    }

    // Adds a book to the catalog.
    public void addBook(LibraryData data, String isbn, String title, String author) {
        data.addBook(isbn, title, author);
    }

    // Edits a catalog entry by ISBN.
    public void updateBook(LibraryData data, String isbn, String title, String author) {
        data.updateBook(isbn, title, author);
    }

    // Removes an available book.
    public void removeBook(LibraryData data, String isbn) {
        data.removeBook(isbn);
    }

    // Registers a librarian account.
    public void addLibrarian(LibraryData data, String id, String name, String username, String password) {
        data.addLibrarian(id, name, username, password);
    }

    // Removes an account by employee ID.
    public void removeLibrarian(LibraryData data, String id) {
        data.removeLibrarian(id);
    }

    // Counts books, students, holds and payments.
    public String generateReport(LibraryData data) {
        return data.generateReport();
    }

    // Builds a text backup in memory.
    public String backupData(LibraryData data) {
        return data.backupData();
    }

    // Changes the shared borrowing policy.
    public void setBorrowingRules(LibraryData data, int loanDays, int maxBooks, int serviceHoursPerDay) {
        data.getPolicy().updatePolicy(loanDays, maxBooks, serviceHoursPerDay);
    }
}
~~~

### src/Librarian.java

~~~java
import java.time.LocalDate;
import java.util.ArrayList;

// Handles transactions at the library desk.
public class Librarian extends User {
    private String employeeId;

    // Initializes Librarian.
    public Librarian(String userId, String name, String username, String password, String employeeId) {
        super(userId, name, username, password);
        this.employeeId = employeeId;
    }

    // Returns the employee id.
    public String getEmployeeId() { return employeeId; }

    // Identifies the account type.
    @Override
    public String getRole() {
        return "Librarian";
    }

    // Shows identifying details.
    @Override
    public String displayInfo() {
        return super.displayInfo() + " | Employee " + employeeId;
    }

    // Adds a book to the catalog.
    public void addBook(LibraryData data, String isbn, String title, String author) {
        data.addBook(isbn, title, author);
    }

    // Edits a catalog entry by ISBN.
    public void updateBook(LibraryData data, String isbn, String title, String author) {
        data.updateBook(isbn, title, author);
    }

    // Removes an available book.
    public void removeBook(LibraryData data, String isbn) {
        data.removeBook(isbn);
    }

    // Adds a new student record.
    public void registerStudent(LibraryData data, String id, String name, String course, String year) {
        data.registerStudent(id, name, course, year);
    }

    // Shows a student record.
    public String searchStudent(LibraryData data, String id) {
        return data.studentRecord(id).displayInfo();
    }

    // Updates an existing student.
    public void updateStudent(LibraryData data, String id, String name, String course, String year) {
        data.studentRecord(id).update(name, course, year);
    }

    // Shows loan history and current clearance.
    public String viewLoans(LibraryData data, String id) {
        return data.viewLoans(id);
    }

    // Searches the catalog and includes availability.
    public ArrayList<Book> searchBook(LibraryData data, String keyword) {
        return data.search(keyword, null);
    }

    // Searches the catalog and includes availability.
    public ArrayList<Book> searchBook(LibraryData data, String title, String author) {
        LibraryData.require(author, "Author");
        return data.search(title, author);
    }

    // Shows the availability of one book.
    public String checkAvailability(LibraryData data, String isbn) {
        Book book = data.findByIsbn(isbn);
        if (book == null) throw new IllegalArgumentException("ISBN not found.");
        return book.getStatus();
    }

    // Checks eligibility and records the loan.
    public BorrowRecord issueBook(LibraryData data, String id, String isbn, LocalDate date) {
        return data.issueBook(this, id, isbn, date);
    }

    // Checks the condition entered at return.
    public String inspectBook(String condition) {
        if ("Good".equalsIgnoreCase(condition)) return "Good";
        if ("Damaged".equalsIgnoreCase(condition)) return "Damaged";
        throw new IllegalArgumentException("Enter Good or Damaged.");
    }

    // Records the returned book and its condition.
    public BorrowRecord processReturn(LibraryData data, String isbn, LocalDate date,
                                      String condition, String notes, double amount) {
        return data.processReturn(isbn, date, inspectBook(condition), notes, amount);
    }

    // Records payment for the damaged book.
    public void collectDamageFee(LibraryData data, String isbn) {
        data.openLoan(isbn).collectDamageFee();
    }

    // Blocks overdue loans and lists them.
    public String trackOverdue(LibraryData data) {
        return data.trackOverdue();
    }

    // Applies the overdue clearance rule.
    public String blockClearance(LibraryData data, String isbn) {
        BorrowRecord loan = data.openLoan(isbn);
        if (!loan.hasHold()) throw new IllegalArgumentException("Only overdue loans cause a hold.");
        return loan.summary();
    }

    // Sets the hours required for this hold.
    public void assignServiceHours(LibraryData data, String isbn, int hours) {
        data.openLoan(isbn).assignServiceHours(hours);
    }

    // Records a verified session and checks clearance.
    public String logServiceHours(LibraryData data, String isbn, LocalDate date, int hours) {
        BorrowRecord loan = data.openLoan(isbn);
        loan.logServiceHours(date, hours, data.getPolicy().getServiceHoursPerDay(), this);
        return loan.summary();
    }

    // Checks and clears the hold for this loan.
    public String unblockClearance(LibraryData data, String isbn) {
        return data.unblockClearance(isbn);
    }
}
~~~

### src/Student.java

~~~java
// Keeps a student record without a login.
public final class Student {
    private String studentId;
    private String name;
    private String course;
    private String yearLevel;

    // Initializes Student.
    public Student(String studentId, String name, String course, String yearLevel) {
        this.studentId = studentId;
        update(name, course, yearLevel);
    }

    // Validates and replaces student details.
    public void update(String name, String course, String yearLevel) {
        LibraryData.require(name, "Name");
        LibraryData.require(course, "Course");
        int year = LibraryData.number(yearLevel, "Year level");
        this.name = name.trim();
        this.course = course.trim();
        this.yearLevel = String.valueOf(year);
    }

    // Returns the student id.
    public String getStudentId() { return studentId; }

    // Shows identifying details.
    public String displayInfo() {
        return name + " (" + studentId + ") - " + course + " " + yearLevel;
    }
}
~~~

### src/Book.java

~~~java
// Represents one catalog entry and its availability.
public class Book {
    private String isbn;
    private String title;
    private String author;
    private boolean available;

    // Initializes Book.
    public Book(String isbn, String title, String author) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.available = true;
    }

    // Returns the isbn.
    public String getIsbn() { return isbn; }

    // Returns the title.
    public String getTitle() { return title; }

    // Returns the author.
    public String getAuthor() { return author; }

    // Checks whether the book can be issued.
    public boolean isAvailable() { return available; }

    // Changes whether this book can be issued.
    public void setAvailable(boolean available) { this.available = available; }

    // Returns the status.
    public String getStatus() {
        return available ? "Available" : "Book is not available";
    }

    // Edits the title or both title and author.
    public void updateDetails(String title) {
        LibraryData.require(title, "Title");
        this.title = title.trim();
    }

    // Edits the title or both title and author.
    public void updateDetails(String title, String author) {
        LibraryData.require(author, "Author");
        updateDetails(title);
        this.author = author.trim();
    }

    // Formats the details for display.
    @Override
    public String toString() {
        return isbn + " - " + title + " by " + author + " - " + getStatus();
    }
}
~~~

### src/BorrowRecord.java

~~~java
import java.time.LocalDate;

// Links a student, a book and the issuing librarian.
public class BorrowRecord {
    private Student student;
    private Book book;
    private Librarian issuedBy;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private String status = "Borrowed";
    private String bookCondition;
    private ClearanceHold hold;
    private DamageFee fee;

    // Initializes BorrowRecord.
    public BorrowRecord(Student student, Book book, Librarian issuedBy, LocalDate borrowDate, LocalDate dueDate) {
        this.student = student;
        this.book = book;
        this.issuedBy = issuedBy;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        book.setAvailable(false);
    }

    // Returns the student.
    public Student getStudent() { return student; }

    // Returns the book.
    public Book getBook() { return book; }

    // Returns the due date.
    public LocalDate getDueDate() { return dueDate; }

    // Returns the fee.
    public DamageFee getFee() { return fee; }

    // Checks whether this loan still reserves the book.
    public boolean isOpen() {
        return !"Closed".equals(status);
    }

    // Checks for an unreturned book past its due date.
    public boolean isOverdue() {
        return returnDate == null && LocalDate.now().isAfter(dueDate);
    }

    // Checks this loan for an active hold.
    public boolean hasHold() {
        return hold != null && hold.isBlocked();
    }

    // Applies the overdue clearance rule.
    public void blockClearance(String id) {
        if (isOverdue() && hold == null) {
            hold = new ClearanceHold(id);
        }
    }

    // A returned book may still have an open loan for payment or service.
    public void checkNotReturned() {
        if (returnDate != null) {
            throw new IllegalArgumentException("Book already returned.");
        }
    }

    // Records the inspection and any damage charge.
    public void markReturned(LocalDate date, String condition, String notes, double amount, String feeId) {
        checkNotReturned();
        if (date == null || date.isBefore(borrowDate) || date.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Return date must be between borrowing and today.");
        }
        if (hasHold() && !date.isAfter(dueDate)) {
            throw new IllegalArgumentException("For this overdue loan, enter a return date after " + dueDate);
        }
        if ("Damaged".equalsIgnoreCase(condition)) {
            LibraryData.require(notes, "Damage notes");
            fee = new DamageFee(feeId, notes, amount);
        } else if (!"Good".equalsIgnoreCase(condition)) {
            throw new IllegalArgumentException("Enter Good or Damaged.");
        }
        bookCondition = condition;
        returnDate = date;
        status = "Returned";
        closeIfReady();
    }

    // Finds the outstanding damage charge.
    public DamageFee unpaidFee() {
        if (fee == null || fee.isPaid()) {
            throw new IllegalArgumentException("No unpaid damage fee.");
        }
        return fee;
    }

    // Records payment for the damaged book.
    public void collectDamageFee() {
        unpaidFee().markPaid();
        closeIfReady();
    }

    // Releases the returned book after payment and clearance.
    private void closeIfReady() {
        if (returnDate != null && !hasHold() && (fee == null || fee.isPaid())) {
            status = "Closed";
            book.setAvailable(true);
        }
    }

    // Checks that service can begin.
    private void checkService() {
        if (!hasHold()) {
            throw new IllegalArgumentException("No active clearance hold.");
        }
        if (returnDate == null) {
            throw new IllegalArgumentException("Return the book first.");
        }
        if (fee != null && !fee.isPaid()) {
            throw new IllegalArgumentException("Collect the damage fee first.");
        }
    }

    // Sets the hours required for this hold.
    public void assignServiceHours(int hours) {
        checkService();
        hold.setRequiredHours(hours);
    }

    // Records a verified session and checks clearance.
    public void logServiceHours(LocalDate date, int hours, int minimum, Librarian staff) {
        checkService();
        if (date == null || date.isBefore(returnDate) || date.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Service date must be between return and today.");
        }
        hold.addSession(date, hours, minimum, staff);
        if (hold.canUnblock()) {
            unblockClearance();
        }
    }

    // Checks and clears the hold for this loan.
    public void unblockClearance() {
        checkService();
        hold.unblock();
        closeIfReady();
    }

    // Formats the record for review and backup.
    public String summary() {
        String result = student.displayInfo() + " | " + book.getIsbn() + " " + book.getTitle()
                + "\nIssued by " + issuedBy.displayInfo() + " on " + borrowDate + " due " + dueDate
                + " | " + status;
        if (returnDate != null) {
            result += " " + returnDate + " " + bookCondition;
        }
        if (fee != null) {
            result += "\n" + fee.getFeeId() + " " + fee.getDamageNotes()
                    + " PHP " + fee.getAmount() + " " + fee.getStatus();
        }
        if (hold != null) {
            result += "\n" + hold.summary();
        }
        return result;
    }
}
~~~

### src/BorrowingPolicy.java

~~~java
// Stores the borrowing limits set by the admin.
public final class BorrowingPolicy {
    private int loanDays;
    private int maxBooks;
    private int serviceHoursPerDay;

    // Initializes BorrowingPolicy.
    public BorrowingPolicy(int loanDays, int maxBooks, int serviceHoursPerDay) {
        updatePolicy(loanDays, maxBooks, serviceHoursPerDay);
    }

    // Returns the loan days.
    public int getLoanDays() { return loanDays; }

    // Returns the max books.
    public int getMaxBooks() { return maxBooks; }

    // Returns the service hours per day.
    public int getServiceHoursPerDay() { return serviceHoursPerDay; }

    // Validates all limits before changing the rules.
    public void updatePolicy(int loanDays, int maxBooks, int serviceHoursPerDay) {
        if (loanDays < 1 || maxBooks < 1 || serviceHoursPerDay < 2) {
            throw new IllegalArgumentException("Use positive loan days and book limit, and at least 2 hours per day.");
        }
        this.loanDays = loanDays;
        this.maxBooks = maxBooks;
        this.serviceHoursPerDay = serviceHoursPerDay;
    }

    // Formats the details for display.
    @Override
    public String toString() {
        return loanDays + "-day loan, max " + maxBooks + " books, " + serviceHoursPerDay + " service hrs/day";
    }
}
~~~

### src/ClearanceHold.java

~~~java
import java.time.LocalDate;
import java.util.ArrayList;

// Tracks service for one overdue loan.
public final class ClearanceHold {
    private String holdId;
    private String status;
    private int requiredHours;
    private int hoursRendered;
    private LocalDate clearedDate;
    private ArrayList<ServiceSession> sessions = new ArrayList<>();

    // Initializes ClearanceHold.
    public ClearanceHold(String holdId) {
        this.holdId = holdId;
        block();
    }

    // Checks whether clearance is blocked.
    public boolean isBlocked() {
        return "Blocked".equals(status);
    }

    // Marks clearance as blocked.
    public void block() {
        status = "Blocked";
    }

    // Sets the required hours.
    public void setRequiredHours(int requiredHours) {
        if (requiredHours < 1 || !sessions.isEmpty()) {
            throw new IllegalArgumentException("Assign positive hours before the first session.");
        }
        this.requiredHours = requiredHours;
    }

    // Checks the daily limit and records verified hours.
    public void addSession(LocalDate date, int hours, int minimum, Librarian staff) {
        if (requiredHours == 0) {
            throw new IllegalArgumentException("Assign service hours first.");
        }
        if (hours < minimum) {
            throw new IllegalArgumentException("Log at least " + minimum + " hours per session.");
        }
        for (ServiceSession session : sessions) {
            if (session.getServiceDate().equals(date)) {
                throw new IllegalArgumentException("This hold already has a session on that date.");
            }
        }
        if (hours > Integer.MAX_VALUE - hoursRendered) {
            throw new IllegalArgumentException("Too many hours.");
        }
        String id = holdId + "-S" + (sessions.size() + 1);
        ServiceSession session = new ServiceSession(id, date, hours);
        session.verify(staff.displayInfo());
        sessions.add(session);
        hoursRendered += hours;
    }

    // Checks whether the assigned hours are complete.
    public boolean canUnblock() {
        return requiredHours > 0 && hoursRendered >= requiredHours;
    }

    // Clears the hold and records the date.
    public void unblock() {
        if (!canUnblock()) {
            throw new IllegalArgumentException("Complete the assigned service hours first.");
        }
        status = "Cleared";
        clearedDate = LocalDate.now();
    }

    // Formats the record for review and backup.
    public String summary() {
        String result = holdId + " " + status + " " + hoursRendered + "/" + requiredHours + " hours";
        if (clearedDate != null) {
            result += " on " + clearedDate;
        }
        for (ServiceSession session : sessions) {
            result += "\n  " + session.getSessionId() + " " + session.getServiceDate()
                    + " " + session.getHoursRendered() + " hours verified by " + session.getVerifiedBy();
        }
        return result;
    }
}
~~~

### src/ServiceSession.java

~~~java
import java.time.LocalDate;

// Records one day of verified service.
public class ServiceSession {
    private String sessionId;
    private LocalDate serviceDate;
    private int hoursRendered;
    private String verifiedBy;

    // Initializes ServiceSession.
    public ServiceSession(String sessionId, LocalDate serviceDate, int hoursRendered) {
        this.sessionId = sessionId;
        this.serviceDate = serviceDate;
        this.hoursRendered = hoursRendered;
        this.verifiedBy = "";
    }

    // Returns the session id.
    public String getSessionId() { return sessionId; }

    // Returns the service date.
    public LocalDate getServiceDate() { return serviceDate; }

    // Returns the hours rendered.
    public int getHoursRendered() { return hoursRendered; }

    // Returns the verified by.
    public String getVerifiedBy() { return verifiedBy; }

    // Records who verified the service.
    public void verify(String librarianName) {
        this.verifiedBy = librarianName;
    }
}
~~~

### src/DamageFee.java

~~~java
// Tracks a damage charge and its payment.
public final class DamageFee {
    private String feeId;
    private String damageNotes;
    private double amount;
    private String status;

    // Initializes DamageFee.
    public DamageFee(String feeId, String damageNotes, double amount) {
        this.feeId = feeId;
        this.damageNotes = damageNotes;
        this.status = "Unpaid";
        setAmount(amount);
    }

    // Returns the fee id.
    public String getFeeId() { return feeId; }

    // Returns the damage notes.
    public String getDamageNotes() { return damageNotes; }

    // Returns the amount.
    public double getAmount() { return amount; }

    // Returns the status.
    public String getStatus() { return status; }

    // Checks whether payment was received.
    public boolean isPaid() {
        return "Paid".equals(status);
    }

    // Reads the amount typed in the damage form.
    public static double readAmount(String value) {
        LibraryData.require(value, "Damage fee");
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException("Enter a numeric damage amount.");
        }
    }

    // Checks that the amount is positive and in whole centavos.
    public void setAmount(double amount) {
        if (!Double.isFinite(amount) || amount <= 0 || amount != Math.round(amount * 100) / 100.0) {
            throw new IllegalArgumentException("Damage fee must be positive with at most two decimal places.");
        }
        this.amount = amount;
    }

    // Records payment.
    public void markPaid() {
        status = "Paid";
    }
}
~~~

### test/LMSTest.java

~~~java
import java.time.LocalDate;

// Checks the library rules with sample transactions.
public class LMSTest {
    private static int passed;

    // Checks an expected test result.
    private static void check(boolean result, String name) {
        if (!result) throw new AssertionError(name);
        passed++;
        System.out.println("PASS " + name);
    }

    // Checks the lookups used before opening issue and return forms.
    private static void checkLookups() {
        LibraryData data = new LibraryData();
        Book book = data.availableBook("101");
        check(book.isAvailable() && book.getIsbn().equals("101"), "ISBN lookup leaves book available");
        try {
            data.availableBook("108");
            check(false, "Borrowed book selected");
        } catch (IllegalArgumentException error) {
            check(error.getMessage().equals("Book is not available"), "Stop before loan form");
        }
        try {
            data.availableBook("10");
            check(false, "Partial ISBN selected");
        } catch (IllegalArgumentException error) {
            check(error.getMessage().contains("ISBN"), "Exact ISBN required");
        }
        BorrowRecord loan = data.loanForReturn("108");
        check(loan.isOverdue() && loan.getFee() == null, "Preview leaves return unsaved");
        data.processReturn("108", LocalDate.now(), "Good", "", 0);
        try {
            data.loanForReturn("108");
            check(false, "Returned book inspected again");
        } catch (IllegalArgumentException error) {
            check(loan.hasHold() && error.getMessage().contains("already returned"), "Prevent repeat return");
        }
    }

    // Runs the circulation and account checks.
    public static void main(String[] args) {
        checkLookups();
        LibraryData data = new LibraryData();
        LocalDate today = LocalDate.now();
        String bob = "251-00001";
        String juan = "261-00001";
        Admin admin = (Admin) data.authenticate("admin", "admin123");
        Librarian lib = (Librarian) data.authenticate("lib", "lib123");
        check(admin.getRole().equals("Admin") && lib.getRole().equals("Librarian"), "Roles");
        check(admin.displayInfo().contains("University Librarian") && lib.displayInfo().contains("E001"), "Staff");
        check(data.authenticate("lib", "wrong") == null && data.authenticate(bob, "123") == null, "Login refused");
        lib.logout();
        check(!lib.login() && lib.login("lib", "lib123"), "Logout and login");

        admin.addLibrarian(data, "E2", "Ana", "ana", "secret");
        check(data.authenticate("ana", "secret") != null && data.staffList().contains("Ana"), "Add staff");
        admin.removeLibrarian(data, "E2");
        check(data.authenticate("ana", "secret") == null, "Remove staff");
        check(admin.generateReport(data).contains("Total books 3\nAvailable 2\nBorrowed 1\nOverdue 1"
                + "\nRegistered students 2\nActive holds 1"), "Opening report");

        lib.registerStudent(data, "S1", "Test", "BSCS", "1");
        lib.updateStudent(data, "S1", "Ana", "BSIT", "2");
        check(lib.searchStudent(data, "S1").contains("BSIT 2"), "Student registration and edit");
        admin.addBook(data, "200", "Java", "Lee");
        lib.updateBook(data, "200", "Java Basics", null);
        check(lib.searchBook(data, "Basics", "Lee").size() == 1, "Title edit and combined search");
        admin.updateBook(data, "200", "Java Lab", "Diaz");
        check(lib.searchBook(data, "Diaz").size() == 1, "Full edit and keyword search");
        lib.removeBook(data, "200");
        lib.addBook(data, "201", "Demo", "Test");
        admin.removeBook(data, "201");
        check(data.findByIsbn("200") == null && data.findByIsbn("201") == null, "Catalog removal");

        admin.setBorrowingRules(data, 5, 1, 3);
        BorrowRecord loan = lib.issueBook(data, bob, "101", today.minusDays(5));
        check(loan.getDueDate().equals(today) && !loan.isOverdue(), "Due today");
        check(lib.checkAvailability(data, "101").equals("Book is not available"), "Unavailable");
        try {
            lib.issueBook(data, bob, "103", today);
            check(false, "Limit ignored");
        } catch (IllegalArgumentException error) {
            check(error.getMessage().contains("limit"), "Book limit");
        }
        lib.processReturn(data, "101", today, "Good", "", 0);
        check(!loan.isOpen() && loan.getBook().isAvailable(), "Normal return");
        lib.issueBook(data, bob, "101", today);
        BorrowRecord damaged = lib.processReturn(data, "101", today, "Damaged", "Torn page", 45.50);
        check(!damaged.getFee().isPaid() && damaged.isOpen(), "Pending damage payment");
        lib.collectDamageFee(data, "101");
        check(damaged.getFee().isPaid() && !damaged.isOpen(), "Damage payment closes loan");

        check(lib.trackOverdue(data).contains("108"), "Overdue found");
        check(lib.blockClearance(data, "108").contains("Blocked"), "Hold applied");
        try {
            lib.issueBook(data, juan, "101", today);
            check(false, "Blocked student borrowed");
        } catch (IllegalArgumentException error) {
            check(error.getMessage().contains("blocked"), "Blocked borrowing");
        }
        BorrowRecord late = lib.processReturn(data, "108", today.minusDays(1), "Good", "", 0);
        check(late.isOpen() && !late.isOverdue() && late.getFee() == null, "Held return without fine");
        lib.assignServiceHours(data, "108", 6);
        lib.logServiceHours(data, "108", today.minusDays(1), 3);
        check(!late.getBook().isAvailable() && late.hasHold(), "Partial service");
        try {
            lib.unblockClearance(data, "108");
            check(false, "Cleared too early");
        } catch (IllegalArgumentException error) {
            check(late.hasHold(), "Early unblock refused");
        }
        try {
            lib.logServiceHours(data, "108", today.minusDays(1), 3);
            check(false, "Duplicate day accepted");
        } catch (IllegalArgumentException error) {
            check(late.hasHold(), "Duplicate day refused");
        }
        lib.logServiceHours(data, "108", today, 3);
        check(!late.isOpen() && late.getBook().isAvailable(), "Service releases book");
        check(lib.unblockClearance(data, "108").contains("Cleared"), "Confirm automatic release");
        check(lib.viewLoans(data, juan).contains("Clearance Clear"), "Clearance restored");
        check(lib.issueBook(data, juan, "108", today.minusDays(6)).hasHold(), "New overdue loan");
        BorrowRecord both = lib.processReturn(data, "108", today, "Damaged", "Spine", 10);
        lib.collectDamageFee(data, "108");
        check(both.isOpen() && both.hasHold(), "Paid damage with hold");
        lib.assignServiceHours(data, "108", 3);
        lib.logServiceHours(data, "108", today, 3);
        check(!both.isOpen(), "New hold has its own service dates");
        String backup = admin.backupData(data);
        check(backup.contains("Torn page") && backup.contains("verified by Carlo")
                && backup.contains(String.format("%.2f", 55.50)) && !backup.contains("admin123"), "In-memory backup");
        System.out.println(passed + " checks passed.");
    }
}
~~~

### README.md

~~~markdown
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
javac -cp bin -d bin-test test\LMSTest.java
java -cp "bin-test;bin" LMSTest
java -cp bin Main
```

## Classroom walkthrough

1. Log in with lib / lib123. Students have no accounts. Logout preserves the shared data until the program closes.
2. Register student S1, Ana Cruz, BSCS, year 1. Search for S1. Try entering S1 again to check duplicate protection.
3. Choose Issue book and search for the exact ISBN 101 (Noli Me Tangere). The form title shows Available and the selected book. Enter S1 and today's date in YYYY-MM-DD format, then select Save. The due date is seven days later. Try the same ISBN again. The system stops before asking for a student ID.
4. Choose Process return, find loan 101 and review the borrower. Select Inspect book condition, then Good. Save today's return date. Check availability and loan history. Cancel at any step before Save to leave the return unrecorded.
5. Issue 103 (Pride and Prejudice) to S1. Use the Inspect book condition shortcut to look up 103 and go straight to inspection. Choose Damaged. Enter today's date, Torn page and 50, then Save. After collecting the money, type PAID and Save. If you cancel payment, use Collect damage fee to find and settle the unpaid charge.
6. Use Track overdue. Juan Dela Cruz (261-00001) has 108 (Clean Code), borrowed nine days ago. Try issuing 101 to Juan. Clearance blocks borrowing. Return 108 as Good with yesterday's date. Assign 4 hours to 108. Log 2 hours yesterday. Try the same date again and try early unblocking. Both should fail. Log 2 hours today. Check that 108 is available and Juan is clear.
7. Log out and use admin / admin123. Generate a report, try changing the minimum to 1, and back up data. The summary includes loan history, sessions and paid fees. Passwords are excluded. Exiting the program clears all changes and the backup.

Bob (251-00001) is the second sample student. Initial limits are 7 days, 3 open loans and a minimum of 2 hours per session. The librarian assigns total service hours. A returned book awaiting service or payment counts as borrowed until closure. Only unreturned books past their due dates count as overdue. No late fee is charged.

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
~~~

## 4. What stayed and what was retired

Unchanged tracked files are run.ps1, run.bat, assets/csu_logo.png, .gitignore and .vscode/settings.json. The plain screens do not need the logo. The repository retains the original diagrams.

Old package copies in src/model, src/data and src/ui have already been removed. Library became LibraryData, LoginUI became LoginScreen and the shared dashboard became AdminScreen and LibrarianScreen. Theme, ActivityLog and test/PreviewTest.java were retired. No manual deletion is needed.

## Verification

The build passed 36 checks in test/LMSTest.java. Separate temporary tests checked 40 invalid inputs and 48 Swing results on Windows. Only the classroom test is in the source tree.

## 5. Compile and run

From the LMS folder, double-click run.bat or use PowerShell.

```powershell
.\run.ps1
```

The launcher looks for a JDK on PATH, in VS Code and in common installation folders.
To run the checks with a JDK on PATH, use PowerShell from the project root.

```powershell
.\run.ps1 -CompileOnly
javac -cp bin -d bin-test test\LMSTest.java
java -cp "bin-test;bin" LMSTest
java -cp bin Main
```

## 6. Lecture topics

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

## 7. Test steps

1. Log in with lib / lib123. Students have no accounts. Logout preserves the shared data until the program closes.
2. Register student S1, Ana Cruz, BSCS, year 1. Search for S1. Try entering S1 again to check duplicate protection.
3. Choose Issue book and search for the exact ISBN 101 (Noli Me Tangere). The form title shows Available and the selected book. Enter S1 and today's date in YYYY-MM-DD format, then select Save. The due date is seven days later. Try the same ISBN again. The system stops before asking for a student ID.
4. Choose Process return, find loan 101 and review the borrower. Select Inspect book condition, then Good. Save today's return date. Check availability and loan history. Cancel at any step before Save to leave the return unrecorded.
5. Issue 103 (Pride and Prejudice) to S1. Use the Inspect book condition shortcut to look up 103 and go straight to inspection. Choose Damaged. Enter today's date, Torn page and 50, then Save. After collecting the money, type PAID and Save. If you cancel payment, use Collect damage fee to find and settle the unpaid charge.
6. Use Track overdue. Juan Dela Cruz (261-00001) has 108 (Clean Code), borrowed nine days ago. Try issuing 101 to Juan. Clearance blocks borrowing. Return 108 as Good with yesterday's date. Assign 4 hours to 108. Log 2 hours yesterday. Try the same date again and try early unblocking. Both should fail. Log 2 hours today. Check that 108 is available and Juan is clear.
7. Log out and use admin / admin123. Generate a report, try changing the minimum to 1, and back up data. The summary includes loan history, sessions and paid fees. Passwords are excluded. Exiting the program clears all changes and the backup.

Bob (251-00001) is the second sample student. Initial limits are 7 days, 3 open loans and a minimum of 2 hours per session. The librarian assigns total service hours. A returned book awaiting service or payment counts as borrowed until closure. Only unreturned books past their due dates count as overdue. No late fee is charged.

## Buttons and storage

Search, Check and View show information. Find loan and Find fee open the next step. Save confirms a record change and shows Successful Save. The payment step is separate from recording the damage. Block and Unblock check the same clearance rules that the program applies automatically.
