package resolvo.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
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
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import resolvo.database.clsConnections;

import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import resolvo.database.NotificationService;
import resolvo.database.UserSession;

public class AdministratorTicketDetailsPanel extends JPanel {

    private static final Color PAGE =
        new Color(246, 248, 251);

    private static final Color INK =
        new Color(22, 40, 63);

    private static final Color MUTED =
        new Color(100, 116, 139);

    private static final Color TEAL =
        new Color(13, 123, 125);

    private int selectedTicketId = -1;
    
private static class TechnicianChoice {

    private final int accountId;
    private final String label;

    public TechnicianChoice(
            int accountId,
            String label
    ) {
        this.accountId = accountId;
        this.label = label;
    }

    public int getAccountId() {
        return accountId;
    }

    @Override
    public String toString() {
        return label;
    }
}

    private final JLabel lblTitle =
        new JLabel("Ticket details");

    private final JLabel lblMeta =
        new JLabel("");

    private final JLabel lblStatus =
        new JLabel("");

    private final JLabel lblRequester =
        new JLabel("-");

    private final JLabel lblDepartment =
        new JLabel("-");

    private final JLabel lblLocation =
        new JLabel("-");

    private final JLabel lblPriority =
        new JLabel("-");

    private final JLabel lblReported =
        new JLabel("-");

    private final JTextArea txtDescription =
        new JTextArea();

    private final JPanel pnlProblems =
        new JPanel(new GridBagLayout());

    private final JPanel pnlHistory =
        new JPanel(new GridBagLayout());

    private final JButton btnAssignRemaining =
        new JButton("Assign remaining problems");

