import java.time.LocalDate;

// Checks the library rules with sample transactions.
public class LMSTest {
    private static int passed;

    // Checks an expected test result.
    private static void check(boolean result, String name) {
        if (!result) throw new AssertionError(name);
        passed++;
        System.out.println("PASS " + name);
    }

    // Checks the lookups and validation used by the issue and return forms.
    private static void checkLookups() {
        LibraryData data = new LibraryData();
        Book book = data.availableBook("101");
        check(book.isAvailable() && book.getIsbn().equals("101"), "ISBN lookup leaves book available");
        try {
            data.issueBook((Librarian) data.authenticate("lib", "lib123"), "251-00001", "108", LocalDate.now());
            check(false, "Borrowed book selected");
        } catch (IllegalArgumentException error) {
            check(error.getMessage().equals("Book is not available") && data.getLoans().size() == 1,
                    "Reject duplicate issue without saving another loan");
        }
        try {
            data.availableBook("10");
            check(false, "Partial ISBN selected");
        } catch (IllegalArgumentException error) {
            check(error.getMessage().contains("ISBN"), "Exact ISBN required");
        }
        BorrowRecord loan = data.loanForReturn("108");
        check(loan.isOverdue() && loan.getFee() == null, "Preview leaves return unsaved");
        data.processReturn("108", LocalDate.now(), "Good", "", 0);
        try {
            data.loanForReturn("108");
            check(false, "Returned book inspected again");
        } catch (IllegalArgumentException error) {
            check(loan.hasHold() && error.getMessage().contains("already returned"), "Prevent repeat return");
        }
    }

    // Runs the circulation and account checks.
    public static void main(String[] args) {
        checkLookups();
        checkDailyHours();
        LibraryData data = new LibraryData();
        LocalDate today = LocalDate.now();
        String bob = "251-00001";
        String juan = "261-00001";
        Admin admin = (Admin) data.authenticate("admin", "admin123");
        Librarian lib = (Librarian) data.authenticate("lib", "lib123");
        check(admin.getRole().equals("Admin") && lib.getRole().equals("Librarian"), "Roles");
        check(data.getLoans().get(0).getBorrowTime() == null, "Backdated loan has no invented time");
        check(admin.displayInfo().contains("University Librarian") && lib.displayInfo().contains("E001"), "Staff");
        check(data.authenticate("lib", "wrong") == null && data.authenticate(bob, "123") == null, "Login refused");
        lib.logout();
        check(!lib.login() && lib.login("lib", "lib123"), "Logout and login");
        try {
            data.authenticate("lib", "lib123", "Admin");
            check(false, "Librarian allowed into Admin portal");
        } catch (IllegalArgumentException expected) {
            check(expected.getMessage().toLowerCase().contains("restricted") && !lib.login(),
                    "Librarian blocked from Admin portal");
        }
        try {
            data.authenticate("admin", "admin123", "Librarian");
            check(false, "Admin allowed into Librarian portal");
        } catch (IllegalArgumentException expected) {
            check(expected.getMessage().toLowerCase().contains("restricted") && !admin.login(),
                    "Admin blocked from Librarian portal");
        }
        check(data.authenticate("admin", "admin123", "Admin") == admin
                && data.authenticate("lib", "lib123", "Librarian") == lib, "Matching portal login allowed");

        admin.addLibrarian(data, "E2", "Ana", "ana", "secret");
        check(data.authenticate("ana", "secret") != null && data.staffList().contains("Ana"), "Add staff");
        admin.removeLibrarian(data, "E2");
        check(data.authenticate("ana", "secret") == null, "Remove staff");
        check(admin.generateReport(data).contains("Total books 3\nAvailable 2\nBorrowed 1\nOverdue 1"
                + "\nRegistered students 2\nActive holds 1"), "Opening report");

        lib.registerStudent(data, "S1", "Test", "BSCS", "1");
        lib.updateStudent(data, "S1", "Ana", "BSIT", "2");
        check(lib.searchStudent(data, "S1").contains("BSIT 2"), "Student registration and edit");
        check(data.studentRecord("S1").getRegisteredBy() == lib, "Student retains the registering librarian");
        admin.addBook(data, "200", "Java", "Lee");
        lib.updateBook(data, "200", "Java Basics", null);
        check(lib.searchBook(data, "Basics", "Lee").size() == 1, "Title edit and combined search");
        check(lib.searchBook(data, "lee  BASICS 200").size() == 1
                && lib.searchBook(data, "Lee 108").isEmpty(), "Match all words across author, title and ISBN");
        admin.updateBook(data, "200", "Java Lab", "Diaz");
        check(data.getActivity().size() == 5 && data.getActivity().get(0)[0].equals("Updated Java Lab"),
                "Recent activity shows latest five events in reverse order");
        check(lib.searchBook(data, "Diaz").size() == 1, "Full edit and keyword search");
        lib.removeBook(data, "200");
        lib.addBook(data, "201", "Demo", "Test");
        admin.removeBook(data, "201");
        check(data.findByIsbn("200") == null && data.findByIsbn("201") == null, "Catalog removal");

        admin.setBorrowingRules(data, 5, 1, 3);
        check(data.getPolicy().getSetBy() == admin, "Borrowing rules retain the admin");
        BorrowRecord loan = lib.issueBook(data, bob, "101", today.minusDays(5));
        check(loan.getDueDate().equals(today) && !loan.isOverdue(), "Due today");
        check(lib.checkAvailability(data, "101").equals("Book is not available"), "Unavailable");
        try {
            lib.issueBook(data, bob, "103", today);
            check(false, "Limit ignored");
        } catch (IllegalArgumentException error) {
            check(error.getMessage().contains("limit"), "Book limit");
        }
        lib.processReturn(data, "101", today, "Good", "", 0);
        check(!loan.isOpen() && loan.getBook().isAvailable(), "Normal return");
        check(lib.issueBook(data, bob, "101", today).getBorrowTime() != null, "Record today's checkout time");
        BorrowRecord damaged = lib.processReturn(data, "101", today, "Damaged", "Torn page", 45.50);
        check(!damaged.getFee().isPaid() && damaged.isOpen(), "Pending damage payment");
        lib.collectDamageFee(data, "101");
        check(damaged.getFee().isPaid() && !damaged.isOpen(), "Damage payment closes loan");

        check(lib.trackOverdue(data).contains("108"), "Overdue found");
        check(lib.blockClearance(data, "108").contains("Blocked"), "Hold applied");
        try {
            lib.assignServiceHours(data, "108", 6);
            check(false, "Assigned service before return");
        } catch (IllegalArgumentException error) {
            check(data.openLoan("108").serviceProgress().equals("Return book"), "Return required before service");
        }
        try {
            lib.issueBook(data, juan, "101", today);
            check(false, "Blocked student borrowed");
        } catch (IllegalArgumentException error) {
            check(error.getMessage().contains("blocked"), "Blocked borrowing");
        }
        BorrowRecord late = lib.processReturn(data, "108", today.minusDays(1), "Good", "", 0);
        check(late.isOpen() && !late.isOverdue() && late.getFee() == null, "Held return without fine");
        lib.assignServiceHours(data, "108", 6);
        lib.logServiceHours(data, "108", today.minusDays(1), 3);
        check(!late.getBook().isAvailable() && late.hasHold(), "Partial service");
        try {
            lib.unblockClearance(data, "108");
            check(false, "Cleared too early");
        } catch (IllegalArgumentException error) {
            check(late.hasHold(), "Early unblock refused");
        }
        try {
            lib.logServiceHours(data, "108", today.minusDays(1), 3);
            check(false, "Duplicate day accepted");
        } catch (IllegalArgumentException error) {
            check(late.hasHold(), "Duplicate day refused");
        }
        lib.logServiceHours(data, "108", today, 3);
        check(!late.isOpen() && late.getBook().isAvailable(), "Service releases book");
        check(lib.unblockClearance(data, "108").contains("Cleared"), "Confirm automatic release");
        check(lib.viewLoans(data, juan).contains("Clearance Clear"), "Clearance restored");
        check(lib.issueBook(data, juan, "108", today.minusDays(6)).hasHold(), "New overdue loan");
        BorrowRecord both = lib.processReturn(data, "108", today, "Damaged", "Spine", 10);
        try {
            lib.assignServiceHours(data, "108", 3);
            check(false, "Assigned service before payment");
        } catch (IllegalArgumentException error) {
            check(both.serviceProgress().equals("Collect fee") && !both.getBook().isAvailable(),
                    "Damage fee required before service");
        }
        lib.collectDamageFee(data, "108");
        check(both.isOpen() && both.hasHold(), "Paid damage with hold");
        lib.assignServiceHours(data, "108", 3);
        lib.logServiceHours(data, "108", today, 3);
        check(!both.isOpen(), "New hold has its own service dates");
        String backup = admin.backupData(data);
        check(backup.contains("Registered by Carlo Reyes") && backup.contains("Set by Alice Garcia"),
                "Backup identifies registration and policy staff");
        check(backup.contains("Torn page") && backup.contains("verified by Carlo")
                && backup.contains(String.format("%.2f", 55.50)) && !backup.contains("admin123"), "In-memory backup");
        System.out.println(passed + " checks passed.");
    }

