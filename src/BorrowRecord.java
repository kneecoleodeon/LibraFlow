import java.time.LocalDate;
import java.time.LocalTime;

// Links a student, a book and the issuing librarian.
public class BorrowRecord {
    private Student student;
    private Book book;
    private Librarian issuedBy;
    private LocalDate borrowDate;
    private LocalTime borrowTime;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private String status = "Borrowed";
    private String bookCondition;
    private ClearanceHold hold;
    private DamageFee fee;

    // Initializes BorrowRecord.
    public BorrowRecord(Student student, Book book, Librarian issuedBy, LocalDate borrowDate, LocalDate dueDate) {
        this.student = student;
        this.book = book;
        this.issuedBy = issuedBy;
        this.borrowDate = borrowDate;
        // Backdated loans have no recorded checkout time.
        if (borrowDate.equals(LocalDate.now())) borrowTime = LocalTime.now();
        this.dueDate = dueDate;
        book.setAvailable(false);
    }

    // Returns the student.
    public Student getStudent() { return student; }

    // Returns the book.
    public Book getBook() { return book; }

    // Returns the issue date for the dashboard.
    public LocalDate getBorrowDate() { return borrowDate; }

    public LocalTime getBorrowTime() { return borrowTime; }

    // Returns the physical return date, if any.
    public LocalDate getReturnDate() { return returnDate; }

    // Shows the next step for a blocked loan.
    public String serviceProgress() {
        if (!hasHold()) return "Clear";
        if (returnDate == null) return "Return book";
        if (fee != null && !fee.isPaid()) return "Collect fee";
        return hold.progress();
    }

    // Returns the due date.
    public LocalDate getDueDate() { return dueDate; }

    // Returns the fee.
    public DamageFee getFee() { return fee; }

    // Checks whether this loan still reserves the book.
    public boolean isOpen() {
        return !"Closed".equals(status);
    }

    // Checks for an unreturned book past its due date.
    public boolean isOverdue() {
        return returnDate == null && LocalDate.now().isAfter(dueDate);
    }

    // Checks this loan for an active hold.
    public boolean hasHold() {
        return hold != null && hold.isBlocked();
    }

    public boolean needsHoursAssigned() {
        return hasHold() && hold.getRequiredHours() == 0;
    }

    public boolean hasServiceSessions() {
        return hold != null && hold.getHoursRendered() > 0;
    }

    // Applies the overdue clearance rule.
    public void blockClearance(String id) {
        if (isOverdue() && hold == null) {
            hold = new ClearanceHold(id);
        }
    }

    // A returned book may still have an open loan for payment or service.
    public void checkNotReturned() {
        if (returnDate != null) {
            throw new IllegalArgumentException("Book already returned.");
        }
    }

    // Records the inspection and any damage charge.
    public void markReturned(LocalDate date, String condition, String notes, double amount, String feeId) {
        checkNotReturned();
        if (date == null || date.isBefore(borrowDate) || date.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Return date must be between borrowing and today.");
        }
        if (hasHold() && !date.isAfter(dueDate)) {
            throw new IllegalArgumentException("For this overdue loan, enter a return date after " + dueDate);
        }
        if ("Damaged".equalsIgnoreCase(condition)) {
            LibraryData.require(notes, "Damage notes");
            fee = new DamageFee(feeId, notes, amount);
        } else if (!"Good".equalsIgnoreCase(condition)) {
            throw new IllegalArgumentException("Enter Good or Damaged.");
        }
        bookCondition = condition;
        returnDate = date;
        status = "Returned";
        closeIfReady();
    }

    // Finds the outstanding damage charge.
    public DamageFee unpaidFee() {
        if (fee == null || fee.isPaid()) {
            throw new IllegalArgumentException("No unpaid damage fee.");
        }
        return fee;
    }

    // Records payment for the damaged book.
    public void collectDamageFee() {
        unpaidFee().markPaid();
        closeIfReady();
    }

    // Releases the returned book after payment and clearance.
    private void closeIfReady() {
        if (returnDate != null && !hasHold() && (fee == null || fee.isPaid())) {
            status = "Closed";
            book.setAvailable(true);
        }
    }

    // Checks that service can begin.
    private void checkService() {
        if (!hasHold()) {
            throw new IllegalArgumentException("No active clearance hold.");
        }
        if (returnDate == null) {
            throw new IllegalArgumentException("Return the book first.");
        }
        if (fee != null && !fee.isPaid()) {
            throw new IllegalArgumentException("Collect the damage fee first.");
        }
    }

    // Sets the hours required for this hold.
    public void assignServiceHours(int hours, BorrowingPolicy policy) {
        checkService();
        hold.setRequiredHours(hours, policy);
    }

    // Records a verified session and checks clearance.
    public void logServiceHours(LocalDate date, int hours, BorrowingPolicy policy, Librarian staff) {
        checkService();
        if (date == null || date.isBefore(returnDate) || date.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Service date must be between return and today.");
        }
        hold.addSession(date, hours, policy, staff);
        if (hold.canUnblock()) {
            unblockClearance();
        }
    }

    // Checks and clears the hold for this loan.
    public void unblockClearance() {
        checkService();
        hold.unblock();
        closeIfReady();
    }

    // The student and title already appear above the loan in the student record.
    public String historyDetails() {
        String text = "ISBN " + book.getIsbn() + "   ·   Borrowed " + borrowDate + "   ·   Due " + dueDate
                + "\nIssued by " + issuedBy.displayInfo();
        if (returnDate != null) text += "\nReturned " + returnDate + "   ·   " + bookCondition;
        if (fee != null) {
            text += "\nDamage fee " + fee.getFeeId() + "   ·   " + String.format("PHP %.2f", fee.getAmount())
                    + " (" + fee.getStatus() + ")   ·   " + fee.getDamageNotes();
        }
        if (needsHoursAssigned()) text += "\nNext step   ·   " + serviceProgress();
        else if (hold != null) text += "\nService   ·   " + hold.summary();
        return text;
    }

    // Formats the record for review and backup.
    public String summary() {
        String result = student.displayInfo() + " | " + book.getIsbn() + " " + book.getTitle()
                + "\nIssued by " + issuedBy.displayInfo() + " on " + borrowDate + " due " + dueDate
                + " | " + status;
        if (returnDate != null) {
            result += " " + returnDate + " " + bookCondition;
        }
        if (fee != null) {
            result += "\n" + fee.getFeeId() + " " + fee.getDamageNotes()
                    + " PHP " + fee.getAmount() + " " + fee.getStatus();
        }
        if (hold != null) {
            result += "\n" + hold.summary();
        }
        return result;
    }
}
