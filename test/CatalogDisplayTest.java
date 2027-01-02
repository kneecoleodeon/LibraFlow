import java.awt.Component;
import java.awt.Container;
import java.awt.Window;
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
        Forms desk = new Forms(data, data.authenticate("lib", "lib123"));
        desk.addPage("Dashboard", "Add book");
        desk.addPage("Catalog");
        desk.addPage("Borrowed books");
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
