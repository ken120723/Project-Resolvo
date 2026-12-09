/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package resolvo.ui;

import javax.swing.JButton;
import javax.swing.JLabel;
import resolvo.ui.components.TechnicianTicketRowPanel;

import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import resolvo.database.UserSession;
import resolvo.database.clsConnections;
import resolvo.ui.components.TechnicianProblemUpdatePanel;
import resolvo.ui.components.TechnicianProblemOverviewRowPanel;

import resolvo.database.NotificationService;

/**
 *
 * @author Ken
 */
public class TechnicianUpdateTicketPanel extends javax.swing.JPanel {
    
    private final List<TechnicianProblemUpdatePanel>
            updateProblemPanels = new ArrayList<>();

    /**
     * Creates new form RequesterNewTicketPanel
     */
    private final java.util.List<TechnicianTicketRowPanel> ticketRows =
        new java.util.ArrayList<>();
    
    private String selectedStatusFilter = "ALL";
    private String selectedPriorityFilter = "ALL";
    
    public TechnicianUpdateTicketPanel() {
        initComponents();
        loadLogo();
        loadIconButton("/resolvo/assets/my_tickets_selected.png", btnMyTickets, 20);
        loadIconButton("/resolvo/assets/history.png", btnHistory, 20);
        loadIconButton("/resolvo/assets/in_progress.png", ticketStatusBadge, 10);
        loadIconButton("/resolvo/assets/arrow_back.png", btnBackButton, 40);
        
        loadIcon("/resolvo/assets/history_dot.png", historyDot, 12);
        loadIcon("/resolvo/assets/history_dot.png", historyDot1, 12);
        loadIcon("/resolvo/assets/history_dot.png", historyDot2, 12);
        
        btnSaveUpdate.addActionListener(e -> saveProblemUpdates());

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent event) {
                refreshFooterProfile();
                loadSelectedTicket();
            }
        });
    }
    
private Connection openConnection() {
    return new clsConnections().setConnection();
}

private void loadSelectedTicket() {
    int ticketId = UserSession.getSelectedTicketId();
    int technicianId = UserSession.getAccountId();

    if (ticketId == -1 || technicianId == -1) {
        return;
    }

    String sql = """
        SELECT
            t.title,
            t.description,
            t.date_created,
            ts.status_name,
            priority.priority_name,
            requester.first_name,
            requester.last_name,
            department.department_name,
            building.building_name,
            floor.floor_name,
            room.room_name
        FROM ticket t
        JOIN ticket_status ts
            ON ts.ticket_status_id =
               t.ticket_status_id
        JOIN ticket_priority priority
            ON priority.ticket_priority_id =
               t.ticket_priority_id
        JOIN account requester
            ON requester.account_id =
               t.requester_account_id
        JOIN department
            ON department.department_id =
               requester.department_id
        JOIN location
            ON location.location_id = t.location_id
        JOIN building
            ON building.building_id =
               location.building_id
        JOIN floor
            ON floor.floor_id =
               location.floor_id
        JOIN room
            ON room.room_id =
               location.room_id
        WHERE t.ticket_id = ?
          AND EXISTS (
              SELECT 1
              FROM ticket_assignment assignment
              JOIN ticket_problem problem
                  ON problem.ticket_problem_id =
                     assignment.ticket_problem_id
              JOIN problem_status problem_status
                  ON problem_status.problem_status_id =
                     problem.problem_status_id
              WHERE problem.ticket_id = t.ticket_id
                AND assignment.technician_account_id = ?
                AND assignment.unassigned_at IS NULL
                AND LOWER(problem_status.status_name) <> 'resolved'
          )
        """;

    try (
        Connection connection = openConnection();
        PreparedStatement statement =
            connection.prepareStatement(sql)
    ) {
        statement.setInt(1, ticketId);
        statement.setInt(2, technicianId);

        try (ResultSet result =
                statement.executeQuery()) {

            if (!result.next()) {
                return;
            }

            jLabel1.setText(
                result.getString("title")
            );

            jTextArea1.setText(
                result.getString("description")
            );

            ticketStatusBadge.setText(
                result.getString("status_name")
            );

            priorityBadge.setText(
                result.getString("priority_name")
                + " Priority"
            );

            lblName.setText(
                result.getString("first_name")
                + " "
                + result.getString("last_name")
            );

            lblDepartment.setText(
                result.getString("department_name")
            );

            lblName1.setText(
                result.getString("room_name")
            );

            lblBuilding.setText(
                result.getString("building_name")
            );

            lblFloor.setText(
                result.getString("floor_name")
            );

            java.text.SimpleDateFormat format =
                new java.text.SimpleDateFormat(
                    "dd MMM, yyyy · hh:mm a"
                );

            lblName2.setText(
                format.format(
                    result.getTimestamp("date_created")
                )
            );
        }

        loadAllProblems(
            connection,
            ticketId,
            technicianId
        );

        loadMyProblemUpdates(
            connection,
            ticketId,
            technicianId
        );
        
        loadTicketHistory(
            connection,
            ticketId,
            technicianId
        );

    } catch (SQLException e) {
        e.printStackTrace();

        javax.swing.JOptionPane.showMessageDialog(
            this,
            "Could not load ticket: "
            + e.getMessage(),
            "Database Error",
            javax.swing.JOptionPane.ERROR_MESSAGE
        );
    }
}

