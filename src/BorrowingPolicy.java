// Stores the borrowing limits set by the admin.
public final class BorrowingPolicy {
    private int loanDays;
    private int maxBooks;
    private int serviceHoursPerDay;
    private Admin setBy;

    // Initializes BorrowingPolicy.
    public BorrowingPolicy(Admin admin, int loanDays, int maxBooks, int serviceHoursPerDay) {
        updatePolicy(admin, loanDays, maxBooks, serviceHoursPerDay);
    }

    // Returns the loan days.
    public int getLoanDays() { return loanDays; }

    // Returns the max books.
    public int getMaxBooks() { return maxBooks; }

    // Returns the service hours per day.
    public int getServiceHoursPerDay() { return serviceHoursPerDay; }

    public Admin getSetBy() { return setBy; }

    // Validates all limits before changing the rules.
    public void updatePolicy(Admin admin, int loanDays, int maxBooks, int serviceHoursPerDay) {
        if (admin == null) throw new IllegalArgumentException("An admin must set the borrowing rules.");
        if (loanDays < 1 || maxBooks < 1 || serviceHoursPerDay < 2 || serviceHoursPerDay > 24) {
            throw new IllegalArgumentException("Use positive loan days and book limit, and 2 to 24 hours per day.");
        }
        this.setBy = admin;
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
