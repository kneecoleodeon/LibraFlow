import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Window;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.time.LocalDate;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

// Run on a desktop to check the catalog as it appears to staff.
public class CatalogDisplayTest {
    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(CatalogDisplayTest::checkCatalog);
    }

    private static void checkCatalog() {
        LibraryData data = new LibraryData();
        String title = "<html>Mga Kuwento ni Doña Luz";
        data.addBook("QA-1", title, "A. Reyes");
        Librarian staff = (Librarian) data.authenticate("lib", "lib123");
        Forms desk = new Forms(data, staff);
        desk.addPage("Dashboard", "Add book");
        desk.addPage("Catalog", "Add book");
        desk.addPage("Borrowed books", "Issue book", "Process return");
        desk.addPage("Students", "Register student");
        desk.addPage("Clearance");
        BorrowRecord[] selected = {null};
        desk.setLoanAction(loan -> selected[0] = loan);
        desk.show();
        Window window = SwingUtilities.getWindowAncestor(desk.getActions().get(0));
        try {
            JLabel cell = findLabel(window, title);
            if (cell == null || cell.getClientProperty("html") != null
                    || cell.getFont().canDisplayUpTo(title) != -1) {
                throw new AssertionError("The catalog must display the original title as plain text.");
            }
            JLabel count = findLabel(window, "4");
            if (count == null || !"Segoe UI".equals(count.getFont().getName())
                    || !"Total library books 4".equals(count.getAccessibleContext().getAccessibleName())) {
                throw new AssertionError("The catalog total must be accessible, scalable Segoe UI text.");
            }
            JButton remove = findButton(window, "Remove Clean Code");
            if (remove == null || remove.isEnabled()) throw new AssertionError("A borrowed book can be removed.");
            JButton dashboard = findButton(window, "Dashboard");
            JButton catalog = findButton(window, "Catalog");
            JButton good = Forms.button("Good", true);
            if (good.isFocusPainted() || !good.isFocusable() || dashboard.isFocusPainted() || remove.isFocusPainted()) {
                throw new AssertionError("Buttons must support keyboard focus without the default focus box.");
            }
            Color idle = good.getBackground();
            for (FocusListener l : good.getFocusListeners()) {
                l.focusGained(new FocusEvent(good, FocusEvent.FOCUS_GAINED, false, null, FocusEvent.Cause.TRAVERSAL_FORWARD));
            }
            if (good.getBackground().equals(idle)) {
                throw new AssertionError("Tab focus must apply the button hover highlight.");
            }
            for (FocusListener l : good.getFocusListeners()) {
                l.focusLost(new FocusEvent(good, FocusEvent.FOCUS_LOST));
            }
            if (!good.getBackground().equals(idle)) {
                throw new AssertionError("Losing focus must restore the idle button background.");
            }
            catalog.doClick(0);
            if (dashboard.isSelected() || !catalog.isSelected() || !dashboard.isFocusable()) {
                throw new AssertionError("Only Catalog should be active, with Dashboard still keyboard accessible.");
            }
            findButton(window, "Available (3)").doClick(0);
            if (findLabel(window, "Showing 3 of 4 books") == null) throw new AssertionError("Availability filter");
            LocalDate today = LocalDate.now();
            staff.issueBook(data, "251-00001", "101", today.minusDays(7));
            findButton(window, "Borrowed books").doClick(0);
            if (findLabel(window, "Due today") == null || findLabel(window, "ISBN 108") == null) {
                throw new AssertionError("Missing due date or book identifier");
            }
            findButton(window, "Overdue (1)").doClick(0);
            if (findLabel(window, "Juan Dela Cruz") == null || findLabel(window, "Bob") != null
                    || findLabel(window, "Clearance blocked") == null) {
                throw new AssertionError("Overdue filter must exclude books due today");
            }
            staff.processReturn(data, "101", today, "Damaged", "Torn page", 50);
            desk.refresh();
            findButton(window, "Returned (1)").doClick(0);
            JButton payment = findButton(window, "Collect fee for Noli Me Tangere");
            if (payment == null || !payment.getText().equals(String.format("Collect PHP %.2f", 50.0))) {
                throw new AssertionError("The returned loan must show the unpaid amount.");
            }
            payment.doClick(0);
            if (selected[0] != data.openLoan("101")) {
                throw new AssertionError("Payment must target the selected loan.");
            }
            staff.collectDamageFee(data, "101");
            desk.refresh();
            if (findLabel(window, "No matching loans.") == null) throw new AssertionError("Paid loan still listed");
            findButton(window, "Clearance").doClick(0);
            if (findLabel(window, "ISBN") != null || findLabel(window, "261-00001") == null) {
                throw new AssertionError("Clearance must show the student ID.");
            }
            Student juan = data.studentRecord("261-00001");
            BorrowRecord loan = data.activeHolds(juan).get(0);
            findButton(window, "Students").doClick(0);
            checkStudentRecord(window);
            findButton(window, "Clearance").doClick(0);
            findButton(window, "Return book 261-00001 Clean Code").doClick(0);
            if (selected[0] != loan) throw new AssertionError("Wrong loan selected for return.");
            String isbn = loan.getBook().getIsbn();
            staff.processReturn(data, isbn, today.minusDays(1), "Good", "", 0);
            staff.assignServiceHours(data, isbn, 4);
            staff.logServiceHours(data, isbn, today.minusDays(1), 2);
            findButton(window, "Borrowed books").doClick(0);
            if (findLabel(window, "Returned") == null || findLabel(window, "2/4 hours") == null) {
                throw new AssertionError("Returned loan must show outstanding service");
            }
            findButton(window, "Students").doClick(0);
            if (!loan.historyDetails().contains("2/4 hours") || !loan.historyDetails().contains("Good")) {
                throw new AssertionError("Loan history must keep the inspection and service details.");
            }
            if (findButton(window, "View 261-00001") == null
                    || findLabel(window, "Blocked") == null || findLabel(window, "2/4 hours") == null
                    || !staff.searchStudent(data, juan.getStudentId()).contains("2/4 hours")) {
                throw new AssertionError("Students must show the current hold and service progress.");
            }
            findButton(window, "Clearance").doClick(0);
            if (findButton(window, "Log hours 261-00001 Clean Code") == null) {
                throw new AssertionError("Clearance must offer the next service session.");
            }
            staff.logServiceHours(data, isbn, today, 2);
            findButton(window, "Borrowed books").doClick(0);
            if (findLabel(window, "No open loans.") == null) throw new AssertionError("Cleared loan still listed");
            findButton(window, "Students").doClick(0);
            if (findLabel(window, "Blocked") != null || findLabel(window, "2/4 hours") != null
                    || !staff.searchStudent(data, juan.getStudentId()).contains("Clearance Clear")) {
                throw new AssertionError("Students must reflect completed service.");
            }
            findButton(window, "Catalog").doClick(0);
            checkBookRetry(desk, window, data);
            System.out.println("Catalog display check passed.");
        } finally {
            window.dispose();
        }
    }

    private static void checkStudentRecord(Window window) {
        boolean[] complete = {false};
        SwingUtilities.invokeLater(() -> {
            for (Window dialog : window.getOwnedWindows()) {
                if (!dialog.isShowing()) continue;
                complete[0] = findLabel(dialog, "Blocked") != null && findLabel(dialog, "Clean Code") != null
                        && findLabel(dialog, "Overdue") != null && findLabel(dialog, "Return book") != null
                        && findLabel(dialog, "Carlo Reyes") != null && findLabel(dialog, "Due date") != null;
                dialog.dispose();
            }
        });
        findButton(window, "View 261-00001").doClick(0);
        if (!complete[0]) throw new AssertionError("Student record is missing overdue loan details.");
    }

    // Correct only the duplicate ISBN. Title and author must survive the failed Save.
    private static void checkBookRetry(Forms desk, Window window, LibraryData data) {
        int[] attempts = {0};
        Timer driver = new Timer(50, event -> {
            for (Window dialog : window.getOwnedWindows()) {
                if (!dialog.isShowing()) continue;
                JButton ok = findButton(dialog, "OK");
                if (ok != null) {
                    ok.doClick(0);
                } else if (++attempts[0] > 2) {
                    findButton(dialog, "Cancel").doClick(0);
                } else {
                    if (attempts[0] == 1) {
                        ((JTextField) findLabel(dialog, "Title").getLabelFor()).setText("Test title");
                        ((JTextField) findLabel(dialog, "Author").getLabelFor()).setText("Test author");
                    }
                    JTextField isbn = (JTextField) findLabel(dialog, "ISBN").getLabelFor();
                    isbn.setText(attempts[0] == 1 ? "101" : "QA-2");
                    findButton(dialog, "Save").doClick(0);
                }
            }
        });
        driver.start();
        try {
            desk.addBook();
        } finally {
            driver.stop();
        }
        Book added = data.findByIsbn("QA-2");
        if (attempts[0] != 2 || added == null || !added.getTitle().equals("Test title")
                || !added.getAuthor().equals("Test author") || data.getBooks().size() != 5) {
            throw new AssertionError("Retry must keep the entries and create exactly one book.");
        }
    }

    private static JButton findButton(Container panel, String name) {
        for (Component child : panel.getComponents()) {
            if (child instanceof JButton && name.equals(child.getAccessibleContext().getAccessibleName())) {
                return (JButton) child;
            }
            if (child instanceof Container) {
                JButton button = findButton((Container) child, name);
                if (button != null) return button;
            }
        }
        return null;
    }

    private static JLabel findLabel(Container panel, String text) {
        for (Component child : panel.getComponents()) {
            if (child instanceof JLabel && text.equals(((JLabel) child).getText())) return (JLabel) child;
            if (child instanceof Container) {
                JLabel label = findLabel((Container) child, text);
                if (label != null) return label;
            }
        }
        return null;
    }
}
