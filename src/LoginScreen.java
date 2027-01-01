import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

// Checks staff credentials and opens the correct menu.
public class LoginScreen {
    private LibraryData data;
    private JFrame window = new JFrame("LibraFlow");
    private JTextField username = new JTextField(16);
    private JPasswordField password = new JPasswordField(16);

    // Places the university name and the staff form side by side.
    public LoginScreen(LibraryData data) {
        this.data = data;
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Forms.forest());
        root.add(brand(), BorderLayout.CENTER);
        root.add(loginForm(), BorderLayout.EAST);
        window.setContentPane(root);
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setResizable(false);
        window.pack();
        window.setLocationRelativeTo(null);
        window.setVisible(true);
        username.requestFocusInWindow();
    }

    // Shows the campus identity on the forest green panel.
    private JPanel brand() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Forms.forest());
        panel.setPreferredSize(new Dimension(555, 585));
        panel.setBorder(new EmptyBorder(44, 46, 56, 32));
        Color gold = new Color(232, 194, 86);
        Box title = Box.createVerticalBox();
        title.add(Forms.label("CARAGA STATE UNIVERSITY", 13, gold));
        title.add(Box.createVerticalStrut(6));
        title.add(Forms.label("LibraFlow", 52, Color.WHITE));
        title.add(Forms.label("Campus Library System", 21, new Color(209, 226, 215)));
        title.add(Box.createVerticalStrut(24));
        JPanel line = new JPanel();
        line.setBackground(gold);
        line.setMaximumSize(new Dimension(52, 3));
        line.setAlignmentX(0);
        title.add(line);
        panel.add(title, BorderLayout.SOUTH);
        return panel;
    }

    // Builds the sign-in panel with the original CSU seal.
    private JPanel loginForm() {
        JPanel sheet = new JPanel(new BorderLayout(0, 30)) {
            // Rounds only the edge next to the campus panel.
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D pen = (Graphics2D) g.create();
                pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                pen.setColor(Color.WHITE);
                pen.fillRoundRect(0, 0, getWidth() + 34, getHeight(), 68, 68);
                pen.dispose();
            }
        };
        sheet.setOpaque(false);
        sheet.setBorder(new EmptyBorder(64, 46, 54, 46));
        sheet.setPreferredSize(new Dimension(435, 585));

        JPanel heading = new JPanel(new BorderLayout(0, 12));
        heading.setOpaque(false);
        ImageIcon seal = new ImageIcon("assets/csu_logo.png");
        if (seal.getIconWidth() > 0) heading.add(new JLabel(seal), BorderLayout.NORTH);
        JLabel title = Forms.label("Staff Login", 25, Forms.forest());
        title.setHorizontalAlignment(JLabel.CENTER);
        heading.add(title, BorderLayout.CENTER);
        heading.add(new JLabel("Sign in as an administrator or librarian.", JLabel.CENTER), BorderLayout.SOUTH);

        JPanel fields = new JPanel(new GridLayout(0, 1, 0, 18));
        fields.setOpaque(false);
        fields.add(Forms.field("Username", username));
        fields.add(Forms.field("Password", password));
        JButton login = Forms.button("Login", true);
        login.addActionListener(e -> signIn());
        window.getRootPane().setDefaultButton(login);
        JPanel controls = new JPanel(new BorderLayout(0, 24));
        controls.setOpaque(false);
        controls.add(fields, BorderLayout.NORTH);
        login.setFont(login.getFont().deriveFont(15f));
        login.setPreferredSize(new Dimension(340, 46));
        controls.add(login, BorderLayout.SOUTH);

        sheet.add(heading, BorderLayout.NORTH);
        sheet.add(controls, BorderLayout.CENTER);
        sheet.add(new JLabel("Students can get help at the library desk.", JLabel.CENTER), BorderLayout.SOUTH);
        return sheet;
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
