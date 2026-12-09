package resolvo.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Vector;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import resolvo.database.UserSession;
import resolvo.database.clsConnections;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

public class AdministratorTicketOverviewPanel extends JPanel {

    private static final Color NAVY =
        new Color(16, 36, 59);

    private static final Color ACTIVE =
        new Color(38, 60, 84);

    private static final Color PAGE =
        new Color(246, 248, 251);

    private static final Color INK =
        new Color(22, 40, 63);

    private static final Color MUTED =
        new Color(100, 116, 139);

    private static final Color TEAL =
        new Color(13, 123, 125);

    private static final Font BODY =
        new Font("Segoe UI", Font.PLAIN, 15);

    private static final Font BOLD =
        new Font("Segoe UI", Font.BOLD, 16);

    private JLabel footerAvatar;
    private JLabel footerName;
    private JLabel footerRole;

    private final JTextField txtSearch =
        new JTextField();

    private final JComboBox<Choice> cbStatus =
        new JComboBox<>();

    private final JComboBox<Choice> cbPriority =
        new JComboBox<>();

    private final JComboBox<Choice> cbBuilding =
        new JComboBox<>();

    private final JComboBox<Choice> cbTechnician =
        new JComboBox<>();

    private final DefaultTableModel tableModel =
        new DefaultTableModel(
            new String[] {
                "ID",
                "Title",
                "Requester",
                "Location",
                "Priority",
                "Status",
                "Technician"
            },
            0
        ) {
            @Override
            public boolean isCellEditable(
                    int row,
                    int column
            ) {
                return false;
            }
        };

    private final JTable tblTickets =
        new JTable(tableModel);

    private final JLabel lblCount =
        new JLabel("0 tickets");

    private boolean loadingFilters;

    private static class Choice {
        private final int id;
        private final String label;

        public Choice(int id, String label) {
            this.id = id;
            this.label = label;
        }

