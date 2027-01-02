import javax.swing.JButton;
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
        forms = new Forms(data, staff);
        forms.addPage("Dashboard", "Add book");
        forms.addPage("Catalog", "Search by title and author", "Check availability");
        forms.addPage("Borrowed books", "Issue book", "Process return", "Inspect book condition",
                "Collect damage fee", "Track overdue");
        forms.addPage("Students", "Register student", "Search student", "View loans and clearance", "Update student");
        forms.addPage("Clearance", "Assign service hours", "Log service hours", "Block clearance", "Unblock clearance");
        for (JButton button : forms.getActions()) {
            button.addActionListener(e -> handle(button.getText()));
        }
        forms.show();
    }

    // Routes a click and displays input errors.
    private void handle(String action) {
        try {
            if (action.equals("Add book")) forms.addBook();
            else choose(action);
        } catch (IllegalArgumentException error) {
            forms.message(error.getMessage());
        }
        forms.refresh();
    }

    // Opens the selected staff task.
    private void choose(String action) {
        if (action.equals("Search by title and author")) {
            String[] fields = forms.ask(action, "Search", "Title", "Author");
            if (fields == null) return;
            ArrayList<Book> matches = staff.searchBook(data, fields[0], fields[1]);
            String result = "";
            for (Book book : matches) result += book + "\n";
            forms.message(matches.isEmpty() ? "No matching books." : result);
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

    // Service belongs to a specific loan, even when a student has several holds.
    private void clearanceAction(String action) {
        boolean assign = action.equals("Assign service hours");
        boolean log = action.equals("Log service hours");
        boolean unblock = action.equals("Unblock clearance");
        String[] fields;
        if (assign) {
            fields = forms.input(action, "Student ID", "Required hours");
        } else if (log) {
            fields = forms.input("Verify and log service", "Student ID", "Service date YYYY-MM-DD", "Hours");
        } else {
            fields = forms.ask(action, unblock ? "Unblock" : "Block", "Student ID");
        }
        if (fields == null) return;

        Student student = data.studentRecord(fields[0]);
        data.trackOverdue();
        ArrayList<BorrowRecord> holds = data.activeHolds(student);
        if (holds.isEmpty()) {
            if (unblock) {
                forms.message(student.displayInfo() + "\nClearance is already clear.");
                return;
            }
            throw new IllegalArgumentException("This student has no active overdue hold.");
        }
        BorrowRecord loan = forms.chooseHold(holds);
        if (loan == null) return;

        String isbn = loan.getBook().getIsbn();
        if (assign) {
            staff.assignServiceHours(data, isbn, LibraryData.number(fields[1], "Hours"));
        } else if (log) {
            staff.logServiceHours(data, isbn, LibraryData.date(fields[1]), LibraryData.number(fields[2], "Hours"));
        } else if (unblock) {
            staff.unblockClearance(data, isbn);
        } else {
            staff.blockClearance(data, isbn);
        }
        String summary = data.studentSummary(student);
        if (assign || log) forms.saved(summary);
        else forms.message(summary);
    }
}
