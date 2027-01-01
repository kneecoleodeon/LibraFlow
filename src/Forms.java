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
