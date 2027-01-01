import javax.swing.SwingUtilities;

// Starts LibraFlow.
public class Main {
    // Starts the program.
    public static void main(String[] args) {
        LibraryData data = new LibraryData();
        SwingUtilities.invokeLater(() -> new LoginScreen(data));
    }
}
