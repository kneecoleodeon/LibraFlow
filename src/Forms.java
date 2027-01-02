import java.awt.*;
import java.awt.event.FocusEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.border.EmptyBorder;

// Shares the library dashboard, navigation and dialogs between staff screens.
public class Forms {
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
    private JButton addBookButton;
    private JFrame window;
    private LibraryData data;
    private JPanel navigation = new JPanel(new GridLayout(0, 1, 0, 4));
    private JPanel content = new JPanel(new BorderLayout(smallScreen ? 14 : 28, 20));
    private ArrayList<JButton> actions = new ArrayList<>();
    private JPanel toolbar;
    private String page;
    private String filter = "All";
    private JTextField search = new JTextField(17);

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
            JLabel glyph = new JLabel(icon(symbol, MUTED));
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
        JButton button = surfaceButton(text);
        button.setForeground(primary ? Color.WHITE : GREEN);
        button.setBackground(primary ? GREEN : MINT);
        button.getModel().addChangeListener(e -> {
            boolean hover = button.getModel().isRollover() || button.getModel().isPressed();
            if (primary) button.setBackground(hover ? FOREST : GREEN);
            else button.setBackground(hover ? new Color(210, 233, 218) : MINT);
        });
        return button;
    }

    private static JButton surfaceButton(String text) {
        return surfaceButton(text, 12, null);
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
        button.setBackground(Color.WHITE);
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
        brand.add(label("CARAGA STATE UNIVERSITY", 11, GOLD), BorderLayout.NORTH);
        brand.add(label("Library", 25, Color.WHITE), BorderLayout.CENTER);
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
        JPanel profile = new JPanel(new BorderLayout(10, 0));
        profile.setOpaque(false);
        profile.setBorder(new EmptyBorder(0, 6, 0, 0));
        profile.add(avatar(staff.getName()), BorderLayout.WEST);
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

    private JLabel avatar(String name) {
        String[] parts = name.trim().split("\s+");
        String initials = parts[0].substring(0, 1);
        if (parts.length > 1) initials += parts[parts.length - 1].substring(0, 1);
        JLabel avatar = new JLabel(initials.toUpperCase(), JLabel.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D pen = (Graphics2D) g.create();
                pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                pen.setColor(MINT);
                pen.fillOval(0, (getHeight() - 36) / 2, 36, 36);
                pen.dispose();
                super.paintComponent(g);
            }
        };
        avatar.setPreferredSize(new Dimension(36, 36));
        avatar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        avatar.setForeground(FOREST);
        return avatar;
    }

    private JButton sidebarButton(String title) {
        boolean logout = title.equals("Log out");
        JButton button = new JButton(title) {
            private boolean keyboardFocus;

            @Override
            protected void processFocusEvent(FocusEvent event) {
                FocusEvent.Cause cause = event.getCause();
                keyboardFocus = event.getID() == FocusEvent.FOCUS_GAINED
                        && (cause == FocusEvent.Cause.TRAVERSAL_FORWARD
                        || cause == FocusEvent.Cause.TRAVERSAL_BACKWARD
                        || cause == FocusEvent.Cause.TRAVERSAL);
                super.processFocusEvent(event);
                repaint();
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D pen = (Graphics2D) g.create();
                pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean hover = getModel().isRollover() || getModel().isPressed();
                if (logout) pen.setColor(hover ? MINT : Color.WHITE);
                else if (isSelected()) pen.setColor(new Color(49, 90, 68));
                else pen.setColor(hover ? new Color(34, 77, 52) : FOREST);
                pen.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                pen.setColor(GOLD);
                if (isSelected()) pen.fillRoundRect(0, 10, 3, getHeight() - 20, 3, 3);
                if (keyboardFocus) {
                    pen.setStroke(new BasicStroke(2));
                    pen.drawRoundRect(2, 2, getWidth() - 5, getHeight() - 5, 14, 14);
                }
                pen.dispose();
                super.paintComponent(g);
            }
        };
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setRolloverEnabled(true);
        button.setHorizontalAlignment(logout ? JButton.CENTER : JButton.LEFT);
        button.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 14));
        button.setForeground(logout ? FOREST : MINT);
        button.setIcon(menuIcon(title));
        button.setIconTextGap(11);
        int padding = smallScreen ? 9 : 12;
        button.setBorder(new EmptyBorder(padding, 13, padding, 9));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    // Draw at the current display scale, with a consistent stroke for every item.
    private Icon menuIcon(String title) {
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
                pen.drawString(symbol, x + 1, y + 17);
                pen.dispose();
            }
        };
    }

    // Registers one page and the actions allowed for this role.
    public void addPage(String title, String... tasks) {
        JPanel tools = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 4));
        tools.setOpaque(false);
        for (String task : tasks) {
            JButton action = button(task, tools.getComponentCount() == 0);
            int padding = title.equals("Borrowed books") ? 10 : 12;
            action.setBorder(new EmptyBorder(10, padding, 10, padding));
            if (task.equals("Issue book")) action.setIcon(icon("\uE710", Color.WHITE));
            if (task.equals("Process return")) action.setIcon(icon("\uE7A7", GREEN));
            actions.add(action);
            if (task.equals("Add book")) addBookButton = action;
            else tools.add(action);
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
        } else if (toolbar.getComponentCount() > 0) {
            top.add(toolbar, BorderLayout.CENTER);
        }
        content.add(top, BorderLayout.NORTH);
        if (page.equals("Dashboard") || page.equals("Catalog") || page.equals("Borrowed books")) {
            JPanel pane = page.equals("Dashboard") ? new JPanel(new BorderLayout(0, 12)) : card();
            if (page.equals("Catalog")) {
                JPanel line = new JPanel(new BorderLayout());
                line.add(entry(null, search, "Search by title, author or ISBN", null), BorderLayout.WEST);
                line.add(filters(), BorderLayout.EAST);
                pane.add(line, BorderLayout.NORTH);
            }
            pane.add(results, BorderLayout.CENTER);
            updateResults();
            content.add(pane, BorderLayout.CENTER);
        } else {
            content.add(records(), BorderLayout.CENTER);
        }
        content.revalidate();
        content.repaint();
    }

    private JPanel heading() {
        JPanel header = new JPanel(new BorderLayout());
        JPanel titles = new JPanel(new BorderLayout(0, 4));
        titles.add(label(page, 25, INK), BorderLayout.NORTH);
        String subtitle = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy"));
        if (page.equals("Catalog")) subtitle = "Add, update and remove books.";
        if (page.equals("Borrowed books")) subtitle = "Track due dates, returns and pending clearance.";
        titles.add(plain(subtitle, 14, MUTED), BorderLayout.SOUTH);
        header.add(titles, BorderLayout.CENTER);
        JPanel tools = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        if (page.equals("Dashboard")) tools.add(entry(null, search, "Search books by title", null));
        if (page.equals("Borrowed books")) tools.add(entry(null, search, "Search student, title or ISBN", "\uE721"));
        if ((page.equals("Dashboard") || page.equals("Catalog")) && addBookButton != null) tools.add(addBookButton);
        header.add(tools, BorderLayout.EAST);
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
        current.add(label("Currently borrowed", 15, INK), BorderLayout.NORTH);
        JPanel list = new JPanel(new GridLayout(0, 1));
        ArrayList<BorrowRecord> loans = data.getLoans();
        for (int i = loans.size() - 1; i >= 0; i--) {
            BorrowRecord loan = loans.get(i);
            if (!loan.isOpen()) continue;
            Student student = loan.getStudent();
            String details = "Borrowed by " + student.getName() + " (" + student.getStudentId() + ")";
            if (!smallScreen) details = loan.getBook().getAuthor() + ". " + details;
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

    // Adds a row of aligned cells to a list of records.
    private void row(JPanel rows, boolean heading, String... values) {
        JPanel line = new JPanel(new GridLayout(1, values.length, 8, 0));
        line.setBackground(heading ? new Color(245, 248, 246) : Color.WHITE);
        line.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, LINE), new EmptyBorder(11, 9, 11, 9)));
        for (String value : values) {
            JLabel cell = label(value, heading ? 11 : 13, heading ? MUTED : INK);
            if (!heading) cell.setFont(cell.getFont().deriveFont(Font.PLAIN));
            if (value.equals("Available")) cell.setForeground(GREEN);
            if (value.equals("Borrowed") || value.equals("Overdue")) cell.setForeground(AMBER);
            cell.setToolTipText(value);
            line.add(cell);
        }
        rows.add(line);
    }

    // Keeps short lists aligned at the top of the table.
    private JScrollPane table(JPanel rows) {
        JPanel body = new JPanel(new BorderLayout());
        body.setBackground(Color.WHITE);
        body.add(rows, BorderLayout.NORTH);
        return scroll(body);
    }

    private JPanel filters() {
        int available = 0;
        ArrayList<Book> books = data.getBooks();
        for (Book book : books) {
            if (book.isAvailable()) available++;
        }
        JPanel tabs = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        tabs.add(filterButton("All", books.size()));
        tabs.add(filterButton("Available", available));
        tabs.add(filterButton("Borrowed", books.size() - available));
        return tabs;
    }

    private JButton filterButton(String name, int count) {
        boolean active = filter.equals(name);
        Color edge = !page.equals("Dashboard") && !active ? LINE : null;
        JButton tab = surfaceButton(name + " (" + count + ")", 38, edge);
        tab.setForeground(active ? INK : MUTED);
        if (page.equals("Dashboard")) {
            tab.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 2, 0, active ? GREEN : Color.WHITE),
                    new EmptyBorder(5, 6, 6, 6)));
        } else {
            if (active) {
                tab.setBackground(GREEN);
                tab.setForeground(Color.WHITE);
            }
            int padding = page.equals("Borrowed books") ? 8 : 10;
            tab.setBorder(new EmptyBorder(padding, 15, padding, 15));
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
        if (page.equals("Borrowed books")) borrowedBooks();
        else catalog();
        results.revalidate();
        results.repaint();
    }

    private void catalog() {
        boolean compact = page.equals("Dashboard");
        if (compact) {
            JPanel header = new JPanel(new BorderLayout());
            header.add(label("Catalog", 18, INK), BorderLayout.WEST);
            header.add(filters(), BorderLayout.EAST);
            results.add(header, BorderLayout.NORTH);
        }
        JPanel rows = new JPanel(new GridLayout(0, 1));
        int[] widths = compact ? new int[]{116, 100, 55, 90, 110} : new int[]{168, 154, 70, 105, 155};
        listRow(rows, widths, true, "TITLE", "AUTHOR", "ISBN", "STATUS", "ACTIONS");
        String term = search.getText().trim();
        ArrayList<Book> books = term.isEmpty() ? data.getBooks() : data.search(term, null);
        for (Book book : books) {
            String status = book.isAvailable() ? "Available" : "Borrowed";
            if (!filter.equals("All") && !filter.equals(status)) continue;
            JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
            actions.add(bookAction(book, "Edit", compact));
            actions.add(bookAction(book, "Remove", compact));
            JLabel state = label(compact ? "\u25cf  " + status : status, 12, book.isAvailable() ? GREEN : AMBER);
            if (!compact) {
                state.setOpaque(true);
                state.setBackground(book.isAvailable() ? MINT : new Color(254, 238, 216));
                state.setBorder(new EmptyBorder(3, 9, 3, 9));
            }
            listRow(rows, widths, false, book.getTitle(), book.getAuthor(), book.getIsbn(), state, actions);
        }
        int shown = rows.getComponentCount() - 1;
        if (shown == 0) rows.add(new JLabel("No matching books."));
        results.add(table(rows), BorderLayout.CENTER);
        if (!compact) {
            JPanel footer = new JPanel(new BorderLayout());
            footer.add(new JLabel("Showing " + shown + " of " + data.getBooks().size() + " books"), BorderLayout.WEST);
            footer.add(new JLabel("A book can be removed once its loan is closed."), BorderLayout.EAST);
            results.add(footer, BorderLayout.SOUTH);
        }
    }

    private JButton bookAction(Book book, String action, boolean compact) {
        boolean remove = action.equals("Remove");
        Color color = remove ? new Color(184, 53, 53) : GREEN;
        boolean enabled = !remove || book.isAvailable();
        Color edge = enabled ? color : LINE;
        JButton button = surfaceButton(action, 10, compact ? null : edge);
        button.setForeground(color);
        button.setEnabled(enabled);
        button.getAccessibleContext().setAccessibleName(action + " " + book.getTitle());
        button.setBorder(compact ? new EmptyBorder(6, 2, 6, 2) : new EmptyBorder(8, 12, 8, 12));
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
        boolean loans = page.equals("Borrowed books");
        int height = page.equals("Dashboard") ? 52 : 46;
        if (loans) height = heading ? 36 : 66;
        GridBagConstraints cell = new GridBagConstraints();
        cell.fill = GridBagConstraints.HORIZONTAL;
        for (int i = 0; i < values.length; i++) {
            JPanel box = new JPanel(new BorderLayout());
            cell.weightx = i < 2 ? 1 : 0;
            box.setPreferredSize(new Dimension(widths[i], height));
            if (loans && heading) box.setBackground(new Color(245, 248, 246));
            if (loans && values[i] instanceof JComponent) {
                box.add((JComponent) values[i], BorderLayout.CENTER);
            } else if (values[i] instanceof JComponent) {
                JPanel centered = new JPanel(new GridBagLayout());
                centered.add((JComponent) values[i]);
                box.add(centered, BorderLayout.WEST);
            } else {
                String text = values[i].toString();
                JLabel value = label(text, heading ? 11 : 13, heading ? MUTED : INK);
                if (!heading && i > 0) value.setFont(value.getFont().deriveFont(Font.PLAIN));
                value.setToolTipText(text);
                value.setBorder(new EmptyBorder(0, loans ? 10 : 2, 0, 7));
                box.add(value, BorderLayout.CENTER);
            }
            line.add(box, cell);
        }
        rows.add(line);
    }

    private JPanel loanCell(String text, String detail, boolean bold) {
        JPanel cell = new JPanel(new GridLayout(2, 1, 0, 2));
        cell.setBorder(new EmptyBorder(12, 10, 12, 6));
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
        JLabel detail = plain(note, 12, MUTED);
        detail.setToolTipText(note);
        cell.add(detail, BorderLayout.CENTER);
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
                    loanCell(student.getName(), student.getStudentId(), true),
                    loanCell(book.getTitle(), "ISBN " + book.getIsbn(), true),
                    loanCell(loan.getBorrowDate().format(date), issued, false),
                    loanCell(loan.getDueDate().format(date), timing, false),
                    loanStatus(loan, status));
        }
        JPanel tabs = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        tabs.add(filterButton("All", onTime + overdue + returned));
        tabs.add(filterButton("On time", onTime));
        tabs.add(filterButton("Overdue", overdue));
        tabs.add(filterButton("Returned", returned));
        JPanel bar = new JPanel(new BorderLayout());
        bar.add(label("Open loans", 17, INK), BorderLayout.WEST);
        bar.add(tabs, BorderLayout.EAST);
        results.add(bar, BorderLayout.NORTH);
        int shown = rows.getComponentCount();
        if (shown == 0) {
            JLabel message = plain(total == 0 ? "No open loans." : "No matching loans.", 14, MUTED);
            message.setHorizontalAlignment(JLabel.CENTER);
            message.setBorder(new EmptyBorder(30, 0, 0, 0));
            rows.add(message);
        }
        JScrollPane loans = table(rows);
        loans.setColumnHeaderView(headings);
        results.add(loans, BorderLayout.CENTER);
        String count = "Showing " + shown + " of " + total + (total == 1 ? " open loan" : " open loans");
        results.add(plain(count, 13, MUTED), BorderLayout.SOUTH);
    }

    // Displays the records for the selected staff task.
    private JPanel records() {
        JPanel panel = card();
        JPanel rows = new JPanel(new GridLayout(0, 1));
        if (page.equals("Students")) {
            int[] widths = {100, 140, 80, 90, 100, 168};
            listRow(rows, widths, true, "STUDENT ID", "NAME", "COURSE", "YEAR LEVEL", "CLEARANCE", "SERVICE");
            for (Student student : data.getStudents()) {
                ArrayList<BorrowRecord> holds = data.activeHolds(student);
                String progress = "";
                for (BorrowRecord loan : holds) {
                    if (!progress.isEmpty()) progress += ", ";
                    progress += loan.serviceProgress();
                }
                JLabel status = holds.isEmpty() ? label("Clear", 13, GREEN) : label("Blocked", 13, AMBER);
                listRow(rows, widths, false, student.getStudentId(), student.getName(), student.getCourse(),
                        student.getYearLevel(), status, holds.isEmpty() ? "\u2014" : progress);
            }
        } else if (page.equals("Librarians")) {
            row(rows, true, "EMPLOYEE ID", "NAME", "USERNAME");
            for (Librarian staff : data.getLibrarians()) {
                row(rows, false, staff.getEmployeeId(), staff.getName(), staff.getUsername());
            }
        } else if (page.equals("Reports & rules")) {
            row(rows, true, "BORROWING POLICY");
            row(rows, false, data.getPolicy().toString());
            row(rows, true, "LIBRARY REPORT");
            for (String detail : data.generateReport().split("\n")) row(rows, false, detail);
        } else {
            loanRows(rows);
        }
        if (rows.getComponentCount() == 1) row(rows, false, "No records to display.");
        panel.add(table(rows), BorderLayout.CENTER);
        return panel;
    }

    private void loanRows(JPanel rows) {
        int[] widths = {100, 140, 190, 108, 135};
        listRow(rows, widths, true, "STUDENT ID", "NAME", "TITLE", "DUE DATE", "SERVICE");
        for (BorrowRecord loan : data.getLoans()) {
            if (loan.hasHold()) {
                listRow(rows, widths, false, loan.getStudent().getStudentId(), loan.getStudent().getName(),
                        loan.getBook().getTitle(), loan.getDueDate().toString(), loan.serviceProgress());
            }
        }
    }

    public BorrowRecord chooseHold(ArrayList<BorrowRecord> holds) {
        if (holds.size() == 1) return holds.get(0);
        JComboBox<String> books = new JComboBox<>();
        books.addItem("Select a book...");
        for (BorrowRecord loan : holds) {
            books.addItem(books.getItemCount() + ". " + loan.getBook().getTitle()
                    + " - due " + loan.getDueDate() + " - " + loan.serviceProgress());
        }
        String title = "Choose a hold for " + holds.get(0).getStudent().getStudentId();
        if (dialog(title, books, 0, "Continue", "Cancel") != 0) return null;
        int choice = books.getSelectedIndex();
        if (choice < 1) throw new IllegalArgumentException("Select a book first.");
        return holds.get(choice - 1);
    }

    // Gives each dialog the same actions and treats closing as cancellation.
    private int dialog(String title, Object body, int defaultChoice, String... options) {
        JOptionPane pane = new JOptionPane(body, JOptionPane.PLAIN_MESSAGE);
        JButton[] buttons = new JButton[options.length];
        for (int i = 0; i < options.length; i++) {
            int choice = i;
            buttons[i] = button(options[i], i == 0);
            buttons[i].addActionListener(e -> pane.setValue(choice));
        }
        pane.setOptions(buttons);
        JDialog dialog = pane.createDialog(window, title);
        dialog.getRootPane().setDefaultButton(buttons[defaultChoice]);
        dialog.setVisible(true);
        dialog.dispose();
        if (pane.getValue() instanceof Integer) return (Integer) pane.getValue();
        return -1;
    }

    // Uses Save for forms that change a record.
    public String[] input(String title, String... labels) {
        return ask(title, "Save", labels);
    }

    // Collects required fields and leaves Cancel available at every step.
    public String[] ask(String title, String action, String... labels) {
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
                return readFields(fields, labels);
            } catch (IllegalArgumentException error) {
                message(error.getMessage());
            }
        }
        return null;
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

    // Shows the loan before the librarian starts the inspection.
    public boolean reviewReturn(BorrowRecord loan) {
        int choice = dialog("Process return", loan.summary(), 0, "Inspect book condition", "Cancel");
        return choice == 0;
    }

    // Asks the librarian to choose the physical condition of the book.
    public String condition(Book book) {
        String[] options = {"Good", "Damaged", "Cancel"};
        String details = book.getIsbn() + " - " + book.getTitle();
        int choice = dialog("Inspect book condition", details, 2, options);
        if (choice == 0 || choice == 1) return options[choice];
        return null;
    }

    // Shows a scrollable result.
    public void message(String text) {
        JTextArea area = new JTextArea(text);
        area.setEditable(false);
        area.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setMargin(new Insets(12, 14, 12, 14));
        area.setRows(Math.min(16, area.getLineCount() + 2));
        area.setColumns(48);
        area.setCaretPosition(0);
        dialog("LibraFlow", scroll(area), 0, "OK");
    }

    // Confirms a successful save.
    public void saved(String result) {
        message("Successful Save\n" + result);
    }

    public void addBook() {
        String[] fields = input("Add book", "ISBN", "Title", "Author");
        if (fields == null) return;
        if (staff instanceof Admin) ((Admin) staff).addBook(data, fields[0], fields[1], fields[2]);
        else ((Librarian) staff).addBook(data, fields[0], fields[1], fields[2]);
        saved(fields[1]);
    }

    private void changeBook(Book book, boolean remove) {
        String isbn = book.getIsbn();
        if (remove) {
            int answer = dialog("Remove book", "Remove " + book.getTitle() + " (" + isbn + ")?", 1, "Remove", "Cancel");
            if (answer != 0) return;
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