    private static void checkDailyHours() {
        LibraryData data = new LibraryData();
        Admin admin = (Admin) data.authenticate("admin", "admin123");
        Librarian lib = (Librarian) data.authenticate("lib", "lib123");
        BorrowingPolicy policy = data.getPolicy();
        try {
            admin.setBorrowingRules(data, 8, 4, 25);
            throw new AssertionError("Accepted a 25-hour daily minimum");
        } catch (IllegalArgumentException expected) {
            check(policy.getLoanDays() == 7 && policy.getMaxBooks() == 3
                    && policy.getServiceHoursPerDay() == 2, "Invalid daily minimum preserves policy");
        }
        LocalDate today = LocalDate.now();
        BorrowRecord loan = lib.processReturn(data, "108", today, "Good", "", 0);
        try {
            lib.assignServiceHours(data, "108", 1);
            check(false, "Assigned less than one service day");
        } catch (IllegalArgumentException expected) {
            check(loan.serviceProgress().equals("Assign hours"), "Reject a one-hour assignment");
        }
        lib.assignServiceHours(data, "108", 24);
        try {
            lib.logServiceHours(data, "108", today, 25);
            throw new AssertionError("Accepted a 25-hour session");
        } catch (IllegalArgumentException expected) {
            check(loan.hasHold() && loan.serviceProgress().equals("0/24 hours"), "Invalid session preserves hold");
        }
        admin.setBorrowingRules(data, 7, 3, 24);
        try {
            lib.logServiceHours(data, "108", today, 2);
            check(false, "Ignored the current daily minimum");
        } catch (IllegalArgumentException expected) {
            check(loan.serviceProgress().equals("0/24 hours"), "Use the updated minimum without recording a session");
        }
        lib.logServiceHours(data, "108", today, 24);
        check(!loan.isOpen(), "A 24-hour session can complete a hold");
    }
}
