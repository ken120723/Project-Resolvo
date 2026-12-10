package resolvo.ui;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import resolvo.database.clsConnections;

import java.util.ArrayList;
import java.util.List;

import resolvo.database.UserSession;
import resolvo.ui.components.DashboardBarChartPanel;

/** Responsive administrator overview built entirely with GridBagLayout. */
public class AdministratorDashboardPanel extends JPanel {
    private JLabel footerAvatar;
    private JLabel footerName;
    private JLabel footerRole;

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
    private final JPanel analytics = new JPanel(new GridBagLayout());
    private final JPanel assignment = new RoundedPanel(Color.WHITE, new Color(226, 232, 240));
    private final JPanel workload = new RoundedPanel(Color.WHITE, new Color(226, 232, 240));
    private final JPanel workloadList = new JPanel(new GridBagLayout());
    private final JScrollPane workloadScroll = new JScrollPane(workloadList);
    private final DashboardBarChartPanel commonProblemsChart =
        new DashboardBarChartPanel();
    private final DashboardBarChartPanel statusChart =
        new DashboardBarChartPanel();
    private final DashboardBarChartPanel priorityChart =
        new DashboardBarChartPanel();
    private boolean compact;

    public AdministratorDashboardPanel() {
        setLayout(new BorderLayout());
        setBackground(PAGE);

        configureWorkloadScroll();

        createDashboard();

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                refreshResponsiveLayout();
            }

            @Override
            public void componentShown(ComponentEvent e) {
                refreshFooterProfile();
                refreshDashboard();
            }
        });
    }

    private void configureWorkloadScroll() {
        workloadList.setOpaque(false);
        workloadList.setBorder(new EmptyBorder(0, 28, 28, 28));

        workloadScroll.setBorder(null);
        workloadScroll.setOpaque(false);
        workloadScroll.getViewport().setBackground(Color.WHITE);
        workloadScroll.getViewport().setOpaque(true);
        workloadScroll.setHorizontalScrollBarPolicy(
            ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
        );
        workloadScroll.setVerticalScrollBarPolicy(
            ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED
        );
        workloadScroll.getVerticalScrollBar().setUnitIncrement(18);
        workloadScroll.setPreferredSize(new Dimension(1, 250));
    }
    
private void refreshDashboard() {
    loadStatistics();
    loadNeedsAssignment();
    loadWorkload();
    loadAnalytics();

    statistics.revalidate();
    statistics.repaint();

    assignment.revalidate();
    assignment.repaint();

    workload.revalidate();
    workload.repaint();

    analytics.revalidate();
    analytics.repaint();
}
    
    private Connection openConnection() {
        return new clsConnections().setConnection();
    }
    
    private void refreshFooterProfile() {
    footerAvatar.setText(UserSession.getInitials());
    footerName.setText(UserSession.getFullName());
    footerRole.setText(UserSession.getRoleName());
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
        put(page, assignment, 0, 2, 1, 1, 0, GridBagConstraints.HORIZONTAL, GridBagConstraints.NORTHWEST, new Insets(0, 0, 22, 0));
        put(page, analytics, 0, 3, 1, 1, 1, GridBagConstraints.HORIZONTAL, GridBagConstraints.NORTHWEST, ZERO);
        createHeader();
        createStatistics();
        createAssignmentCard();
        loadWorkload();
        createAnalytics();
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

        String[] entries = {"Dashboard", "Tickets", "Users", "Locations"};
        String[] icons = {"/resolvo/assets/dashboard_selected.png", "/resolvo/assets/my_tickets.png", "/resolvo/assets/users.png", "/resolvo/assets/location.png"};
        for (int i = 0; i < entries.length; i++) {
            JButton navigation = navButton(entries[i], icons[i], i == 0);
            if (i == 1) navigation.addActionListener(
                e -> switchPage("ADMIN_TICKETS")
            );
            if (i == 2) navigation.addActionListener(e -> switchPage("ADMIN_USERS"));
            put(panel, navigation, 0, i + 1, 1, 1, 0, GridBagConstraints.HORIZONTAL,
                    GridBagConstraints.NORTHWEST, new Insets(0, 0, 7, 0));
            if (i == 3) navigation.addActionListener(
                e -> switchPage("ADMIN_LOCATIONS")
            );
        }

        JPanel footer = transparent();
        JSeparator separator = new JSeparator(); separator.setForeground(new Color(41, 65, 91));
        put(footer, separator, 0, 0, 2, 1, 0, GridBagConstraints.HORIZONTAL, GridBagConstraints.NORTHWEST, new Insets(0, 0, 18, 0));
        footerAvatar = label("", new Font("Segoe UI", Font.BOLD, 13),Color.WHITE);
        footerAvatar.setHorizontalAlignment(SwingConstants.CENTER); footerAvatar.setOpaque(true); footerAvatar.setBackground(new Color(42, 68, 97));
        footerAvatar.setPreferredSize(new Dimension(42, 42)); footerAvatar.setBorder(new RoundedBorder(new Color(42, 68, 97), 21));
        put(footer, footerAvatar, 0, 1, 1, 0, 0, GridBagConstraints.NONE, GridBagConstraints.WEST, new Insets(0, 0, 0, 12));
        JPanel user = transparent();
        
        footerName = label("", BOLD, Color.WHITE);
        put(user, footerName, 0, 0, 1, 1, 0, GridBagConstraints.HORIZONTAL, GridBagConstraints.WEST, new Insets(0, 0, 2, 0));
        
        footerRole = label("", BODY, new Color(172, 186, 202));
        put(user, footerRole, 0, 1, 1, 1, 0, GridBagConstraints.HORIZONTAL, GridBagConstraints.WEST, ZERO);
        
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
    }

