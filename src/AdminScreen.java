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
        forms.addPage("Catalog", "Add book");
        forms.addPage("Borrowed books");
        forms.addPage("Librarians", "Add librarian");
        forms.addPage("Reports & rules", "Set borrowing rules", "Back up data");
        for (JButton button : forms.getActions()) {
            button.addActionListener(e -> handle(button.getText()));
        }
        forms.show();
    }

    private void handle(String action) {
        if (action.equals("Add book")) {
            forms.addBook();
        } else if (action.equals("Back up data")) {
            forms.saved("Backup in memory\n" + staff.backupData(data));
        } else if (action.equals("Add librarian")) {
            forms.input(action, fields -> {
                staff.addLibrarian(data, fields[0], fields[1], fields[2], fields[3]);
                forms.saved(fields[1]);
            }, "Employee ID", "Name", "Username", "Password");
        } else if (action.equals("Set borrowing rules")) {
            forms.input("Current rules - " + data.getPolicy(), fields -> {
                staff.setBorrowingRules(data, LibraryData.number(fields[0], "Loan days"),
                        LibraryData.number(fields[1], "Max books"), LibraryData.number(fields[2], "Hours"));
                forms.saved(data.getPolicy().toString());
            }, "Loan days", "Max books", "Minimum hours per day");
        }
        forms.refresh();
    }
}
