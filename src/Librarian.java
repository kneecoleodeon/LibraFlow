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
        data.registerStudent(this, id, name, course, year);
    }

    // Shows a student record.
    public String searchStudent(LibraryData data, String id) {
        return data.studentSummary(data.studentRecord(id));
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
        data.openLoan(isbn).assignServiceHours(hours, data.getPolicy());
    }

    // Records a verified session and checks clearance.
    public String logServiceHours(LibraryData data, String isbn, LocalDate date, int hours) {
        BorrowRecord loan = data.openLoan(isbn);
        loan.logServiceHours(date, hours, data.getPolicy(), this);
        return loan.summary();
    }

    // Checks and clears the hold for this loan.
    public String unblockClearance(LibraryData data, String isbn) {
        return data.unblockClearance(isbn);
    }
}