private void createStatistics() {
    loadStatistics();
}

private void loadStatistics() {
    statistics.removeAll();

    int totalTickets = 0;
    int openTickets = 0;
    int inProgressTickets = 0;
    int resolvedTickets = 0;
    int urgentTickets = 0;

    String sql = """
        SELECT
            COUNT(*) AS total_tickets,
            SUM(
                CASE
                    WHEN ts.status_name = 'Open'
                    THEN 1
                    ELSE 0
                END
            ) AS open_tickets,
            SUM(
                CASE
                    WHEN ts.status_name = 'In Progress'
                    THEN 1
                    ELSE 0
                END
            ) AS in_progress_tickets,
            SUM(
                CASE
                    WHEN ts.status_name IN ('Resolved', 'Closed')
                    THEN 1
                    ELSE 0
                END
            ) AS resolved_tickets,
            SUM(
                CASE
                    WHEN tp.priority_name = 'Urgent'
                    THEN 1
                    ELSE 0
                END
            ) AS urgent_tickets
        FROM ticket t
        JOIN ticket_status ts
            ON ts.ticket_status_id = t.ticket_status_id
        JOIN ticket_priority tp
            ON tp.ticket_priority_id = t.ticket_priority_id
        """;

    try (
        Connection connection = openConnection();
        PreparedStatement statement =
            connection.prepareStatement(sql);
        ResultSet result = statement.executeQuery()
    ) {
        if (result.next()) {
            totalTickets = result.getInt("total_tickets");
            openTickets = result.getInt("open_tickets");
            inProgressTickets =
                result.getInt("in_progress_tickets");
            resolvedTickets =
                result.getInt("resolved_tickets");
            urgentTickets =
                result.getInt("urgent_tickets");
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }

    String[][] data = {
        {
            "Total tickets",
            String.valueOf(totalTickets),
            "All tickets"
        },
        {
            "Open",
            String.valueOf(openTickets),
            "Not yet started"
        },
        {
            "In progress",
            String.valueOf(inProgressTickets),
            "Being worked on"
        },
        {
            "Resolved",
            String.valueOf(resolvedTickets),
            "Includes closed"
        },
        {
            "Urgent",
            String.valueOf(urgentTickets),
            "Need attention first"
        }
    };

    for (int i = 0; i < data.length; i++) {
        statistics.add(
            statCard(
                data[i][0],
                data[i][1],
                data[i][2],
                i == 4
            )
        );
    }

    layoutStatistics();
    statistics.revalidate();
    statistics.repaint();
}

    private JPanel statCard(String heading, String total, String footnote, boolean urgent) {
        Color alert = new Color(183, 42, 42);
        RoundedPanel card = new RoundedPanel(urgent ? new Color(255, 249, 249) : Color.WHITE,
                urgent ? new Color(255, 202, 198) : new Color(226, 232, 240));
        card.setLayout(new GridBagLayout()); card.setPreferredSize(new Dimension(188, 166));
        Color accent = urgent ? alert : INK;
        put(card, label(heading, BODY, urgent ? alert : MUTED), 0, 0, 1, 1, 0, GridBagConstraints.HORIZONTAL, GridBagConstraints.WEST, new Insets(22, 28, 0, 28));
        put(card, label(total, new Font("Segoe UI", Font.PLAIN, 58), accent), 0, 1, 1, 1, 1, GridBagConstraints.HORIZONTAL, GridBagConstraints.WEST, new Insets(2, 28, 0, 28));
        put(card, label(footnote, BODY, urgent ? alert : MUTED), 0, 2, 1, 1, 0, GridBagConstraints.HORIZONTAL, GridBagConstraints.WEST, new Insets(0, 28, 23, 28));
        return card;
    }

    private void createAnalytics() {
        analytics.setOpaque(false);
        loadAnalytics();
    }

    private void loadAnalytics() {
        commonProblemsChart.setBars(loadChartBars(
            """
            SELECT
                problem_type.problem_name AS chart_label,
                COUNT(ticket_problem.ticket_problem_id) AS chart_value
            FROM ticket_problem
            JOIN problem_type
                ON problem_type.problem_type_id =
                   ticket_problem.problem_type_id
            GROUP BY
                problem_type.problem_type_id,
                problem_type.problem_name
            ORDER BY chart_value DESC, chart_label ASC
            LIMIT 5
            """,
            TEAL,
            "problems"
        ));

        statusChart.setBars(loadChartBars(
            """
            SELECT
                ticket_status.status_name AS chart_label,
                COUNT(ticket.ticket_id) AS chart_value
            FROM ticket_status
            LEFT JOIN ticket
                ON ticket.ticket_status_id =
                   ticket_status.ticket_status_id
            GROUP BY
                ticket_status.ticket_status_id,
                ticket_status.status_name
            ORDER BY
                FIELD(
                    UPPER(ticket_status.status_name),
                    'OPEN',
                    'IN PROGRESS',
                    'RESOLVED',
                    'CLOSED'
                ),
                chart_label ASC
            """,
            NAVY_LIGHT,
            "status"
        ));

        priorityChart.setBars(loadChartBars(
            """
            SELECT
                ticket_priority.priority_name AS chart_label,
                COUNT(ticket.ticket_id) AS chart_value
            FROM ticket_priority
            LEFT JOIN ticket
                ON ticket.ticket_priority_id =
                   ticket_priority.ticket_priority_id
            GROUP BY
                ticket_priority.ticket_priority_id,
                ticket_priority.priority_name
            ORDER BY
                FIELD(
                    UPPER(ticket_priority.priority_name),
                    'URGENT',
                    'HIGH',
                    'MEDIUM',
                    'LOW'
                ),
                chart_label ASC
            """,
            TEAL,
            "priority"
        ));

        layoutAnalytics();
    }

    private List<DashboardBarChartPanel.Bar> loadChartBars(
            String sql,
            Color defaultColor,
            String kind
    ) {
        List<DashboardBarChartPanel.Bar> bars =
            new ArrayList<>();

        try (
            Connection connection = openConnection();
            PreparedStatement statement =
                connection.prepareStatement(sql);
            ResultSet result = statement.executeQuery()
        ) {
            while (result.next()) {
                String label = result.getString("chart_label");

                bars.add(new DashboardBarChartPanel.Bar(
                    label,
                    result.getInt("chart_value"),
                    chartColor(kind, label, defaultColor)
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return bars;
    }

    private Color chartColor(
            String kind,
            String label,
            Color defaultColor
    ) {
        String key = label == null
            ? ""
            : label.trim().toUpperCase();

        if ("priority".equals(kind)) {
            if ("URGENT".equals(key)) {
                return new Color(183, 42, 42);
            }

            if ("HIGH".equals(key)) {
                return new Color(190, 104, 32);
            }

            if ("MEDIUM".equals(key)) {
                return new Color(159, 132, 0);
            }

            return TEAL;
        }

        if ("status".equals(kind)) {
            if ("RESOLVED".equals(key)
                    || "CLOSED".equals(key)) {
                return new Color(45, 134, 70);
            }

            if ("IN PROGRESS".equals(key)) {
                return TEAL;
            }
        }

        return defaultColor;
    }

    private JPanel analyticsCard(
            String title,
            String subtitle,
            DashboardBarChartPanel chart
    ) {
        JPanel card = new RoundedPanel(
            Color.WHITE,
            new Color(226, 232, 240)
        );

        card.setLayout(new GridBagLayout());

        put(card, label(
            title,
            new Font("Segoe UI", Font.BOLD, 20),
            INK
        ), 0, 0, 1, 1, 0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.WEST,
            new Insets(28, 28, 3, 28));

        put(card, label(subtitle, BODY, MUTED),
            0, 1, 1, 1, 0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.WEST,
            new Insets(0, 28, 20, 28));

        put(card, chart,
            0, 2, 1, 1, 1,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.NORTHWEST,
            new Insets(0, 28, 28, 28));

        return card;
    }

    private void layoutAnalytics() {
        analytics.removeAll();

        JPanel commonProblems = analyticsCard(
            "Most common problems",
            "Top reported problem types",
            commonProblemsChart
        );

        JPanel statuses = analyticsCard(
            "Ticket status",
            "Current ticket distribution",
            statusChart
        );

        JPanel priorities = analyticsCard(
            "Ticket priorities",
            "Current workload by urgency",
            priorityChart
        );

        JPanel[] cards = {
            workload,
            commonProblems,
            statuses,
            priorities
        };

        int contentWidth = Math.max(0, getWidth() - 238);
        int columns = contentWidth >= 1300 ? 4
                : contentWidth >= 780 ? 2
                : 1;

        for (int index = 0; index < cards.length; index++) {
            int column = index % columns;
            int row = index / columns;

            put(analytics, cards[index], column, row, 1,
                1.0, 0.0,
                GridBagConstraints.BOTH,
                GridBagConstraints.NORTHWEST,
                new Insets(
                    row == 0 ? 0 : 16,
                    column == 0 ? 0 : 16,
                    0,
                    0
                ));
        }

        analytics.revalidate();
        analytics.repaint();
    }

private void createAssignmentCard() {
    loadNeedsAssignment();
}

private void loadNeedsAssignment() {
    assignment.removeAll();
    assignment.setLayout(new GridBagLayout());

    int unassignedProblemCount = 0;

    String countSql = """
        SELECT COUNT(*) AS total_unassigned
        FROM ticket_problem tp
        JOIN problem_status ps
            ON ps.problem_status_id =
               tp.problem_status_id
        WHERE LOWER(ps.status_name) <> 'resolved'
          AND NOT EXISTS (
            SELECT 1
            FROM ticket_assignment ta
            WHERE ta.ticket_problem_id =
                  tp.ticket_problem_id
              AND ta.unassigned_at IS NULL
        )
        """;

    try (
        Connection connection = openConnection();
        PreparedStatement statement =
            connection.prepareStatement(countSql);
        ResultSet result = statement.executeQuery()
    ) {
        if (result.next()) {
            unassignedProblemCount =
                result.getInt("total_unassigned");
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }

    JPanel top = transparent();
    JPanel title = transparent();

    put(
        title,
        label(
            "Needs assignment",
            new Font("Segoe UI", Font.BOLD, 22),
            INK
        ),
        0, 0, 1, 1, 0,
        GridBagConstraints.HORIZONTAL,
        GridBagConstraints.WEST,
        ZERO
    );

    put(
        title,
        label(
            unassignedProblemCount
            + " unassigned problem"
            + (unassignedProblemCount == 1 ? "" : "s"),
            BODY,
            MUTED
        ),
        0, 1, 1, 1, 0,
        GridBagConstraints.HORIZONTAL,
        GridBagConstraints.WEST,
        new Insets(4, 0, 0, 0)
    );

    put(
        top,
        title,
        0, 0, 1, 1, 0,
        GridBagConstraints.HORIZONTAL,
        GridBagConstraints.WEST,
        ZERO
    );

    JButton all = new JButton("View all tickets");

    all.setFont(
        new Font("Segoe UI", Font.BOLD, 15)
    );

    all.setForeground(TEAL);
    all.setBorderPainted(false);
    all.setContentAreaFilled(false);
    all.setFocusPainted(false);

    all.setCursor(
        Cursor.getPredefinedCursor(
            Cursor.HAND_CURSOR
        )
    );

    all.addActionListener(
        e -> switchPage("ADMIN_TICKETS")
    );

    put(
        top,
        all,
        1, 0, 1, 0, 0,
        GridBagConstraints.NONE,
        GridBagConstraints.EAST,
        ZERO
    );

    put(
        assignment,
        top,
        0, 0, 1, 1, 0,
        GridBagConstraints.HORIZONTAL,
        GridBagConstraints.NORTHWEST,
        new Insets(26, 28, 22, 28)
    );

    JPanel table = new JPanel(new GridBagLayout());

    table.setOpaque(false);

    table.setBorder(
        BorderFactory.createMatteBorder(
            1, 0, 0, 0,
            new Color(232, 237, 242)
        )
    );

    String[] headings = {
        "Ticket",
        "Requester",
        "Location",
        "Problems",
        "Priority"
    };

    double[] weights = {
        2.25, 1.15, 1.75, 1.05, .78
    };

    for (int i = 0; i < headings.length; i++) {
        put(
            table,
            label(
                headings[i],
                new Font("Segoe UI", Font.BOLD, 14),
                MUTED
            ),
            i, 0, 1,
            weights[i], 0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.WEST,
            new Insets(
                15,
                i == 0 ? 28 : 12,
                15,
                i == 4 ? 28 : 12
            )
        );
    }

    String ticketSql = """
        SELECT
            t.ticket_id,
            t.title,
            a.first_name,
            a.last_name,
            b.building_name,
            f.floor_name,
            r.room_name,
            priority.priority_name,
            COUNT(tp.ticket_problem_id) AS total_problems,
            SUM(
                CASE
                    WHEN LOWER(problem_status.status_name)
                         <> 'resolved'
                     AND NOT EXISTS (
                        SELECT 1
                        FROM ticket_assignment ta
                        WHERE ta.ticket_problem_id =
                              tp.ticket_problem_id
                          AND ta.unassigned_at IS NULL
                    )
                    THEN 1
                    ELSE 0
                END
            ) AS unassigned_problems
        FROM ticket t
        JOIN account a
            ON a.account_id = t.requester_account_id
        JOIN location l
            ON l.location_id = t.location_id
        JOIN building b
            ON b.building_id = l.building_id
        JOIN floor f
            ON f.floor_id = l.floor_id
        JOIN room r
            ON r.room_id = l.room_id
        JOIN ticket_priority priority
            ON priority.ticket_priority_id =
               t.ticket_priority_id
        JOIN ticket_problem tp
            ON tp.ticket_id = t.ticket_id
        JOIN problem_status problem_status
            ON problem_status.problem_status_id =
               tp.problem_status_id
        GROUP BY
            t.ticket_id,
            t.title,
            a.first_name,
            a.last_name,
            b.building_name,
            f.floor_name,
            r.room_name,
            priority.priority_name,
            t.date_created
        HAVING unassigned_problems > 0
        ORDER BY
            FIELD(
                priority.priority_name,
                'Urgent',
                'High',
                'Medium',
                'Low'
            ),
            t.date_created ASC
        LIMIT 5
        """;

    int row = 1;

    try (
        Connection connection = openConnection();
        PreparedStatement statement =
            connection.prepareStatement(ticketSql);
        ResultSet result = statement.executeQuery()
    ) {
        while (result.next()) {
            int ticketId = result.getInt("ticket_id");

            String[] data = {
                result.getString("title"),
                "#" + ticketId,
                result.getString("first_name")
                    + " "
                    + result.getString("last_name"),
                result.getString("room_name"),
                result.getString("building_name")
                    + " · "
                    + result.getString("floor_name"),
                String.valueOf(
                    result.getInt("total_problems")
                ),
                String.valueOf(
                    result.getInt("unassigned_problems")
                ),
                result.getString("priority_name")
            };

            addTicketRow(
                table,
                row++,
                ticketId,
                data,
                weights
            );
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }

    if (row == 1) {
        put(
            table,
            label(
                "No ticket problems are waiting for assignment.",
                BODY,
                MUTED
            ),
            0, 1, 5, 1, 0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.WEST,
            new Insets(22, 28, 22, 28)
        );
    }

    put(
        assignment,
        table,
        0, 1, 1, 1, 1,
        GridBagConstraints.BOTH,
        GridBagConstraints.NORTHWEST,
        ZERO
    );

    assignment.revalidate();
    assignment.repaint();
}

    private void addTicketRow(
            JPanel table,
            int row,
            int ticketId,
            String[] d, 
            double[] w
    ) {
        JPanel ticketCell = twoLine(d[0], d[1], true);

        JLabel requesterCell = html(d[2], BODY, new Color(55, 72, 93));

        JPanel locationCell =
            twoLine(d[3], d[4], false);

        JPanel problemsCell =
            twoLine(
                "<b>" + d[5] + "</b> problem"
                + ("1".equals(d[5]) ? "" : "s"),
                "<font color='#ad6500'>"
                + d[6]
                + " <b>unassigned</b></font>",
                false
            );

        JLabel priorityCell = priority(d[7]);

        makeAssignmentLink(ticketCell, ticketId);
        makeAssignmentLink(requesterCell, ticketId);
        makeAssignmentLink(locationCell, ticketId);
        makeAssignmentLink(problemsCell, ticketId);
        makeAssignmentLink(priorityCell, ticketId);

        Insets first = new Insets(18, 28, 18, 12);
        Insets middle = new Insets(18, 12, 18, 12);
        Insets last = new Insets(18, 12, 18, 28);

        put(
            table, ticketCell,
            0, row, 1, w[0], 0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.WEST,
            first
        );

        put(
            table, requesterCell,
            1, row, 1, w[1], 0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.WEST,
            middle
        );

        put(
            table, locationCell,
            2, row, 1, w[2], 0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.WEST,
            middle
        );

        put(
            table, problemsCell,
            3, row, 1, w[3], 0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.WEST,
            middle
        );

        put(
            table, priorityCell,
            4, row, 1, w[4], 0,
            GridBagConstraints.NONE,
            GridBagConstraints.WEST,
            last
        );
    }
    
    
private void makeAssignmentLink(
        java.awt.Component component,
        int ticketId
) {
    component.setCursor(
        Cursor.getPredefinedCursor(
            Cursor.HAND_CURSOR
        )
    );

    component.addMouseListener(
        new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(
                    java.awt.event.MouseEvent event
            ) {
                Window window =
                    SwingUtilities.getWindowAncestor(
                        AdministratorDashboardPanel.this
                    );

                if (window instanceof MainFrame) {
                    ((MainFrame) window)
                        .openAssignmentForTicket(ticketId);
                }
            }
        }
    );

    if (component instanceof java.awt.Container) {
        for (java.awt.Component child :
                ((java.awt.Container) component)
                    .getComponents()) {

            makeAssignmentLink(child, ticketId);
        }
    }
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

private void loadWorkload() {
    workload.removeAll();
    workload.setLayout(new GridBagLayout());
    workloadList.removeAll();

    put(
        workload,
        label(
            "Technician workload",
            new Font("Segoe UI", Font.BOLD, 20),
            INK
        ),
        0, 0, 1, 1, 0,
        GridBagConstraints.HORIZONTAL,
        GridBagConstraints.WEST,
        new Insets(28, 28, 3, 28)
    );

    put(
        workload,
        label(
            "Active problems per technician",
            BODY,
            MUTED
        ),
        0, 1, 1, 1, 0,
        GridBagConstraints.HORIZONTAL,
        GridBagConstraints.WEST,
        new Insets(0, 28, 20, 28)
    );

    List<String> technicianNames =
        new ArrayList<>();

    List<Integer> problemCounts =
        new ArrayList<>();

    String sql = """
        SELECT
            a.account_id,
            CONCAT(
                a.first_name,
                ' ',
                a.last_name
            ) AS technician_name,
            COUNT(
                CASE
                    WHEN ps.status_name <> 'Resolved'
                    THEN tp.ticket_problem_id
                    ELSE NULL
                END
            ) AS active_problem_count
        FROM account a
        JOIN role r
            ON r.role_id = a.role_id
        LEFT JOIN ticket_assignment ta
            ON ta.technician_account_id =
               a.account_id
           AND ta.unassigned_at IS NULL
        LEFT JOIN ticket_problem tp
            ON tp.ticket_problem_id =
               ta.ticket_problem_id
        LEFT JOIN problem_status ps
            ON ps.problem_status_id =
               tp.problem_status_id
        WHERE r.role_name = 'Technician'
          AND a.is_active = 1
        GROUP BY
            a.account_id,
            a.first_name,
            a.last_name
        ORDER BY
            active_problem_count DESC,
            a.first_name,
            a.last_name
        """;

    try (
        Connection connection = new clsConnections()
            .setConnection();

        PreparedStatement statement =
            connection.prepareStatement(sql);

        ResultSet result =
            statement.executeQuery()
    ) {
        while (result.next()) {
            technicianNames.add(
                result.getString("technician_name")
            );

            problemCounts.add(
                result.getInt(
                    "active_problem_count"
                )
            );
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }

    if (technicianNames.isEmpty()) {
        JLabel emptyLabel = label(
            "No active technician accounts found.",
            BODY,
            MUTED
        );

        put(
            workloadList,
            emptyLabel,
            0, 0, 1, 1, 0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.WEST,
            ZERO
        );
    } else {
        int highestWorkload = 1;

        for (int count : problemCounts) {
            highestWorkload = Math.max(
                highestWorkload,
                count
            );
        }

        for (int i = 0; i < technicianNames.size(); i++) {
            addRealWorkload(
                technicianNames.get(i),
                problemCounts.get(i),
                highestWorkload,
                i,
                i == technicianNames.size() - 1
            );
        }
    }

    int fillerRow = Math.max(1, technicianNames.size());
    put(
        workloadList,
        Box.createVerticalGlue(),
        0, fillerRow, 1, 1, 1,
        GridBagConstraints.BOTH,
        GridBagConstraints.NORTHWEST,
        ZERO
    );

    put(
        workload,
        workloadScroll,
        0, 2, 1, 1, 1,
        GridBagConstraints.BOTH,
        GridBagConstraints.NORTHWEST,
        ZERO
    );

    workload.revalidate();
    workload.repaint();
}

private void addRealWorkload(
        String technicianName,
        int problemCount,
        int highestWorkload,
        int gridY,
        boolean isLast
) {
    JPanel item = transparent();

    put(
        item,
        label(technicianName, BOLD, INK),
        0, 0, 1, 1, 1,
        GridBagConstraints.HORIZONTAL,
        GridBagConstraints.WEST,
        ZERO
    );

    JLabel number = label(
        String.valueOf(problemCount),
        BODY,
        MUTED
    );

    number.setHorizontalAlignment(
        SwingConstants.RIGHT
    );

    put(
        item,
        number,
        1, 0, 1, 0, 0,
        GridBagConstraints.HORIZONTAL,
        GridBagConstraints.EAST,
        ZERO
    );

    double progress =
        (double) problemCount / highestWorkload;

    put(
        item,
        new Progress(progress),
        0, 1, 2, 1, 0,
        GridBagConstraints.HORIZONTAL,
        GridBagConstraints.WEST,
        new Insets(
            10,
            0,
            isLast ? 28 : 26,
            0
        )
    );

    put(
        workloadList,
        item,
        0, gridY, 1, 1, 0,
        GridBagConstraints.HORIZONTAL,
        GridBagConstraints.WEST,
        ZERO
    );
}

    private void refreshResponsiveLayout() {
        boolean newCompact = getWidth() < 1040;
        if (compact != newCompact) {
            compact = newCompact;
            layoutStatistics();
        }

        layoutAnalytics();
        statistics.revalidate();
        analytics.revalidate();
        page.revalidate();
        page.repaint();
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
