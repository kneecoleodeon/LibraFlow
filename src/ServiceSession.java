import java.time.LocalDate;

// Records one day of verified service.
public class ServiceSession {
    private String sessionId;
    private LocalDate serviceDate;
    private int hoursRendered;
    private String verifiedBy;

    // Initializes ServiceSession.
    public ServiceSession(String sessionId, LocalDate serviceDate, int hoursRendered) {
        this.sessionId = sessionId;
        this.serviceDate = serviceDate;
        this.hoursRendered = hoursRendered;
        this.verifiedBy = "";
    }

    // Returns the session id.
    public String getSessionId() { return sessionId; }

    // Returns the service date.
    public LocalDate getServiceDate() { return serviceDate; }

    // Returns the hours rendered.
    public int getHoursRendered() { return hoursRendered; }

    // Returns the verified by.
    public String getVerifiedBy() { return verifiedBy; }

    // Records who verified the service.
    public void verify(String librarianName) {
        this.verifiedBy = librarianName;
    }
}
