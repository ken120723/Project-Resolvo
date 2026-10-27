package resolvo.ui;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;

/** Responsive administrator overview built entirely with GridBagLayout. */
public class AdministratorDashboardPanel extends JPanel {
    private static final Color NAVY = new Color(16, 36, 59);
    private static final Color NAVY_LIGHT = new Color(38, 60, 84);
    private static final Color PAGE = new Color(246, 248, 251);
    private static final Color INK = new Color(22, 40, 63);
    private static final Color MUTED = new Color(100, 116, 139);
    private static final Color TEAL = new Color(13, 123, 125);
    private static final Font BODY = new Font("Segoe UI", Font.PLAIN, 15);
    private static final Font BOLD = new Font("Segoe UI", Font.BOLD, 16);
    private static final Insets ZERO = new Insets(0, 0, 0, 0);

    private final JPanel page = new JPanel(new GridBagLayout());
    private final JPanel header = new JPanel(new GridBagLayout());
    private final JPanel statistics = new JPanel(new GridBagLayout());
    private final JPanel details = new JPanel(new GridBagLayout());
    private final JPanel assignment = new RoundedPanel(Color.WHITE, new Color(226, 232, 240));
    private final JPanel workload = new RoundedPanel(Color.WHITE, new Color(226, 232, 240));
    private boolean compact;

