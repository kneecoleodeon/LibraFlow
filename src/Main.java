import java.awt.Color;
import java.awt.Font;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

// Starts LibraFlow.
public class Main {
    // Starts the program.
    public static void main(String[] args) {
        Font font = new Font("Segoe UI", Font.PLAIN, 13);
        UIManager.put("Label.font", font);
        UIManager.put("Label.foreground", new Color(83, 102, 92));
        UIManager.put("Button.font", font.deriveFont(Font.BOLD));
        UIManager.put("OptionPane.background", Color.WHITE);
        UIManager.put("Panel.background", Color.WHITE);
        LibraryData data = new LibraryData();
        SwingUtilities.invokeLater(() -> new LoginScreen(data));
    }
}