    public AdministratorTicketDetailsPanel() {
        setLayout(new BorderLayout());
        setBackground(PAGE);

        add(createPage(), BorderLayout.CENTER);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(
                    ComponentEvent event
            ) {
                loadTicket();
            }
        });
    }

    public void setTicketId(int ticketId) {
        selectedTicketId = ticketId;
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

        JButton btnBack = new JButton();
        
        loadIconButton("/resolvo/assets/arrow_back.png", btnBack, 40);
        
        btnBack.setCursor(
        Cursor.getPredefinedCursor(
            Cursor.HAND_CURSOR
        )
    );

        btnBack.addActionListener(
            e -> go("ADMIN_TICKETS")
        );

        lblTitle.setFont(
            new Font("Segoe UI", Font.BOLD, 32)
        );

        lblTitle.setForeground(INK);

        lblMeta.setFont(
            new Font("Segoe UI", Font.PLAIN, 16)
        );

        lblMeta.setForeground(MUTED);

        lblStatus.setFont(
            new Font("Segoe UI", Font.BOLD, 14)
        );

        lblStatus.setOpaque(true);

        GridBagConstraints constraints =
            new GridBagConstraints();

        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.anchor = GridBagConstraints.WEST;
        constraints.insets = new Insets(0, 0, 16, 0);

        heading.add(btnBack, constraints);

        constraints = new GridBagConstraints();

        constraints.gridx = 0;
        constraints.gridy = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.weightx = 1.0;

        heading.add(lblTitle, constraints);

        constraints = new GridBagConstraints();

        constraints.gridx = 0;
        constraints.gridy = 2;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.weightx = 1.0;
        constraints.insets = new Insets(5, 0, 0, 0);

        heading.add(lblMeta, constraints);

        constraints = new GridBagConstraints();

        constraints.gridx = 1;
        constraints.gridy = 1;
        constraints.gridheight = 2;
        constraints.anchor = GridBagConstraints.EAST;
        constraints.insets = new Insets(0, 20, 0, 0);

        heading.add(lblStatus, constraints);

        add(
            page,
            heading,
            0, 0, 1,
            1.0, 0.0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.NORTHWEST,
            new Insets(0, 0, 24, 0)
        );

        JPanel summaryCard = createCard();

        JLabel detailsTitle = sectionTitle("Details");

        txtDescription.setEditable(false);
        txtDescription.setFocusable(false);
        txtDescription.setLineWrap(true);
        txtDescription.setWrapStyleWord(true);
        txtDescription.setRows(3);
        txtDescription.setFont(
            new Font("Segoe UI", Font.PLAIN, 16)
        );

        txtDescription.setForeground(
            new Color(71, 85, 105)
        );

        txtDescription.setOpaque(false);
        txtDescription.setBorder(null);

        add(
            summaryCard,
            detailsTitle,
            0, 0, 1,
            1.0, 0.0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.WEST,
            new Insets(0, 0, 12, 0)
        );

        add(
            summaryCard,
            txtDescription,
            0, 1, 1,
            1.0, 0.0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.WEST,
            new Insets(0, 0, 20, 0)
        );

        add(
            summaryCard,
            new JSeparator(),
            0, 2, 1,
            1.0, 0.0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.WEST,
            new Insets(0, 0, 20, 0)
        );

        JPanel ticketInfo = new JPanel(
            new GridBagLayout()
        );

        ticketInfo.setOpaque(false);

        addInfoBlock(
            ticketInfo,
            "Requester",
            lblRequester,
            0
        );

        addInfoBlock(
            ticketInfo,
            "Department",
            lblDepartment,
            1
        );

        addInfoBlock(
            ticketInfo,
            "Location",
            lblLocation,
            2
        );

        addInfoBlock(
            ticketInfo,
            "Priority",
            lblPriority,
            3
        );

        addInfoBlock(
            ticketInfo,
            "Reported",
            lblReported,
            4
        );

        add(
            summaryCard,
            ticketInfo,
            0, 3, 1,
            1.0, 0.0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.WEST,
            new Insets(0, 0, 0, 0)
        );

        add(
            page,
            summaryCard,
            0, 1, 1,
            1.0, 0.0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.NORTHWEST,
            new Insets(0, 0, 24, 0)
        );

        JPanel problemsCard = createCard();

        add(
            problemsCard,
            sectionTitle("Problems and assignments"),
            0, 0, 1,
            1.0, 0.0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.WEST,
            new Insets(0, 0, 4, 0)
        );

        JLabel problemSubtitle = new JLabel(
            "View the technician and current status for each reported problem."
        );

        problemSubtitle.setFont(
            new Font("Segoe UI", Font.PLAIN, 15)
        );

        problemSubtitle.setForeground(MUTED);

        add(
            problemsCard,
            problemSubtitle,
            0, 1, 1,
            1.0, 0.0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.WEST,
            new Insets(0, 0, 16, 0)
        );

        add(
            problemsCard,
            new JSeparator(),
            0, 2, 1,
            1.0, 0.0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.WEST,
            new Insets(0, 0, 16, 0)
        );

        pnlProblems.setOpaque(false);

        add(
            problemsCard,
            pnlProblems,
            0, 3, 1,
            1.0, 0.0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.WEST,
            new Insets(0, 0, 18, 0)
        );

        btnAssignRemaining.setFont(
            new Font("Segoe UI", Font.BOLD, 15)
        );

        btnAssignRemaining.setForeground(Color.WHITE);
        btnAssignRemaining.setBackground(TEAL);
        btnAssignRemaining.setBorderPainted(false);
        btnAssignRemaining.setFocusPainted(false);

        btnAssignRemaining.addActionListener(
            e -> openAssignment()
        );

        add(
            problemsCard,
            btnAssignRemaining,
            0, 4, 1,
            0.0, 0.0,
            GridBagConstraints.NONE,
            GridBagConstraints.WEST,
            new Insets(0, 0, 0, 0)
        );

        add(
            page,
            problemsCard,
            0, 2, 1,
            1.0, 0.0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.NORTHWEST,
            new Insets(0, 0, 24, 0)
        );

        JPanel historyCard = createCard();

        add(
            historyCard,
            sectionTitle("Ticket history"),
            0, 0, 1,
            1.0, 0.0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.WEST,
            new Insets(0, 0, 4, 0)
        );

        JLabel historySubtitle = new JLabel(
            "Track assignment and status updates."
        );

        historySubtitle.setFont(
            new Font("Segoe UI", Font.PLAIN, 15)
        );

        historySubtitle.setForeground(MUTED);

        add(
            historyCard,
            historySubtitle,
            0, 1, 1,
            1.0, 0.0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.WEST,
            new Insets(0, 0, 16, 0)
        );

        add(
            historyCard,
            new JSeparator(),
            0, 2, 1,
            1.0, 0.0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.WEST,
            new Insets(0, 0, 16, 0)
        );

        pnlHistory.setOpaque(false);

        add(
            historyCard,
            pnlHistory,
            0, 3, 1,
            1.0, 0.0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.WEST,
            new Insets(0, 0, 0, 0)
        );

        add(
            page,
            historyCard,
            0, 3, 1,
            1.0, 1.0,
            GridBagConstraints.HORIZONTAL,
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
    
    public void loadIconButton(String filePath, JButton button, int size){
        java.net.URL iconUrl = getClass().getResource(
            filePath
        );
        
        if (iconUrl == null) {
            return;
        }
        
        javax.swing.ImageIcon original = new javax.swing.ImageIcon(iconUrl);
        
        int maxWidth = size;
        int maxHeight = size;

        double scale = Math.min(
            (double) maxWidth / original.getIconWidth(),
            (double) maxHeight / original.getIconHeight()
        );

        int width = (int) (original.getIconWidth() * scale);
        int height = (int) (original.getIconHeight() * scale);

        java.awt.Image resized = original.getImage().getScaledInstance(
            width,
            height,
            java.awt.Image.SCALE_SMOOTH
        );
        
        button.setIcon(new javax.swing.ImageIcon(resized));
    }

    private JPanel createCard() {
        JPanel card = new JPanel(
            new GridBagLayout()
        );

        card.setBackground(Color.WHITE);

        card.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(226, 232, 240)
                ),
                new EmptyBorder(28, 32, 28, 32)
            )
        );

        return card;
    }

    private JLabel sectionTitle(String text) {
        JLabel label = new JLabel(text);

        label.setFont(
            new Font("Segoe UI", Font.BOLD, 22)
        );

        label.setForeground(INK);

        return label;
    }

    private void addInfoBlock(
            JPanel panel,
            String heading,
            JLabel value,
            int column
    ) {
        JPanel block = new JPanel(
            new GridBagLayout()
        );

        block.setOpaque(false);

        JLabel label = new JLabel(heading);

        label.setFont(
            new Font("Segoe UI", Font.BOLD, 13)
        );

        label.setForeground(MUTED);

        value.setFont(
            new Font("Segoe UI Semibold", Font.PLAIN, 15)
        );

        value.setForeground(INK);

        add(
            block,
            label,
            0, 0, 1,
            1.0, 0.0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.WEST,
            new Insets(0, 0, 4, 0)
        );

        add(
            block,
            value,
            0, 1, 1,
            1.0, 0.0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.WEST,
            new Insets(0, 0, 0, 0)
        );

        add(
            panel,
            block,
            column, 0, 1,
            1.0, 0.0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.WEST,
            new Insets(0, column == 0 ? 0 : 16, 0, 0)
        );
    }

    private void loadTicket() {
        if (selectedTicketId == -1) {
            return;
        }

        String ticketSql = """
            SELECT
                t.title,
                t.description,
                t.date_created,
                CONCAT(
                    requester.first_name,
                    ' ',
                    requester.last_name
                ) AS requester_name,
                requester.email,
                COALESCE(
                    department.department_name,
                    '-'
                ) AS department_name,
                building.building_name,
                floor.floor_name,
                room.room_name,
                priority.priority_name,
                ticket_status.status_name
            FROM ticket t
            JOIN account requester
                ON requester.account_id =
                   t.requester_account_id
            LEFT JOIN department
                ON department.department_id =
                   requester.department_id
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
            Connection connection = openConnection();
            PreparedStatement statement =
                connection.prepareStatement(ticketSql)
        ) {
            statement.setInt(1, selectedTicketId);

            try (ResultSet result =
                    statement.executeQuery()) {

                if (!result.next()) {
                    return;
                }

                lblTitle.setText(
                    result.getString("title")
                );

                lblMeta.setText(
                    "#" + selectedTicketId
                    + " · "
                    + result.getString("building_name")
                    + " · "
                    + result.getString("floor_name")
                    + " · "
                    + result.getString("room_name")
                );

                txtDescription.setText(
                    safeText(
                        result.getString("description")
                    )
                );

                lblRequester.setText(
                    result.getString("requester_name")
                );

                lblDepartment.setText(
                    result.getString("department_name")
                );

                lblLocation.setText(
                    result.getString("room_name")
                );

                lblPriority.setText(
                    result.getString("priority_name")
                );

                lblReported.setText(
                    formatDate(
                        result.getTimestamp(
                            "date_created"
                        )
                    )
                );

                setStatusBadge(
                    result.getString("status_name")
                );
            }

            loadProblems(connection);
            loadHistory(connection);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadProblems(
            Connection connection
    ) throws SQLException {

        pnlProblems.removeAll();

        String sql = """
            SELECT
                problem.ticket_problem_id,
                problem_type.problem_name,
                category.category_name,
                problem_status.status_name,
                problem.problem_description,
                GROUP_CONCAT(
                    DISTINCT CONCAT(
                        technician.first_name,
                        ' ',
                        technician.last_name
                    )
                    SEPARATOR ', '
                ) AS technician_names,
                EXISTS (
                    SELECT 1
                    FROM ticket_assignment active_assignment
                    WHERE active_assignment.ticket_problem_id =
                          problem.ticket_problem_id
                      AND active_assignment.unassigned_at
                          IS NULL
                ) AS is_assigned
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
            GROUP BY
                problem.ticket_problem_id,
                problem_type.problem_name,
                category.category_name,
                problem_status.status_name,
                problem.problem_description
            ORDER BY problem.ticket_problem_id
            """;

        int row = 0;
        int unassignedCount = 0;

        try (
            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {
            statement.setInt(1, selectedTicketId);

            try (ResultSet result =
                    statement.executeQuery()) {

                while (result.next()) {
                    boolean assigned =
                        result.getBoolean("is_assigned");

                    if (!assigned) {
                        unassignedCount++;
                    }

                    pnlProblems.add(
                        createProblemRow(
                            result.getInt("ticket_problem_id"),
                            result.getString("problem_name"),
                            result.getString("category_name"),
                            result.getString("status_name"),
                            result.getString("technician_names"),
                            result.getString("problem_description"),
                            assigned
                        ),
                        createRowConstraints(row++)
                    );
                }
            }
        }

        btnAssignRemaining.setVisible(
            unassignedCount > 0
        );

        if (row == 0) {
            JLabel empty = new JLabel(
                "No problems were recorded for this ticket."
            );

            empty.setForeground(MUTED);

            pnlProblems.add(
                empty,
                createRowConstraints(0)
            );
        }

        pnlProblems.revalidate();
        pnlProblems.repaint();
    }

    private JPanel createProblemRow(
            int ticketProblemId,
            String problemName,
            String category,
            String status,
            String technicians,
            String details,
            boolean assigned
    ) {
        JPanel row = new JPanel(
            new GridBagLayout()
        );

        row.setBackground(
            new Color(248, 250, 252)
        );

        row.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(
                    0, 3, 0, 0, TEAL
                ),
                new EmptyBorder(14, 16, 14, 16)
            )
        );

        JLabel name = new JLabel(problemName);

        name.setFont(
            new Font("Segoe UI", Font.BOLD, 16)
        );

        name.setForeground(INK);

        JLabel info = new JLabel(
            category
            + " · "
            + (
                technicians == null
                || technicians.trim().isEmpty()
                    ? "Not assigned"
                    : technicians
            )
        );

        info.setFont(
            new Font("Segoe UI", Font.PLAIN, 14)
        );

        info.setForeground(MUTED);

        JLabel statusLabel = new JLabel(status);

        statusLabel.setFont(
            new Font("Segoe UI", Font.BOLD, 13)
        );

        statusLabel.setForeground(statusColor(status));

        JTextArea description = new JTextArea(
            safeText(details)
        );

        description.setEditable(false);
        description.setFocusable(false);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setFont(
            new Font("Segoe UI", Font.PLAIN, 14)
        );

        description.setForeground(
            new Color(71, 85, 105)
        );

        description.setOpaque(false);

        add(
            row,
            name,
            0, 0, 1,
            1.0, 0.0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.WEST,
            new Insets(0, 0, 4, 10)
        );

        add(
            row,
            statusLabel,
            1, 0, 1,
            0.0, 0.0,
            GridBagConstraints.NONE,
            GridBagConstraints.EAST,
            new Insets(0, 0, 4, 0)
        );

        add(
            row,
            info,
            0, 1, 2,
            1.0, 0.0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.WEST,
            new Insets(0, 0, 6, 0)
        );

        add(
            row,
            description,
            0, 2, 2,
            1.0, 0.0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.WEST,
            new Insets(0, 0, 0, 0)
        );
        
        if (assigned
                && !"Resolved".equalsIgnoreCase(status)) {

            JPanel actions = new JPanel(
                new java.awt.FlowLayout(
                    java.awt.FlowLayout.RIGHT,
                    8,
                    0
                )
            );

            actions.setOpaque(false);

            JButton btnReassign =
                new JButton("Reassign");

            btnReassign.setFont(
                new Font("Segoe UI", Font.BOLD, 13)
            );

            btnReassign.setForeground(Color.WHITE);
            btnReassign.setBackground(TEAL);
            btnReassign.setFocusPainted(false);

            btnReassign.addActionListener(
                event -> showReassignDialog(
                    ticketProblemId,
                    problemName
                )
            );

            JButton btnUnassign =
                new JButton("Unassign");

            btnUnassign.setFont(
                new Font("Segoe UI", Font.BOLD, 13)
            );

            btnUnassign.setForeground(Color.WHITE);
            btnUnassign.setBackground(
                new Color(190, 48, 48)
            );

            btnUnassign.setFocusPainted(false);

            btnUnassign.addActionListener(
                event -> showUnassignDialog(
                    ticketProblemId,
                    problemName
                )
            );

            actions.add(btnReassign);
            actions.add(btnUnassign);

            add(
                row,
                actions,
                0, 3, 2,
                1.0, 0.0,
                GridBagConstraints.HORIZONTAL,
                GridBagConstraints.EAST,
                new Insets(10, 0, 0, 0)
            );
        }
        
        return row;
    }
    
    private List<TechnicianChoice> loadTechnicians() {
    List<TechnicianChoice> technicians =
        new ArrayList<>();

    String sql = """
        SELECT
            account.account_id,
            account.first_name,
            account.last_name,
            COUNT(assignment.ticket_assignment_id)
                AS active_problems
        FROM account
        JOIN `role`
            ON role.role_id = account.role_id
        LEFT JOIN ticket_assignment assignment
            ON assignment.technician_account_id =
               account.account_id
           AND assignment.unassigned_at IS NULL
        WHERE role.role_name = 'Technician'
          AND account.is_active = 1
        GROUP BY
            account.account_id,
            account.first_name,
            account.last_name
        ORDER BY
            active_problems,
            account.last_name,
            account.first_name
        """;

    try (
        Connection connection = openConnection();
        PreparedStatement statement =
            connection.prepareStatement(sql);
        ResultSet result = statement.executeQuery()
    ) {
        while (result.next()) {
            technicians.add(
                new TechnicianChoice(
                    result.getInt("account_id"),
                    result.getString("first_name")
                    + " "
                    + result.getString("last_name")
                    + " ("
                    + result.getInt("active_problems")
                    + " active)"
                )
            );
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }

    return technicians;
}

private void showReassignDialog(
        int ticketProblemId,
        String problemName
) {
    JComboBox<TechnicianChoice> cbTechnicians =
        new JComboBox<>();

    for (TechnicianChoice technician :
            loadTechnicians()) {
        cbTechnicians.addItem(technician);
    }

    if (cbTechnicians.getItemCount() == 0) {
        JOptionPane.showMessageDialog(
            this,
            "There are no active technicians available."
        );
        return;
    }

    int choice = JOptionPane.showConfirmDialog(
        this,
        cbTechnicians,
        "Reassign: " + problemName,
        JOptionPane.OK_CANCEL_OPTION,
        JOptionPane.PLAIN_MESSAGE
    );

    if (choice != JOptionPane.OK_OPTION) {
        return;
    }

    TechnicianChoice technician =
        (TechnicianChoice)
            cbTechnicians.getSelectedItem();

    if (technician == null) {
        return;
    }

    reassignProblem(
        ticketProblemId,
        technician,
        problemName
    );
}

private void unassignProblem(
        int ticketProblemId,
        String problemName
) {
    try (Connection connection = openConnection()) {
        connection.setAutoCommit(false);

        try {
            int previousTechnicianId = -1;
            int assignmentId = -1;

            String activeAssignmentSql = """
                SELECT
                    assignment.ticket_assignment_id,
                    assignment.technician_account_id
                FROM ticket_assignment assignment
                JOIN ticket_problem problem
                    ON problem.ticket_problem_id =
                       assignment.ticket_problem_id
                JOIN problem_status status
                    ON status.problem_status_id =
                       problem.problem_status_id
                WHERE assignment.ticket_problem_id = ?
                  AND assignment.unassigned_at IS NULL
                  AND LOWER(status.status_name) <> 'resolved'
                FOR UPDATE
                """;

            try (
                PreparedStatement statement =
                    connection.prepareStatement(
                        activeAssignmentSql
                    )
            ) {
                statement.setInt(1, ticketProblemId);

                try (ResultSet result =
                        statement.executeQuery()) {

                    if (!result.next()) {
                        throw new SQLException(
                            "This problem is no longer "
                            + "actively assigned."
                        );
                    }

                    assignmentId = result.getInt(
                        "ticket_assignment_id"
                    );

                    previousTechnicianId = result.getInt(
                        "technician_account_id"
                    );
                }
            }

            String unassignSql = """
                UPDATE ticket_assignment
                SET unassigned_at = NOW()
                WHERE ticket_assignment_id = ?
                  AND unassigned_at IS NULL
                """;

            try (
                PreparedStatement statement =
                    connection.prepareStatement(
                        unassignSql
                    )
            ) {
                statement.setInt(1, assignmentId);

                if (statement.executeUpdate() != 1) {
                    throw new SQLException(
                        "Could not unassign this problem."
                    );
                }
            }

            connection.commit();

            NotificationService.notifyAccount(
                previousTechnicianId,
                selectedTicketId,
                "You were unassigned from ticket #"
                + selectedTicketId
                + ": "
                + problemName
            );

            JOptionPane.showMessageDialog(
                this,
                "Problem unassigned successfully."
            );

            loadTicket();

        } catch (SQLException e) {
            connection.rollback();
            throw e;
        }

    } catch (SQLException e) {
        e.printStackTrace();

        JOptionPane.showMessageDialog(
            this,
            "Could not unassign problem: "
            + e.getMessage(),
            "Database Error",
            JOptionPane.ERROR_MESSAGE
        );
    }
}

private void showUnassignDialog(
        int ticketProblemId,
        String problemName
) {
    int choice = JOptionPane.showConfirmDialog(
        this,
        "Unassign this problem?\n\n"
        + "Problem: " + problemName + "\n\n"
        + "It will return to the Admin Assign queue.",
        "Confirm unassignment",
        JOptionPane.YES_NO_OPTION,
        JOptionPane.WARNING_MESSAGE
    );

    if (choice != JOptionPane.YES_OPTION) {
        return;
    }

    unassignProblem(ticketProblemId, problemName);
}

private void reassignProblem(
        int ticketProblemId,
        TechnicianChoice technician,
        String problemName
) {
    int administratorId = UserSession.getAccountId();

    if (administratorId == -1) {
        JOptionPane.showMessageDialog(
            this,
            "Your session has expired. Please sign in again."
        );
        return;
    }

    try (Connection connection = openConnection()) {
        connection.setAutoCommit(false);

        try {
            String closeOldAssignmentSql = """
                UPDATE ticket_assignment
                SET unassigned_at = NOW()
                WHERE ticket_problem_id = ?
                  AND unassigned_at IS NULL
                """;

            try (
                PreparedStatement statement =
                    connection.prepareStatement(
                        closeOldAssignmentSql
                    )
            ) {
                statement.setInt(1, ticketProblemId);

                if (statement.executeUpdate() != 1) {
                    throw new SQLException(
                        "This problem no longer has an "
                        + "active assignment."
                    );
                }
            }

            String newAssignmentSql = """
                INSERT INTO ticket_assignment (
                    ticket_problem_id,
                    technician_account_id,
                    assigned_by_account_id,
                    assigned_at
                )
                VALUES (?, ?, ?, NOW())
                """;

            try (
                PreparedStatement statement =
                    connection.prepareStatement(
                        newAssignmentSql
                    )
            ) {
                statement.setInt(1, ticketProblemId);
                statement.setInt(
                    2,
                    technician.getAccountId()
                );
                statement.setInt(3, administratorId);

                statement.executeUpdate();
            }

            connection.commit();

            NotificationService.notifyAccount(
                technician.getAccountId(),
                selectedTicketId,
                "You were reassigned to ticket #"
                + selectedTicketId
                + ": "
                + problemName
            );

            JOptionPane.showMessageDialog(
                this,
                "Problem reassigned successfully."
            );

            loadTicket();

        } catch (SQLException e) {
            connection.rollback();
            throw e;
        }

    } catch (SQLException e) {
        e.printStackTrace();

        JOptionPane.showMessageDialog(
            this,
            "Could not reassign problem: "
            + e.getMessage(),
            "Database Error",
            JOptionPane.ERROR_MESSAGE
        );
    }
}

private void loadHistory(
        Connection connection
) throws SQLException {

    pnlHistory.removeAll();

    String sql = """
        SELECT
            history.changed_at AS occurred_at,
            CONCAT(
                COALESCE(
                    NULLIF(
                        CONCAT(
                            account.first_name,
                            ' ',
                            account.last_name
                        ),
                        ' '
                    ),
                    'System'
                ),
                ' changed ticket status to ',
                new_status.status_name
            ) AS event_title,
            CONCAT(
                COALESCE(
                    old_status.status_name,
                    'No previous status'
                ),
                ' → ',
                new_status.status_name,
                CASE
                    WHEN history.resolution_note IS NULL
                         OR TRIM(history.resolution_note) = ''
                    THEN ''
                    ELSE CONCAT(
                        ' · ',
                        history.resolution_note
                    )
                END
            ) AS event_details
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

        UNION ALL

        SELECT
            assignment.assigned_at AS occurred_at,
            CONCAT(
                COALESCE(
                    NULLIF(
                        CONCAT(
                            assigned_by.first_name,
                            ' ',
                            assigned_by.last_name
                        ),
                        ' '
                    ),
                    'System'
                ),
                ' assigned ',
                technician.first_name,
                ' ',
                technician.last_name,
                ' to ',
                problem_type.problem_name
            ) AS event_title,
            CONCAT(
                'Problem: ',
                problem_type.problem_name
            ) AS event_details
        FROM ticket_assignment assignment
        JOIN ticket_problem problem
            ON problem.ticket_problem_id =
               assignment.ticket_problem_id
        JOIN problem_type
            ON problem_type.problem_type_id =
               problem.problem_type_id
        JOIN account technician
            ON technician.account_id =
               assignment.technician_account_id
        LEFT JOIN account assigned_by
            ON assigned_by.account_id =
               assignment.assigned_by_account_id
        WHERE problem.ticket_id = ?

        UNION ALL

        SELECT
            assignment.unassigned_at AS occurred_at,
            CONCAT(
                technician.first_name,
                ' ',
                technician.last_name,
                ' was unassigned from ',
                problem_type.problem_name
            ) AS event_title,
            CONCAT(
                'Problem: ',
                problem_type.problem_name
            ) AS event_details
        FROM ticket_assignment assignment
        JOIN ticket_problem problem
            ON problem.ticket_problem_id =
               assignment.ticket_problem_id
        JOIN problem_type
            ON problem_type.problem_type_id =
               problem.problem_type_id
        JOIN account technician
            ON technician.account_id =
               assignment.technician_account_id
        WHERE problem.ticket_id = ?
          AND assignment.unassigned_at IS NOT NULL

        ORDER BY occurred_at ASC
        """;

    int row = 0;

    try (
        PreparedStatement statement =
            connection.prepareStatement(sql)
    ) {
        statement.setInt(1, selectedTicketId);
        statement.setInt(2, selectedTicketId);
        statement.setInt(3, selectedTicketId);

        try (ResultSet result =
                statement.executeQuery()) {

            while (result.next()) {
                pnlHistory.add(
                    createAuditHistoryRow(
                        result.getString("event_title"),
                        result.getString("event_details"),
                        result.getTimestamp("occurred_at")
                    ),
                    createRowConstraints(row++)
                );
            }
        }
    }

    if (row == 0) {
        JLabel empty = new JLabel(
            "No activity has been recorded yet."
        );

        empty.setForeground(MUTED);

        pnlHistory.add(
            empty,
            createRowConstraints(0)
        );
    }

    pnlHistory.revalidate();
    pnlHistory.repaint();
}

private JPanel createAuditHistoryRow(
        String titleText,
        String detailsText,
        java.sql.Timestamp occurredAt
) {
    JPanel row = new JPanel(
        new GridBagLayout()
    );

    row.setOpaque(false);

    JLabel title = new JLabel(titleText);

    title.setFont(
        new Font("Segoe UI", Font.BOLD, 15)
    );

    title.setForeground(INK);

    JLabel date = new JLabel(
        formatDate(occurredAt)
    );

    date.setFont(
        new Font("Segoe UI", Font.PLAIN, 13)
    );

    date.setForeground(MUTED);

    JLabel details = new JLabel(detailsText);

    details.setFont(
        new Font("Segoe UI", Font.PLAIN, 14)
    );

    details.setForeground(
        new Color(71, 85, 105)
    );

    add(
        row,
        title,
        0, 0, 1,
        1.0, 0.0,
        GridBagConstraints.HORIZONTAL,
        GridBagConstraints.WEST,
        new Insets(0, 14, 3, 0)
    );

    add(
        row,
        date,
        0, 1, 1,
        1.0, 0.0,
        GridBagConstraints.HORIZONTAL,
        GridBagConstraints.WEST,
        new Insets(0, 14, 5, 0)
    );

    add(
        row,
        details,
        0, 2, 1,
        1.0, 0.0,
        GridBagConstraints.HORIZONTAL,
        GridBagConstraints.WEST,
        new Insets(0, 14, 14, 0)
    );

    return row;
}

    private JPanel createHistoryRow(
            String changedBy,
            String oldStatus,
            String newStatus,
            String note,
            java.sql.Timestamp changedAt
    ) {
        JPanel row = new JPanel(
            new GridBagLayout()
        );

        row.setOpaque(false);

        JLabel title = new JLabel(
            safeText(changedBy)
            + " changed status to "
            + safeText(newStatus)
        );

        title.setFont(
            new Font("Segoe UI", Font.BOLD, 15)
        );

        title.setForeground(INK);

        JLabel date = new JLabel(
            formatDate(changedAt)
        );

        date.setFont(
            new Font("Segoe UI", Font.PLAIN, 13)
        );

        date.setForeground(MUTED);

        JLabel details = new JLabel(
            oldStatus == null
                ? safeText(note)
                : safeText(oldStatus)
                  + " → "
                  + safeText(newStatus)
                  + (
                      note == null || note.trim().isEmpty()
                          ? ""
                          : " · " + note
                  )
        );

        details.setFont(
            new Font("Segoe UI", Font.PLAIN, 14)
        );

        details.setForeground(
            new Color(71, 85, 105)
        );

        add(
            row,
            title,
            0, 0, 1,
            1.0, 0.0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.WEST,
            new Insets(0, 14, 3, 0)
        );

        add(
            row,
            date,
            0, 1, 1,
            1.0, 0.0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.WEST,
            new Insets(0, 14, 5, 0)
        );

        add(
            row,
            details,
            0, 2, 1,
            1.0, 0.0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.WEST,
            new Insets(0, 14, 0, 0)
        );

        return row;
    }

    private GridBagConstraints createRowConstraints(
            int row
    ) {
        GridBagConstraints constraints =
            new GridBagConstraints();

        constraints.gridx = 0;
        constraints.gridy = row;
        constraints.fill =
            GridBagConstraints.HORIZONTAL;

        constraints.weightx = 1.0;

        constraints.anchor =
            GridBagConstraints.NORTHWEST;

        constraints.insets =
            new Insets(0, 0, 12, 0);

        return constraints;
    }

    private void setStatusBadge(String status) {
        lblStatus.setText("  " + status + "  ");

        lblStatus.setBorder(
            BorderFactory.createEmptyBorder(
                7, 12, 7, 12
            )
        );

        if ("Resolved".equalsIgnoreCase(status)) {
            lblStatus.setForeground(
                new Color(42, 132, 71)
            );

            lblStatus.setBackground(
                new Color(225, 245, 230)
            );

        } else if ("In Progress".equalsIgnoreCase(status)) {
            lblStatus.setForeground(
                new Color(49, 93, 178)
            );

            lblStatus.setBackground(
                new Color(229, 238, 255)
            );

        } else if ("Open".equalsIgnoreCase(status)) {
            lblStatus.setForeground(
                new Color(166, 102, 0)
            );

            lblStatus.setBackground(
                new Color(255, 243, 224)
            );

        } else {
            lblStatus.setForeground(
                new Color(91, 105, 125)
            );

            lblStatus.setBackground(
                new Color(237, 240, 244)
            );
        }
    }

    private Color statusColor(String status) {
        if ("Resolved".equalsIgnoreCase(status)) {
            return new Color(42, 132, 71);
        }

        if ("In Progress".equalsIgnoreCase(status)) {
            return new Color(49, 93, 178);
        }

        if ("Open".equalsIgnoreCase(status)) {
            return new Color(166, 102, 0);
        }

        return MUTED;
    }

    private void openAssignment() {
        Window window =
            SwingUtilities.getWindowAncestor(this);

        if (window instanceof MainFrame) {
            ((MainFrame) window)
                .openAssignmentForTicket(
                    selectedTicketId
                );
        }
    }

    private void go(String pageName) {
        Window window =
            SwingUtilities.getWindowAncestor(this);

        if (window instanceof MainFrame) {
            ((MainFrame) window).showPage(pageName);
        }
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

        return new java.text.SimpleDateFormat(
            "dd MMM yyyy, hh:mm a"
        ).format(timestamp);
    }

    private void add(
            JPanel panel,
            java.awt.Component component,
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