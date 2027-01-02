import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.GraphicsEnvironment;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Font;
import java.awt.RenderingHints;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

// Checks staff credentials and opens the correct menu.
public class LoginScreen {
    private final boolean compact = GraphicsEnvironment.getLocalGraphicsEnvironment()
            .getMaximumWindowBounds().height < 610;
    private LibraryData data;
    private JFrame window = new JFrame("LibraFlow");
    private JTextField username = new JTextField(16);
    private JPasswordField password = new JPasswordField(16);
    private String portalRole = "Admin";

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
        Forms.showWindow(window, window.getSize(), window.getSize());
        username.requestFocusInWindow();
    }

    // Shows the campus identity on the forest green panel.
    private JPanel brand() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Forms.forest());
        panel.setPreferredSize(compact ? new Dimension(522, 458) : new Dimension(595, 570));
        panel.setBorder(compact ? new EmptyBorder(24, 32, 52, 12) : new EmptyBorder(44, 56, 80, 24));
        Color gold = new Color(232, 194, 86);
        Box title = Box.createVerticalBox();
        title.add(Forms.label("LIBRAFLOW", 13, gold));
        title.add(Box.createVerticalStrut(6));
        title.add(Forms.label("Library Management System", compact ? 30 : 34, Color.WHITE));
        title.add(Box.createVerticalStrut(6));
        title.add(Forms.plain("Manage the catalog, check books in and out, and keep the", 15, Color.WHITE));
        title.add(Forms.plain("collection up to date.", 15, Color.WHITE));
        title.add(Box.createVerticalStrut(14));
        JPanel line = new JPanel();
        line.setBackground(Color.WHITE);
        line.setMaximumSize(new Dimension(40, 2));
        line.setAlignmentX(0);
        title.add(line);
        panel.add(title, BorderLayout.SOUTH);
        return panel;
    }

    // Builds the sign-in panel with the library logo.
    private JPanel loginForm() {
        JPanel sheet = new JPanel(new BorderLayout(0, compact ? 8 : 20)) {
            // Rounds only the edge next to the brand panel.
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
        sheet.setBorder(compact ? new EmptyBorder(14, 32, 12, 32) : new EmptyBorder(42, 46, 32, 46));
        sheet.setPreferredSize(compact ? new Dimension(390, 458) : new Dimension(420, 570));

        JPanel heading = new JPanel(new BorderLayout(0, 4));
        heading.setOpaque(false);
        ImageIcon seal = new ImageIcon("assets/logo.png");
        if (seal.getIconWidth() > 0) {
            JLabel logo = new JLabel(seal);
            logo.setBorder(new EmptyBorder(0, 0, 6, 0));
            heading.add(logo, BorderLayout.NORTH);
        }
        JLabel title = Forms.label("Admin Login", 23, Color.BLACK);
        title.setHorizontalAlignment(JLabel.CENTER);
        heading.add(title, BorderLayout.CENTER);
        JLabel subtitle = new JLabel("Sign in to manage books and the catalog.", JLabel.CENTER);
        heading.add(subtitle, BorderLayout.SOUTH);

        JPanel fields = new JPanel(new GridLayout(0, 1, 0, compact ? 10 : 17));
        fields.add(Forms.entry("Username", username, "Enter your username", "\uE77B"));
        fields.add(Forms.entry("Password", password, "Enter your password", "\uE72E"));

        JCheckBox show = new JCheckBox("Show password");
        show.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        Forms.styleHover(show);
        char mask = password.getEchoChar();
        show.addActionListener(e -> password.setEchoChar(show.isSelected() ? (char) 0 : mask));
        JButton help = link("Forgot password?");
        help.addActionListener(e -> message("Ask the university librarian for help with your staff account."));
        JPanel options = new JPanel(new BorderLayout());
        options.add(show, BorderLayout.WEST);
        options.add(help, BorderLayout.EAST);

        JButton login = Forms.button("Log in", true);
        login.addActionListener(e -> signIn());
        window.getRootPane().setDefaultButton(login);
        login.setFont(login.getFont().deriveFont(16f));
        login.setPreferredSize(new Dimension(320, 46));
        JPanel controls = new JPanel(new BorderLayout(0, 8));
        controls.add(options, BorderLayout.NORTH);
        controls.add(login, BorderLayout.SOUTH);

        JButton change = link("Librarian login");
        JLabel prompt = new JLabel("Not an admin?");
        change.addActionListener(e -> {
            boolean librarian = change.getText().equals("Librarian login");
            portalRole = librarian ? "Librarian" : "Admin";
            title.setText(librarian ? "Librarian Login" : "Admin Login");
            subtitle.setText(librarian ? "Sign in to manage loans and student records."
                    : "Sign in to manage books and the catalog.");
            prompt.setText(librarian ? "Not a librarian?" : "Not an admin?");
            change.setText(librarian ? "Admin login" : "Librarian login");
            username.setText("");
            password.setText("");
            show.setSelected(false);
            password.setEchoChar(mask);
            username.requestFocusInWindow();
        });
        JPanel footer = new JPanel();
        footer.add(prompt);
        footer.add(change);
        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.add(fields, BorderLayout.NORTH);
        body.add(controls, BorderLayout.SOUTH);
        sheet.add(heading, BorderLayout.NORTH);
        sheet.add(body, BorderLayout.CENTER);
        sheet.add(footer, BorderLayout.SOUTH);
        return sheet;
    }

    private JButton link(String text) {
        JButton link = new JButton(text);
        Forms.styleHover(link);
        link.setFont(new Font("Segoe UI", Font.PLAIN, 13).deriveFont(
                java.util.Collections.singletonMap(java.awt.font.TextAttribute.UNDERLINE,
                        java.awt.font.TextAttribute.UNDERLINE_ON)));
        link.setForeground(Forms.forest());
        link.setContentAreaFilled(false);
        link.setOpaque(true);
        link.setBorder(new EmptyBorder(3, 3, 3, 3));
        link.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        return link;
    }

    private void message(String text) {
        Forms.showDialog(window, "LibraFlow", text, 0, "OK");
    }

    // Checks credentials before opening a staff screen.
    private void signIn() {
        String name = username.getText().trim();
        String secret = new String(password.getPassword());
        password.setText("");
        if (name.isEmpty() || secret.trim().isEmpty()) {
            message("Enter username and password.");
            return;
        }
        User staff;
        try {
            staff = data.authenticate(name, secret, portalRole);
        } catch (IllegalArgumentException error) {
            message(error.getMessage());
            return;
        }
        if (staff == null) {
            message("Incorrect username or password.");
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
