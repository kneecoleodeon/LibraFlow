import java.awt.Component;
import java.awt.Container;
import java.awt.Window;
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
            System.out.println("Catalog display check passed.");
        } finally {
            window.dispose();
        }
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
