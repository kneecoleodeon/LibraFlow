// Manages staff, rules, reports and books.
public class Admin extends User {
    private String title;

    // Initializes Admin.
    public Admin(String userId, String name, String username, String password, String title) {
        super(userId, name, username, password);
        this.title = title;
    }

    public String getTitle() { return title; }

    // Identifies the account type.
    @Override
    public String getRole() {
        return "Admin";
    }

    // Shows identifying details.
    @Override
    public String displayInfo() {
        return super.displayInfo() + " - " + title;
    }

    // Adds a book to the catalog.
    public void addBook(LibraryData data, String isbn, String title, String author) {
        data.addBook(isbn, title, author);
    }

    // Edits a catalog entry by ISBN.
    public void updateBook(LibraryData data, String isbn, String title, String author) {
        data.updateBook(isbn, title, author);
    }

    // Removes an available book.
    public void removeBook(LibraryData data, String isbn) {
        data.removeBook(isbn);
    }

    // Registers a librarian account.
    public void addLibrarian(LibraryData data, String id, String name, String username, String password) {
        data.addLibrarian(id, name, username, password);
    }

    // Removes an account by employee ID.
    public void removeLibrarian(LibraryData data, String id) {
        data.removeLibrarian(id);
    }

    // Counts books, students, holds and payments.
    public String generateReport(LibraryData data) {
        return data.generateReport();
    }

    // Builds a text backup in memory.
    public String backupData(LibraryData data) {
        return data.backupData();
    }

    // Changes the shared borrowing policy.
    public void setBorrowingRules(LibraryData data, int loanDays, int maxBooks, int serviceHoursPerDay) {
        data.getPolicy().updatePolicy(this, loanDays, maxBooks, serviceHoursPerDay);
    }
}
