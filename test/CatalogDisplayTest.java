import java.awt.Component;
import java.awt.Container;
import java.awt.Window;
import java.time.LocalDate;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;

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
        desk.addPage("Catalog");
        desk.addPage("Borrowed books");
        desk.addPage("Students");
        desk.addPage("Clearance");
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
            catalog.doClick(0);
            if (dashboard.isSelected() || !catalog.isSelected() || !dashboard.isFocusable()) {
                throw new AssertionError("Only Catalog should be active, with Dashboard still keyboard accessible.");
            }
            findButton(window, "Available (3)").doClick(0);
            if (findLabel(window, "Showing 3 of 4 books") == null) throw new AssertionError("Availability filter");
            findButton(window, "Borrowed books").doClick(0);
            if (findLabel(window, "Juan Dela Cruz") == null) throw new AssertionError("Missing borrower");
            findButton(window, "Clearance").doClick(0);
            if (findLabel(window, "ISBN") != null || findLabel(window, "261-00001") == null) {
                throw new AssertionError("Clearance must show the student ID.");
            }
            Student juan = data.studentRecord("261-00001");
            BorrowRecord loan = data.activeHolds(juan).get(0);
            String isbn = loan.getBook().getIsbn();
            LocalDate today = LocalDate.now();
            staff.processReturn(data, isbn, today.minusDays(1), "Good", "", 0);
            staff.assignServiceHours(data, isbn, 4);
            staff.logServiceHours(data, isbn, today.minusDays(1), 2);
            findButton(window, "Students").doClick(0);
            if (findLabel(window, "Blocked") == null || findLabel(window, "2/4 hours") == null
                    || !staff.searchStudent(data, juan.getStudentId()).contains("2/4 hours")) {
                throw new AssertionError("Students must show the current hold and service progress.");
            }
            findButton(window, "Clearance").doClick(0);
            staff.logServiceHours(data, isbn, today, 2);
            findButton(window, "Students").doClick(0);
            if (findLabel(window, "Blocked") != null || findLabel(window, "2/4 hours") != null
                    || !staff.searchStudent(data, juan.getStudentId()).contains("Clearance Clear")) {
                throw new AssertionError("Students must reflect completed service.");
            }
            System.out.println("Catalog display check passed.");
        } finally {
            window.dispose();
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