        public int getId() {
            return id;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    public AdministratorTicketOverviewPanel() {
        setLayout(new BorderLayout());
        setBackground(PAGE);

        JSplitPane split = new JSplitPane(
            JSplitPane.HORIZONTAL_SPLIT,
            createSidebar(),
            createPage()
        );

        split.setDividerLocation(238);
        split.setDividerSize(0);
        split.setResizeWeight(0);
        split.setBorder(null);

        add(split, BorderLayout.CENTER);

        txtSearch.getDocument().addDocumentListener(
            new javax.swing.event.DocumentListener() {
                @Override
                public void insertUpdate(
                        javax.swing.event.DocumentEvent event
                ) {
                    loadTickets();
                }

                @Override
                public void removeUpdate(
                        javax.swing.event.DocumentEvent event
                ) {
                    loadTickets();
                }

                @Override
                public void changedUpdate(
                        javax.swing.event.DocumentEvent event
                ) {
                    loadTickets();
                }
            }
        );

        cbStatus.addActionListener(
            e -> loadTickets()
        );

        cbPriority.addActionListener(
            e -> loadTickets()
        );

        cbBuilding.addActionListener(
            e -> loadTickets()
        );

        cbTechnician.addActionListener(
            e -> loadTickets()
        );

        tblTickets.getSelectionModel()
            .addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting()
                        && tblTickets.getSelectedRow() != -1) {
                    openSelectedTicketForAssignment();
                }
            });

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent event) {
                refreshFooterProfile();
                loadFilters();
            }
        });
    }

    private Connection openConnection() {
        return new clsConnections().setConnection();
    }

    private JScrollPane createPage() {
        JPanel page = new JPanel(
            new GridBagLayout()
        );

        page.setBackground(PAGE);
        page.setBorder(
            new EmptyBorder(42, 40, 48, 40)
        );

        JPanel heading = new JPanel(
            new GridBagLayout()
        );

        heading.setOpaque(false);

        JLabel title = new JLabel("All Tickets");

        title.setFont(
            new Font("Segoe UI", Font.BOLD, 36)
        );

        title.setForeground(INK);

        JLabel subtitle = new JLabel(
            "Monitor all submitted tickets, assignments, and progress."
        );

        subtitle.setFont(
            new Font("Segoe UI", Font.PLAIN, 17)
        );

        subtitle.setForeground(MUTED);

        add(
            heading,
            title,
            0, 0, 1,
            1.0, 0.0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.WEST,
            new Insets(0, 0, 5, 0)
        );

        add(
            heading,
            subtitle,
            0, 1, 1,
            1.0, 0.0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.WEST,
            new Insets(0, 0, 0, 0)
        );

        JPanel filterCard = new JPanel(
            new GridBagLayout()
        );

        filterCard.setBackground(Color.WHITE);
        filterCard.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(226, 232, 240)
                ),
                new EmptyBorder(20, 22, 20, 22)
            )
        );

        txtSearch.setFont(BODY);
        txtSearch.setPreferredSize(
            new Dimension(280, 44)
        );

        txtSearch.setToolTipText(
            "Search ticket number, title, or requester"
        );

        txtSearch.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(203, 213, 225)
                ),
                new EmptyBorder(0, 12, 0, 12)
            )
        );

        addFilter(
            filterCard,
            new JLabel("Search"),
            txtSearch,
            0
        );

        addFilter(
            filterCard,
            new JLabel("Status"),
            cbStatus,
            1
        );

        addFilter(
            filterCard,
            new JLabel("Priority"),
            cbPriority,
            2
        );

        addFilter(
            filterCard,
            new JLabel("Building"),
            cbBuilding,
            3
        );

        addFilter(
            filterCard,
            new JLabel("Technician"),
            cbTechnician,
            4
        );

        JButton clearButton = new JButton("Clear");

        clearButton.setFont(BOLD);
        clearButton.setForeground(TEAL);
        clearButton.setContentAreaFilled(false);
        clearButton.setBorderPainted(false);
        clearButton.setFocusPainted(false);

        clearButton.addActionListener(
            e -> clearFilters()
        );

        GridBagConstraints clearConstraints =
            new GridBagConstraints();

        clearConstraints.gridx = 5;
        clearConstraints.gridy = 1;
        clearConstraints.anchor =
            GridBagConstraints.SOUTHWEST;
        clearConstraints.insets =
            new Insets(0, 8, 0, 0);

        filterCard.add(
            clearButton,
            clearConstraints
        );

        add(
            page,
            filterCard,
            0, 1, 1,
            1.0, 0.0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.NORTHWEST,
            new Insets(0, 0, 22, 0)
        );

        JPanel tableCard = new JPanel(
            new BorderLayout()
        );

        tableCard.setBackground(Color.WHITE);
        tableCard.setBorder(
            BorderFactory.createLineBorder(
                new Color(226, 232, 240)
            )
        );

        JPanel tableTop = new JPanel(
            new BorderLayout()
        );

        tableTop.setBackground(Color.WHITE);
        tableTop.setBorder(
            new EmptyBorder(20, 22, 16, 22)
        );

        JLabel tableHeading = new JLabel(
            "Ticket overview"
        );

        tableHeading.setFont(
            new Font("Segoe UI", Font.BOLD, 20)
        );

        tableHeading.setForeground(INK);

        lblCount.setFont(BODY);
        lblCount.setForeground(MUTED);

        tableTop.add(
            tableHeading,
            BorderLayout.WEST
        );

        tableTop.add(
            lblCount,
            BorderLayout.EAST
        );

        tableCard.add(
            tableTop,
            BorderLayout.NORTH
        );

        tblTickets.setFont(
            new Font("Segoe UI", Font.PLAIN, 14)
        );

        tblTickets.setForeground(INK);
        tblTickets.setRowHeight(46);
        tblTickets.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        tblTickets.setShowVerticalLines(false);
        tblTickets.getTableHeader().setFont(
            new Font("Segoe UI", Font.BOLD, 13)
        );

        tblTickets.getTableHeader().setForeground(
            MUTED
        );

        tblTickets.getTableHeader().setBackground(
            new Color(248, 250, 252)
        );

        tblTickets.getColumnModel()
            .getColumn(0)
            .setPreferredWidth(45);

        tblTickets.getColumnModel()
            .getColumn(1)
            .setPreferredWidth(250);

        tblTickets.getColumnModel()
            .getColumn(2)
            .setPreferredWidth(170);

        tblTickets.getColumnModel()
            .getColumn(3)
            .setPreferredWidth(240);

        tblTickets.getColumnModel()
            .getColumn(4)
            .setPreferredWidth(90);

        tblTickets.getColumnModel()
            .getColumn(5)
            .setPreferredWidth(115);

        tblTickets.getColumnModel()
            .getColumn(6)
            .setPreferredWidth(170);

        JScrollPane tableScroll =
            new JScrollPane(tblTickets);

        tableScroll.setBorder(
            BorderFactory.createMatteBorder(
                1, 0, 0, 0,
                new Color(226, 232, 240)
            )
        );

        tableCard.add(
            tableScroll,
            BorderLayout.CENTER
        );
        

        add(
            page,
            tableCard,
            0, 2, 1,
            1.0, 1.0,
            GridBagConstraints.BOTH,
            GridBagConstraints.NORTHWEST,
            new Insets(0, 0, 0, 0)
        );

        JScrollPane scroll = new JScrollPane(page);

        scroll.setBorder(null);
        scroll.getViewport().setBackground(PAGE);
        scroll.getVerticalScrollBar()
            .setUnitIncrement(18);

        return scroll;
    }

    private void addFilter(
            JPanel panel,
            JLabel label,
            Component component,
            int column
    ) {
        label.setFont(
            new Font("Segoe UI", Font.BOLD, 13)
        );

        label.setForeground(MUTED);

        if (component instanceof JComboBox) {
            ((JComboBox<?>) component).setFont(BODY);
            component.setPreferredSize(
                new Dimension(160, 44)
            );
        }

        GridBagConstraints constraints =
            new GridBagConstraints();

        constraints.gridx = column;
        constraints.gridy = 0;
        constraints.anchor =
            GridBagConstraints.WEST;
        constraints.insets =
            new Insets(0, column == 0 ? 0 : 8, 5, 0);

        panel.add(label, constraints);

        constraints = new GridBagConstraints();
        constraints.gridx = column;
        constraints.gridy = 1;
        constraints.fill =
            GridBagConstraints.HORIZONTAL;
        constraints.weightx =
            column == 0 ? 2.0 : 1.0;

        constraints.insets = new Insets(
            0,
            column == 0 ? 0 : 8,
            0,
            0
        );

        panel.add(component, constraints);
    }
    
