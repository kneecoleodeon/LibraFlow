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

    private void handle(String action) {
        if (action.equals("Add book")) {
            forms.addBook();
        } else if (action.equals("Issue book")) {
            forms.issueBook(staff);
        } else if (action.equals("Process return")) {
            forms.ask("Find borrowed book", "Find loan", fields -> handleLoan(data.loanForReturn(fields[0])), "ISBN");
        } else if (action.equals("Register student")) {
            forms.input(action, fields -> {
                staff.registerStudent(data, fields[0], fields[1], fields[2], fields[3]);
                forms.saved(staff.searchStudent(data, fields[0]));
            }, "Student ID", "Name", "Course", "Year level");
        }
        forms.refresh();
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
        boolean damaged = condition.equals("Damaged");
        String[] labels = damaged
                ? new String[]{"Return date YYYY-MM-DD", "Damage notes", "Amount in PHP"}
                : new String[]{"Return date YYYY-MM-DD"};
        forms.input(title, fields -> {
            LocalDate date = LibraryData.date(fields[0]);
            String notes = damaged ? fields[1] : "";
            double amount = damaged ? DamageFee.readAmount(fields[2]) : 0;
            BorrowRecord loan = staff.processReturn(data, isbn, date, condition, notes, amount);
            forms.saved(loan.summary());
            if (damaged) collect(isbn);
        }, labels);
    }

    // Confirms receipt of the damage fee.
    private void collect(String isbn) {
        BorrowRecord loan = data.openLoan(isbn);
        DamageFee fee = loan.unpaidFee();

        forms.input("Collect PHP " + fee.getAmount(), fields -> {
            if (!fields[0].equalsIgnoreCase("PAID")) {
                throw new IllegalArgumentException("Type PAID to confirm payment or cancel to collect later.");
            }
            staff.collectDamageFee(data, isbn);
            forms.saved(loan.summary());
        }, "Type PAID to confirm");
    }

    private void service(BorrowRecord loan) {
        String id = loan.getStudent().getStudentId();
        String isbn = loan.getBook().getIsbn();
        String title = id + " - " + loan.getBook().getTitle();
        int minimum = data.getPolicy().getServiceHoursPerDay();
        int choice = forms.serviceChoice(loan);
        if (choice == 0) {
            forms.input("Assign hours - " + title, fields -> {
                staff.assignServiceHours(data, isbn, LibraryData.number(fields[0], "Hours"));
                forms.saved(staff.searchStudent(data, id));
            }, "Required hours (minimum " + minimum + ")");
        } else if (choice == 1) {
            forms.input("Log hours - " + title, fields -> {
                staff.logServiceHours(data, isbn, LibraryData.date(fields[0]), LibraryData.number(fields[1], "Hours"));
                forms.saved(staff.searchStudent(data, id));
            }, "Service date YYYY-MM-DD", "Hours (" + minimum + " to 24 per day)");
        }
    }
}
