import javax.swing.JButton;

// Shows the admin menu.
public class AdminScreen {
    private LibraryData data;
    private Admin staff;
    private Forms forms;

    // Initializes AdminScreen.
    public AdminScreen(LibraryData data, Admin staff) {
        this.data = data;
        this.staff = staff;
        forms = new Forms(data, staff);
        forms.addPage("Dashboard", "Add book");
        forms.addPage("Catalog", "Add book", "Edit title", "Edit book", "Remove book");
        forms.addPage("Librarians", "Add librarian", "List librarians", "Remove librarian");
        forms.addPage("Reports & rules", "Generate report", "Set borrowing rules", "Back up data");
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
        if (action.equals("Generate report")) {
            forms.message(staff.generateReport(data));
        } else if (action.equals("Back up data")) {
            forms.saved("Backup in memory\n" + staff.backupData(data));
        } else if (action.equals("List librarians")) {
            forms.message("Librarians\n" + data.staffList());
        } else if (action.equals("Add librarian")) {
            String[] v = forms.input(action, "Employee ID", "Name", "Username", "Password");
            if (v == null) return;
            staff.addLibrarian(data, v[0], v[1], v[2], v[3]);
            forms.saved(v[1]);
        } else if (action.equals("Remove librarian")) {
            String[] v = forms.input(action, "Employee ID");
            if (v == null) return;
            staff.removeLibrarian(data, v[0]);
            forms.saved(v[0]);
        } else if (action.equals("Set borrowing rules")) {
            String[] v = forms.input("Current rules - " + data.getPolicy(),
                    "Loan days", "Max books", "Minimum hours per day");
            if (v == null) return;
            staff.setBorrowingRules(data, LibraryData.number(v[0], "Loan days"),
                    LibraryData.number(v[1], "Max books"), LibraryData.number(v[2], "Hours"));
            forms.saved(data.getPolicy().toString());
        }
    }
}
