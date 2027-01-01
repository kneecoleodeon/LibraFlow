// Tracks a damage charge and its payment.
public final class DamageFee {
    private String feeId;
    private String damageNotes;
    private double amount;
    private String status;

    // Initializes DamageFee.
    public DamageFee(String feeId, String damageNotes, double amount) {
        this.feeId = feeId;
        this.damageNotes = damageNotes;
        this.status = "Unpaid";
        setAmount(amount);
    }

    // Returns the fee id.
    public String getFeeId() { return feeId; }

    // Returns the damage notes.
    public String getDamageNotes() { return damageNotes; }

    // Returns the amount.
    public double getAmount() { return amount; }

    // Returns the status.
    public String getStatus() { return status; }

    // Checks whether payment was received.
    public boolean isPaid() {
        return "Paid".equals(status);
    }

    // Reads the amount typed in the damage form.
    public static double readAmount(String value) {
        LibraryData.require(value, "Damage fee");
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException("Enter a numeric damage amount.");
        }
    }

    // Checks that the amount is positive and in whole centavos.
    public void setAmount(double amount) {
        if (!Double.isFinite(amount) || amount <= 0 || amount != Math.round(amount * 100) / 100.0) {
            throw new IllegalArgumentException("Damage fee must be positive with at most two decimal places.");
        }
        this.amount = amount;
    }

    // Records payment.
    public void markPaid() {
        status = "Paid";
    }
}