private void openSelectedTicketForAssignment() {
    int row = tblTickets.getSelectedRow();

    if (row == -1) {
        return;
    }

    String ticketText = String.valueOf(
        tableModel.getValueAt(row, 0)
    );

    int ticketId = Integer.parseInt(
        ticketText.replace("#", "")
    );

    if (!hasUnassignedProblems(ticketId)) {
    Window window =
        SwingUtilities.getWindowAncestor(this);

    if (window instanceof MainFrame) {
        ((MainFrame) window).openTicketDetails(
            ticketId
        );
    }

    return;
}

    Window window =
        SwingUtilities.getWindowAncestor(this);

    if (window instanceof MainFrame) {
        ((MainFrame) window).openAssignmentForTicket(
            ticketId
        );
    }
}

private boolean hasUnassignedProblems(int ticketId) {
    String sql = """
        SELECT EXISTS (
            SELECT 1
            FROM ticket_problem problem
            WHERE problem.ticket_id = ?
              AND NOT EXISTS (
                  SELECT 1
                  FROM ticket_assignment assignment
                  WHERE assignment.ticket_problem_id =
                        problem.ticket_problem_id
                    AND assignment.unassigned_at IS NULL
              )
        ) AS has_unassigned
        """;

    try (
        Connection connection = openConnection();
        PreparedStatement statement =
            connection.prepareStatement(sql)
    ) {
        statement.setInt(1, ticketId);

        try (ResultSet result =
                statement.executeQuery()) {

            if (result.next()) {
                return result.getBoolean(
                    "has_unassigned"
                );
            }
        }

    } catch (SQLException e) {
        JOptionPane.showMessageDialog(
            this,
            "Could not check ticket assignment: "
            + e.getMessage(),
            "Database Error",
            JOptionPane.ERROR_MESSAGE
        );
    }

    return false;
}

    private void loadFilters() {
        loadingFilters = true;

        try (Connection connection = openConnection()) {
            if (connection == null) {
                return;
            }

            loadChoiceList(
                connection,
                cbStatus,
                """
                SELECT ticket_status_id,
                       status_name
                FROM ticket_status
                ORDER BY ticket_status_id
                """,
                "All statuses"
            );

            loadChoiceList(
                connection,
                cbPriority,
                """
                SELECT ticket_priority_id,
                       priority_name
                FROM ticket_priority
                ORDER BY priority_rank,
                         priority_name
                """,
                "All priorities"
            );

            loadChoiceList(
                connection,
                cbBuilding,
                """
                SELECT building_id,
                       building_name
                FROM building
                ORDER BY building_name
                """,
                "All buildings"
            );

            loadChoiceList(
                connection,
                cbTechnician,
                """
                SELECT a.account_id,
                       CONCAT(
                           a.first_name,
                           ' ',
                           a.last_name
                       ) AS technician_name
                FROM account a
                JOIN role r
                    ON r.role_id = a.role_id
                WHERE r.role_name = 'Technician'
                  AND a.is_active = 1
                ORDER BY a.first_name,
                         a.last_name
                """,
                "All technicians"
            );

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Could not load ticket filters: "
                + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        } finally {
            loadingFilters = false;
        }

        loadTickets();
    }

    private void loadChoiceList(
            Connection connection,
            JComboBox<Choice> comboBox,
            String sql,
            String allText
    ) throws SQLException {

        comboBox.removeAllItems();
        comboBox.addItem(new Choice(-1, allText));

        try (
            PreparedStatement statement =
                connection.prepareStatement(sql);
            ResultSet result =
                statement.executeQuery()
        ) {
            while (result.next()) {
                comboBox.addItem(
                    new Choice(
                        result.getInt(1),
                        result.getString(2)
                    )
                );
            }
        }
    }

    private void loadTickets() {
        if (loadingFilters) {
            return;
        }

        Choice status =
            (Choice) cbStatus.getSelectedItem();

        Choice priority =
            (Choice) cbPriority.getSelectedItem();

        Choice building =
            (Choice) cbBuilding.getSelectedItem();

        Choice technician =
            (Choice) cbTechnician.getSelectedItem();

        if (status == null
                || priority == null
                || building == null
                || technician == null) {
            return;
        }

        tableModel.setRowCount(0);

        StringBuilder sql = new StringBuilder(
            """
            SELECT
                t.ticket_id,
                t.title,
                CONCAT(
                    requester.first_name,
                    ' ',
                    requester.last_name
                ) AS requester_name,
                CONCAT(
                    building.building_name,
                    ' - ',
                    floor.floor_name,
                    ' - ',
                    room.room_name
                ) AS location_name,
                priority.priority_name,
                ticket_status.status_name,
                GROUP_CONCAT(
                    DISTINCT CONCAT(
                        technician_account.first_name,
                        ' ',
                        technician_account.last_name
                    )
                    ORDER BY technician_account.first_name,
                             technician_account.last_name
                    SEPARATOR ', '
                ) AS technician_names
            FROM ticket t
            JOIN account requester
                ON requester.account_id =
                   t.requester_account_id
            JOIN location location_data
                ON location_data.location_id =
                   t.location_id
            JOIN building
                ON building.building_id =
                   location_data.building_id
            JOIN floor
                ON floor.floor_id =
                   location_data.floor_id
            JOIN room
                ON room.room_id =
                   location_data.room_id
            JOIN ticket_priority priority
                ON priority.ticket_priority_id =
                   t.ticket_priority_id
            JOIN ticket_status
                ON ticket_status.ticket_status_id =
                   t.ticket_status_id
            LEFT JOIN ticket_problem problem
                ON problem.ticket_id = t.ticket_id
            LEFT JOIN ticket_assignment assignment
                ON assignment.ticket_problem_id =
                   problem.ticket_problem_id
               AND assignment.unassigned_at IS NULL
            LEFT JOIN account technician_account
                ON technician_account.account_id =
                   assignment.technician_account_id
            WHERE 1 = 1
            """
        );

        java.util.ArrayList<Object> values =
            new java.util.ArrayList<>();

        String search = txtSearch.getText().trim();

        if (!search.isEmpty()) {
            sql.append(
                """
                 AND (
                    CAST(t.ticket_id AS CHAR) LIKE ?
                    OR t.title LIKE ?
                    OR CONCAT(
                        requester.first_name,
                        ' ',
                        requester.last_name
                    ) LIKE ?
                 )
                """
            );

            String searchValue = "%" + search + "%";

            values.add(searchValue);
            values.add(searchValue);
            values.add(searchValue);
        }

        if (status.getId() != -1) {
            sql.append(
                " AND t.ticket_status_id = ? "
            );

            values.add(status.getId());
        }

        if (priority.getId() != -1) {
            sql.append(
                " AND t.ticket_priority_id = ? "
            );

            values.add(priority.getId());
        }

        if (building.getId() != -1) {
            sql.append(
                " AND location_data.building_id = ? "
            );

            values.add(building.getId());
        }

        if (technician.getId() != -1) {
            sql.append(
                """
                 AND EXISTS (
                    SELECT 1
                    FROM ticket_problem technician_problem
                    JOIN ticket_assignment technician_assignment
                        ON technician_assignment.ticket_problem_id =
                           technician_problem.ticket_problem_id
                    WHERE technician_problem.ticket_id =
                          t.ticket_id
                      AND technician_assignment
                          .technician_account_id = ?
                      AND technician_assignment.unassigned_at
                          IS NULL
                 )
                """
            );

            values.add(technician.getId());
        }

        sql.append(
            """
            GROUP BY
                t.ticket_id,
                t.title,
                requester.first_name,
                requester.last_name,
                building.building_name,
                floor.floor_name,
                room.room_name,
                priority.priority_name,
                ticket_status.status_name
            ORDER BY t.updated_at DESC,
                     t.ticket_id DESC
            """
        );

        try (
            Connection connection = openConnection();
            PreparedStatement statement =
                connection.prepareStatement(
                    sql.toString()
                )
        ) {
            if (connection == null) {
                return;
            }

            for (int i = 0; i < values.size(); i++) {
                Object value = values.get(i);

                if (value instanceof Integer) {
                    statement.setInt(
                        i + 1,
                        (Integer) value
                    );
                } else {
                    statement.setString(
                        i + 1,
                        String.valueOf(value)
                    );
                }
            }

            try (ResultSet result =
                    statement.executeQuery()) {

                while (result.next()) {
                    String technicianName =
                        result.getString(
                            "technician_names"
                        );

                    if (technicianName == null
                            || technicianName.trim()
                                .isEmpty()) {
                        technicianName =
                            "Not assigned";
                    }

                    tableModel.addRow(
                        new Object[] {
                            "#" + result.getInt(
                                "ticket_id"
                            ),
                            result.getString("title"),
                            result.getString(
                                "requester_name"
                            ),
                            result.getString(
                                "location_name"
                            ),
                            result.getString(
                                "priority_name"
                            ),
                            result.getString(
                                "status_name"
                            ),
                            technicianName
                        }
                    );
                }
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Could not load tickets: "
                + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }

        int count = tableModel.getRowCount();

        lblCount.setText(
            count + " ticket"
            + (count == 1 ? "" : "s")
        );
    }

    private void clearFilters() {
        txtSearch.setText("");

        cbStatus.setSelectedIndex(0);
        cbPriority.setSelectedIndex(0);
        cbBuilding.setSelectedIndex(0);
        cbTechnician.setSelectedIndex(0);

        loadTickets();
    }

    private void showSelectedTicket() {
        int row = tblTickets.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Select a ticket first."
            );

            return;
        }

        String ticketText =
            String.valueOf(
                tableModel.getValueAt(row, 0)
            );

        int ticketId = Integer.parseInt(
            ticketText.replace("#", "")
        );

        showTicketDetails(ticketId);
    }

    private void showTicketDetails(int ticketId) {
        StringBuilder details = new StringBuilder();

        try (Connection connection = openConnection()) {
            if (connection == null) {
                return;
            }

            String ticketSql = """
                SELECT
                    t.title,
                    t.description,
                    t.date_created,
                    t.updated_at,
                    CONCAT(
                        requester.first_name,
                        ' ',
                        requester.last_name
                    ) AS requester_name,
                    requester.email,
                    CONCAT(
                        building.building_name,
                        ' - ',
                        floor.floor_name,
                        ' - ',
                        room.room_name
                    ) AS location_name,
                    priority.priority_name,
                    ticket_status.status_name
                FROM ticket t
                JOIN account requester
                    ON requester.account_id =
                       t.requester_account_id
                JOIN location location_data
                    ON location_data.location_id =
                       t.location_id
                JOIN building
                    ON building.building_id =
                       location_data.building_id
                JOIN floor
                    ON floor.floor_id =
                       location_data.floor_id
                JOIN room
                    ON room.room_id =
                       location_data.room_id
                JOIN ticket_priority priority
                    ON priority.ticket_priority_id =
                       t.ticket_priority_id
                JOIN ticket_status
                    ON ticket_status.ticket_status_id =
                       t.ticket_status_id
                WHERE t.ticket_id = ?
                """;

            try (
                PreparedStatement statement =
                    connection.prepareStatement(
                        ticketSql
                    )
            ) {
                statement.setInt(1, ticketId);

                try (ResultSet result =
                        statement.executeQuery()) {

                    if (result.next()) {
                        details.append(
                            "TICKET #"
                        );

                        details.append(ticketId)
                            .append("\n\nTitle: ")
                            .append(
                                result.getString("title")
                            )
                            .append("\nRequester: ")
                            .append(
                                result.getString(
                                    "requester_name"
                                )
                            )
                            .append("\nEmail: ")
                            .append(
                                result.getString("email")
                            )
                            .append("\nLocation: ")
                            .append(
                                result.getString(
                                    "location_name"
                                )
                            )
                            .append("\nPriority: ")
                            .append(
                                result.getString(
                                    "priority_name"
                                )
                            )
                            .append("\nStatus: ")
                            .append(
                                result.getString(
                                    "status_name"
                                )
                            )
                            .append("\nReported: ")
                            .append(
                                formatDate(
                                    result.getTimestamp(
                                        "date_created"
                                    )
                                )
                            )
                            .append("\nLast updated: ")
                            .append(
                                formatDate(
                                    result.getTimestamp(
                                        "updated_at"
                                    )
                                )
                            )
                            .append("\n\nDESCRIPTION\n")
                            .append(
                                safeText(
                                    result.getString(
                                        "description"
                                    )
                                )
                            );
                    }
                }
            }

            details.append("\n\nPROBLEMS AND ASSIGNMENTS\n");

            String problemsSql = """
                SELECT
                    problem_type.problem_name,
                    category.category_name,
                    problem_status.status_name,
                    problem.problem_description,
                    CONCAT(
                        COALESCE(
                            technician.first_name,
                            ''
                        ),
                        ' ',
                        COALESCE(
                            technician.last_name,
                            ''
                        )
                    ) AS technician_name
                FROM ticket_problem problem
                JOIN problem_type
                    ON problem_type.problem_type_id =
                       problem.problem_type_id
                JOIN problem_category category
                    ON category.problem_category_id =
                       problem_type.problem_category_id
                JOIN problem_status
                    ON problem_status.problem_status_id =
                       problem.problem_status_id
                LEFT JOIN ticket_assignment assignment
                    ON assignment.ticket_problem_id =
                       problem.ticket_problem_id
                   AND assignment.unassigned_at IS NULL
                LEFT JOIN account technician
                    ON technician.account_id =
                       assignment.technician_account_id
                WHERE problem.ticket_id = ?
                ORDER BY problem.ticket_problem_id
                """;

            try (
                PreparedStatement statement =
                    connection.prepareStatement(
                        problemsSql
                    )
            ) {
                statement.setInt(1, ticketId);

                try (ResultSet result =
                        statement.executeQuery()) {

                    while (result.next()) {
                        String technician =
                            result.getString(
                                "technician_name"
                            );

                        if (technician == null
                                || technician.trim()
                                    .isEmpty()) {
                            technician =
                                "Not assigned";
                        }

                        details.append("\n• ")
                            .append(
                                result.getString(
                                    "problem_name"
                                )
                            )
                            .append(" [")
                            .append(
                                result.getString(
                                    "category_name"
                                )
                            )
                            .append("]")
                            .append("\n  Status: ")
                            .append(
                                result.getString(
                                    "status_name"
                                )
                            )
                            .append("\n  Technician: ")
                            .append(technician)
                            .append("\n  Details: ")
                            .append(
                                safeText(
                                    result.getString(
                                        "problem_description"
                                    )
                                )
                            )
                            .append("\n");
                    }
                }
            }

            details.append("\nHISTORY\n");

            String historySql = """
                SELECT
                    history.changed_at,
                    old_status.status_name AS old_status,
                    new_status.status_name AS new_status,
                    history.resolution_note,
                    CONCAT(
                        COALESCE(account.first_name, ''),
                        ' ',
                        COALESCE(account.last_name, '')
                    ) AS changed_by
                FROM ticket_history history
                LEFT JOIN ticket_status old_status
                    ON old_status.ticket_status_id =
                       history.old_ticket_status_id
                JOIN ticket_status new_status
                    ON new_status.ticket_status_id =
                       history.new_ticket_status_id
                LEFT JOIN account
                    ON account.account_id =
                       history.changed_by_account_id
                WHERE history.ticket_id = ?
                ORDER BY history.changed_at ASC
                """;

            try (
                PreparedStatement statement =
                    connection.prepareStatement(
                        historySql
                    )
            ) {
                statement.setInt(1, ticketId);

                try (ResultSet result =
                        statement.executeQuery()) {

                    while (result.next()) {
                        String person =
                            result.getString("changed_by");

                        if (person == null
                                || person.trim().isEmpty()) {
                            person = "System";
                        }

                        details.append("\n• ")
                            .append(
                                formatDate(
                                    result.getTimestamp(
                                        "changed_at"
                                    )
                                )
                            )
                            .append("\n  ")
                            .append(person)
                            .append(": ")
                            .append(
                                safeText(
                                    result.getString(
                                        "old_status"
                                    )
                                )
                            )
                            .append(" → ")
                            .append(
                                result.getString(
                                    "new_status"
                                )
                            );

                        String note =
                            result.getString(
                                "resolution_note"
                            );

                        if (note != null
                                && !note.trim().isEmpty()) {
                            details.append("\n  Note: ")
                                .append(note);
                        }

                        details.append("\n");
                    }
                }
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Could not load ticket details: "
                + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        JTextArea textArea = new JTextArea(
            details.toString()
        );

        textArea.setEditable(false);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setFont(
            new Font("Segoe UI", Font.PLAIN, 14)
        );

        JScrollPane scroll = new JScrollPane(textArea);
        scroll.setPreferredSize(
            new Dimension(760, 560)
        );

        JOptionPane.showMessageDialog(
            this,
            scroll,
            "Ticket #" + ticketId + " details",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    private String safeText(String text) {
        if (text == null || text.trim().isEmpty()) {
            return "-";
        }

        return text;
    }

    private String formatDate(
            java.sql.Timestamp timestamp
    ) {
        if (timestamp == null) {
            return "-";
        }

        return new SimpleDateFormat(
            "dd MMM yyyy, hh:mm a"
        ).format(timestamp);
    }

    private JPanel createSidebar() {
        JPanel side = new JPanel(
            new GridBagLayout()
        );

        side.setBackground(NAVY);
        side.setBorder(
            new EmptyBorder(24, 18, 22, 18)
        );

        JPanel brand = new JPanel(
            new java.awt.FlowLayout(
                java.awt.FlowLayout.LEFT,
                12,
                0
            )
        );

        brand.setOpaque(false);

        JLabel logo = new JLabel(
            asset(
                "/resolvo/assets/resolvo_icon_white.png",
                42
            )
        );

        JLabel brandName = new JLabel("Resolvo");

        brandName.setFont(
            new Font("Segoe UI", Font.BOLD, 22)
        );

        brandName.setForeground(Color.WHITE);

        brand.add(logo);
        brand.add(brandName);

        add(
            side,
            brand,
            0, 0, 1,
            1.0, 0.0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.NORTHWEST,
            new Insets(0, 6, 42, 6)
        );

        JButton dashboard = navButton(
            "Dashboard",
            "/resolvo/assets/dashboard.png",
            false
        );

        dashboard.addActionListener(
            e -> go("ADMIN_DASHBOARD")
        );

        add(
            side,
            dashboard,
            0, 1, 1,
            1.0, 0.0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.NORTHWEST,
            new Insets(0, 0, 7, 0)
        );

        JButton tickets = navButton(
            "Tickets",
            "/resolvo/assets/my_tickets_selected.png",
            true
        );

        add(
            side,
            tickets,
            0, 2, 1,
            1.0, 0.0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.NORTHWEST,
            new Insets(0, 0, 7, 0)
        );

        JButton users = navButton(
            "Users",
            "/resolvo/assets/users.png",
            false
        );

        users.addActionListener(
            e -> go("ADMIN_USERS")
        );

        add(
            side,
            users,
            0, 3, 1,
            1.0, 0.0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.NORTHWEST,
            new Insets(0, 0, 7, 0)
        );
        
        JButton locations = navButton(
    "Locations",
    "/resolvo/assets/location.png",
    false
);

locations.addActionListener(
    e -> go("ADMIN_LOCATIONS")
);

add(
    side,
    locations,
    0, 4, 1,
    1.0, 0.0,
    GridBagConstraints.HORIZONTAL,
    GridBagConstraints.NORTHWEST,
    new Insets(0, 0, 7, 0)
);

        JPanel footer = new JPanel(
            new GridBagLayout()
        );

        footer.setOpaque(false);

        JSeparator separator = new JSeparator();
        separator.setForeground(
            new Color(41, 65, 91)
        );

        add(
            footer,
            separator,
            0, 0, 2,
            1.0, 0.0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.NORTHWEST,
            new Insets(0, 0, 18, 0)
        );

        footerAvatar = new JLabel();
        footerAvatar.setFont(
            new Font("Segoe UI", Font.BOLD, 13)
        );

        footerAvatar.setForeground(Color.WHITE);
        footerAvatar.setOpaque(true);
        footerAvatar.setBackground(
            new Color(42, 68, 97)
        );

        footerAvatar.setHorizontalAlignment(
            SwingConstants.CENTER
        );

        footerAvatar.setPreferredSize(
            new Dimension(42, 42)
        );

        add(
            footer,
            footerAvatar,
            0, 1, 1,
            0.0, 0.0,
            GridBagConstraints.NONE,
            GridBagConstraints.WEST,
            new Insets(0, 0, 0, 12)
        );

        JPanel profileText = new JPanel(
            new GridBagLayout()
        );

        profileText.setOpaque(false);

        footerName = new JLabel();
        footerName.setFont(BOLD);
        footerName.setForeground(Color.WHITE);

        footerRole = new JLabel();
        footerRole.setFont(BODY);
        footerRole.setForeground(
            new Color(172, 186, 202)
        );

        add(
            profileText,
            footerName,
            0, 0, 1,
            1.0, 0.0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.WEST,
            new Insets(0, 0, 2, 0)
        );

        add(
            profileText,
            footerRole,
            0, 1, 1,
            1.0, 0.0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.WEST,
            new Insets(0, 0, 0, 0)
        );

        add(
            footer,
            profileText,
            1, 1, 1,
            1.0, 0.0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.WEST,
            new Insets(0, 0, 0, 0)
        );

        add(
            side,
            footer,
            0, 5, 1,
            1.0, 1.0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.SOUTHWEST,
            new Insets(0, 6, 0, 6)
        );

        return side;
    }

    private JButton navButton(
            String text,
            String iconPath,
            boolean selected
    ) {
        JButton button = new JButton(text);

        button.setFont(
            new Font(
                "Segoe UI",
                selected ? Font.BOLD : Font.PLAIN,
                16
            )
        );

        button.setForeground(
            selected
                ? Color.WHITE
                : new Color(184, 198, 212)
        );

        button.setBackground(
            selected ? ACTIVE : NAVY
        );

        button.setIcon(asset(iconPath, 20));
        button.setIconTextGap(12);

        button.setContentAreaFilled(selected);
        button.setBorderPainted(false);
        button.setFocusPainted(false);

        button.setHorizontalAlignment(
            SwingConstants.LEFT
        );

        button.setBorder(
            new EmptyBorder(0, 16, 0, 10)
        );

        button.setPreferredSize(
            new Dimension(196, 50)
        );

        return button;
    }

    private void refreshFooterProfile() {
        footerAvatar.setText(
            UserSession.getInitials()
        );

        footerName.setText(
            UserSession.getFullName()
        );

        footerRole.setText(
            UserSession.getRoleName()
        );
    }

    private void go(String pageName) {
        Window window =
            SwingUtilities.getWindowAncestor(this);

        if (window instanceof MainFrame) {
            ((MainFrame) window).showPage(pageName);
        }
    }

    private ImageIcon asset(
            String path,
            int size
    ) {
        java.net.URL url =
            getClass().getResource(path);

        if (url == null) {
            return null;
        }

        ImageIcon source = new ImageIcon(url);

        return new ImageIcon(
            source.getImage().getScaledInstance(
                size,
                size,
                java.awt.Image.SCALE_SMOOTH
            )
        );
    }

    private void add(
            JPanel panel,
            Component component,
            int x,
            int y,
            int width,
            double weightX,
            double weightY,
            int fill,
            int anchor,
            Insets insets
    ) {
        GridBagConstraints constraints =
            new GridBagConstraints();

        constraints.gridx = x;
        constraints.gridy = y;
        constraints.gridwidth = width;
        constraints.weightx = weightX;
        constraints.weighty = weightY;
        constraints.fill = fill;
        constraints.anchor = anchor;
        constraints.insets = insets;

        panel.add(component, constraints);
    }
}