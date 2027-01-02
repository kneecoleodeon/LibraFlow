import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.border.EmptyBorder;
import javax.swing.text.DefaultCaret;

// Shares the library dashboard, navigation and dialogs between staff screens.
public class Forms {
    private static final int RECORD_WIDTH = 414;
    private static final Color FOREST = new Color(18, 62, 36);
    private static final Color GOLD = new Color(232, 194, 86);
    private static final Color GREEN = new Color(30, 107, 60);
    private static final Color MINT = new Color(231, 244, 236);
    private static final Color INK = new Color(24, 40, 34);
    private static final Color MUTED = new Color(88, 105, 98);
    private static final Color LINE = new Color(225, 232, 228);
    private static final Color AMBER = new Color(186, 106, 28);
    private final boolean smallScreen = isCompactDesktop();
    private final User staff;
    private final JPanel results = new JPanel(new BorderLayout(0, 10));
    private final JPanel tabs = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
    private Consumer<BorrowRecord> loanAction;
    private JFrame window;
    private LibraryData data;
    private JPanel navigation = new JPanel(new GridLayout(0, 1, 0, 4));
    private JPanel content = new JPanel(new BorderLayout(smallScreen ? 14 : 28, 20));
    private ArrayList<JButton> actions = new ArrayList<>();
    private JPanel toolbar;
    private String page;
    private String filter = "All";
    private JTextField search = new JTextField(18);

    private static boolean isCompactDesktop() {
        Rectangle desktop = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        return desktop.width < 1080 || desktop.height < 590;
    }

    // Returns the original CSU background color.
    public static Color forest() {
        return FOREST;
    }

