import javax.swing.JButton;
import java.time.LocalDate;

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
        forms.addPage("Catalog", "Add book");
        forms.addPage("Borrowed books", "Issue book", "Process return");
        forms.addPage("Students", "Register student");
        forms.addPage("Clearance");
        forms.setLoanAction(this::handleLoan);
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

    private void choose(String action) {
        if (action.equals("Issue book")) {
            forms.issueBook(staff);
        } else if (action.equals("Process return")) {
            String[] search = forms.ask("Find borrowed book", "Find loan", "ISBN");
            if (search != null) handleLoan(data.loanForReturn(search[0]));
        } else if (action.equals("Register student")) {
            String[] fields = forms.input(action, "Student ID", "Name", "Course", "Year level");
            if (fields == null) return;
            staff.registerStudent(data, fields[0], fields[1], fields[2], fields[3]);
            forms.saved(staff.searchStudent(data, fields[0]));
        }
    }

    // Continue from the last completed step, including a canceled payment.
    private void handleLoan(BorrowRecord loan) {
        String isbn = loan.getBook().getIsbn();
        if (loan.getReturnDate() == null) {
            String condition = forms.condition(loan);
            if (condition != null) saveReturn(isbn, condition);
        } else if (loan.getFee() != null && !loan.getFee().isPaid()) {
            collect(isbn);
        } else {
            service(loan);
        }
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
            forms.message("Payment unconfirmed. Select the fee on the returned loan to retry.");
            return;
        }
        staff.collectDamageFee(data, isbn);
        forms.saved(loan.summary());
    }

    private void service(BorrowRecord loan) {
        String id = loan.getStudent().getStudentId();
        String isbn = loan.getBook().getIsbn();
        String title = id + " - " + loan.getBook().getTitle();
        int minimum = data.getPolicy().getServiceHoursPerDay();
        int choice = forms.serviceChoice(loan);
        if (choice == 0) {
            String[] input = forms.input("Assign hours - " + title, "Required hours (minimum " + minimum + ")");
            if (input == null) return;
            staff.assignServiceHours(data, isbn, LibraryData.number(input[0], "Hours"));
        } else if (choice == 1) {
            String[] input = forms.input("Log hours - " + title, "Service date YYYY-MM-DD",
                    "Hours (" + minimum + " to 24 per day)");
            if (input == null) return;
            staff.logServiceHours(data, isbn, LibraryData.date(input[0]), LibraryData.number(input[1], "Hours"));
        } else {
            return;
        }
        forms.saved(staff.searchStudent(data, id));
    }
}
