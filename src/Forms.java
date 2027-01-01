import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

// Shares the library dashboard, navigation and dialogs between staff screens.
public class Forms {
    private static final Color FOREST = new Color(18, 62, 36);
    private static final Color GREEN = new Color(30, 107, 60);
    private static final Color MINT = new Color(231, 244, 236);
    private static final Color INK = new Color(24, 40, 34);
    private static final Color MUTED = new Color(88, 105, 98);
    private static final Color LINE = new Color(225, 232, 228);
    private static final Color AMBER = new Color(186, 106, 28);
    private JFrame window;
    private LibraryData data;
    private JPanel navigation = new JPanel(new GridLayout(0, 1, 0, 5));
    private JPanel content = new JPanel(new BorderLayout(16, 18));
    private ArrayList<JButton> actions = new ArrayList<>();
    private JPanel toolbar;
    private String page;
    private String filter = "All";
    private JTextField search = new JTextField(17);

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

    // Gives actions a consistent size and a visible hover state.
    public static JButton button(String text, boolean primary) {
        JButton button = new JButton(text) {
            // Paints the soft corners used in the original staff portal.
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D pen = (Graphics2D) g.create();
                pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                pen.setColor(getBackground());
                pen.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                pen.dispose();
                super.paintComponent(g);
            }
        };
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(primary ? Color.WHITE : GREEN);
        button.setBackground(primary ? GREEN : MINT);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setBorder(new EmptyBorder(10, 15, 10, 15));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.getModel().addChangeListener(e -> {
            boolean hover = button.getModel().isRollover() || button.getModel().isPressed();
            if (primary) button.setBackground(hover ? FOREST : GREEN);
            else button.setBackground(hover ? new Color(210, 233, 218) : MINT);
        });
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
        window = new JFrame("LibraFlow - " + staff.getRole());
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.add(sidebar(staff), BorderLayout.WEST);
        content.setBackground(new Color(247, 248, 249));
        content.setBorder(new EmptyBorder(24, 26, 24, 26));
        window.add(content, BorderLayout.CENTER);
        search.addActionListener(e -> refresh());
    }

    // Keeps the staff account and logout available on every page.
    private JPanel sidebar(User staff) {
        JPanel side = new JPanel(new BorderLayout(0, 32));
        side.setPreferredSize(new Dimension(220, 0));
        side.setBorder(new EmptyBorder(26, 16, 20, 16));
        side.setBackground(FOREST);
        Color pale = new Color(197, 219, 205);
        Box brand = Box.createVerticalBox();
        brand.add(label("CARAGA STATE UNIVERSITY", 11, new Color(223, 184, 72)));
        brand.add(label("LibraFlow", 26, Color.WHITE));
        side.add(brand, BorderLayout.NORTH);

        JPanel menu = new JPanel(new BorderLayout());
        menu.setOpaque(false);
        navigation.setOpaque(false);
        menu.add(navigation, BorderLayout.NORTH);
        side.add(menu, BorderLayout.CENTER);

        JPanel account = new JPanel(new BorderLayout(0, 5));
        account.setOpaque(false);
        JLabel name = label(staff.getName(), 15, Color.WHITE);
        name.setToolTipText(staff.displayInfo());
        account.add(name, BorderLayout.NORTH);
        account.add(label(staff.getRole(), 12, pale), BorderLayout.CENTER);
        JButton logout = button("Logout", false);
        logout.addActionListener(e -> {
            staff.logout();
            window.dispose();
            new LoginScreen(data);
        });
        account.add(logout, BorderLayout.SOUTH);
        side.add(account, BorderLayout.SOUTH);
        return side;
    }

    // Uses the built-in Windows symbols when available.
    private Icon menuIcon(String title) {
        String symbol = "\uE80F";
        if (title.equals("Catalog")) symbol = "\uE82D";
        if (title.equals("Borrowed books")) symbol = "\uE8AB";
        if (title.equals("Students")) symbol = "\uE716";
        if (title.equals("Clearance")) symbol = "\uE73E";
        if (title.equals("Librarians")) symbol = "\uE77B";
        if (title.equals("Reports & rules")) symbol = "\uE9D2";
        return icon(symbol, new Color(204, 225, 211));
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
        if (tasks.length == 1) tools.setLayout(new GridLayout(1, 1));
        if (tasks.length > 5) tools.setLayout(new GridLayout(0, 4, 8, 8));
        tools.setOpaque(false);
        for (String task : tasks) {
            JButton action = button(task, tools.getComponentCount() == 0);
            action.setBorder(new EmptyBorder(10, 12, 10, 12));
            actions.add(action);
            tools.add(action);
        }
        JButton tab = new JButton(title);
        tab.setIcon(menuIcon(title));
        tab.setIconTextGap(12);
        tab.setHorizontalAlignment(JButton.LEFT);
        tab.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tab.setContentAreaFilled(false);
        tab.setOpaque(true);
        tab.setBorder(new EmptyBorder(12, 16, 12, 16));
        tab.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        tab.addActionListener(e -> {
            page = title;
            toolbar = tools;
            filter = "All";
            search.setText("");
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
        showWindow(window, new Dimension(1180, 735), new Dimension(1080, 650));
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
            Color marker = active ? new Color(223, 184, 72) : FOREST;
            tab.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 3, 0, 0, marker), new EmptyBorder(12, 13, 12, 16)));
            tab.setBackground(active ? new Color(36, 94, 59) : FOREST);
            tab.setForeground(active ? Color.WHITE : new Color(200, 222, 209));
        }
        content.removeAll();
        JPanel top = new JPanel(new BorderLayout(0, 16));
        top.setOpaque(false);
        top.add(heading(), BorderLayout.NORTH);
        if (page.equals("Dashboard")) {
            top.add(summary(), BorderLayout.CENTER);
            content.add(activity(), BorderLayout.EAST);
        } else {
            top.add(toolbar, BorderLayout.CENTER);
        }
        content.add(top, BorderLayout.NORTH);
        if (page.equals("Dashboard") || page.equals("Catalog")) {
            content.add(catalog(), BorderLayout.CENTER);
        } else {
            content.add(records(), BorderLayout.CENTER);
        }
        content.revalidate();
        content.repaint();
    }

    // Shows today's date and a quick catalog search.
    private JPanel heading() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JPanel titles = new JPanel(new BorderLayout(0, 2));
        titles.setOpaque(false);
        titles.add(label(page, 26, INK), BorderLayout.NORTH);
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy"));
        titles.add(label(today, 13, MUTED), BorderLayout.SOUTH);
        header.add(titles, BorderLayout.CENTER);
        if (page.equals("Dashboard") || page.equals("Catalog")) {
            JPanel tools = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
            tools.setOpaque(false);
            search.setToolTipText("Search by title, author or ISBN. Clear the field to see all books.");
            search.getAccessibleContext().setAccessibleName("Search the catalog");
            search.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            search.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(LINE), new EmptyBorder(8, 10, 8, 10)));
            tools.add(search);
            JButton find = button("Search", false);
            find.addActionListener(e -> refresh());
            tools.add(find);
            if (page.equals("Dashboard")) tools.add(toolbar);
            header.add(tools, BorderLayout.EAST);
        }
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
        JPanel panel = card();
        JPanel rings = new JPanel(new GridLayout(1, 3));
        rings.setOpaque(false);
        rings.add(gauge("Total library books", total, total, FOREST));
        rings.add(gauge("Available books", available, total, GREEN));
        rings.add(gauge("Borrowed books", total - available, total, AMBER));
        panel.add(rings, BorderLayout.CENTER);

        JPanel current = new JPanel(new GridLayout(4, 1, 0, 4));
        current.setOpaque(false);
        current.setPreferredSize(new Dimension(280, 130));
        current.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 1, 0, 0, LINE), new EmptyBorder(0, 20, 0, 0)));
        current.add(label("Currently borrowed", 14, MUTED));
        ArrayList<BorrowRecord> loans = data.getLoans();
        for (int i = loans.size() - 1; i >= 0 && current.getComponentCount() < 4; i--) {
            BorrowRecord loan = loans.get(i);
            if (loan.isOpen()) {
                JLabel title = label(loan.getBook().getTitle(), 14, INK);
                title.setToolTipText("Due " + loan.getDueDate());
                current.add(title);
            }
        }
        if (current.getComponentCount() == 1) current.add(new JLabel("No open loans"));
        panel.add(current, BorderLayout.EAST);
        return panel;
    }

    // Draws the original progress ring behind a readable count.
    private JPanel gauge(String caption, int count, int total, Color color) {
        JLabel number = new JLabel(String.valueOf(count), JLabel.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D pen = (Graphics2D) g.create();
                pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int size = Math.min(88, Math.min(getWidth(), getHeight()) - 10);
                int x = (getWidth() - size) / 2;
                int y = (getHeight() - size) / 2;
                pen.setStroke(new BasicStroke(8, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                pen.setColor(LINE);
                pen.drawOval(x, y, size, size);
                pen.setColor(color);
                if (total > 0) pen.drawArc(x, y, size, size, 90, (int) Math.round(-360.0 * count / total));
                pen.dispose();
                super.paintComponent(g);
            }
        };
        number.setFont(new Font("Segoe UI", Font.BOLD, 27));
        number.setForeground(INK);
        number.getAccessibleContext().setAccessibleName(caption + " " + count);
        JLabel name = label(caption, 13, MUTED);
        name.setHorizontalAlignment(JLabel.CENTER);
        JPanel gauge = new JPanel(new BorderLayout(0, 6));
        gauge.setOpaque(false);
        gauge.add(number, BorderLayout.CENTER);
        gauge.add(name, BorderLayout.SOUTH);
        return gauge;
    }

    // Shows the latest five loans and their return status.
    private JPanel activity() {
        JPanel panel = card();
        panel.setPreferredSize(new Dimension(280, 0));
        panel.add(label("Recent loans", 17, INK), BorderLayout.NORTH);
        Box list = Box.createVerticalBox();
        ArrayList<BorrowRecord> loans = data.getLoans();
        for (int i = loans.size() - 1; i >= 0 && i >= loans.size() - 5; i--) {
            BorrowRecord loan = loans.get(i);
            boolean returned = loan.getReturnDate() != null;
            String event = returned ? "Returned" : "Borrowed";
            LocalDate date = returned ? loan.getReturnDate() : loan.getBorrowDate();
            list.add(label(event + "   /   " + date, 12, returned ? GREEN : MUTED));
            list.add(label(loan.getBook().getTitle(), 14, INK));
            if (loan.hasHold()) list.add(label("Clearance blocked", 12, AMBER));
            list.add(Box.createVerticalStrut(18));
        }
        if (loans.isEmpty()) list.add(new JLabel("No activity yet."));
        panel.add(scroll(list), BorderLayout.CENTER);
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

    // Filters the current catalog by search text and availability.
    private JPanel catalog() {
        JPanel panel = card();
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        String title = page.equals("Dashboard") ? "Catalog" : "Book list";
        header.add(label(title, 17, INK), BorderLayout.WEST);
        JPanel tabs = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        tabs.setOpaque(false);
        for (String name : new String[]{"All", "Available", "Borrowed"}) {
            JButton tab = button(name, filter.equals(name));
            tab.setBorder(new EmptyBorder(6, 12, 6, 12));
            tab.addActionListener(e -> {
                filter = name;
                refresh();
            });
            tabs.add(tab);
        }
        header.add(tabs, BorderLayout.EAST);
        panel.add(header, BorderLayout.NORTH);

        JPanel rows = new JPanel(new GridLayout(0, 1));
        row(rows, true, "TITLE", "AUTHOR", "ISBN", "STATUS");
        String term = search.getText().trim();
        ArrayList<Book> books = term.isEmpty() ? data.getBooks() : data.search(term, null);
        for (Book book : books) {
            String status = book.isAvailable() ? "Available" : "Borrowed";
            if (filter.equals("All") || filter.equals(status)) {
                row(rows, false, book.getTitle(), book.getAuthor(), book.getIsbn(), status);
            }
        }
        if (rows.getComponentCount() == 1) row(rows, false, "No matching books.");
        panel.add(table(rows), BorderLayout.CENTER);
        return panel;
    }

    // Displays the records for the selected staff task.
    private JPanel records() {
        JPanel panel = card();
        JPanel rows = new JPanel(new GridLayout(0, 1));
        if (page.equals("Students")) {
            row(rows, true, "STUDENT ID", "NAME", "COURSE", "YEAR LEVEL");
            for (Student student : data.getStudents()) {
                row(rows, false, student.getStudentId(), student.getName(), student.getCourse(), student.getYearLevel());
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

    // Shows outstanding loans or service progress for active holds.
    private void loanRows(JPanel rows) {
        boolean clearance = page.equals("Clearance");
        row(rows, true, "ISBN", "TITLE", "STUDENT ID", "DUE DATE", clearance ? "SERVICE" : "STATUS");
        for (BorrowRecord loan : data.getLoans()) {
            if (!loan.isOpen() || (clearance && !loan.hasHold())) continue;
            String status = loan.isOverdue() ? "Overdue" : "Borrowed";
            if (loan.getReturnDate() != null) status = "Returned";
            if (clearance) status = loan.serviceProgress();
            row(rows, false, loan.getBook().getIsbn(), loan.getBook().getTitle(),
                    loan.getStudent().getStudentId(), loan.getDueDate().toString(), status);
        }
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

    // Collects the details for a catalog change.
    public void editCatalog(User staff, LibraryData data, String action) {
        String[] values;
        if (action.equals("Remove book")) {
            values = input(action, "ISBN");
        } else if (action.equals("Edit title")) {
            values = input(action, "ISBN", "Title");
        } else {
            values = input(action, "ISBN", "Title", "Author");
        }
        if (values == null) return;
        String isbn = values[0];
        String author = values.length == 3 ? values[2] : null;
        if (staff instanceof Admin) {
            Admin admin = (Admin) staff;
            if (action.equals("Remove book")) admin.removeBook(data, isbn);
            else if (action.equals("Add book")) admin.addBook(data, isbn, values[1], author);
            else admin.updateBook(data, isbn, values[1], author);
        } else {
            Librarian lib = (Librarian) staff;
            if (action.equals("Remove book")) lib.removeBook(data, isbn);
            else if (action.equals("Add book")) lib.addBook(data, isbn, values[1], author);
            else lib.updateBook(data, isbn, values[1], author);
        }
        saved(isbn);
    }
}