private void loadAllProblems(
        Connection connection,
        int ticketId,
        int technicianId
) throws SQLException {

    pnlAllProblemsList.removeAll();

    String sql = """
        SELECT
            problem.ticket_problem_id,
            problem_type.problem_name,
            category.category_name,
            problem_status.status_name,
            problem.problem_description,
            technician.account_id AS technician_id,
            technician.first_name,
            technician.last_name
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

    int row = 0;

    try (
        PreparedStatement statement =
            connection.prepareStatement(sql)
    ) {
        statement.setInt(1, ticketId);

        try (ResultSet result =
                statement.executeQuery()) {

            while (result.next()) {
                TechnicianProblemOverviewRowPanel panel =
                    new TechnicianProblemOverviewRowPanel();

                String technicianName =
                    result.getString("first_name");

                if (technicianName == null) {
                    technicianName = "Not assigned yet";
                } else {
                    technicianName += " "
                        + result.getString("last_name");
                }

                panel.setProblemData(
                    result.getString("problem_name"),
                    result.getString("category_name"),
                    technicianName,
                    displayStatus(
                        result.getString("status_name")
                    ),
                    safeText(
                        result.getString(
                            "problem_description"
                        )
                    )
                );

                panel.isProblemAssigned(
                    result.getInt("technician_id")
                    == technicianId
                );

                java.awt.GridBagConstraints constraints =
                    new java.awt.GridBagConstraints();

                constraints.gridx = 0;
                constraints.gridy = row++;
                constraints.fill =
                    java.awt.GridBagConstraints.HORIZONTAL;
                constraints.weightx = 1.0;
                constraints.insets =
                    new java.awt.Insets(0, 0, 12, 0);

                pnlAllProblemsList.add(
                    panel,
                    constraints
                );
            }
        }
    }

    pnlAllProblemsList.revalidate();
    pnlAllProblemsList.repaint();
}

private void loadMyProblemUpdates(
        Connection connection,
        int ticketId,
        int technicianId
) throws SQLException {

    pnlProblemUpdatesList.removeAll();
    updateProblemPanels.clear();

    String sql = """
        SELECT
            problem.ticket_problem_id,
            problem_type.problem_name,
            category.category_name,
            problem_status.status_name
        FROM ticket_assignment assignment
        JOIN ticket_problem problem
            ON problem.ticket_problem_id =
               assignment.ticket_problem_id
        JOIN problem_type
            ON problem_type.problem_type_id =
               problem.problem_type_id
        JOIN problem_category category
            ON category.problem_category_id =
               problem_type.problem_category_id
        JOIN problem_status
            ON problem_status.problem_status_id =
               problem.problem_status_id
        WHERE problem.ticket_id = ?
          AND assignment.technician_account_id = ?
          AND assignment.unassigned_at IS NULL
          AND LOWER(problem_status.status_name) <> 'resolved'
        ORDER BY problem.ticket_problem_id
        """;

    int row = 0;

    try (
        PreparedStatement statement =
            connection.prepareStatement(sql)
    ) {
        statement.setInt(1, ticketId);
        statement.setInt(2, technicianId);

        try (ResultSet result =
                statement.executeQuery()) {

            while (result.next()) {
                TechnicianProblemUpdatePanel panel =
                    new TechnicianProblemUpdatePanel();

                panel.setDatabaseData(
                    result.getInt("ticket_problem_id"),
                    result.getString("problem_name"),
                    result.getString("category_name"),
                    result.getString("status_name"),
                    ""
                );

                java.awt.GridBagConstraints constraints =
                    new java.awt.GridBagConstraints();

                constraints.gridx = 0;
                constraints.gridy = row++;
                constraints.fill =
                    java.awt.GridBagConstraints.HORIZONTAL;
                constraints.weightx = 1.0;
                constraints.insets =
                    new java.awt.Insets(0, 0, 16, 0);

                pnlProblemUpdatesList.add(
                    panel,
                    constraints
                );

                updateProblemPanels.add(panel);
            }
        }
    }
    
    int editableProblemCount = updateProblemPanels.size();
    
    Ownership.setText(
        editableProblemCount == 0
            ? "No active problems assigned to you"
            : editableProblemCount + " active problem"
              + (editableProblemCount == 1 ? "" : "s")
              + " assigned to you"
    );
    
    btnSaveUpdate.setEnabled(editableProblemCount > 0);

    pnlProblemUpdatesList.revalidate();
    pnlProblemUpdatesList.repaint();
}

private void loadTicketHistory(
        Connection connection,
        int ticketId,
        int technicianId
) throws SQLException {

    pnlHistoryList.removeAll();

    String sql = """
        SELECT
            t.date_created AS event_at,
            'Ticket created' AS event_title,
            CONCAT(
                'Created by ',
                requester.first_name,
                ' ',
                requester.last_name
            ) AS event_details
        FROM ticket t
        JOIN account requester
            ON requester.account_id =
               t.requester_account_id
        WHERE t.ticket_id = ?

        UNION ALL

        SELECT
            assignment.assigned_at AS event_at,
            CONCAT(
                'You were assigned: ',
                problem_type.problem_name
            ) AS event_title,
            CONCAT(
                'Assigned by ',
                COALESCE(
                    CONCAT(
                        assigned_by.first_name,
                        ' ',
                        assigned_by.last_name
                    ),
                    'an administrator'
                )
            ) AS event_details
        FROM ticket_assignment assignment
        JOIN ticket_problem problem
            ON problem.ticket_problem_id =
               assignment.ticket_problem_id
        JOIN problem_type
            ON problem_type.problem_type_id =
               problem.problem_type_id
        LEFT JOIN account assigned_by
            ON assigned_by.account_id =
               assignment.assigned_by_account_id
        WHERE problem.ticket_id = ?
          AND assignment.technician_account_id = ?

        UNION ALL

        SELECT
            assignment.unassigned_at AS event_at,
            CONCAT(
                'You were unassigned: ',
                problem_type.problem_name
            ) AS event_title,
            'This problem was reassigned by an administrator.'
                AS event_details
        FROM ticket_assignment assignment
        JOIN ticket_problem problem
            ON problem.ticket_problem_id =
               assignment.ticket_problem_id
        JOIN problem_type
            ON problem_type.problem_type_id =
               problem.problem_type_id
        WHERE problem.ticket_id = ?
          AND assignment.technician_account_id = ?
          AND assignment.unassigned_at IS NOT NULL

        UNION ALL

        SELECT
            history.changed_at AS event_at,
            CONCAT(
                COALESCE(
                    CONCAT(
                        changed_by.first_name,
                        ' ',
                        changed_by.last_name
                    ),
                    'System'
                ),
                ' changed ticket status to ',
                new_status.status_name
            ) AS event_title,
            COALESCE(
                history.resolution_note,
                'No additional note.'
            ) AS event_details
        FROM ticket_history history
        JOIN ticket_status new_status
            ON new_status.ticket_status_id =
               history.new_ticket_status_id
        LEFT JOIN account changed_by
            ON changed_by.account_id =
               history.changed_by_account_id
        WHERE history.ticket_id = ?

        ORDER BY event_at DESC
        """;

    int row = 0;

    try (
        PreparedStatement statement =
            connection.prepareStatement(sql)
    ) {
        statement.setInt(1, ticketId);
        statement.setInt(2, ticketId);
        statement.setInt(3, technicianId);
        statement.setInt(4, ticketId);
        statement.setInt(5, technicianId);
        statement.setInt(6, ticketId);

        try (ResultSet result =
                statement.executeQuery()) {

            while (result.next()) {
                java.awt.GridBagConstraints constraints =
                    new java.awt.GridBagConstraints();

                constraints.gridx = 0;
                constraints.gridy = row++;
                constraints.fill =
                    java.awt.GridBagConstraints.HORIZONTAL;
                constraints.weightx = 1.0;
                constraints.insets =
                    new java.awt.Insets(0, 0, 16, 0);

                pnlHistoryList.add(
                    createTicketHistoryRow(
                        result.getString("event_title"),
                        result.getString("event_details"),
                        result.getTimestamp("event_at")
                    ),
                    constraints
                );
            }
        }
    }

    if (row == 0) {
        javax.swing.JLabel empty =
            new javax.swing.JLabel(
                "No history has been recorded yet."
            );

        empty.setForeground(
            new java.awt.Color(100, 116, 139)
        );

        pnlHistoryList.add(empty);
    }

    pnlHistoryList.revalidate();
    pnlHistoryList.repaint();
}

private javax.swing.JPanel createTicketHistoryRow(
        String title,
        String details,
        java.sql.Timestamp eventAt
) {
    javax.swing.JPanel row =
        new javax.swing.JPanel(
            new java.awt.GridBagLayout()
        );

    row.setBackground(java.awt.Color.white);

    javax.swing.JLabel dot =
        new javax.swing.JLabel("•");

    dot.setFont(
        new java.awt.Font(
            "Segoe UI",
            java.awt.Font.BOLD,
            24
        )
    );

    dot.setForeground(
        new java.awt.Color(17, 124, 128)
    );

    javax.swing.JPanel text =
        new javax.swing.JPanel();

    text.setBackground(java.awt.Color.white);

    text.setLayout(
        new javax.swing.BoxLayout(
            text,
            javax.swing.BoxLayout.Y_AXIS
        )
    );

    javax.swing.JLabel titleLabel =
        new javax.swing.JLabel(title);

    titleLabel.setFont(
        new java.awt.Font(
            "Segoe UI Semibold",
            java.awt.Font.PLAIN,
            16
        )
    );

    titleLabel.setForeground(
        new java.awt.Color(18, 36, 59)
    );

    javax.swing.JLabel detailsLabel =
        new javax.swing.JLabel(details);

    detailsLabel.setFont(
        new java.awt.Font(
            "Segoe UI",
            java.awt.Font.PLAIN,
            14
        )
    );

    detailsLabel.setForeground(
        new java.awt.Color(100, 116, 139)
    );

    javax.swing.JLabel dateLabel =
        new javax.swing.JLabel(
            new java.text.SimpleDateFormat(
                "dd MMM, yyyy · hh:mm a"
            ).format(eventAt)
        );

    dateLabel.setFont(
        new java.awt.Font(
            "Segoe UI",
            java.awt.Font.PLAIN,
            14
        )
    );

    dateLabel.setForeground(
        new java.awt.Color(100, 116, 139)
    );

    text.add(titleLabel);
    text.add(detailsLabel);
    text.add(dateLabel);

    java.awt.GridBagConstraints constraints =
        new java.awt.GridBagConstraints();

    constraints.gridx = 0;
    constraints.gridy = 0;
    constraints.anchor =
        java.awt.GridBagConstraints.NORTHWEST;

    constraints.insets =
        new java.awt.Insets(0, 0, 0, 10);

    row.add(dot, constraints);

    constraints = new java.awt.GridBagConstraints();

    constraints.gridx = 1;
    constraints.gridy = 0;
    constraints.fill =
        java.awt.GridBagConstraints.HORIZONTAL;

    constraints.weightx = 1.0;

    row.add(text, constraints);

    return row;
}

private String buildHistoryNote() {
    StringBuilder notes = new StringBuilder();

    for (TechnicianProblemUpdatePanel panel : updateProblemPanels) {
        String note = panel.getResolutionNote();

        if (!note.isEmpty()) {
            if (notes.length() > 0) {
                notes.append("\n\n");
            }

            notes.append(note);
        }
    }

    return notes.length() == 0
            ? "Technician updated assigned problems."
            : notes.toString();
}

private void saveProblemUpdates() {
    int ticketId = UserSession.getSelectedTicketId();
    int technicianId = UserSession.getAccountId();

    if (ticketId == -1 || technicianId == -1) {
        return;
    }

    for (TechnicianProblemUpdatePanel panel :
            updateProblemPanels) {

        if ("Resolved".equals(
                panel.getSelectedStatusName()
            )
            && panel.getResolutionNote().isEmpty()) {

            javax.swing.JOptionPane.showMessageDialog(
                this,
                "Enter a resolution note before "
                + "marking a problem as Resolved."
            );

            return;
        }
    }

    try (Connection connection = openConnection()) {
        connection.setAutoCommit(false);

        try {
            for (TechnicianProblemUpdatePanel panel :
                    updateProblemPanels) {

                int problemStatusId = findStatusId(
                    connection,
                    "problem_status",
                    "problem_status_id",
                    panel.getSelectedStatusName()
                );

                String sql = """
                    UPDATE ticket_problem problem
                    SET problem_status_id = ?,
                        resolved_at = CASE
                            WHEN ? = (
                                SELECT problem_status_id
                                FROM problem_status
                                WHERE status_name = 'Resolved'
                                LIMIT 1
                            ) THEN COALESCE(resolved_at, NOW())
                            ELSE NULL
                        END
                    WHERE problem.ticket_problem_id = ?
                      AND problem.problem_status_id <> (
                          SELECT problem_status_id
                          FROM problem_status
                          WHERE status_name = 'Resolved'
                          LIMIT 1
                      )
                      AND EXISTS (
                          SELECT 1
                          FROM ticket_assignment assignment
                          WHERE assignment.ticket_problem_id =
                                problem.ticket_problem_id
                            AND assignment.technician_account_id = ?
                            AND assignment.unassigned_at IS NULL
                      )
                    """;

                try (
                    PreparedStatement statement =
                        connection.prepareStatement(sql)
                ) {
                    statement.setInt(1, problemStatusId);
                    statement.setInt(2, problemStatusId);
                    statement.setInt(3, panel.getTicketProblemId());
                    statement.setInt(4, technicianId);

                    if (statement.executeUpdate() != 1) {
                        throw new SQLException(
                            "This problem was already resolved or reassigned. "
                            + "Reload the ticket and try again."
                        );
                    }
                }
            }

            int oldTicketStatusId =
                getCurrentTicketStatusId(
                    connection,
                    ticketId
                );

            String overallStatus =
                calculateTicketStatus(
                    connection,
                    ticketId
                );

            int newTicketStatusId = findStatusId(
                connection,
                "ticket_status",
                "ticket_status_id",
                overallStatus
            );

            try (
                PreparedStatement statement =
                    connection.prepareStatement(
                        """
                        UPDATE ticket
                        SET ticket_status_id = ?,
                            updated_at = NOW()
                        WHERE ticket_id = ?
                        """
                    )
            ) {
                statement.setInt(
                    1,
                    newTicketStatusId
                );

                statement.setInt(2, ticketId);

                statement.executeUpdate();
            }

            if (oldTicketStatusId != newTicketStatusId) {
                try (
                    PreparedStatement statement =
                        connection.prepareStatement(
                            """
                            INSERT INTO ticket_history (
                                ticket_id,
                                changed_by_account_id,
                                old_ticket_status_id,
                                new_ticket_status_id,
                                resolution_note,
                                changed_at
                            )
                            VALUES (?, ?, ?, ?, ?, NOW())
                            """
                        )
                ) {
                    statement.setInt(1, ticketId);
                    statement.setInt(2, technicianId);

                    statement.setInt(
                        3,
                        oldTicketStatusId
                    );

                    statement.setInt(
                        4,
                        newTicketStatusId
                    );

                    statement.setString(
                        5,
                        buildHistoryNote()
                    );

                    statement.executeUpdate();
                }
            }

            connection.commit();
            
            if ("Resolved".equalsIgnoreCase(overallStatus)) {
                NotificationService.notifyRequester(
                    ticketId,
                    "Your ticket #" + ticketId
                    + " has been resolved by a technician."
                );
            }

            javax.swing.JOptionPane.showMessageDialog(
                this,
                "Problem updates saved."
            );

            loadSelectedTicket();
            
            java.awt.Window window = javax.swing.SwingUtilities.getWindowAncestor(this);

            if (window instanceof MainFrame) {
                ((MainFrame) window).showPage("TECHNICIAN_TICKETS");
            }

        } catch (SQLException e) {
            connection.rollback();
            throw e;
        }

    } catch (SQLException e) {
        e.printStackTrace();

        javax.swing.JOptionPane.showMessageDialog(
            this,
            "Could not save updates: "
            + e.getMessage(),
            "Database Error",
            javax.swing.JOptionPane.ERROR_MESSAGE
        );
    }
}

private void refreshFooterProfile() {
    lblAvatar.setText(UserSession.getInitials());
    lblUserName.setText(UserSession.getFullName());
    lblRole.setText(UserSession.getRoleName());

    lblAvatar.revalidate();
    lblAvatar.repaint();
}

private int findStatusId(
        Connection connection,
        String table,
        String idColumn,
        String statusName
) throws SQLException {

    String sql =
        "SELECT " + idColumn
        + " FROM " + table
        + " WHERE status_name = ?";

    try (
        PreparedStatement statement =
            connection.prepareStatement(sql)
    ) {
        statement.setString(1, statusName);

        try (ResultSet result =
                statement.executeQuery()) {

            if (result.next()) {
                return result.getInt(idColumn);
            }
        }
    }

    throw new SQLException(
        "Missing status: " + statusName
    );
}

private int getCurrentTicketStatusId(
        Connection connection,
        int ticketId
) throws SQLException {

    try (
        PreparedStatement statement =
            connection.prepareStatement(
                """
                SELECT ticket_status_id
                FROM ticket
                WHERE ticket_id = ?
                """
            )
    ) {
        statement.setInt(1, ticketId);

        try (ResultSet result =
                statement.executeQuery()) {

            if (result.next()) {
                return result.getInt(
                    "ticket_status_id"
                );
            }
        }
    }

    throw new SQLException("Ticket not found.");
}

private String calculateTicketStatus(
        Connection connection,
        int ticketId
) throws SQLException {

    String sql = """
        SELECT
            SUM(
                CASE
                    WHEN status.status_name = 'Resolved'
                    THEN 1
                    ELSE 0
                END
            ) AS resolved_count,
            COUNT(*) AS total_count
        FROM ticket_problem problem
        JOIN problem_status status
            ON status.problem_status_id =
               problem.problem_status_id
        WHERE problem.ticket_id = ?
        """;

    try (
        PreparedStatement statement =
            connection.prepareStatement(sql)
    ) {
        statement.setInt(1, ticketId);

        try (ResultSet result =
                statement.executeQuery()) {

            if (result.next()) {
                int resolved =
                    result.getInt("resolved_count");

                int total =
                    result.getInt("total_count");

                if (total > 0 && resolved == total) {
                    return "Resolved";
                }
            }
        }
    }

    return "In Progress";
}

private String displayStatus(String status) {
    if ("In Progress".equalsIgnoreCase(status)) {
        return "In progress";
    }

    return status;
}

private String safeText(String text) {
    if (text == null || text.trim().isEmpty()) {
        return "";
    }

    return text;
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
    
    public void loadLogo(){
        java.net.URL logoUrl = getClass().getResource(
            "/resolvo/assets/resolvo_icon_white.png"
        );
        
        if (logoUrl == null) {
            return;
        }
        
        javax.swing.ImageIcon original = new javax.swing.ImageIcon(logoUrl);
        
        int maxWidth = 40;
        int maxHeight = 40;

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
        
        lblImage.setIcon(new javax.swing.ImageIcon(resized));
    }
    
    public void loadIcon(String path, JLabel lbl, int size){
        java.net.URL logoUrl = getClass().getResource(
            path
        );
        
        if (logoUrl == null) {
            return;
        }
        
        javax.swing.ImageIcon original = new javax.swing.ImageIcon(logoUrl);
        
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
        
        lbl.setIcon(new javax.swing.ImageIcon(resized));
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        buttonGroup1 = new javax.swing.ButtonGroup();
        groupTicketFilter = new javax.swing.ButtonGroup();
        groupPriorityFIlter = new javax.swing.ButtonGroup();
        splitRequester = new javax.swing.JSplitPane();
        pnlSidebar = new javax.swing.JPanel();
        pnlBrand = new javax.swing.JPanel();
        lblImage = new javax.swing.JLabel();
        lblBrandName = new javax.swing.JLabel();
        pnlNavButtons = new javax.swing.JPanel();
        btnMyTickets = new javax.swing.JButton();
        btnHistory = new javax.swing.JButton();
        pnlNavSpacer = new javax.swing.JPanel();
        pnlFooter = new javax.swing.JPanel();
        jSeparator1 = new javax.swing.JSeparator();
        lblAvatar = new javax.swing.JLabel();
        pnlUserText = new javax.swing.JPanel();
        lblUserName = new javax.swing.JLabel();
        lblRole = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        pnlTicketPage = new javax.swing.JPanel();
        pnlMainContent = new javax.swing.JPanel();
        pnlTicketHeader = new javax.swing.JPanel();
        btnBackButton = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        pnlTicketBadge = new javax.swing.JPanel();
        ticketStatusBadge = new javax.swing.JButton();
        priorityBadge = new javax.swing.JButton();
        Ownership = new javax.swing.JButton();
        pnlColumns = new javax.swing.JPanel();
        pnlLeftColumn = new javax.swing.JPanel();
        pnlDetailsCard = new javax.swing.JPanel();
        lblDetailsHeading = new javax.swing.JLabel();
        jTextArea1 = new javax.swing.JTextArea();
        jSeparator2 = new javax.swing.JSeparator();
        pnlTicketInfo = new javax.swing.JPanel();
        pnlRequesterInfo = new javax.swing.JPanel();
        lblRequester = new javax.swing.JLabel();
        lblName = new javax.swing.JLabel();
        lblDepartment = new javax.swing.JLabel();
        pnlLocationInfo = new javax.swing.JPanel();
        lblRequester1 = new javax.swing.JLabel();
        lblName1 = new javax.swing.JLabel();
        lblBuilding = new javax.swing.JLabel();
        lblFloor = new javax.swing.JLabel();
        pnlReportedInfo = new javax.swing.JPanel();
        pnlRequesterInfo3 = new javax.swing.JPanel();
        lblRequester2 = new javax.swing.JLabel();
        lblName2 = new javax.swing.JLabel();
        pnlAllProblemsCard = new javax.swing.JPanel();
        lblAllProblemsHeading = new javax.swing.JLabel();
        lblAllProblemsSubtitle = new javax.swing.JLabel();
        pnlAllProblemsList = new javax.swing.JPanel();
        problem1 = new resolvo.ui.components.TechnicianProblemOverviewRowPanel();
        problem2 = new resolvo.ui.components.TechnicianProblemOverviewRowPanel();
        problem3 = new resolvo.ui.components.TechnicianProblemOverviewRowPanel();
        pnlHistoryCard = new javax.swing.JPanel();
        lblHistoryHeading = new javax.swing.JLabel();
        pnlHistoryList = new javax.swing.JPanel();
        pnlRow1 = new javax.swing.JPanel();
        historyDot = new javax.swing.JLabel();
        pnlTextRow1 = new javax.swing.JPanel();
        lblHistoryTitle = new javax.swing.JLabel();
        lblDetail = new javax.swing.JLabel();
        lblDate = new javax.swing.JLabel();
        pnlRow2 = new javax.swing.JPanel();
        historyDot1 = new javax.swing.JLabel();
        pnlTextRow2 = new javax.swing.JPanel();
        lblHistoryTitle1 = new javax.swing.JLabel();
        lblDetail1 = new javax.swing.JLabel();
        lblDate1 = new javax.swing.JLabel();
        pnlRow3 = new javax.swing.JPanel();
        historyDot2 = new javax.swing.JLabel();
        pnlTextRow3 = new javax.swing.JPanel();
        lblHistoryTitle2 = new javax.swing.JLabel();
        lblDetail2 = new javax.swing.JLabel();
        lblDate2 = new javax.swing.JLabel();
        pnlRightColumn = new javax.swing.JPanel();
        pnlUpdateCard = new javax.swing.JPanel();
        lblUpdateHeading = new javax.swing.JLabel();
        lblUpdateSubtitle = new javax.swing.JLabel();
        pnlProblemUpdatesList = new javax.swing.JPanel();
        problemUpdate1 = new resolvo.ui.components.TechnicianProblemUpdatePanel();
        problemUpdate2 = new resolvo.ui.components.TechnicianProblemUpdatePanel();
        btnSaveUpdate = new javax.swing.JButton();

        splitRequester.setDividerLocation(248);
        splitRequester.setDividerSize(0);

        pnlSidebar.setBackground(new java.awt.Color(16, 36, 59));
        pnlSidebar.setForeground(new java.awt.Color(16, 36, 59));
        pnlSidebar.setLayout(new java.awt.BorderLayout());

        pnlBrand.setBackground(new java.awt.Color(16, 36, 59));
        pnlBrand.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 20, 22));

        lblImage.setPreferredSize(new java.awt.Dimension(40, 40));
        pnlBrand.add(lblImage);

        lblBrandName.setFont(new java.awt.Font("Inter Medium", 0, 20)); // NOI18N
        lblBrandName.setForeground(java.awt.Color.white);
        lblBrandName.setText("Resolvo");
        lblBrandName.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        pnlBrand.add(lblBrandName);

        pnlSidebar.add(pnlBrand, java.awt.BorderLayout.NORTH);

        pnlNavButtons.setBackground(new java.awt.Color(16, 36, 59));
        pnlNavButtons.setLayout(new java.awt.GridBagLayout());

        btnMyTickets.setBackground(new java.awt.Color(38, 60, 84));
        btnMyTickets.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        btnMyTickets.setForeground(java.awt.Color.white);
        btnMyTickets.setText("My tickets");
        btnMyTickets.setBorderPainted(false);
        btnMyTickets.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnMyTickets.setFocusPainted(false);
        btnMyTickets.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnMyTickets.setIconTextGap(12);
        btnMyTickets.setMaximumSize(new java.awt.Dimension(98, 48));
        btnMyTickets.setMinimumSize(new java.awt.Dimension(98, 48));
        btnMyTickets.setPreferredSize(new java.awt.Dimension(98, 48));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(20, 12, 8, 12);
        pnlNavButtons.add(btnMyTickets, gridBagConstraints);

        btnHistory.setBackground(new java.awt.Color(38, 60, 84));
        btnHistory.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        btnHistory.setForeground(java.awt.Color.lightGray);
        btnHistory.setText("History");
        btnHistory.setBorderPainted(false);
        btnHistory.setContentAreaFilled(false);
        btnHistory.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnHistory.setFocusPainted(false);
        btnHistory.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnHistory.setIconTextGap(12);
        btnHistory.setMaximumSize(new java.awt.Dimension(115, 48));
        btnHistory.setMinimumSize(new java.awt.Dimension(115, 48));
        btnHistory.setPreferredSize(new java.awt.Dimension(98, 48));
        btnHistory.addActionListener(this::btnHistoryActionPerformed);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 12, 8, 12);
        pnlNavButtons.add(btnHistory, gridBagConstraints);

        pnlNavSpacer.setBackground(new java.awt.Color(16, 36, 59));

        javax.swing.GroupLayout pnlNavSpacerLayout = new javax.swing.GroupLayout(pnlNavSpacer);
        pnlNavSpacer.setLayout(pnlNavSpacerLayout);
        pnlNavSpacerLayout.setHorizontalGroup(
            pnlNavSpacerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 248, Short.MAX_VALUE)
        );
        pnlNavSpacerLayout.setVerticalGroup(
            pnlNavSpacerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1051, Short.MAX_VALUE)
        );

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlNavButtons.add(pnlNavSpacer, gridBagConstraints);

        pnlSidebar.add(pnlNavButtons, java.awt.BorderLayout.CENTER);

        pnlFooter.setBackground(new java.awt.Color(16, 36, 59));
        pnlFooter.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        pnlFooter.setPreferredSize(new java.awt.Dimension(248, 112));
        pnlFooter.setLayout(new java.awt.GridBagLayout());
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 20, 16, 20);
        pnlFooter.add(jSeparator1, gridBagConstraints);

        lblAvatar.setBackground(new java.awt.Color(39, 61, 85));
        lblAvatar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblAvatar.setForeground(java.awt.Color.white);
        lblAvatar.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblAvatar.setText("SA");
        lblAvatar.setOpaque(true);
        lblAvatar.setPreferredSize(new java.awt.Dimension(40, 40));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.insets = new java.awt.Insets(0, 20, 18, 12);
        pnlFooter.add(lblAvatar, gridBagConstraints);

        pnlUserText.setBackground(new java.awt.Color(16, 36, 59));
        pnlUserText.setLayout(new javax.swing.BoxLayout(pnlUserText, javax.swing.BoxLayout.Y_AXIS));

        lblUserName.setFont(new java.awt.Font("Segoe UI Semibold", 0, 16)); // NOI18N
        lblUserName.setForeground(java.awt.Color.white);
        lblUserName.setText("Seanne Adrian");
        pnlUserText.add(lblUserName);

        lblRole.setForeground(new java.awt.Color(170, 184, 200));
        lblRole.setText("Technician");
        pnlUserText.add(lblRole);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 18, 20);
        pnlFooter.add(pnlUserText, gridBagConstraints);

        pnlSidebar.add(pnlFooter, java.awt.BorderLayout.PAGE_END);

        splitRequester.setLeftComponent(pnlSidebar);

        jScrollPane1.setBackground(new java.awt.Color(245, 246, 248));
        jScrollPane1.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        jScrollPane1.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));

        pnlTicketPage.setBackground(new java.awt.Color(245, 246, 248));
        pnlTicketPage.setLayout(new java.awt.GridBagLayout());

        pnlMainContent.setBackground(new java.awt.Color(245, 246, 248));
        pnlMainContent.setLayout(new java.awt.GridBagLayout());

        pnlTicketHeader.setBackground(new java.awt.Color(245, 246, 248));
        pnlTicketHeader.setLayout(new java.awt.GridBagLayout());

        btnBackButton.setBorder(null);
        btnBackButton.setBorderPainted(false);
        btnBackButton.setContentAreaFilled(false);
        btnBackButton.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnBackButton.setFocusPainted(false);
        btnBackButton.setPreferredSize(new java.awt.Dimension(40, 40));
        btnBackButton.addActionListener(this::btnBackButtonActionPerformed);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlTicketHeader.add(btnBackButton, gridBagConstraints);

        jLabel1.setFont(new java.awt.Font("Segoe UI Semibold", 0, 32)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(16, 36, 59));
        jLabel1.setText("Station 6 in IT Laboratory 2 is not working");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlTicketHeader.add(jLabel1, gridBagConstraints);

        pnlTicketBadge.setBackground(new java.awt.Color(245, 246, 248));
        pnlTicketBadge.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 5));

        ticketStatusBadge.setBackground(new java.awt.Color(229, 238, 255));
        ticketStatusBadge.setFont(new java.awt.Font("Inter 28pt SemiBold", 0, 14)); // NOI18N
        ticketStatusBadge.setForeground(new java.awt.Color(49, 93, 178));
        ticketStatusBadge.setText("In progress");
        ticketStatusBadge.setBorderPainted(false);
        ticketStatusBadge.setPreferredSize(new java.awt.Dimension(120, 28));
        pnlTicketBadge.add(ticketStatusBadge);

        priorityBadge.setBackground(new java.awt.Color(255, 235, 219));
        priorityBadge.setFont(new java.awt.Font("Inter 28pt SemiBold", 0, 14)); // NOI18N
        priorityBadge.setForeground(new java.awt.Color(164, 82, 22));
        priorityBadge.setText("High Priority");
        priorityBadge.setBorderPainted(false);
        priorityBadge.setFocusPainted(false);
        priorityBadge.setPreferredSize(new java.awt.Dimension(120, 28));
        pnlTicketBadge.add(priorityBadge);

        Ownership.setBackground(new java.awt.Color(229, 246, 247));
        Ownership.setFont(new java.awt.Font("Inter 28pt SemiBold", 0, 14)); // NOI18N
        Ownership.setForeground(new java.awt.Color(17, 110, 114));
        Ownership.setText("2 of 3 problems are yours");
        Ownership.setBorderPainted(false);
        Ownership.setFocusPainted(false);
        Ownership.setPreferredSize(new java.awt.Dimension(200, 28));
        pnlTicketBadge.add(Ownership);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        pnlTicketHeader.add(pnlTicketBadge, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 28, 0);
        pnlMainContent.add(pnlTicketHeader, gridBagConstraints);

        pnlColumns.setBackground(new java.awt.Color(245, 246, 248));
        pnlColumns.setLayout(new java.awt.GridBagLayout());

        pnlLeftColumn.setBackground(new java.awt.Color(245, 246, 248));
        pnlLeftColumn.setLayout(new java.awt.GridBagLayout());

        pnlDetailsCard.setBackground(java.awt.Color.white);
        pnlDetailsCard.setBorder(javax.swing.BorderFactory.createEmptyBorder(28, 32, 28, 32));
        pnlDetailsCard.setLayout(new java.awt.GridBagLayout());

        lblDetailsHeading.setFont(new java.awt.Font("Inter 28pt SemiBold", 0, 20)); // NOI18N
        lblDetailsHeading.setForeground(new java.awt.Color(16, 36, 59));
        lblDetailsHeading.setText("Details");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 18, 0);
        pnlDetailsCard.add(lblDetailsHeading, gridBagConstraints);

        jTextArea1.setEditable(false);
        jTextArea1.setBackground(java.awt.Color.white);
        jTextArea1.setColumns(20);
        jTextArea1.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        jTextArea1.setForeground(new java.awt.Color(64, 81, 106));
        jTextArea1.setLineWrap(true);
        jTextArea1.setRows(3);
        jTextArea1.setText("Several things are wrong at station 6 in the laboratory. The other stations work normally");
        jTextArea1.setWrapStyleWord(true);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 20, 0);
        pnlDetailsCard.add(jTextArea1, gridBagConstraints);

        jSeparator2.setBackground(java.awt.Color.lightGray);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 20, 0);
        pnlDetailsCard.add(jSeparator2, gridBagConstraints);

        pnlTicketInfo.setBackground(java.awt.Color.white);
        pnlTicketInfo.setLayout(new java.awt.GridBagLayout());

        pnlRequesterInfo.setBackground(java.awt.Color.white);
        pnlRequesterInfo.setLayout(new javax.swing.BoxLayout(pnlRequesterInfo, javax.swing.BoxLayout.Y_AXIS));

        lblRequester.setFont(new java.awt.Font("Segoe UI Semibold", 0, 14)); // NOI18N
        lblRequester.setForeground(new java.awt.Color(100, 116, 139));
        lblRequester.setText("Requester");
        pnlRequesterInfo.add(lblRequester);

        lblName.setFont(new java.awt.Font("Segoe UI Semibold", 0, 16)); // NOI18N
        lblName.setForeground(new java.awt.Color(18, 36, 59));
        lblName.setText("IT Laboratory 2");
        pnlRequesterInfo.add(lblName);

        lblDepartment.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblDepartment.setForeground(new java.awt.Color(100, 116, 139));
        lblDepartment.setText("College of Computer Studies");
        pnlRequesterInfo.add(lblDepartment);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 16);
        pnlTicketInfo.add(pnlRequesterInfo, gridBagConstraints);

        pnlLocationInfo.setBackground(java.awt.Color.white);
        pnlLocationInfo.setLayout(new javax.swing.BoxLayout(pnlLocationInfo, javax.swing.BoxLayout.Y_AXIS));

        lblRequester1.setFont(new java.awt.Font("Segoe UI Semibold", 0, 14)); // NOI18N
        lblRequester1.setForeground(new java.awt.Color(100, 116, 139));
        lblRequester1.setText("Location");
        pnlLocationInfo.add(lblRequester1);

        lblName1.setFont(new java.awt.Font("Segoe UI Semibold", 0, 16)); // NOI18N
        lblName1.setForeground(new java.awt.Color(18, 36, 59));
        lblName1.setText("IT Laboratory 2");
        pnlLocationInfo.add(lblName1);

        lblBuilding.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblBuilding.setForeground(new java.awt.Color(100, 116, 139));
        lblBuilding.setText("College of Computer Studies");
        pnlLocationInfo.add(lblBuilding);

        lblFloor.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblFloor.setForeground(new java.awt.Color(100, 116, 139));
        lblFloor.setText("2nd Floor");
        pnlLocationInfo.add(lblFloor);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 16);
        pnlTicketInfo.add(pnlLocationInfo, gridBagConstraints);

        pnlReportedInfo.setBackground(java.awt.Color.white);
        pnlReportedInfo.setLayout(new javax.swing.BoxLayout(pnlReportedInfo, javax.swing.BoxLayout.Y_AXIS));

        javax.swing.GroupLayout pnlRequesterInfo3Layout = new javax.swing.GroupLayout(pnlRequesterInfo3);
        pnlRequesterInfo3.setLayout(pnlRequesterInfo3Layout);
        pnlRequesterInfo3Layout.setHorizontalGroup(
            pnlRequesterInfo3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        pnlRequesterInfo3Layout.setVerticalGroup(
            pnlRequesterInfo3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        pnlReportedInfo.add(pnlRequesterInfo3);

        lblRequester2.setFont(new java.awt.Font("Segoe UI Semibold", 0, 14)); // NOI18N
        lblRequester2.setForeground(new java.awt.Color(100, 116, 139));
        lblRequester2.setText("Reported");
        pnlReportedInfo.add(lblRequester2);

        lblName2.setFont(new java.awt.Font("Segoe UI Semibold", 0, 16)); // NOI18N
        lblName2.setForeground(new java.awt.Color(18, 36, 59));
        lblName2.setText("19 Oct, 9:12 AM");
        pnlReportedInfo.add(lblName2);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlTicketInfo.add(pnlReportedInfo, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        pnlDetailsCard.add(pnlTicketInfo, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 24, 0);
        pnlLeftColumn.add(pnlDetailsCard, gridBagConstraints);

        pnlAllProblemsCard.setBackground(java.awt.Color.white);
        pnlAllProblemsCard.setBorder(javax.swing.BorderFactory.createEmptyBorder(28, 32, 28, 32));
        pnlAllProblemsCard.setLayout(new java.awt.GridBagLayout());

        lblAllProblemsHeading.setFont(new java.awt.Font("Inter 28pt SemiBold", 0, 20)); // NOI18N
        lblAllProblemsHeading.setForeground(new java.awt.Color(16, 36, 59));
        lblAllProblemsHeading.setText("All problems in this ticket");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlAllProblemsCard.add(lblAllProblemsHeading, gridBagConstraints);

        lblAllProblemsSubtitle.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        lblAllProblemsSubtitle.setForeground(new java.awt.Color(100, 116, 139));
        lblAllProblemsSubtitle.setText("You can only update the problems assigned to you.");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 20, 0);
        pnlAllProblemsCard.add(lblAllProblemsSubtitle, gridBagConstraints);

        pnlAllProblemsList.setBackground(java.awt.Color.white);
        pnlAllProblemsList.setLayout(new java.awt.GridBagLayout());
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlAllProblemsList.add(problem1, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlAllProblemsList.add(problem2, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlAllProblemsList.add(problem3, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        pnlAllProblemsCard.add(pnlAllProblemsList, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 24, 0);
        pnlLeftColumn.add(pnlAllProblemsCard, gridBagConstraints);

        pnlHistoryCard.setBackground(java.awt.Color.white);
        pnlHistoryCard.setBorder(javax.swing.BorderFactory.createEmptyBorder(28, 32, 28, 32));
        pnlHistoryCard.setLayout(new java.awt.GridBagLayout());

        lblHistoryHeading.setFont(new java.awt.Font("Inter 28pt SemiBold", 0, 20)); // NOI18N
        lblHistoryHeading.setForeground(new java.awt.Color(16, 36, 59));
        lblHistoryHeading.setText("History");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 18, 0);
        pnlHistoryCard.add(lblHistoryHeading, gridBagConstraints);

        pnlHistoryList.setBackground(java.awt.Color.white);
        pnlHistoryList.setLayout(new java.awt.GridBagLayout());

        pnlRow1.setBackground(java.awt.Color.white);
        pnlRow1.setLayout(new java.awt.GridBagLayout());

        historyDot.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        historyDot.setPreferredSize(new java.awt.Dimension(40, 40));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 10);
        pnlRow1.add(historyDot, gridBagConstraints);

        pnlTextRow1.setBackground(java.awt.Color.white);
        pnlTextRow1.setLayout(new javax.swing.BoxLayout(pnlTextRow1, javax.swing.BoxLayout.Y_AXIS));

        lblHistoryTitle.setFont(new java.awt.Font("Segoe UI Semibold", 0, 16)); // NOI18N
        lblHistoryTitle.setForeground(new java.awt.Color(18, 36, 59));
        lblHistoryTitle.setText("Resolved: Monitor flickers");
        pnlTextRow1.add(lblHistoryTitle);

        lblDetail.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblDetail.setForeground(new java.awt.Color(100, 116, 139));
        lblDetail.setText("Rina Aquino replaced the display cable");
        pnlTextRow1.add(lblDetail);

        lblDate.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblDate.setForeground(new java.awt.Color(100, 116, 139));
        lblDate.setText("19 Oct, 11:05 AM");
        pnlTextRow1.add(lblDate);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlRow1.add(pnlTextRow1, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 20, 0);
        pnlHistoryList.add(pnlRow1, gridBagConstraints);

        pnlRow2.setBackground(java.awt.Color.white);
        pnlRow2.setLayout(new java.awt.GridBagLayout());

        historyDot1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        historyDot1.setPreferredSize(new java.awt.Dimension(40, 40));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 10);
        pnlRow2.add(historyDot1, gridBagConstraints);

        pnlTextRow2.setBackground(java.awt.Color.white);
        pnlTextRow2.setLayout(new javax.swing.BoxLayout(pnlTextRow2, javax.swing.BoxLayout.Y_AXIS));

        lblHistoryTitle1.setFont(new java.awt.Font("Segoe UI Semibold", 0, 16)); // NOI18N
        lblHistoryTitle1.setForeground(new java.awt.Color(18, 36, 59));
        lblHistoryTitle1.setText("2 problems assigned to you");
        pnlTextRow2.add(lblHistoryTitle1);

        lblDetail1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblDetail1.setForeground(new java.awt.Color(100, 116, 139));
        lblDetail1.setText("Lawrence Cataylo, administrator");
        pnlTextRow2.add(lblDetail1);

        lblDate1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblDate1.setForeground(new java.awt.Color(100, 116, 139));
        lblDate1.setText("19 Oct, 9:41 AM");
        pnlTextRow2.add(lblDate1);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlRow2.add(pnlTextRow2, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 20, 0);
        pnlHistoryList.add(pnlRow2, gridBagConstraints);

        pnlRow3.setBackground(java.awt.Color.white);
        pnlRow3.setLayout(new java.awt.GridBagLayout());

        historyDot2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        historyDot2.setPreferredSize(new java.awt.Dimension(40, 40));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 10);
        pnlRow3.add(historyDot2, gridBagConstraints);

        pnlTextRow3.setBackground(java.awt.Color.white);
        pnlTextRow3.setLayout(new javax.swing.BoxLayout(pnlTextRow3, javax.swing.BoxLayout.Y_AXIS));

        lblHistoryTitle2.setFont(new java.awt.Font("Segoe UI Semibold", 0, 16)); // NOI18N
        lblHistoryTitle2.setForeground(new java.awt.Color(18, 36, 59));
        lblHistoryTitle2.setText("Ticket created");
        pnlTextRow3.add(lblHistoryTitle2);

        lblDetail2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblDetail2.setForeground(new java.awt.Color(100, 116, 139));
        lblDetail2.setText("Jenna Cruz set the status to Open");
        pnlTextRow3.add(lblDetail2);

        lblDate2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblDate2.setForeground(new java.awt.Color(100, 116, 139));
        lblDate2.setText("19 Oct, 9:12 AM");
        pnlTextRow3.add(lblDate2);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlRow3.add(pnlTextRow3, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlHistoryList.add(pnlRow3, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlHistoryCard.add(pnlHistoryList, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlLeftColumn.add(pnlHistoryCard, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 24);
        pnlColumns.add(pnlLeftColumn, gridBagConstraints);

        pnlRightColumn.setBackground(new java.awt.Color(245, 246, 248));
        pnlRightColumn.setPreferredSize(new java.awt.Dimension(340, 360));
        pnlRightColumn.setLayout(new java.awt.GridBagLayout());

        pnlUpdateCard.setBackground(java.awt.Color.white);
        pnlUpdateCard.setBorder(javax.swing.BorderFactory.createEmptyBorder(28, 24, 28, 24));
        pnlUpdateCard.setPreferredSize(new java.awt.Dimension(360, 100));
        pnlUpdateCard.setLayout(new java.awt.GridBagLayout());

        lblUpdateHeading.setFont(new java.awt.Font("Inter 28pt SemiBold", 0, 20)); // NOI18N
        lblUpdateHeading.setForeground(new java.awt.Color(16, 36, 59));
        lblUpdateHeading.setText("Update my problems");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlUpdateCard.add(lblUpdateHeading, gridBagConstraints);

        lblUpdateSubtitle.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        lblUpdateSubtitle.setForeground(new java.awt.Color(64, 81, 106));
        lblUpdateSubtitle.setText("Set the state of each of your problems.");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 18, 0);
        pnlUpdateCard.add(lblUpdateSubtitle, gridBagConstraints);

        pnlProblemUpdatesList.setBackground(java.awt.Color.white);
        pnlProblemUpdatesList.setLayout(new java.awt.GridBagLayout());
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 16, 0);
        pnlProblemUpdatesList.add(problemUpdate1, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        pnlProblemUpdatesList.add(problemUpdate2, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 20, 0);
        pnlUpdateCard.add(pnlProblemUpdatesList, gridBagConstraints);

        btnSaveUpdate.setBackground(new java.awt.Color(17, 124, 128));
        btnSaveUpdate.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        btnSaveUpdate.setForeground(java.awt.Color.white);
        btnSaveUpdate.setText("Save Updates");
        btnSaveUpdate.setBorderPainted(false);
        btnSaveUpdate.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnSaveUpdate.setFocusPainted(false);
        btnSaveUpdate.setMinimumSize(new java.awt.Dimension(75, 48));
        btnSaveUpdate.setPreferredSize(new java.awt.Dimension(75, 48));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        pnlUpdateCard.add(btnSaveUpdate, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlRightColumn.add(pnlUpdateCard, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlColumns.add(pnlRightColumn, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlMainContent.add(pnlColumns, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(40, 40, 40, 40);
        pnlTicketPage.add(pnlMainContent, gridBagConstraints);

        jScrollPane1.setViewportView(pnlTicketPage);

        splitRequester.setRightComponent(jScrollPane1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(splitRequester)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(splitRequester, javax.swing.GroupLayout.DEFAULT_SIZE, 1379, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnHistoryActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHistoryActionPerformed
        java.awt.Window window = javax.swing.SwingUtilities.getWindowAncestor(this);

        if (window instanceof MainFrame) {
        ((MainFrame) window).showPage("");
        }
    }//GEN-LAST:event_btnHistoryActionPerformed

    private void btnBackButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackButtonActionPerformed
        java.awt.Window window =
        javax.swing.SwingUtilities.getWindowAncestor(this);

        if (window instanceof MainFrame) {
            ((MainFrame) window).showPage("TECHNICIAN_TICKETS");
        }
    }//GEN-LAST:event_btnBackButtonActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton Ownership;
    private javax.swing.JButton btnBackButton;
    private javax.swing.JButton btnHistory;
    private javax.swing.JButton btnMyTickets;
    private javax.swing.JButton btnSaveUpdate;
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.ButtonGroup groupPriorityFIlter;
    private javax.swing.ButtonGroup groupTicketFilter;
    private javax.swing.JLabel historyDot;
    private javax.swing.JLabel historyDot1;
    private javax.swing.JLabel historyDot2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    private javax.swing.JTextArea jTextArea1;
    private javax.swing.JLabel lblAllProblemsHeading;
    private javax.swing.JLabel lblAllProblemsSubtitle;
    private javax.swing.JLabel lblAvatar;
    private javax.swing.JLabel lblBrandName;
    private javax.swing.JLabel lblBuilding;
    private javax.swing.JLabel lblDate;
    private javax.swing.JLabel lblDate1;
    private javax.swing.JLabel lblDate2;
    private javax.swing.JLabel lblDepartment;
    private javax.swing.JLabel lblDetail;
    private javax.swing.JLabel lblDetail1;
    private javax.swing.JLabel lblDetail2;
    private javax.swing.JLabel lblDetailsHeading;
    private javax.swing.JLabel lblFloor;
    private javax.swing.JLabel lblHistoryHeading;
    private javax.swing.JLabel lblHistoryTitle;
    private javax.swing.JLabel lblHistoryTitle1;
    private javax.swing.JLabel lblHistoryTitle2;
    private javax.swing.JLabel lblImage;
    private javax.swing.JLabel lblName;
    private javax.swing.JLabel lblName1;
    private javax.swing.JLabel lblName2;
    private javax.swing.JLabel lblRequester;
    private javax.swing.JLabel lblRequester1;
    private javax.swing.JLabel lblRequester2;
    private javax.swing.JLabel lblRole;
    private javax.swing.JLabel lblUpdateHeading;
    private javax.swing.JLabel lblUpdateSubtitle;
    private javax.swing.JLabel lblUserName;
    private javax.swing.JPanel pnlAllProblemsCard;
    private javax.swing.JPanel pnlAllProblemsList;
    private javax.swing.JPanel pnlBrand;
    private javax.swing.JPanel pnlColumns;
    private javax.swing.JPanel pnlDetailsCard;
    private javax.swing.JPanel pnlFooter;
    private javax.swing.JPanel pnlHistoryCard;
    private javax.swing.JPanel pnlHistoryList;
    private javax.swing.JPanel pnlLeftColumn;
    private javax.swing.JPanel pnlLocationInfo;
    private javax.swing.JPanel pnlMainContent;
    private javax.swing.JPanel pnlNavButtons;
    private javax.swing.JPanel pnlNavSpacer;
    private javax.swing.JPanel pnlProblemUpdatesList;
    private javax.swing.JPanel pnlReportedInfo;
    private javax.swing.JPanel pnlRequesterInfo;
    private javax.swing.JPanel pnlRequesterInfo3;
    private javax.swing.JPanel pnlRightColumn;
    private javax.swing.JPanel pnlRow1;
    private javax.swing.JPanel pnlRow2;
    private javax.swing.JPanel pnlRow3;
    private javax.swing.JPanel pnlSidebar;
    private javax.swing.JPanel pnlTextRow1;
    private javax.swing.JPanel pnlTextRow2;
    private javax.swing.JPanel pnlTextRow3;
    private javax.swing.JPanel pnlTicketBadge;
    private javax.swing.JPanel pnlTicketHeader;
    private javax.swing.JPanel pnlTicketInfo;
    private javax.swing.JPanel pnlTicketPage;
    private javax.swing.JPanel pnlUpdateCard;
    private javax.swing.JPanel pnlUserText;
    private javax.swing.JButton priorityBadge;
    private resolvo.ui.components.TechnicianProblemOverviewRowPanel problem1;
    private resolvo.ui.components.TechnicianProblemOverviewRowPanel problem2;
    private resolvo.ui.components.TechnicianProblemOverviewRowPanel problem3;
    private resolvo.ui.components.TechnicianProblemUpdatePanel problemUpdate1;
    private resolvo.ui.components.TechnicianProblemUpdatePanel problemUpdate2;
    private javax.swing.JSplitPane splitRequester;
    private javax.swing.JButton ticketStatusBadge;
    // End of variables declaration//GEN-END:variables
}
