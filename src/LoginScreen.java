import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

// Checks staff credentials and opens the correct menu.
public class LoginScreen {
    private LibraryData data;
    private JFrame window = new JFrame("Campus Library System");
    private JTextField username = new JTextField(16);
    private JPasswordField password = new JPasswordField(16);

    // Initializes LoginScreen.
    public LoginScreen(LibraryData data) {
        this.data = data;
        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("Username"));
        panel.add(username);
        panel.add(new JLabel("Password"));
        panel.add(password);
        JButton login = new JButton("Login");
        login.addActionListener(e -> signIn());
        panel.add(login);
        window.add(panel);
        window.getRootPane().setDefaultButton(login);
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.pack();
        window.setLocationRelativeTo(null);
        window.setVisible(true);
    }

    // Checks credentials before opening a staff screen.
    private void signIn() {
        String name = username.getText().trim();
        String secret = new String(password.getPassword());
        password.setText("");
        if (name.isEmpty() || secret.trim().isEmpty()) {
            JOptionPane.showMessageDialog(window, "Enter username and password.");
            return;
        }
        User staff = data.authenticate(name, secret);
        if (staff == null) {
            JOptionPane.showMessageDialog(window, "Incorrect username or password.");
            return;
        }
        window.dispose();
        if (staff instanceof Admin) {
            new AdminScreen(data, (Admin) staff);
        } else {
            new LibrarianScreen(data, (Librarian) staff);
        }
    }
}