    // Creates a heading in the campus typeface.
    public static JLabel label(String text, int size, Color color) {
        JLabel label = new JLabel();
        label.putClientProperty("html.disable", true);
        label.setText(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, size));
        label.setForeground(color);
        return label;
    }

    static JLabel plain(String text, int size, Color color) {
        JLabel value = label(text, size, color);
        value.setFont(value.getFont().deriveFont(Font.PLAIN));
        return value;
    }

    // Hints are painted separately so a blank field always stays empty.
    static JPanel entry(String name, JTextField input, String hint, String symbol) {
        input.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        input.setBorder(new EmptyBorder(9, 10, 9, 10));
        input.setOpaque(false);
        input.getAccessibleContext().setAccessibleName(hint);
        JPanel box = new JPanel(new BorderLayout()) {
            @Override
            protected void paintChildren(Graphics g) {
                super.paintChildren(g);
                if (input.getDocument().getLength() == 0) {
                    g.setColor(new Color(114, 120, 116));
                    g.setFont(input.getFont());
                    int baseline = input.getBaseline(input.getWidth(), input.getHeight());
                    g.drawString(hint, input.getX() + 11, input.getY() + baseline);
                }
            }
        };
        box.setBorder(BorderFactory.createLineBorder(new Color(192, 197, 194), 1, true));
        box.add(input, BorderLayout.CENTER);
        if (symbol != null) {
            JLabel glyph = new JLabel(symbol.equals("Search") ? menuIcon(symbol) : icon(symbol, MUTED));
            glyph.setForeground(MUTED);
            glyph.setBorder(new EmptyBorder(0, 12, 0, 0));
            box.add(glyph, BorderLayout.WEST);
        }
        if (name == null) return box;
        JPanel group = new JPanel(new BorderLayout(0, 6));
        JLabel caption = label(name, 13, INK);
        caption.setLabelFor(input);
        group.add(caption, BorderLayout.NORTH);
        group.add(box, BorderLayout.CENTER);
        return group;
    }

    // Gives actions a consistent size and a visible hover state.
    public static JButton button(String text, boolean primary) {
        JButton button = surfaceButton(text, 12, null);
        button.setForeground(primary ? Color.WHITE : GREEN);
        styleHover(button, primary ? GREEN : MINT, primary ? FOREST : new Color(210, 233, 218));
        return button;
    }

    static void styleHover(AbstractButton button) {
        styleHover(button, Color.WHITE, MINT);
    }

    // Tab navigation uses the same highlight as the pointer, without changing the border.
    private static void styleHover(AbstractButton button, Color normal, Color hover) {
        button.setFocusPainted(false);
        button.setRolloverEnabled(true);
        button.setBackground(normal);
        class Highlight extends FocusAdapter {
            private boolean tabbed;

            void update() {
                ButtonModel model = button.getModel();
                boolean active = tabbed || model.isRollover() || model.isPressed();
                button.setBackground(button.isEnabled() && active ? hover : normal);
            }

            @Override
            public void focusGained(FocusEvent event) {
                button.scrollRectToVisible(new Rectangle(0, 0, button.getWidth(), button.getHeight()));
                FocusEvent.Cause cause = event.getCause();
                tabbed = cause == FocusEvent.Cause.TRAVERSAL_FORWARD || cause == FocusEvent.Cause.TRAVERSAL_BACKWARD
                        || cause == FocusEvent.Cause.TRAVERSAL;
                update();
            }

            @Override
            public void focusLost(FocusEvent event) {
                tabbed = false;
                update();
            }
        }
        Highlight highlight = new Highlight();
        button.addFocusListener(highlight);
        button.addChangeListener(e -> highlight.update());
    }

    private static JButton surfaceButton(String text, int radius, Color edge) {
        JButton button = new JButton(text) {
            // Paints the soft corners used in the original staff portal.
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D pen = (Graphics2D) g.create();
                pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                pen.setColor(getBackground());
                pen.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
                if (edge != null) {
                    pen.setColor(edge);
                    pen.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, radius, radius);
                }
                pen.dispose();
                super.paintComponent(g);
            }
        };
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(GREEN);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setBorder(new EmptyBorder(10, 15, 10, 15));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    // Pairs a label with a padded text or password field.
    public static JPanel field(String title, JTextField input) {
        input.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        input.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(177, 196, 184)), new EmptyBorder(9, 11, 9, 11)));
        JPanel group = new JPanel(new BorderLayout(0, 6));
        group.setOpaque(false);
        JLabel caption = label(title, 13, INK);
        if (title.equals("Username")) caption.setIcon(icon("\uE77B", GREEN));
        if (title.equals("Password")) caption.setIcon(icon("\uE72E", GREEN));
        caption.setLabelFor(input);
        group.add(caption, BorderLayout.NORTH);
        group.add(input, BorderLayout.CENTER);
        return group;
    }

    // Opens a shared workspace for the signed-in staff member.
    public Forms(LibraryData data, User staff) {
        this.data = data;
        this.staff = staff;
        window = new JFrame("LibraFlow - " + staff.getRole());
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.getContentPane().setBackground(Color.WHITE);
        window.add(sidebar(staff), BorderLayout.WEST);
        content.setBackground(Color.WHITE);
        content.setBorder(smallScreen ? new EmptyBorder(15, 16, 12, 16) : new EmptyBorder(34, 36, 26, 36));
        window.add(content, BorderLayout.CENTER);
        onChange(search, this::updateResults);
    }

    private void onChange(JTextField input, Runnable update) {
        input.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { update.run(); }
            public void removeUpdate(DocumentEvent e) { update.run(); }
            public void changedUpdate(DocumentEvent e) { update.run(); }
        });
    }

    // Keeps the staff account and logout available on every page.
    private JPanel sidebar(User staff) {
        JPanel side = new JPanel(new BorderLayout(0, smallScreen ? 16 : 26)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D pen = (Graphics2D) g.create();
                pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                pen.setColor(FOREST);
                pen.fillRoundRect(-22, 0, getWidth() + 22, getHeight(), 44, 44);
                pen.dispose();
            }
        };
        side.setOpaque(false);
        side.setPreferredSize(new Dimension(smallScreen ? 196 : 216, 0));
        side.setBorder(smallScreen ? new EmptyBorder(15, 9, 12, 9) : new EmptyBorder(32, 14, 28, 14));
        Color pale = new Color(197, 219, 205);
        JPanel brand = new JPanel(new BorderLayout(0, 4));
        brand.setOpaque(false);
        brand.setBorder(new EmptyBorder(0, 12, 0, 0));
        brand.add(label("LIBRAFLOW", 11, GOLD), BorderLayout.NORTH);
        brand.add(label("Management System", smallScreen ? 15 : 17, Color.WHITE), BorderLayout.CENTER);
        side.add(brand, BorderLayout.NORTH);

        JPanel menu = new JPanel(new BorderLayout());
        menu.setOpaque(false);
        navigation.setOpaque(false);
        menu.add(navigation, BorderLayout.NORTH);
        side.add(menu, BorderLayout.CENTER);

        JPanel account = new JPanel(new BorderLayout(0, 14));
        account.setOpaque(false);
        account.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(63, 99, 77)),
                new EmptyBorder(16, 0, 0, 0)));
        JPanel profile = new JPanel(new BorderLayout(6, 0));
        profile.setOpaque(false);
        profile.setBorder(new EmptyBorder(0, 8, 0, 0));
        profile.add(avatar(staff.getName(), 30), BorderLayout.WEST);
        JPanel details = new JPanel(new BorderLayout(0, 2));
        details.setOpaque(false);
        JLabel name = label(staff.getName(), 14, Color.WHITE);
        name.setToolTipText(staff.displayInfo());
        details.add(name, BorderLayout.NORTH);
        String role = staff instanceof Admin ? ((Admin) staff).getTitle() : staff.getRole();
        details.add(plain(role, 12, pale), BorderLayout.SOUTH);
        profile.add(details, BorderLayout.CENTER);
        account.add(profile, BorderLayout.NORTH);
        JButton logout = sidebarButton("Log out");
        logout.addActionListener(e -> {
            staff.logout();
            window.dispose();
            new LoginScreen(data);
        });
        account.add(logout, BorderLayout.SOUTH);
        side.add(account, BorderLayout.SOUTH);
        return side;
    }

    private JLabel avatar(String name, int size) {
        String[] parts = name.trim().split("\\s+");
        String initials = parts[0].substring(0, 1);
        if (parts.length > 1) initials += parts[parts.length - 1].substring(0, 1);
        JLabel avatar = new JLabel(initials.toUpperCase(), JLabel.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D pen = (Graphics2D) g.create();
                pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                pen.setColor(MINT);
                pen.fillOval(0, (getHeight() - size) / 2, size, size);
                pen.dispose();
                super.paintComponent(g);
            }
        };
        avatar.setPreferredSize(new Dimension(size, size));
        avatar.setFont(new Font("Segoe UI", Font.BOLD, size == 30 ? 13 : 16));
        avatar.setForeground(FOREST);
        return avatar;
    }

    private JButton sidebarButton(String title) {
        boolean logout = title.equals("Log out");
        JButton button = new JButton(title) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D pen = (Graphics2D) g.create();
                pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                pen.setColor(isSelected() && FOREST.equals(getBackground())
                        ? new Color(49, 90, 68) : getBackground());
                pen.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                pen.setColor(GOLD);
                if (isSelected()) pen.fillRoundRect(0, 10, 3, getHeight() - 20, 3, 3);
                pen.dispose();
                super.paintComponent(g);
            }
        };
        button.setContentAreaFilled(false);
        if (logout) styleHover(button);
        else styleHover(button, FOREST, new Color(34, 77, 52));
        button.setHorizontalAlignment(logout ? JButton.CENTER : JButton.LEFT);
        button.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 14));
        button.setForeground(logout ? FOREST : MINT);
        button.setIcon(menuIcon(title));
        button.setIconTextGap(11);
        button.setVerticalTextPosition(SwingConstants.CENTER);
        int padding = smallScreen ? 9 : 12;
        button.setBorder(new EmptyBorder(padding, 13, padding, logout ? 13 : 9));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    // Draw at the current display scale, with a consistent stroke for every item.
    private static Icon menuIcon(String title) {
        return new Icon() {
            public int getIconWidth() { return 20; }
            public int getIconHeight() { return 20; }

            public void paintIcon(Component component, Graphics g, int x, int y) {
                Graphics2D pen = (Graphics2D) g.create();
                pen.translate(x, y);
                pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                pen.setColor(component.getForeground());
                pen.setStroke(new BasicStroke(1.55f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                switch (title) {
                    case "Add book":
                    case "Add librarian":
                    case "Register student":
                    case "Issue book":
                        pen.drawLine(3, 10, 17, 10);
                        pen.drawLine(10, 3, 10, 17);
                        break;
                    case "Process return":
                        pen.drawPolyline(new int[]{8, 3, 8}, new int[]{2, 7, 12}, 3);
                        pen.drawPolyline(new int[]{3, 17, 17, 8}, new int[]{7, 7, 16, 16}, 4);
                        break;
                    case "Back up data":
                        pen.drawRoundRect(3, 3, 14, 14, 3, 3);
                        pen.drawRect(7, 3, 6, 5);
                        pen.drawLine(7, 13, 13, 13);
                        break;
                    case "Set borrowing rules":
                        for (int n = 0; n < 3; n++) {
                            int yBar = 4 + n * 6;
                            int knob = n == 1 ? 13 : 7;
                            pen.drawLine(2, yBar, knob - 2, yBar);
                            pen.drawOval(knob - 2, yBar - 2, 4, 4);
                            pen.drawLine(knob + 2, yBar, 18, yBar);
                        }
                        break;
                    case "Edit":
                        pen.drawPolygon(new int[]{3, 4, 14, 17, 7}, new int[]{17, 13, 3, 6, 16}, 5);
                        pen.drawLine(12, 5, 15, 8);
                        break;
                    case "Remove":
                        pen.drawLine(3, 5, 17, 5);
                        pen.drawLine(8, 2, 12, 2);
                        pen.drawPolyline(new int[]{5, 6, 14, 15}, new int[]{5, 17, 17, 5}, 4);
                        pen.drawLine(9, 9, 9, 13);
                        pen.drawLine(11, 9, 11, 13);
                        break;
                    case "Search":
                        pen.drawOval(3, 3, 11, 11);
                        pen.drawLine(13, 13, 18, 18);
                        break;
                    case "Dashboard":
                        for (int left = 2; left <= 11; left += 9) {
                            pen.drawRoundRect(left, 2, 6, 6, 2, 2);
                            pen.drawRoundRect(left, 11, 6, 6, 2, 2);
                        }
                        break;
                    case "Catalog":
                        pen.drawRoundRect(4, 2, 12, 16, 3, 3);
                        pen.drawLine(4, 14, 16, 14);
                        pen.drawLine(7, 6, 13, 6);
                        break;
                    case "Borrowed books":
                        pen.drawPolyline(new int[]{2, 17, 14}, new int[]{6, 6, 3}, 3);
                        pen.drawPolyline(new int[]{18, 3, 6}, new int[]{14, 14, 17}, 3);
                        break;
                    case "Students":
                    case "Librarians":
                        pen.drawOval(4, 3, 6, 6);
                        pen.drawArc(1, 12, 12, 10, 0, 180);
                        pen.drawArc(11, 3, 6, 6, -70, 140);
                        pen.drawArc(10, 12, 9, 10, 0, 78);
                        break;
                    case "Clearance":
                        pen.drawPolygon(new int[]{10, 17, 16, 14, 10, 6, 4, 3},
                                new int[]{2, 5, 12, 15, 18, 15, 12, 5}, 8);
                        pen.drawPolyline(new int[]{7, 9, 13}, new int[]{10, 12, 8}, 3);
                        break;
                    case "Reports & rules":
                        pen.drawRoundRect(2, 2, 16, 16, 4, 4);
                        pen.drawLine(6, 14, 6, 11);
                        pen.drawLine(10, 14, 10, 6);
                        pen.drawLine(14, 14, 14, 9);
                        break;
                    case "Log out":
                        pen.drawPolyline(new int[]{9, 3, 3, 9}, new int[]{3, 3, 17, 17}, 4);
                        pen.drawLine(8, 10, 18, 10);
                        pen.drawPolyline(new int[]{14, 18, 14}, new int[]{6, 10, 14}, 3);
                        break;
                }
                pen.dispose();
            }
        };
    }

    // Draws a small icon without an external font or image file.
    private static Icon icon(String symbol, Color color) {
        Font icons = new Font("Segoe MDL2 Assets", Font.PLAIN, 17);
        if (!icons.canDisplay(symbol.charAt(0))) return null;
        return new Icon() {
            public int getIconWidth() { return 20; }
            public int getIconHeight() { return 20; }

            public void paintIcon(Component component, Graphics g, int x, int y) {
                Graphics2D pen = (Graphics2D) g.create();
                pen.setFont(icons);
                pen.setColor(color);
                FontMetrics metrics = pen.getFontMetrics();
                pen.drawString(symbol, x + (20 - metrics.stringWidth(symbol)) / 2,
                        y + (20 - metrics.getHeight()) / 2 + metrics.getAscent());
                pen.dispose();
            }
        };
    }

    // Registers one page and the actions allowed for this role.
    public void addPage(String title, String... tasks) {
        JPanel tools = new JPanel(new GridLayout(1, 0, 8, 0));
        tools.setOpaque(false);
        for (String task : tasks) {
            JButton action = button(task, tools.getComponentCount() == 0);
            action.setIcon(menuIcon(task));
            action.setIconTextGap(7);
            action.setBorder(new EmptyBorder(10, 12, 10, 12));
            actions.add(action);
            tools.add(action);
        }
        JButton tab = sidebarButton(title);
        tab.addActionListener(e -> {
            search.setText("");
            page = title;
            toolbar = tools;
            filter = "All";
            refresh();
        });
        navigation.add(tab);
    }

    public void setLoanAction(Consumer<BorrowRecord> action) {
        loanAction = action;
    }

    // Lets the role screen connect each button to its existing handler.
    public ArrayList<JButton> getActions() {
        return new ArrayList<>(actions);
    }

    // Starts on the dashboard.
    public void show() {
        JButton home = (JButton) navigation.getComponent(0);
        home.doClick(0);
        window.pack();
        showWindow(window, new Dimension(1180, 735), smallScreen ? new Dimension(950, 495) : new Dimension(1080, 590));
    }

    // Keep all controls reachable when display scaling leaves a small desktop.
    static void showWindow(JFrame window, Dimension preferred, Dimension minimum) {
        Rectangle desktop = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        if (minimum.width > desktop.width || minimum.height > desktop.height) {
            Container body = window.getContentPane();
            Insets frame = window.getInsets();
            body.setPreferredSize(new Dimension(minimum.width - frame.left - frame.right,
                    minimum.height - frame.top - frame.bottom));
            JScrollPane viewport = new JScrollPane(body);
            viewport.getVerticalScrollBar().setUnitIncrement(20);
            viewport.getHorizontalScrollBar().setUnitIncrement(20);
            window.setContentPane(viewport);
        }
        window.setMinimumSize(new Dimension(Math.min(minimum.width, desktop.width), Math.min(minimum.height, desktop.height)));
        window.setSize(Math.min(preferred.width, desktop.width), Math.min(preferred.height, desktop.height));
        window.setLocationRelativeTo(null);
        window.setVisible(true);
    }

    // Updates counts and visible records after a staff action.
    public void refresh() {
        data.trackOverdue();
        for (Component item : navigation.getComponents()) {
            JButton tab = (JButton) item;
            boolean active = tab.getText().equals(page);
            tab.setSelected(active);
            tab.setForeground(active ? Color.WHITE : new Color(212, 229, 218));
        }
        content.removeAll();
        JPanel top = new JPanel(new BorderLayout(0, 16));
        top.setOpaque(false);
        top.add(heading(), BorderLayout.NORTH);
        if (page.equals("Dashboard")) {
            top.add(summary(), BorderLayout.CENTER);
            content.add(activity(), BorderLayout.EAST);
        }
        content.add(top, BorderLayout.NORTH);
        if (page.equals("Reports & rules")) {
            content.add(reports(), BorderLayout.CENTER);
        } else {
            JPanel pane = page.equals("Dashboard") ? new JPanel(new BorderLayout()) : card();
            if (!page.equals("Dashboard")) {
                JPanel bar = new JPanel(new BorderLayout(12, 0));
                bar.add(entry(null, search, searchHint(), "Search"), BorderLayout.WEST);
                bar.add(tabs, BorderLayout.EAST);
                pane.add(bar, BorderLayout.NORTH);
            }
            pane.add(results, BorderLayout.CENTER);
            updateResults();
            content.add(pane, BorderLayout.CENTER);
        }
        content.revalidate();
        content.repaint();
    }

    private String searchHint() {
        switch (page) {
            case "Students": return "Search name or student ID";
            case "Clearance": return "Search student ID, name or book";
            case "Librarians": return "Search name, ID or username";
            case "Borrowed books": return "Search student, title or ISBN";
            default: return "Search title, author or ISBN";
        }
    }

    private JPanel heading() {
        JPanel header = new JPanel(new BorderLayout());
        JPanel titles = new JPanel(new BorderLayout(0, 4));
        titles.add(label(page, 25, INK), BorderLayout.NORTH);
        String subtitle;
        switch (page) {
            case "Catalog": subtitle = "Find books and check availability."; break;
            case "Borrowed books": subtitle = "Track due dates, returns and damage fees."; break;
            case "Students": subtitle = "View loans, clearance and student details."; break;
            case "Clearance": subtitle = "Complete returns, fees and service to clear each hold."; break;
            case "Librarians": subtitle = "Manage library staff accounts."; break;
            case "Reports & rules": subtitle = "Review activity and borrowing limits."; break;
            default: subtitle = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy"));
        }
        titles.add(plain(subtitle, 14, MUTED), BorderLayout.SOUTH);
        header.add(titles, BorderLayout.CENTER);
        JPanel tools = new JPanel(new BorderLayout(10, 0));
        tools.setBorder(new EmptyBorder(6, 0, 6, 0));
        if (page.equals("Dashboard")) tools.add(entry(null, search, searchHint(), "Search"), BorderLayout.WEST);
        if (toolbar.getComponentCount() > 0) tools.add(toolbar, BorderLayout.EAST);
        JPanel aligned = new JPanel(new GridBagLayout());
        aligned.add(tools);
        header.add(aligned, BorderLayout.EAST);
        return header;
    }

    // Groups related information on a white panel.
    private JPanel card() {
        JPanel panel = new JPanel(new BorderLayout(0, 14)) {
            // Draws a white sheet with a thin edge.
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D pen = (Graphics2D) g.create();
                pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                pen.setColor(Color.WHITE);
                pen.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                pen.setColor(LINE);
                pen.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
                pen.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(18, 18, 18, 18));
        return panel;
    }

    // Shows the catalog totals beside the most recent open loans.
    private JPanel summary() {
        ArrayList<Book> books = data.getBooks();
        int total = books.size();
        int available = 0;
        for (Book book : books) {
            if (book.isAvailable()) available++;
        }
        JPanel panel = new JPanel(new BorderLayout(36, 0));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, LINE), new EmptyBorder(6, 0, 26, 0)));
        JPanel rings = new JPanel(new GridLayout(1, 3, 10, 0));
        rings.setPreferredSize(new Dimension(390, 122));
        rings.setOpaque(false);
        rings.add(gauge("Total library books", total, total, FOREST));
        rings.add(gauge("Available books", available, total, GREEN));
        rings.add(gauge("Borrowed books", total - available, total, AMBER));
        panel.add(rings, BorderLayout.WEST);
        JPanel current = new JPanel(new BorderLayout());
        current.setBorder(new EmptyBorder(10, 0, 0, 0));
        current.add(label("Open loans", 15, INK), BorderLayout.NORTH);
        JPanel list = new JPanel(new GridLayout(0, 1));
        ArrayList<BorrowRecord> loans = data.getLoans();
        for (int i = loans.size() - 1; i >= 0; i--) {
            BorrowRecord loan = loans.get(i);
            if (!loan.isOpen()) continue;
            Student student = loan.getStudent();
            String details = student.getName() + "  ·  ";
            if (loan.getReturnDate() != null) details += "Returned, pending closure";
            else {
                details += "Due " + loan.getDueDate().format(DateTimeFormatter.ofPattern("MMM d"));
                if (loan.isOverdue()) details += " (overdue)";
            }
            list.add(detail(loan.getBook().getTitle(), details));
        }
        if (list.getComponentCount() == 0) list.add(new JLabel("No open loans"));
        JScrollPane borrowed = table(list);
        borrowed.setPreferredSize(new Dimension(300, 88));
        current.add(borrowed, BorderLayout.CENTER);
        panel.add(current, BorderLayout.CENTER);
        return panel;
    }

    // Draws the original progress ring behind a readable count.
    private JPanel gauge(String caption, int count, int total, Color color) {
        JPanel ring = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D pen = (Graphics2D) g.create();
                pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int size = Math.min(82, Math.min(getWidth(), getHeight()) - 10);
                int x = (getWidth() - size) / 2;
                int y = (getHeight() - size) / 2;
                pen.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                pen.setColor(LINE);
                pen.drawOval(x, y, size, size);
                pen.setColor(color);
                if (total > 0) pen.drawArc(x, y, size, size, 90, (int) Math.round(-360.0 * count / total));
                pen.dispose();
                super.paintComponent(g);
            }
        };
        JPanel center = new JPanel(new BorderLayout());
        JLabel number = label(String.valueOf(count), 22, INK);
        number.setHorizontalAlignment(JLabel.CENTER);
        center.setOpaque(false);
        number.getAccessibleContext().setAccessibleName(caption + " " + count);
        center.add(number, BorderLayout.CENTER);
        JLabel part = plain(color.equals(FOREST) ? "books" : "of " + total, 11, MUTED);
        part.setHorizontalAlignment(JLabel.CENTER);
        center.add(part, BorderLayout.SOUTH);
        ring.add(center);
        JLabel name = plain(caption, 13, INK);
        name.setHorizontalAlignment(JLabel.CENTER);
        JPanel gauge = new JPanel(new BorderLayout(0, 6));
        gauge.setOpaque(false);
        ring.setOpaque(false);
        gauge.add(ring, BorderLayout.CENTER);
        gauge.add(name, BorderLayout.SOUTH);
        return gauge;
    }

    private JPanel detail(String title, String subtitle) {
        JPanel item = new JPanel(new BorderLayout(0, 2));
        item.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, LINE), new EmptyBorder(9, 0, 9, 0)));
        JLabel event = label(title, 13, INK);
        event.setToolTipText(title);
        JLabel info = plain(subtitle, 13, MUTED);
        info.setToolTipText(subtitle);
        item.add(event, BorderLayout.NORTH);
        item.add(info, BorderLayout.SOUTH);
        item.setPreferredSize(new Dimension(1, 62));
        return item;
    }

    private JPanel activity() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setPreferredSize(new Dimension(smallScreen ? 188 : 253, 0));
        panel.add(label("Recent activity", 18, INK), BorderLayout.NORTH);
        JPanel list = new JPanel(new GridLayout(0, 1));
        for (String[] event : data.getActivity()) {
            list.add(detail(event[0], event[1]));
        }
        panel.add(table(list), BorderLayout.CENTER);
        return panel;
    }

    // Keeps tables and long messages inside the window.
    private JScrollPane scroll(JComponent contents) {
        JScrollPane pane = new JScrollPane(contents);
        pane.getViewport().setBackground(Color.WHITE);
        pane.setBorder(null);
        pane.getVerticalScrollBar().setUnitIncrement(20);
        return pane;
    }

    private void showRows(JPanel headings, JPanel rows, String empty, String footer) {
        if (rows.getComponentCount() == 0) {
            JLabel message = plain(empty, 14, MUTED);
            message.setHorizontalAlignment(JLabel.CENTER);
            message.setBorder(new EmptyBorder(25, 0, 0, 0));
            rows.add(message);
        }
        JScrollPane list = table(rows);
        list.setColumnHeaderView(headings);
        results.add(list, BorderLayout.CENTER);
        if (!footer.isEmpty()) results.add(plain(footer, 13, MUTED), BorderLayout.SOUTH);
    }

    // Keeps short lists aligned at the top of the table.
    private JScrollPane table(JPanel rows) {
        JPanel body = new JPanel(new BorderLayout());
        body.setBackground(Color.WHITE);
        body.add(rows, BorderLayout.NORTH);
        return scroll(body);
    }

    private JButton filterButton(String name, int count) {
        boolean active = filter.equals(name);
        Color edge = !page.equals("Dashboard") && !active ? LINE : null;
        JButton tab = surfaceButton(name + " (" + count + ")", 38, edge);
        if (active && !page.equals("Dashboard")) styleHover(tab, GREEN, FOREST);
        else styleHover(tab);
        tab.setForeground(active ? INK : MUTED);
        if (page.equals("Dashboard")) {
            tab.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 2, 0, active ? GREEN : new Color(0, 0, 0, 0)),
                    new EmptyBorder(5, 6, 6, 6)));
        } else {
            if (active) {
                tab.setForeground(Color.WHITE);
            }
            int padding = smallScreen ? 9 : 14;
            tab.setBorder(new EmptyBorder(11, padding, 11, padding));
        }
        tab.addActionListener(e -> {
            filter = name;
            refresh();
        });
        return tab;
    }

    // Keep the search field in place while its results change.
    private void updateResults() {
        results.removeAll();
        tabs.removeAll();
        if (page.equals("Borrowed books")) borrowedBooks();
        else if (page.equals("Dashboard") || page.equals("Catalog")) catalog();
        else records();
        tabs.revalidate();
        tabs.repaint();
        results.revalidate();
        results.repaint();
    }

    private void catalog() {
        boolean compact = page.equals("Dashboard");
        String term = search.getText().trim();
        ArrayList<Book> books = term.isEmpty() ? data.getBooks() : data.search(term, null);
        int available = 0;
        for (Book book : books) {
            if (book.isAvailable()) available++;
        }
        tabs.add(filterButton("All", books.size()));
        tabs.add(filterButton("Available", available));
        tabs.add(filterButton("Borrowed", books.size() - available));
        if (compact) {
            JPanel header = new JPanel(new BorderLayout());
            header.add(label("Catalog", 18, INK), BorderLayout.WEST);
            header.add(tabs, BorderLayout.EAST);
            results.add(header, BorderLayout.NORTH);
        }
        JPanel rows = new JPanel(new GridLayout(0, 1));
        JPanel headings = new JPanel(new GridLayout(1, 1));
        int[] widths = compact ? new int[]{156, 90, 100, 90} : new int[]{218, 140, 120, 96};
        listRow(headings, widths, true, "BOOK", "ISBN", "STATUS", "ACTIONS");
        for (Book book : books) {
            String status = book.isAvailable() ? "Available" : "Borrowed";
            if (!filter.equals("All") && !filter.equals(status)) continue;
            JPanel actions = new JPanel(new GridLayout(1, 2, 4, 0));
            actions.setBorder(new EmptyBorder(compact ? 12 : 16, 6, compact ? 12 : 16, 6));
            actions.add(bookAction(book, "Edit"));
            actions.add(bookAction(book, "Remove"));
            listRow(rows, widths, false, pair(book.getTitle(), book.getAuthor(), true),
                    book.getIsbn(), badge(status, book.isAvailable()), actions);
        }
        String count = "Showing " + rows.getComponentCount() + " of " + data.getBooks().size() + " books";
        showRows(headings, rows, "No matching books.", compact ? "" : count);
    }

    private JLabel badge(String text, boolean clear) {
        JLabel status = label(text, 12, clear ? GREEN : new Color(141, 75, 6));
        status.setOpaque(true);
        status.setBackground(clear ? MINT : new Color(254, 238, 216));
        status.setBorder(new EmptyBorder(3, 9, 3, 9));
        return status;
    }

    private JButton bookAction(Book book, String action) {
        boolean remove = action.equals("Remove");
        boolean enabled = !remove || book.isAvailable();
        JButton button = surfaceButton("", 10, null);
        button.setIcon(menuIcon(action));
        button.setDisabledIcon(button.getIcon());
        button.setForeground(!enabled ? new Color(172, 182, 176) : remove ? new Color(169, 53, 53) : GREEN);
        button.setEnabled(enabled);
        String name = action + " " + book.getTitle();
        button.getAccessibleContext().setAccessibleName(name);
        button.setToolTipText(enabled ? name : "Close the loan before removing this book.");
        button.setBorder(new EmptyBorder(6, 6, 6, 6));
        styleHover(button);
        button.addActionListener(e -> {
            try {
                changeBook(book, remove);
            } catch (IllegalArgumentException error) {
                message(error.getMessage());
            }
            refresh();
        });
        return button;
    }

    private void listRow(JPanel rows, int[] widths, boolean heading, Object... values) {
        JPanel line = new JPanel(new GridBagLayout());
        line.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, LINE));
        int height = heading ? 36 : (page.equals("Dashboard") ? 56 : 64);
        GridBagConstraints cell = new GridBagConstraints();
        cell.fill = GridBagConstraints.HORIZONTAL;
        for (int i = 0; i < values.length; i++) {
            JPanel box = new JPanel(new BorderLayout());
            cell.weightx = i < 2 ? 1 : 0;
            box.setPreferredSize(new Dimension(widths[i], height));
            if (heading) box.setBackground(new Color(245, 248, 246));
            if (values[i] instanceof JPanel) {
                box.add((JPanel) values[i], BorderLayout.CENTER);
            } else if (values[i] instanceof JComponent) {
                JPanel centered = new JPanel(new GridBagLayout());
                centered.setBorder(new EmptyBorder(0, 10, 0, 0));
                centered.add((JComponent) values[i]);
                box.add(centered, BorderLayout.WEST);
            } else {
                String text = values[i].toString();
                JLabel value = label(text, heading ? 11 : 13, heading ? MUTED : INK);
                if (!heading && i > 0) value.setFont(value.getFont().deriveFont(Font.PLAIN));
                value.setToolTipText(text);
                value.setBorder(new EmptyBorder(0, 10, 0, 7));
                box.add(value, BorderLayout.CENTER);
            }
            line.add(box, cell);
        }
        rows.add(line);
    }

    private JPanel pair(String text, String detail, boolean bold) {
        JPanel cell = new JPanel(new GridLayout(2, 1, 0, 2));
        cell.setBorder(new EmptyBorder(9, 10, 9, 6));
        JLabel title = bold ? label(text, 13, INK) : plain(text, 13, INK);
        title.setToolTipText(text);
        JLabel note = plain(detail, 12, MUTED);
        note.setToolTipText(detail);
        cell.add(title);
        cell.add(note);
        return cell;
    }

    private JPanel loanStatus(BorrowRecord loan, String status) {
        String note = "";
        Color ink = GREEN;
        Color background = MINT;
        if (status.equals("Overdue")) {
            ink = new Color(141, 75, 6);
            background = new Color(254, 238, 216);
            note = "Clearance blocked";
        } else if (status.equals("Returned")) {
            ink = MUTED;
            background = new Color(236, 241, 238);
            DamageFee fee = loan.getFee();
            note = fee != null && !fee.isPaid() ? "Fee due PHP " + String.format("%.2f", fee.getAmount())
                    : loan.serviceProgress();
        }
        JLabel badge = label(status, 12, ink);
        badge.setOpaque(true);
        badge.setBackground(background);
        badge.setBorder(new EmptyBorder(3, 9, 3, 9));
        JPanel cell = new JPanel(new BorderLayout(0, 3));
        cell.setBorder(new EmptyBorder(10, 10, 10, 0));
        JPanel line = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        line.add(badge);
        cell.add(line, BorderLayout.NORTH);
        if (loanAction != null && loan.getFee() != null && !loan.getFee().isPaid()) {
            JButton pay = surfaceButton(String.format("Collect PHP %.2f", loan.getFee().getAmount()), 12, null);
            styleHover(pay);
            pay.setBorder(new EmptyBorder(0, 0, 0, 0));
            pay.setHorizontalAlignment(JButton.LEFT);
            pay.setToolTipText("Collect fee · " + note);
            pay.getAccessibleContext().setAccessibleName("Collect fee for " + loan.getBook().getTitle());
            pay.addActionListener(e -> runLoanAction(loan));
            cell.add(pay, BorderLayout.CENTER);
        } else {
            JLabel detail = plain(note, 12, MUTED);
            detail.setToolTipText(note);
            cell.add(detail, BorderLayout.CENTER);
        }
        return cell;
    }

    private void borrowedBooks() {
        JPanel rows = new JPanel(new GridLayout(0, 1));
        JPanel headings = new JPanel(new GridLayout(1, 1));
        int[] widths = {125, 155, 112, 124, 136};
        listRow(headings, widths, true, "STUDENT", "BOOK", "BORROWED", "DUE DATE", "STATUS");
        String term = search.getText().trim().toLowerCase();
        int total = 0;
        int onTime = 0;
        int overdue = 0;
        int returned = 0;
        LocalDate today = LocalDate.now();
        DateTimeFormatter date = DateTimeFormatter.ofPattern("MMM d, yyyy");
        DateTimeFormatter time = DateTimeFormatter.ofPattern("h:mm a");
        for (BorrowRecord loan : data.getLoans()) {
            if (!loan.isOpen()) continue;
            total++;
            Student student = loan.getStudent();
            Book book = loan.getBook();
            String keywords = student.getName() + " " + student.getStudentId() + " " + book.getTitle() + " " + book.getIsbn();
            if (!keywords.toLowerCase().contains(term)) continue;
            String status;
            String timing;
            long days = ChronoUnit.DAYS.between(today, loan.getDueDate());
            if (loan.getReturnDate() != null) {
                returned++;
                status = "Returned";
                timing = "Back " + loan.getReturnDate().format(date);
            } else if (loan.isOverdue()) {
                overdue++;
                status = "Overdue";
                timing = days == -1 ? "1 day late" : -days + " days late";
            } else {
                onTime++;
                status = "On time";
                if (days == 0) timing = "Due today";
                else if (days == 1) timing = "Due tomorrow";
                else timing = "In " + days + " days";
            }
            if (!filter.equals("All") && !filter.equals(status)) continue;
            String issued = loan.getBorrowTime() == null ? "\u2014" : loan.getBorrowTime().format(time);
            listRow(rows, widths, false,
                    pair(student.getName(), student.getStudentId(), true),
                    pair(book.getTitle(), "ISBN " + book.getIsbn(), true),
                    pair(loan.getBorrowDate().format(date), issued, false),
                    pair(loan.getDueDate().format(date), timing, false),
                    loanStatus(loan, status));
        }
        tabs.add(filterButton("All", onTime + overdue + returned));
        tabs.add(filterButton("On time", onTime));
        tabs.add(filterButton("Overdue", overdue));
        tabs.add(filterButton("Returned", returned));
        int shown = rows.getComponentCount();
        String count = "Showing " + shown + " of " + total + (total == 1 ? " open loan" : " open loans");
        showRows(headings, rows, total == 0 ? "No open loans." : "No matching loans.", count);
    }

    private void records() {
        String term = search.getText().trim().toLowerCase();
        JPanel headings = new JPanel(new GridLayout(1, 1));
        JPanel rows = new JPanel(new GridLayout(0, 1));
        if (page.equals("Students")) {
            int[] widths = {152, 105, 108, 134, 112};
            listRow(headings, widths, true, "STUDENT", "COURSE", "CLEARANCE", "PROGRESS", "RECORD");
            for (Student student : data.getStudents()) {
                if (!student.displayInfo().toLowerCase().contains(term)) continue;
                ArrayList<BorrowRecord> holds = data.activeHolds(student);
                String progress = "";
                for (BorrowRecord loan : holds) {
                    if (!progress.isEmpty()) progress += ", ";
                    progress += loan.serviceProgress();
                }
                JButton view = recordButton("View", student.getStudentId());
                view.addActionListener(e -> viewStudent(student));
                listRow(rows, widths, false, pair(student.getName(), student.getStudentId(), true),
                        pair(student.getCourse(), "Year " + student.getYearLevel(), false),
                        badge(holds.isEmpty() ? "Clear" : "Blocked", holds.isEmpty()),
                        holds.isEmpty() ? "\u2014" : progress, view);
            }
        } else if (page.equals("Librarians")) {
            int[] widths = {168, 140, 150, 105};
            listRow(headings, widths, true, "LIBRARIAN", "EMPLOYEE ID", "USERNAME", "ACCOUNT");
            for (Librarian person : data.getLibrarians()) {
                String keywords = person.displayInfo() + " " + person.getUsername();
                if (!keywords.toLowerCase().contains(term)) continue;
                JButton remove = recordButton("Remove", person.getEmployeeId());
                remove.setForeground(new Color(169, 53, 53));
                remove.addActionListener(e -> removeLibrarian(person));
                listRow(rows, widths, false, person.getName(), person.getEmployeeId(), person.getUsername(), remove);
            }
        } else {
            int[] widths = {130, 156, 106, 127, 132};
            listRow(headings, widths, true, "STUDENT", "BOOK", "DUE DATE", "PROGRESS", "NEXT STEP");
            for (BorrowRecord loan : data.getLoans()) {
                if (!loan.hasHold()) continue;
                Student student = loan.getStudent();
                Book book = loan.getBook();
                String keywords = student.getName() + " " + student.getStudentId() + " " + book.getTitle();
                if (!keywords.toLowerCase().contains(term)) continue;
                String step = "Service hours";
                String progress = loan.serviceProgress();
                if (loan.getReturnDate() == null) {
                    step = "Return book";
                    progress = "Overdue";
                } else if (loan.getFee() != null && !loan.getFee().isPaid()) {
                    step = "Collect fee";
                    progress = String.format("PHP %.2f due", loan.getFee().getAmount());
                } else if (loan.needsHoursAssigned()) {
                    step = "Assign hours";
                    progress = "Unassigned";
                } else if (loan.hasServiceSessions()) {
                    step = "Log hours";
                }
                JButton next = recordButton(step, student.getStudentId() + " " + book.getTitle());
                next.setEnabled(loanAction != null);
                next.addActionListener(e -> runLoanAction(loan));
                listRow(rows, widths, false, pair(student.getName(), student.getStudentId(), true),
                        pair(book.getTitle(), book.getAuthor(), true),
                        loan.getDueDate().format(DateTimeFormatter.ofPattern("MMM d, yyyy")), progress, next);
            }
        }
        int shown = rows.getComponentCount();
        String empty = term.isEmpty() ? "No records to display." : "No matching records.";
        if (page.equals("Clearance") && term.isEmpty()) empty = "No active clearance holds.";
        showRows(headings, rows, empty, shown + (shown == 1 ? " record" : " records"));
    }

    private JButton recordButton(String text, String record) {
        JButton action = surfaceButton(text, 10, LINE);
        styleHover(action);
        action.setBorder(new EmptyBorder(7, 12, 7, 12));
        action.getAccessibleContext().setAccessibleName(text + " " + record);
        return action;
    }

    private JPanel studentPanel(Student student, JPanel content) {
        boolean clear = data.activeHolds(student).isEmpty();
        JPanel profile = new JPanel(new BorderLayout(12, 14));
        profile.setBorder(new EmptyBorder(8, 12, 6, 12));
        JPanel identity = new JPanel(new BorderLayout(12, 0));
        identity.add(avatar(student.getName(), 44), BorderLayout.WEST);
        JPanel name = new JPanel(new BorderLayout(0, 2));
        JLabel heading = label(student.getName(), 20, INK);
        heading.setToolTipText(student.getName());
        name.add(heading, BorderLayout.NORTH);
        String info = student.getStudentId() + "   ·   " + student.getCourse() + "   ·   Year " + student.getYearLevel();
        JLabel number = plain(info, 13, MUTED);
        number.setToolTipText("Student ID  " + info);
        number.getAccessibleContext().setAccessibleName("Student ID " + info);
        name.add(number, BorderLayout.SOUTH);
        identity.add(name, BorderLayout.CENTER);
        identity.add(recordField("Clearance", badge(clear ? "Clear" : "Blocked", clear)), BorderLayout.EAST);
        profile.add(identity, BorderLayout.NORTH);
        profile.add(content, BorderLayout.CENTER);
        profile.setPreferredSize(new Dimension(RECORD_WIDTH + 24, profile.getPreferredSize().height));
        return profile;
    }

    private JPanel studentProfile(Student student) {
        data.trackOverdue();
        JPanel history = new JPanel(new BorderLayout(0, 10));
        history.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, LINE), new EmptyBorder(14, 0, 0, 0)));
        history.add(label("Loan history", 15, INK), BorderLayout.NORTH);
        Box entries = Box.createVerticalBox();
        for (BorrowRecord loan : data.getLoans()) {
            if (loan.getStudent() != student) continue;
            if (entries.getComponentCount() > 0) entries.add(Box.createVerticalStrut(10), 0);
            entries.add(loanEntry(loan), 0);
        }
        if (entries.getComponentCount() == 0) {
            history.add(plain("No loans recorded.", 13, MUTED), BorderLayout.CENTER);
        } else {
            JScrollPane list = scroll(entries);
            list.setPreferredSize(new Dimension(RECORD_WIDTH, Math.min(222, entries.getPreferredSize().height)));
            history.add(list, BorderLayout.CENTER);
        }
        return studentPanel(student, history);
    }

    private JPanel recordField(String caption, JLabel value) {
        JPanel field = new JPanel(new BorderLayout(0, 4));
        field.add(plain(caption, 12, MUTED), BorderLayout.NORTH);
        value.setToolTipText(value.getText());
        field.add(value, value.isOpaque() ? BorderLayout.WEST : BorderLayout.CENTER);
        return field;
    }

    private JPanel loanCard(BorrowRecord loan) {
        JPanel row = card();
        row.setBorder(new EmptyBorder(13, 15, 13, 15));
        JPanel title = new JPanel(new BorderLayout(10, 0));
        JLabel book = label(loan.getBook().getTitle(), 15, FOREST);
        book.setToolTipText(book.getText());
        title.add(book, BorderLayout.CENTER);
        JLabel isbn = plain("ISBN " + loan.getBook().getIsbn(), 12, MUTED);
        isbn.setToolTipText(isbn.getText());
        title.add(isbn, BorderLayout.SOUTH);
        String state = loan.isOpen() ? "Borrowed" : "Closed";
        if (loan.isOverdue()) state = "Overdue";
        else if (loan.isOpen() && loan.getReturnDate() != null) state = "Returned";
        title.add(badge(state, !loan.isOpen() || state.equals("Borrowed")), BorderLayout.EAST);
        row.add(title, BorderLayout.NORTH);
        DateTimeFormatter date = DateTimeFormatter.ofPattern("MMM d, yyyy");
        JPanel facts = new JPanel(new GridLayout(1, 3, 10, 0));
        facts.add(recordField("Borrowed", label(loan.getBorrowDate().format(date), 13, INK)));
        facts.add(recordField("Due date", label(loan.getDueDate().format(date), 13, INK)));
        JLabel issuer = label(loan.getIssuedBy().getName(), 13, INK);
        facts.add(recordField("Issued by", issuer));
        issuer.setToolTipText(loan.getIssuedBy().displayInfo());
        issuer.getAccessibleContext().setAccessibleDescription(issuer.getToolTipText());
        row.add(facts, BorderLayout.CENTER);
        return row;
    }

    private JPanel loanEntry(BorrowRecord loan) {
        JPanel row = loanCard(loan);
        JPanel notes = new JPanel(new BorderLayout(0, 8));
        if (loan.getReturnDate() != null) {
            JTextArea details = new JTextArea();
            ((DefaultCaret) details.getCaret()).setUpdatePolicy(DefaultCaret.NEVER_UPDATE);
            details.setText(loan.historyDetails());
            details.setEditable(false);
            details.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            details.setForeground(MUTED);
            details.setLineWrap(true);
            details.setWrapStyleWord(true);
            details.setSize(RECORD_WIDTH - 30 - UIManager.getInt("ScrollBar.width"), 1);
            notes.add(details, BorderLayout.CENTER);
        }
        if (loan.needsHoursAssigned()) {
            JPanel next = new JPanel(new BorderLayout(10, 0));
            next.setBackground(MINT);
            next.setBorder(new EmptyBorder(6, 10, 6, 10));
            next.add(plain("Next step", 13, FOREST), BorderLayout.WEST);
            next.add(label(loan.serviceProgress(), 13, GREEN), BorderLayout.EAST);
            notes.add(next, loan.getReturnDate() == null ? BorderLayout.CENTER : BorderLayout.SOUTH);
        }
        if (notes.getComponentCount() > 0) row.add(notes, BorderLayout.SOUTH);
        row.setPreferredSize(new Dimension(1, row.getPreferredSize().height));
        return row;
    }

    private void viewStudent(Student student) {
        String id = student.getStudentId();
        Librarian librarian = (Librarian) staff;
        if (dialog("Student record", studentProfile(student), 1, "Edit student", "Close") != 0) return;
        JTextField name = new JTextField(student.getName(), 24);
        JTextField course = new JTextField(student.getCourse(), 24);
        JTextField year = new JTextField(student.getYearLevel(), 24);
        JPanel form = new JPanel(new GridLayout(3, 1, 0, 12));
        form.add(field("Name", name));
        form.add(field("Course", course));
        form.add(field("Year level", year));
        while (dialog("Update student - " + id, form, 0, "Save", "Cancel") == 0) {
            try {
                librarian.updateStudent(data, id, name.getText(), course.getText(), year.getText());
                saved(librarian.searchStudent(data, id));
                refresh();
                return;
            } catch (IllegalArgumentException error) {
                message(error.getMessage());
            }
        }
    }

    private void removeLibrarian(Librarian person) {
        String prompt = "Remove " + person.getName() + " (" + person.getEmployeeId() + ")?";
        if (dialog("Remove librarian", messageBody(prompt), 1, "Remove", "Cancel") != 0) return;
        ((Admin) staff).removeLibrarian(data, person.getEmployeeId());
        saved(person.getName());
        refresh();
    }

    private void runLoanAction(BorrowRecord loan) {
        try {
            loanAction.accept(loan);
        } catch (IllegalArgumentException error) {
            message(error.getMessage());
        }
        refresh();
    }

    public int serviceChoice(BorrowRecord loan) {
        if (loan.needsHoursAssigned()) return 0;
        if (loan.hasServiceSessions()) return 1;
        String details = loan.getStudent().displayInfo() + "\n" + loan.getBook().getTitle()
                + "\n" + loan.serviceProgress() + "\nMinimum " + data.getPolicy().getServiceHoursPerDay() + " hours per day";
        return dialog("Service hours", messageBody(details), 1, "Change hours", "Log hours", "Cancel");
    }

    private JPanel reports() {
        BorrowingPolicy policy = data.getPolicy();
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        JPanel rules = card();
        rules.add(label("Borrowing rules", 17, INK), BorderLayout.NORTH);
        JPanel limits = new JPanel(new GridLayout(1, 3, 12, 0));
        limits.add(pair(policy.getLoanDays() + (policy.getLoanDays() == 1 ? " day" : " days"), "Loan period", true));
        limits.add(pair(policy.getMaxBooks() + (policy.getMaxBooks() == 1 ? " book" : " books"), "Limit per student", true));
        limits.add(pair(policy.getServiceHoursPerDay() + " hours", "Minimum daily service", true));
        limits.setBackground(MINT);
        for (Component limit : limits.getComponents()) limit.setBackground(MINT);
        rules.add(limits, BorderLayout.CENTER);
        panel.add(rules, BorderLayout.NORTH);

        JPanel report = card();
        report.add(label("Library report", 17, INK), BorderLayout.NORTH);
        JPanel rows = new JPanel(new GridLayout(0, 1));
        for (String line : ((Admin) staff).generateReport(data).split("\n")) {
            int split = line.contains(" PHP ") ? line.indexOf(" PHP ") : line.lastIndexOf(' ');
            JPanel row = new JPanel(new BorderLayout());
            row.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, LINE), new EmptyBorder(10, 8, 10, 8)));
            row.add(plain(line.substring(0, split), 14, INK), BorderLayout.WEST);
            row.add(label(line.substring(split + 1), 14, GREEN), BorderLayout.EAST);
            rows.add(row);
        }
        report.add(table(rows), BorderLayout.CENTER);
        panel.add(report, BorderLayout.CENTER);
        return panel;
    }

    // Gives each dialog the same actions and treats closing as cancellation.
    private int dialog(String title, Object body, int defaultChoice, String... options) {
        return showDialog(window, title, body, defaultChoice, options);
    }

    static int showDialog(JFrame owner, String title, Object body, int defaultChoice, String... options) {
        JOptionPane pane = new JOptionPane(body, JOptionPane.PLAIN_MESSAGE);
        JButton[] buttons = new JButton[options.length];
        for (int i = 0; i < options.length; i++) {
            int choice = i;
            buttons[i] = button(options[i], i == 0);
            buttons[i].addActionListener(e -> pane.setValue(choice));
        }
        pane.setOptions(buttons);
        JDialog dialog = pane.createDialog(owner, title);
        dialog.getRootPane().setDefaultButton(buttons[defaultChoice]);
        dialog.setVisible(true);
        dialog.dispose();
        if (pane.getValue() instanceof Integer) return (Integer) pane.getValue();
        return -1;
    }

    // Uses Save for forms that change a record.
    public void input(String title, Consumer<String[]> save, String... labels) {
        ask(title, "Save", save, labels);
    }

    // Keep the same fields for corrections when either form or record validation fails.
    public void ask(String title, String action, Consumer<String[]> submit, String... labels) {
        JPanel form = new JPanel(new GridLayout(0, 1, 0, 12));
        form.setBorder(new EmptyBorder(8, 10, 12, 10));
        JTextField[] fields = new JTextField[labels.length];
        for (int i = 0; i < labels.length; i++) {
            if (labels[i].equals("Password")) {
                fields[i] = new JPasswordField(24);
            } else {
                fields[i] = new JTextField(24);
            }
            if (labels[i].contains("YYYY-MM-DD")) {
                fields[i].setText(LocalDate.now().toString());
            }
            form.add(field(labels[i], fields[i]));
        }
        while (dialog(title, form, 0, action, "Cancel") == 0) {
            try {
                submit.accept(readFields(fields, labels));
                return;
            } catch (IllegalArgumentException error) {
                message(error.getMessage());
            }
        }
    }

    // Reads each value and checks for empty fields.
    private String[] readFields(JTextField[] fields, String[] labels) {
        String[] values = new String[fields.length];
        for (int i = 0; i < fields.length; i++) {
            if (fields[i] instanceof JPasswordField) {
                values[i] = new String(((JPasswordField) fields[i]).getPassword());
            } else {
                values[i] = fields[i].getText().trim();
            }
            LibraryData.require(values[i], labels[i]);
        }
        return values;
    }

    // Preview both records while typing. Only Save creates the loan.
    public void issueBook(Librarian librarian) {
        JTextField isbn = new JTextField(24);
        JTextField studentId = new JTextField(24);
        JTextField date = new JTextField(LocalDate.now().toString(), 24);
        JPanel bookField = field("ISBN", isbn);
        JPanel studentField = field("Student ID", studentId);
        String bookHint = "Enter the exact ISBN to check availability.";
        String studentHint = "Enter the registered student ID.";
        JLabel bookInfo = plain(bookHint, 13, MUTED);
        JLabel studentInfo = plain(studentHint, 13, MUTED);
        bookField.add(bookInfo, BorderLayout.SOUTH);
        studentField.add(studentInfo, BorderLayout.SOUTH);
        onChange(isbn, () -> {
            String code = isbn.getText().trim();
            Book book = data.findByIsbn(code);
            if (book == null) bookInfo.setText(code.isEmpty() ? bookHint : "No matching ISBN.");
            else bookInfo.setText(book.getStatus() + " - " + book.getTitle());
            bookInfo.setForeground(book != null && book.isAvailable() ? GREEN : MUTED);
            bookInfo.setToolTipText(bookInfo.getText());
        });
        onChange(studentId, () -> {
            String id = studentId.getText().trim();
            Student student = data.findStudent(id);
            if (student == null) studentInfo.setText(id.isEmpty() ? studentHint : "No matching student.");
            else studentInfo.setText(student.getName());
            studentInfo.setForeground(student == null ? MUTED : GREEN);
            studentInfo.setToolTipText(studentInfo.getText());
        });

        JPanel form = new JPanel(new BorderLayout(0, 12));
        form.setBorder(new EmptyBorder(8, 10, 12, 10));
        form.add(bookField, BorderLayout.NORTH);
        form.add(studentField, BorderLayout.CENTER);
        form.add(field("Borrow date YYYY-MM-DD", date), BorderLayout.SOUTH);
        // Keep long preview text from widening the dialog after a failed save.
        form.setPreferredSize(form.getPreferredSize());
        while (dialog("Issue book", form, 0, "Save", "Cancel") == 0) {
            try {
                LibraryData.require(isbn.getText(), "ISBN");
                LibraryData.require(studentId.getText(), "Student ID");
                BorrowRecord loan = librarian.issueBook(data, studentId.getText(), isbn.getText(),
                        LibraryData.date(date.getText().trim()));
                saved("Due date " + loan.getDueDate() + "\n" + loan.summary());
                return;
            } catch (IllegalArgumentException error) {
                message(error.getMessage());
            }
        }
    }

    // Review the borrower and inspect the book in the same step.
    public String condition(BorrowRecord loan) {
        JPanel inspection = new JPanel(new BorderLayout(0, 16));
        inspection.add(loanCard(loan), BorderLayout.CENTER);
        JLabel prompt = label("What condition is the book in?", 14, INK);
        prompt.setHorizontalAlignment(JLabel.CENTER);
        inspection.add(prompt, BorderLayout.SOUTH);
        String[] options = {"Good", "Damaged", "Cancel"};
        int choice = dialog("Inspect book condition", studentPanel(loan.getStudent(), inspection), 2, options);
        if (choice == 0 || choice == 1) return options[choice];
        return null;
    }

    // Shows a scrollable result.
    public void message(String text) {
        dialog("LibraFlow", messageBody(text), 0, "OK");
    }

    private JScrollPane messageBody(String text) {
        JTextArea area = new JTextArea(text);
        area.setEditable(false);
        area.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setMargin(new Insets(12, 14, 12, 14));
        area.setRows(Math.min(16, area.getLineCount() + 2));
        area.setColumns(48);
        area.setCaretPosition(0);
        return scroll(area);
    }

    // Confirms a successful save.
    public void saved(String result) {
        message("Successful Save\n" + result);
    }

    public void addBook() {
        input("Add book", fields -> {
            if (staff instanceof Admin) ((Admin) staff).addBook(data, fields[0], fields[1], fields[2]);
            else ((Librarian) staff).addBook(data, fields[0], fields[1], fields[2]);
            saved(fields[1]);
        }, "ISBN", "Title", "Author");
    }

    private void changeBook(Book book, boolean remove) {
        String isbn = book.getIsbn();
        if (remove) {
            String prompt = "Remove " + book.getTitle() + " (" + isbn + ")?";
            if (dialog("Remove book", messageBody(prompt), 1, "Remove", "Cancel") != 0) return;
            if (staff instanceof Admin) ((Admin) staff).removeBook(data, isbn);
            else ((Librarian) staff).removeBook(data, isbn);
        } else {
            JTextField title = new JTextField(book.getTitle(), 24);
            JTextField author = new JTextField(book.getAuthor(), 24);
            JPanel form = new JPanel(new GridLayout(2, 1, 0, 12));
            form.add(field("Title", title));
            form.add(field("Author", author));
            while (true) {
                if (dialog("Edit book - " + isbn, form, 0, "Save", "Cancel") != 0) return;
                if (!title.getText().trim().isEmpty() && !author.getText().trim().isEmpty()) break;
                message("Title and author are required.");
            }
            String writer = author.getText().trim();
            if (writer.equals(book.getAuthor())) writer = null;
            if (staff instanceof Admin) ((Admin) staff).updateBook(data, isbn, title.getText(), writer);
            else ((Librarian) staff).updateBook(data, isbn, title.getText(), writer);
        }
        saved(book.getTitle());
    }
}
