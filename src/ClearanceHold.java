import java.time.LocalDate;
import java.util.ArrayList;

// Tracks service for one overdue loan.
public final class ClearanceHold {
    private String holdId;
    private String status;
    private int requiredHours;
    private int hoursRendered;
    private LocalDate clearedDate;
    private ArrayList<ServiceSession> sessions = new ArrayList<>();

    // Initializes ClearanceHold.
    public ClearanceHold(String holdId) {
        this.holdId = holdId;
        block();
    }

    // Checks whether clearance is blocked.
    public boolean isBlocked() {
        return "Blocked".equals(status);
    }

    public int getRequiredHours() { return requiredHours; }

    public int getHoursRendered() { return hoursRendered; }

    // Marks clearance as blocked.
    public void block() {
        status = "Blocked";
    }

    // Sets the required hours.
    public void setRequiredHours(int requiredHours, BorrowingPolicy policy) {
        if (!sessions.isEmpty()) {
            throw new IllegalArgumentException("Assign hours before the first session.");
        }
        int minimum = policy.getServiceHoursPerDay();
        if (requiredHours < minimum) {
            throw new IllegalArgumentException("Assign at least " + minimum + " hours to cover one service day.");
        }
        this.requiredHours = requiredHours;
    }

    // Checks the daily limit and records verified hours.
    public void addSession(LocalDate date, int hours, BorrowingPolicy policy, Librarian staff) {
        if (requiredHours == 0) {
            throw new IllegalArgumentException("Assign service hours first.");
        }
        int minimum = policy.getServiceHoursPerDay();
        if (hours < minimum || hours > 24) {
            throw new IllegalArgumentException("Log between " + minimum + " and 24 hours per session.");
        }
        for (ServiceSession session : sessions) {
            if (session.getServiceDate().equals(date)) {
                throw new IllegalArgumentException("This hold already has a session on that date.");
            }
        }
        if (hours > Integer.MAX_VALUE - hoursRendered) {
            throw new IllegalArgumentException("Too many hours.");
        }
        String id = holdId + "-S" + (sessions.size() + 1);
        ServiceSession session = new ServiceSession(id, date, hours);
        session.verify(staff.displayInfo());
        sessions.add(session);
        hoursRendered += hours;
    }

    // Checks whether the assigned hours are complete.
    public boolean canUnblock() {
        return requiredHours > 0 && hoursRendered >= requiredHours;
    }

    // Clears the hold and records the date.
    public void unblock() {
        if (!canUnblock()) {
            throw new IllegalArgumentException("Complete the assigned service hours first.");
        }
        status = "Cleared";
        clearedDate = LocalDate.now();
    }

    // Shows assigned hours and the amount already completed.
    public String progress() {
        if (requiredHours == 0) return "Assign hours";
        return hoursRendered + "/" + requiredHours + " hours";
    }

    // Formats the record for review and backup.
    public String summary() {
        String result = holdId + " " + status + " " + hoursRendered + "/" + requiredHours + " hours";
        if (clearedDate != null) {
            result += " on " + clearedDate;
        }
        for (ServiceSession session : sessions) {
            result += "\n  " + session.getSessionId() + " " + session.getServiceDate()
                    + " " + session.getHoursRendered() + " hours verified by " + session.getVerifiedBy();
        }
        return result;
    }
}
