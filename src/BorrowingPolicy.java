// Stores the borrowing limits set by the admin.
public final class BorrowingPolicy {
    private int loanDays;
    private int maxBooks;
    private int serviceHoursPerDay;

    // Initializes BorrowingPolicy.
    public BorrowingPolicy(int loanDays, int maxBooks, int serviceHoursPerDay) {
        updatePolicy(loanDays, maxBooks, serviceHoursPerDay);
    }

    // Returns the loan days.
    public int getLoanDays() { return loanDays; }

    // Returns the max books.
    public int getMaxBooks() { return maxBooks; }

    // Returns the service hours per day.
    public int getServiceHoursPerDay() { return serviceHoursPerDay; }

    // Validates all limits before changing the rules.
    public void updatePolicy(int loanDays, int maxBooks, int serviceHoursPerDay) {
        if (loanDays < 1 || maxBooks < 1 || serviceHoursPerDay < 2) {
            throw new IllegalArgumentException("Use positive loan days and book limit, and at least 2 hours per day.");
        }
        this.loanDays = loanDays;
        this.maxBooks = maxBooks;
        this.serviceHoursPerDay = serviceHoursPerDay;
    }

    // Formats the details for display.
    @Override
    public String toString() {
        return loanDays + "-day loan, max " + maxBooks + " books, " + serviceHoursPerDay + " service hrs/day";
    }
}