    public AdministratorDashboardPanel() {
        setLayout(new BorderLayout());
        setBackground(PAGE);
        createDashboard();
        addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) { refreshResponsiveLayout(); }
        });
    }

    private void createDashboard() {
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, sidebar(), scrollPage());
        split.setDividerSize(0);
        split.setDividerLocation(238);
        split.setResizeWeight(0);
        split.setBorder(null);
        add(split, BorderLayout.CENTER);

        page.setBackground(PAGE);
        page.setBorder(new EmptyBorder(38, 40, 40, 40));
        put(page, header, 0, 0, 1, 1, 0, GridBagConstraints.HORIZONTAL, GridBagConstraints.NORTHWEST, new Insets(0, 0, 24, 0));
        put(page, statistics, 0, 1, 1, 1, 0, GridBagConstraints.HORIZONTAL, GridBagConstraints.NORTHWEST, new Insets(0, 0, 22, 0));
        put(page, details, 0, 2, 1, 1, 1, GridBagConstraints.HORIZONTAL, GridBagConstraints.NORTHWEST, ZERO);
        createHeader();
        createStatistics();
        createDetails();
    }

    private JScrollPane scrollPage() {
        JScrollPane scroll = new JScrollPane(page);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(PAGE);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        return scroll;
    }

    private JPanel sidebar() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(NAVY);
        panel.setOpaque(true);
        panel.setBorder(new EmptyBorder(24, 18, 22, 18));

        JPanel brand = transparent();
        JLabel logo = new JLabel(asset("/resolvo/assets/resolvo_icon_white.png", 42));
        logo.setPreferredSize(new Dimension(42, 42));
        put(brand, logo, 0, 0, 1, 0, 0, GridBagConstraints.NONE, GridBagConstraints.WEST, new Insets(0, 0, 0, 12));
        put(brand, label("Resolvo", new Font("Segoe UI", Font.BOLD, 22), Color.WHITE), 1, 0, 1, 1, 0, GridBagConstraints.HORIZONTAL, GridBagConstraints.WEST, ZERO);
        put(panel, brand, 0, 0, 1, 1, 0, GridBagConstraints.HORIZONTAL, GridBagConstraints.NORTHWEST, new Insets(0, 6, 42, 6));

        String[] entries = {"Dashboard", "Tickets", "Users"};
        String[] icons = {"/resolvo/assets/dashboard_selected.png", "/resolvo/assets/my_tickets.png", "/resolvo/assets/users.png"};
        for (int i = 0; i < entries.length; i++) {
            JButton navigation = navButton(entries[i], icons[i], i == 0);
            if (i == 1) navigation.addActionListener(e -> switchPage("ADMIN_ASSIGN"));
            if (i == 2) navigation.addActionListener(e -> switchPage("ADMIN_USERS"));
            put(panel, navigation, 0, i + 1, 1, 1, 0, GridBagConstraints.HORIZONTAL,
                    GridBagConstraints.NORTHWEST, new Insets(0, 0, 7, 0));
        }

        JPanel footer = transparent();
        JSeparator separator = new JSeparator(); separator.setForeground(new Color(41, 65, 91));
        put(footer, separator, 0, 0, 2, 1, 0, GridBagConstraints.HORIZONTAL, GridBagConstraints.NORTHWEST, new Insets(0, 0, 18, 0));
        JLabel avatar = label("MS", new Font("Segoe UI", Font.BOLD, 13), Color.WHITE);
        avatar.setHorizontalAlignment(SwingConstants.CENTER); avatar.setOpaque(true); avatar.setBackground(new Color(42, 68, 97));
        avatar.setPreferredSize(new Dimension(42, 42)); avatar.setBorder(new RoundedBorder(new Color(42, 68, 97), 21));
        put(footer, avatar, 0, 1, 1, 0, 0, GridBagConstraints.NONE, GridBagConstraints.WEST, new Insets(0, 0, 0, 12));
        JPanel user = transparent();
        put(user, label("Maria Santos", BOLD, Color.WHITE), 0, 0, 1, 1, 0, GridBagConstraints.HORIZONTAL, GridBagConstraints.WEST, new Insets(0, 0, 2, 0));
        put(user, label("Administrator", BODY, new Color(172, 186, 202)), 0, 1, 1, 1, 0, GridBagConstraints.HORIZONTAL, GridBagConstraints.WEST, ZERO);
        put(footer, user, 1, 1, 1, 1, 0, GridBagConstraints.HORIZONTAL, GridBagConstraints.WEST, ZERO);
        put(panel, footer, 0, 8, 1, 1, 1, GridBagConstraints.HORIZONTAL, GridBagConstraints.SOUTHWEST, new Insets(0, 6, 0, 6));
        return panel;
    }

    private JButton navButton(String text, String iconPath, boolean selected) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", selected ? Font.BOLD : Font.PLAIN, 16));
        button.setForeground(selected ? Color.WHITE : new Color(184, 198, 212));
        button.setBackground(selected ? NAVY_LIGHT : NAVY);
        button.setContentAreaFilled(selected); button.setBorderPainted(false); button.setFocusPainted(false);
        button.setIcon(asset(iconPath, 20)); button.setIconTextGap(12);
        button.setHorizontalAlignment(SwingConstants.LEFT); button.setBorder(new EmptyBorder(0, 16, 0, 10));
        button.setPreferredSize(new Dimension(196, 50)); button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void createHeader() {
        header.setOpaque(false);
        JPanel heading = transparent();
        put(heading, label("Dashboard", new Font("Segoe UI", Font.BOLD, 36), INK), 0, 0, 1, 1, 0, GridBagConstraints.HORIZONTAL, GridBagConstraints.WEST, ZERO);
        put(heading, label("Monday, 19 October", new Font("Segoe UI", Font.PLAIN, 17), MUTED), 0, 1, 1, 1, 0, GridBagConstraints.HORIZONTAL, GridBagConstraints.WEST, new Insets(4, 0, 0, 0));
        put(header, heading, 0, 0, 1, 1, 0, GridBagConstraints.HORIZONTAL, GridBagConstraints.WEST, new Insets(0, 0, 0, 18));
        JTextField search = new JTextField("⌕   Search tickets");
        search.setFont(new Font("Segoe UI", Font.PLAIN, 16)); search.setForeground(MUTED); search.setBackground(Color.WHITE);
        search.setPreferredSize(new Dimension(315, 50)); search.setBorder(new RoundedBorder(new Color(220, 227, 236), 14, new Insets(0, 16, 0, 16)));
        put(header, search, 1, 0, 1, 0, 0, GridBagConstraints.HORIZONTAL, GridBagConstraints.EAST, ZERO);
    }

    private void createStatistics() {
        statistics.setOpaque(false);
        String[][] data = {{"Total tickets", "128", "All tickets"}, {"Open", "34", "Not yet started"},
            {"In progress", "21", "Being worked on"}, {"Resolved", "73", "Includes closed"}, {"Urgent", "5", "Need attention first"}};
        for (int i = 0; i < data.length; i++) statistics.add(statCard(data[i][0], data[i][1], data[i][2], i == 4));
        layoutStatistics();
    }

    private JPanel statCard(String heading, String total, String footnote, boolean urgent) {
        Color alert = new Color(183, 42, 42);
        RoundedPanel card = new RoundedPanel(urgent ? new Color(255, 249, 249) : Color.WHITE,
                urgent ? new Color(255, 202, 198) : new Color(226, 232, 240));
        card.setLayout(new GridBagLayout()); card.setPreferredSize(new Dimension(188, 166));
        Color accent = urgent ? alert : INK;
        put(card, label(heading, BODY, urgent ? alert : MUTED), 0, 0, 1, 1, 0, GridBagConstraints.HORIZONTAL, GridBagConstraints.WEST, new Insets(22, 26, 0, 26));
        put(card, label(total, new Font("Segoe UI", Font.PLAIN, 58), accent), 0, 1, 1, 1, 1, GridBagConstraints.HORIZONTAL, GridBagConstraints.WEST, new Insets(2, 26, 0, 26));
        put(card, label(footnote, BODY, urgent ? alert : MUTED), 0, 2, 1, 1, 0, GridBagConstraints.HORIZONTAL, GridBagConstraints.WEST, new Insets(0, 26, 23, 26));
        return card;
    }

    private void createDetails() {
        details.setOpaque(false);
        createAssignmentCard();
        createWorkloadCard();
        layoutDetails();
    }

    private void createAssignmentCard() {
        assignment.setLayout(new GridBagLayout());
        JPanel top = transparent(), title = transparent();
        put(title, label("Needs assignment", new Font("Segoe UI", Font.BOLD, 22), INK), 0, 0, 1, 1, 0, GridBagConstraints.HORIZONTAL, GridBagConstraints.WEST, ZERO);
        put(title, label("34 tickets with unassigned problems", BODY, MUTED), 0, 1, 1, 1, 0, GridBagConstraints.HORIZONTAL, GridBagConstraints.WEST, new Insets(4, 0, 0, 0));
        put(top, title, 0, 0, 1, 1, 0, GridBagConstraints.HORIZONTAL, GridBagConstraints.WEST, ZERO);
        JButton all = new JButton("View all tickets");
        all.setFont(new Font("Segoe UI", Font.BOLD, 15)); all.setForeground(TEAL); all.setBorderPainted(false); all.setContentAreaFilled(false); all.setFocusPainted(false);
        all.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); all.addActionListener(e -> switchPage("ADMIN_ASSIGN"));
        put(top, all, 1, 0, 1, 0, 0, GridBagConstraints.NONE, GridBagConstraints.EAST, ZERO);
        put(assignment, top, 0, 0, 1, 1, 0, GridBagConstraints.HORIZONTAL, GridBagConstraints.NORTHWEST, new Insets(26, 28, 22, 28));

        JPanel table = new JPanel(new GridBagLayout()); table.setOpaque(false);
        table.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(232, 237, 242)));
        String[] heads = {"Ticket", "Requester", "Location", "Problems", "Priority"};
        double[] weights = {2.25, 1.15, 1.75, 1.05, .78};
        for (int i = 0; i < heads.length; i++) put(table, label(heads[i], new Font("Segoe UI", Font.BOLD, 14), MUTED), i, 0, 1,
                weights[i], 0, GridBagConstraints.HORIZONTAL, GridBagConstraints.WEST, new Insets(15, i == 0 ? 28 : 12, 15, i == 4 ? 28 : 12));
        String[][] rows = {
            {"Station 6 in IT Laboratory 2 is<br>not working", "#1042", "Jenna Cruz", "IT Laboratory 2", "Building A · 2nd floor", "3", "3", "High"},
            {"Faculty email login keeps<br>failing", "#1039", "Diego<br>Ramos", "Faculty Office", "Administration Building ·<br>1st floor", "1", "1", "Urgent"},
            {"Projector and cable problems<br>in Room 204", "#1041", "Marco Reyes", "Room 204", "Building B · 2nd floor", "2", "1", "Medium"},
            {"Wi-Fi drops in the cafeteria", "#1038", "Lea Torres", "Cafeteria", "Student Center · Ground<br>floor", "1", "1", "Medium"},
            {"Library printer problems", "#1037", "Ana<br>Villanueva", "Library Main Hall", "Library · 1st floor", "3", "2", "Low"}
        };
        for (int i = 0; i < rows.length; i++) addTicketRow(table, i + 1, rows[i], weights);
        put(assignment, table, 0, 1, 1, 1, 1, GridBagConstraints.BOTH, GridBagConstraints.NORTHWEST, ZERO);
    }

    private void addTicketRow(JPanel table, int row, String[] d, double[] w) {
        Insets first = new Insets(18, 28, 18, 12), middle = new Insets(18, 12, 18, 12), last = new Insets(18, 12, 18, 28);
        put(table, twoLine(d[0], d[1], true), 0, row, 1, w[0], 0, GridBagConstraints.HORIZONTAL, GridBagConstraints.WEST, first);
        put(table, html(d[2], BODY, new Color(55, 72, 93)), 1, row, 1, w[1], 0, GridBagConstraints.HORIZONTAL, GridBagConstraints.WEST, middle);
        put(table, twoLine(d[3], d[4], false), 2, row, 1, w[2], 0, GridBagConstraints.HORIZONTAL, GridBagConstraints.WEST, middle);
        put(table, twoLine("<b>" + d[5] + "</b> problem" + ("1".equals(d[5]) ? "" : "s"), "<font color='#ad6500'>" + d[6] + " <b>unassigned</b></font>", false), 3, row, 1, w[3], 0, GridBagConstraints.HORIZONTAL, GridBagConstraints.WEST, middle);
        put(table, priority(d[7]), 4, row, 1, w[4], 0, GridBagConstraints.NONE, GridBagConstraints.WEST, last);
    }

    private JPanel twoLine(String first, String second, boolean strong) {
        JPanel cell = transparent();
        put(cell, html(first, strong ? new Font("Segoe UI", Font.BOLD, 15) : BODY, strong ? INK : new Color(55, 72, 93)), 0, 0, 1, 1, 0, GridBagConstraints.HORIZONTAL, GridBagConstraints.WEST, ZERO);
        put(cell, html(second, new Font("Segoe UI", Font.PLAIN, 14), MUTED), 0, 1, 1, 1, 0, GridBagConstraints.HORIZONTAL, GridBagConstraints.WEST, new Insets(3, 0, 0, 0));
        return cell;
    }

    private JLabel priority(String text) {
        Color bg = new Color(241, 242, 245), fg = MUTED;
        if ("Urgent".equals(text)) { bg = new Color(255, 228, 228); fg = new Color(183, 42, 42); }
        if ("High".equals(text)) { bg = new Color(255, 239, 225); fg = new Color(165, 77, 17); }
        if ("Medium".equals(text)) { bg = new Color(246, 242, 210); fg = new Color(110, 96, 0); }
        JLabel result = label(text, new Font("Segoe UI", Font.BOLD, 14), fg);
        result.setOpaque(true); result.setBackground(bg); result.setHorizontalAlignment(SwingConstants.CENTER);
        result.setBorder(new RoundedBorder(bg, 8, new Insets(6, 12, 6, 12)));
        return result;
    }

    private void createWorkloadCard() {
        workload.setLayout(new GridBagLayout());
        put(workload, label("Technician workload", new Font("Segoe UI", Font.BOLD, 22), INK), 0, 0, 1, 1, 0, GridBagConstraints.HORIZONTAL, GridBagConstraints.WEST, new Insets(26, 28, 3, 28));
        put(workload, label("Active problems per technician", BODY, MUTED), 0, 1, 1, 1, 0, GridBagConstraints.HORIZONTAL, GridBagConstraints.WEST, new Insets(0, 28, 25, 28));
        addWorkload("Paolo Mendoza", 6, 2, 0); addWorkload("Rina Aquino", 4, 3, 1); addWorkload("Kenji Lim", 3, 4, 2);
    }

    private void addWorkload(String name, int count, int gridY, int index) {
        JPanel item = transparent();
        put(item, label(name, BOLD, INK), 0, 0, 1, 1, 0, GridBagConstraints.HORIZONTAL, GridBagConstraints.WEST, ZERO);
        JLabel number = label(String.valueOf(count), BODY, MUTED); number.setHorizontalAlignment(SwingConstants.RIGHT);
        put(item, number, 1, 0, 1, 0, 0, GridBagConstraints.HORIZONTAL, GridBagConstraints.EAST, ZERO);
        put(item, new Progress((double) count / 6), 0, 1, 2, 1, 0, GridBagConstraints.HORIZONTAL, GridBagConstraints.WEST, new Insets(10, 0, index == 2 ? 0 : 26, 0));
        put(workload, item, 0, gridY, 1, 1, 0, GridBagConstraints.HORIZONTAL, GridBagConstraints.WEST, new Insets(0, 28, 0, 28));
    }

    private void refreshResponsiveLayout() {
        boolean newCompact = getWidth() < 1040;
        if (compact == newCompact && details.getComponentCount() > 0) return;
        compact = newCompact;
        layoutStatistics(); layoutDetails();
        statistics.revalidate(); details.revalidate(); page.revalidate(); page.repaint();
    }

    private void layoutStatistics() {
        Component[] cards = statistics.getComponents();
        statistics.removeAll();
        int columns = compact ? 2 : 5;
        for (int i = 0; i < cards.length; i++) {
            int column = i % columns, row = i / columns;
            put(statistics, cards[i], column, row, 1, 1, 0, GridBagConstraints.BOTH, GridBagConstraints.NORTHWEST,
                    new Insets(row == 0 ? 0 : 10, column == 0 ? 0 : 10, 0, 0));
        }
    }

    private void layoutDetails() {
        details.removeAll();
        if (compact) {
            put(details, assignment, 0, 0, 1, 1, 0, GridBagConstraints.BOTH, GridBagConstraints.NORTHWEST, new Insets(0, 0, 20, 0));
            put(details, workload, 0, 1, 1, 1, 0, GridBagConstraints.BOTH, GridBagConstraints.NORTHWEST, ZERO);
        } else {
            put(details, assignment, 0, 0, 1, 2.25, 1, GridBagConstraints.BOTH, GridBagConstraints.NORTHWEST, new Insets(0, 0, 0, 22));
            put(details, workload, 1, 0, 1, 1, 0, GridBagConstraints.BOTH, GridBagConstraints.NORTHWEST, ZERO);
        }
    }

    private void switchPage(String page) {
        Window parent = SwingUtilities.getWindowAncestor(this);
        if (parent == null) return;
        try {
            parent.getClass().getMethod("showPage", String.class).invoke(parent, page);
        } catch (ReflectiveOperationException ignored) {
            // This dashboard can also be embedded in a preview frame.
        }
    }

    private static JPanel transparent() { JPanel p = new JPanel(new GridBagLayout()); p.setOpaque(false); return p; }
    private static JLabel label(String text, Font font, Color color) { JLabel l = new JLabel(text); l.setFont(font); l.setForeground(color); return l; }
    private static JLabel html(String text, Font font, Color color) { return label("<html>" + text + "</html>", font, color); }
    private static ImageIcon asset(String path, int size) {
        java.net.URL url = AdministratorDashboardPanel.class.getResource(path);
        if (url == null) return null;
        ImageIcon source = new ImageIcon(url);
        return new ImageIcon(source.getImage().getScaledInstance(size, size, Image.SCALE_SMOOTH));
    }
    private static void put(JPanel p, Component c, int x, int y, int span, double wx, double wy, int fill, int anchor, Insets insets) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = x; g.gridy = y; g.gridwidth = span; g.weightx = wx; g.weighty = wy; g.fill = fill; g.anchor = anchor; g.insets = insets;
        p.add(c, g);
    }

    private static class RoundedPanel extends JPanel {
        private final Color fill, stroke;
        RoundedPanel(Color fill, Color stroke) { this.fill = fill; this.stroke = stroke; setOpaque(false); }
        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(fill); g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
            g.setColor(stroke); g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20); g.dispose(); super.paintComponent(graphics);
        }
    }
    private static class RoundedBorder extends EmptyBorder {
        private final Color color; private final int radius;
        RoundedBorder(Color c, int r) { this(c, r, new Insets(1, 1, 1, 1)); }
        RoundedBorder(Color c, int r, Insets i) { super(i); color = c; radius = r; }
        @Override public void paintBorder(Component c, Graphics graphics, int x, int y, int w, int h) {
            Graphics2D g = (Graphics2D) graphics.create(); g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(color); g.drawRoundRect(x, y, w - 1, h - 1, radius * 2, radius * 2); g.dispose();
        }
    }
    private static class Progress extends JPanel {
        private final double amount;
        Progress(double amount) { this.amount = amount; setOpaque(false); setPreferredSize(new Dimension(1, 8)); }
        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create(); g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int y = Math.max(0, (getHeight() - 8) / 2); g.setColor(new Color(234, 238, 242)); g.fillRoundRect(0, y, getWidth(), 8, 8, 8);
            g.setColor(TEAL); g.fillRoundRect(0, y, (int) (getWidth() * amount), 8, 8, 8); g.dispose();
        }
    }
}
