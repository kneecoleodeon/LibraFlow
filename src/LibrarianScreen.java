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
        forms.addPage("Catalog", "Add book", "Edit title", "Edit book", "Remove book",
                "Search books", "Search by title and author", "Check availability");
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
            if (action.equals("Add book") || action.equals("Edit title")
                    || action.equals("Edit book") || action.equals("Remove book")) {
                forms.editCatalog(staff, data, action);
            } else {
                choose(action);
            }
        } catch (IllegalArgumentException error) {
            forms.message(error.getMessage());
        }
        forms.refresh();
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
