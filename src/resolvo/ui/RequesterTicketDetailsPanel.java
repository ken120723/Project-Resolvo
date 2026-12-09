/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package resolvo.ui;

import javax.swing.JButton;
import javax.swing.JOptionPane;

import java.awt.GridBagConstraints;
import java.awt.Insets;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JLabel;
import resolvo.database.UserSession;
import resolvo.database.clsConnections;
import resolvo.ui.components.RequesterProblemRowPanel;

import resolvo.database.NotificationService;
/**
 *
 * @author Ken
 */
public class RequesterTicketDetailsPanel extends javax.swing.JPanel {
    
    private javax.swing.JPanel pnlHistoryCard;
    private javax.swing.JPanel pnlHistoryList;
    
    private javax.swing.JPanel pnlRequesterActionCard;
    private javax.swing.JTextArea txtRequesterNote;
    private javax.swing.JButton btnCloseTicket;
    private javax.swing.JButton btnReopenTicket;

    /**
     * Creates new form RequesterNewTicketPanel
     */
    private Connection openConnection() {
        return new clsConnections().setConnection();
    }
    
private void refreshFooterProfile() {
    lblAvatar.setText(UserSession.getInitials());
    lblUserName.setText(UserSession.getFullName());
    lblRole.setText(UserSession.getRoleName());

    lblAvatar.revalidate();
    lblAvatar.repaint();
}

private void loadSelectedTicket() {
    int ticketId = UserSession.getSelectedTicketId();
    int accountId = UserSession.getAccountId();

    if (ticketId == -1 || accountId == -1) {
        return;
    }

    String ticketSql = """
        SELECT
            t.ticket_id,
            t.title,
            t.description,
            t.date_created,
            t.updated_at,
            ts.status_name,
            b.building_name,
            f.floor_name,
            r.room_name
        FROM ticket t
        JOIN location l
            ON l.location_id = t.location_id
        JOIN building b
            ON b.building_id = l.building_id
        JOIN floor f
            ON f.floor_id = l.floor_id
        JOIN room r
            ON r.room_id = l.room_id
        JOIN ticket_status ts
            ON ts.ticket_status_id = t.ticket_status_id
        WHERE t.ticket_id = ?
          AND t.requester_account_id = ?
        """;

    try (
        Connection connection = openConnection();
        PreparedStatement statement =
            connection.prepareStatement(ticketSql)
    ) {
        if (connection == null) {
            throw new SQLException("Database connection failed.");
        }

        statement.setInt(1, ticketId);
        statement.setInt(2, accountId);

        try (ResultSet result = statement.executeQuery()) {
            if (!result.next()) {
                JOptionPane.showMessageDialog(
                    this,
                    "This ticket could not be found."
                );
                return;
            }

            String buildingName =
                result.getString("building_name");

            String floorName =
                result.getString("floor_name");

            String roomName =
                result.getString("room_name");

            lblTicketTitle.setText(
                result.getString("title")
            );

            lblDetails.setText(
                "#" + result.getInt("ticket_id")
                + " · " + buildingName
                + " · " + floorName
                + " · " + roomName
            );

            txtDescription.setText(
                result.getString("description")
            );

            lblLocation.setText(roomName);

            lblLocationCont.setText(
                "<html>"
                + buildingName
                + "<br>"
                + floorName
                + "</html>"
            );

            lblReported.setText(
                formatDate(
                    result.getTimestamp("date_created")
                )
            );

            lblUpdated.setText(
                formatDate(
                    result.getTimestamp("updated_at")
                )
            );

            String ticketStatus =
                result.getString("status_name");

            setStatus(
                normalizeStatus(ticketStatus)
            );

            configureRequesterActions(ticketStatus);
        }

        loadProblems(connection, ticketId);
        loadHistory(connection, ticketId, accountId);

    } catch (SQLException e) {
        JOptionPane.showMessageDialog(
            this,
            "Could not load ticket details: "
            + e.getMessage(),
            "Database Error",
            JOptionPane.ERROR_MESSAGE
        );

        e.printStackTrace();
    }
}

private void configureRequesterActions(
        String ticketStatus
) {
    boolean isResolved =
        "Resolved".equalsIgnoreCase(ticketStatus);

    pnlRequesterActionCard.setVisible(isResolved);

    if (isResolved) {
        txtRequesterNote.setText("");
    }

    pnlMainContent.revalidate();
    pnlMainContent.repaint();
}

private void confirmRequesterAction(boolean reopen) {
    String action = reopen
        ? "reopen this ticket"
        : "close this ticket";

    int result = JOptionPane.showConfirmDialog(
        this,
        "Are you sure you want to "
        + action
        + "?",
        "Confirm action",
        JOptionPane.YES_NO_OPTION,
        JOptionPane.QUESTION_MESSAGE
    );

    if (result != JOptionPane.YES_OPTION) {
        return;
    }

    saveRequesterAction(reopen);
}

private void saveRequesterAction(boolean reopen) {
    int ticketId = UserSession.getSelectedTicketId();
    int requesterId = UserSession.getAccountId();

    if (ticketId == -1 || requesterId == -1) {
        return;
    }

    String targetStatus = reopen
        ? "In Progress"
        : "Closed";

    String note = txtRequesterNote.getText().trim();

    String historyNote;

    if (reopen) {
        historyNote = note.isEmpty()
            ? "Requester reopened the ticket."
            : "Requester reopened the ticket: " + note;
    } else {
        historyNote = note.isEmpty()
            ? "Requester confirmed that the ticket is resolved."
            : "Requester closed the ticket: " + note;
    }

    try (Connection connection = openConnection()) {
        if (connection == null) {
            throw new SQLException(
                "Database connection failed."
            );
        }

        connection.setAutoCommit(false);

        try {
            int oldStatusId = getTicketStatusId(
                connection,
                ticketId,
                requesterId
            );

            int resolvedStatusId = getStatusId(
                connection,
                "ticket_status",
                "ticket_status_id",
                "Resolved"
            );

            if (oldStatusId != resolvedStatusId) {
                throw new SQLException(
                    "Only resolved tickets can be "
                    + "closed or reopened."
                );
            }

            int newStatusId = getStatusId(
                connection,
                "ticket_status",
                "ticket_status_id",
                targetStatus
            );

            if (reopen) {
                int inProgressProblemStatusId =
                    getStatusId(
                        connection,
                        "problem_status",
                        "problem_status_id",
                        "In Progress"
                    );

                String reactivateProblemsSql = """
                    UPDATE ticket_problem
                    SET problem_status_id = ?,
                        resolved_at = NULL
                    WHERE ticket_id = ?
                      AND problem_status_id = (
                          SELECT problem_status_id
                          FROM problem_status
                          WHERE status_name = 'Resolved'
                          LIMIT 1
                      )
                    """;

                try (
                    PreparedStatement statement =
                        connection.prepareStatement(
                            reactivateProblemsSql
                        )
                ) {
                    statement.setInt(
                        1,
                        inProgressProblemStatusId
                    );

                    statement.setInt(2, ticketId);

                    statement.executeUpdate();
                }
            }

            String updateTicketSql = """
                UPDATE ticket
                SET ticket_status_id = ?,
                    updated_at = NOW()
                WHERE ticket_id = ?
                  AND requester_account_id = ?
                """;

            try (
                PreparedStatement statement =
                    connection.prepareStatement(
                        updateTicketSql
                    )
            ) {
                statement.setInt(1, newStatusId);
                statement.setInt(2, ticketId);
                statement.setInt(3, requesterId);

                statement.executeUpdate();
            }

            String historySql = """
                INSERT INTO ticket_history (
                    ticket_id,
                    changed_by_account_id,
                    old_ticket_status_id,
                    new_ticket_status_id,
                    resolution_note,
                    changed_at
                )
                VALUES (?, ?, ?, ?, ?, NOW())
                """;

            try (
                PreparedStatement statement =
                    connection.prepareStatement(
                        historySql
                    )
            ) {
                statement.setInt(1, ticketId);
                statement.setInt(2, requesterId);
                statement.setInt(3, oldStatusId);
                statement.setInt(4, newStatusId);
                statement.setString(5, historyNote);

                statement.executeUpdate();
            }

            connection.commit();
            
            if (reopen) {
                NotificationService.notifyAssignedTechnicians(
                    ticketId,
                    "Ticket #" + ticketId
                    + " was reopened by the requester."
                );
            } else {
                NotificationService.notifyAssignedTechnicians(
                    ticketId,
                    "Ticket #" + ticketId
                    + " was closed by the requester."
                );
            }

            JOptionPane.showMessageDialog(
                this,
                reopen
                    ? "Ticket reopened. The technician can "
                      + "continue working on it."
                    : "Ticket closed successfully."
            );

            loadSelectedTicket();

        } catch (SQLException e) {
            connection.rollback();
            throw e;
        }

    } catch (SQLException e) {
        JOptionPane.showMessageDialog(
            this,
            "Could not update the ticket: "
            + e.getMessage(),
            "Database Error",
            JOptionPane.ERROR_MESSAGE
        );

        e.printStackTrace();
    }
}

private int getTicketStatusId(
        Connection connection,
        int ticketId,
        int requesterId
) throws SQLException {

    String sql = """
        SELECT ticket_status_id
        FROM ticket
        WHERE ticket_id = ?
          AND requester_account_id = ?
        """;

    try (
        PreparedStatement statement =
            connection.prepareStatement(sql)
    ) {
        statement.setInt(1, ticketId);
        statement.setInt(2, requesterId);

        try (ResultSet result =
                statement.executeQuery()) {

            if (result.next()) {
                return result.getInt(
                    "ticket_status_id"
                );
            }
        }
    }

    throw new SQLException(
        "Ticket not found or access denied."
    );
}

private int getStatusId(
        Connection connection,
        String tableName,
        String idColumn,
        String statusName
) throws SQLException {

    String sql = "SELECT " + idColumn
        + " FROM " + tableName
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
        "Status not found: " + statusName
    );
}

private void loadProblems(
        Connection connection,
        int ticketId
) throws SQLException {

    pnlProblemList.removeAll();

    String problemSql = """
        SELECT
            pt.problem_name,
            pc.category_name,
            ps.status_name,
            tp.problem_description,
            CONCAT(
                COALESCE(a.first_name, ''),
                ' ',
                COALESCE(a.last_name, '')
            ) AS technician_name
        FROM ticket_problem tp
        JOIN problem_type pt
            ON pt.problem_type_id = tp.problem_type_id
        JOIN problem_category pc
            ON pc.problem_category_id =
               pt.problem_category_id
        JOIN problem_status ps
            ON ps.problem_status_id =
               tp.problem_status_id
        LEFT JOIN ticket_assignment ta
            ON ta.ticket_problem_id =
               tp.ticket_problem_id
           AND ta.unassigned_at IS NULL
        LEFT JOIN account a
            ON a.account_id =
               ta.technician_account_id
        WHERE tp.ticket_id = ?
        ORDER BY tp.ticket_problem_id
        """;

    int row = 0;

    try (
        PreparedStatement statement =
            connection.prepareStatement(problemSql)
    ) {
        statement.setInt(1, ticketId);

        try (ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                RequesterProblemRowPanel problemRow =
                    new RequesterProblemRowPanel();

                String technician =
                    result.getString("technician_name");

                if (technician == null
                        || technician.trim().isEmpty()) {
                    technician = "Not assigned yet";
                }

                String problemDetails =
                    result.getString("problem_description");

                if (problemDetails == null) {
                    problemDetails = "";
                }

                problemRow.setProblemData(
                    result.getString("problem_name"),
                    result.getString("category_name"),
                    technician,
                    normalizeStatus(
                        result.getString("status_name")
                    ),
                    problemDetails
                );

                GridBagConstraints constraints =
                    new GridBagConstraints();

                constraints.gridx = 0;
                constraints.gridy = row++;
                constraints.fill =
                    GridBagConstraints.HORIZONTAL;
                constraints.anchor =
                    GridBagConstraints.NORTHWEST;
                constraints.weightx = 1.0;
                constraints.insets =
                    new Insets(0, 0, 12, 0);

                pnlProblemList.add(
                    problemRow,
                    constraints
                );
            }
        }
    }

    if (row == 0) {
        JLabel emptyLabel = new JLabel(
            "No problems were recorded for this ticket."
        );

        emptyLabel.setForeground(
            new java.awt.Color(100, 116, 139)
        );

        pnlProblemList.add(emptyLabel);
    }

    pnlProblemList.revalidate();
    pnlProblemList.repaint();
}

private void setupHistoryCard() {
    pnlHistoryCard = new javax.swing.JPanel(
        new java.awt.GridBagLayout()
    );

    pnlHistoryCard.setBackground(java.awt.Color.white);
    pnlHistoryCard.setBorder(
        javax.swing.BorderFactory.createEmptyBorder(
            28, 32, 28, 32
        )
    );

    javax.swing.JLabel heading = new javax.swing.JLabel(
        "Ticket history"
    );

    heading.setFont(
        new java.awt.Font(
            "Segoe UI Semibold",
            java.awt.Font.PLAIN,
            22
        )
    );

    heading.setForeground(
        new java.awt.Color(18, 36, 59)
    );

    javax.swing.JLabel subtitle = new javax.swing.JLabel(
        "Follow each update made to this ticket."
    );

    subtitle.setFont(
        new java.awt.Font(
            "Segoe UI",
            java.awt.Font.PLAIN,
            15
        )
    );

    subtitle.setForeground(
        new java.awt.Color(100, 116, 139)
    );

    pnlHistoryList = new javax.swing.JPanel(
        new java.awt.GridBagLayout()
    );

    pnlHistoryList.setBackground(java.awt.Color.white);

    GridBagConstraints constraints =
        new GridBagConstraints();

    constraints.gridx = 0;
    constraints.gridy = 0;
    constraints.fill = GridBagConstraints.HORIZONTAL;
    constraints.weightx = 1.0;
    constraints.anchor = GridBagConstraints.WEST;

    pnlHistoryCard.add(heading, constraints);

    constraints = new GridBagConstraints();
    constraints.gridx = 0;
    constraints.gridy = 1;
    constraints.fill = GridBagConstraints.HORIZONTAL;
    constraints.weightx = 1.0;
    constraints.anchor = GridBagConstraints.WEST;
    constraints.insets = new Insets(4, 0, 16, 0);

    pnlHistoryCard.add(subtitle, constraints);

    constraints = new GridBagConstraints();
    constraints.gridx = 0;
    constraints.gridy = 2;
    constraints.fill = GridBagConstraints.HORIZONTAL;
    constraints.weightx = 1.0;

    pnlHistoryCard.add(
        new javax.swing.JSeparator(),
        constraints
    );

    constraints = new GridBagConstraints();
    constraints.gridx = 0;
    constraints.gridy = 3;
    constraints.fill = GridBagConstraints.HORIZONTAL;
    constraints.weightx = 1.0;
    constraints.insets = new Insets(16, 0, 0, 0);

    pnlHistoryCard.add(pnlHistoryList, constraints);

    constraints = new GridBagConstraints();
    constraints.gridx = 0;
    constraints.gridy = 3;
    constraints.fill = GridBagConstraints.HORIZONTAL;
    constraints.weightx = 1.0;
    constraints.anchor = GridBagConstraints.NORTHWEST;
    constraints.insets = new Insets(0, 0, 24, 0);

    pnlMainContent.add(pnlHistoryCard, constraints);
}

private void loadHistory(
        Connection connection,
        int ticketId,
        int accountId
) throws SQLException {

    pnlHistoryList.removeAll();

    String historySql = """
        SELECT event_time, event_title, event_details
        FROM (
            SELECT
                t.date_created AS event_time,
                'Ticket reported' AS event_title,
                'Your ticket was submitted successfully.'
                    AS event_details
            FROM ticket t
            WHERE t.ticket_id = ?
              AND t.requester_account_id = ?

            UNION ALL

            SELECT
                h.changed_at AS event_time,
                CONCAT(
                    'Status changed to ',
                    ts.status_name
                ) AS event_title,
                CONCAT(
                    COALESCE(
                        NULLIF(
                            CONCAT(
                                a.first_name,
                                ' ',
                                a.last_name
                            ),
                            ''
                        ),
                        'System'
                    ),
                    CASE
                        WHEN h.resolution_note IS NULL
                          OR h.resolution_note = ''
                        THEN ''
                        ELSE CONCAT(
                            ' - ',
                            h.resolution_note
                        )
                    END
                ) AS event_details
            FROM ticket_history h
            JOIN ticket_status ts
                ON ts.ticket_status_id =
                   h.new_ticket_status_id
            LEFT JOIN account a
                ON a.account_id =
                   h.changed_by_account_id
            WHERE h.ticket_id = ?
        ) AS history_events
        ORDER BY event_time ASC
        """;

    int row = 0;

    try (
        PreparedStatement statement =
            connection.prepareStatement(historySql)
    ) {
        statement.setInt(1, ticketId);
        statement.setInt(2, accountId);
        statement.setInt(3, ticketId);

        try (ResultSet result =
                statement.executeQuery()) {

            while (result.next()) {
                pnlHistoryList.add(
                    createHistoryRow(
                        result.getString("event_title"),
                        result.getString("event_details"),
                        result.getTimestamp("event_time")
                    ),
                    createHistoryConstraints(row++)
                );
            }
        }
    }

    pnlHistoryList.revalidate();
    pnlHistoryList.repaint();
}

private GridBagConstraints createHistoryConstraints(int row) {
    GridBagConstraints constraints =
        new GridBagConstraints();

    constraints.gridx = 0;
    constraints.gridy = row;
    constraints.fill = GridBagConstraints.HORIZONTAL;
    constraints.weightx = 1.0;
    constraints.anchor = GridBagConstraints.NORTHWEST;
    constraints.insets = new Insets(0, 0, 14, 0);

    return constraints;
}

private javax.swing.JPanel createHistoryRow(
        String title,
        String details,
        java.sql.Timestamp happenedAt
) {
    javax.swing.JPanel row =
        new javax.swing.JPanel(
            new java.awt.GridBagLayout()
        );

    row.setBackground(java.awt.Color.white);
    row.setBorder(
        javax.swing.BorderFactory.createMatteBorder(
            0,
            3,
            0,
            0,
            new java.awt.Color(23, 137, 139)
        )
    );

    javax.swing.JLabel lblTitle =
        new javax.swing.JLabel(title);

    lblTitle.setFont(
        new java.awt.Font(
            "Segoe UI Semibold",
            java.awt.Font.PLAIN,
            15
        )
    );

    lblTitle.setForeground(
        new java.awt.Color(18, 36, 59)
    );

    javax.swing.JLabel lblDate =
        new javax.swing.JLabel(formatDate(happenedAt));

    lblDate.setForeground(
        new java.awt.Color(100, 116, 139)
    );

    javax.swing.JTextArea txtDetails =
        new javax.swing.JTextArea(
            details == null ? "" : details
        );

    txtDetails.setEditable(false);
    txtDetails.setFocusable(false);
    txtDetails.setLineWrap(true);
    txtDetails.setWrapStyleWord(true);
    txtDetails.setOpaque(false);
    txtDetails.setFont(
        new java.awt.Font(
            "Segoe UI",
            java.awt.Font.PLAIN,
            14
        )
    );

    txtDetails.setForeground(
        new java.awt.Color(71, 85, 105)
    );

    GridBagConstraints constraints =
        new GridBagConstraints();

    constraints.gridx = 0;
    constraints.gridy = 0;
    constraints.fill = GridBagConstraints.HORIZONTAL;
    constraints.weightx = 1.0;
    constraints.insets = new Insets(0, 14, 2, 14);

    row.add(lblTitle, constraints);

    constraints = new GridBagConstraints();
    constraints.gridx = 0;
    constraints.gridy = 1;
    constraints.fill = GridBagConstraints.HORIZONTAL;
    constraints.weightx = 1.0;
    constraints.insets = new Insets(0, 14, 5, 14);

    row.add(lblDate, constraints);

    constraints = new GridBagConstraints();
    constraints.gridx = 0;
    constraints.gridy = 2;
    constraints.fill = GridBagConstraints.HORIZONTAL;
    constraints.weightx = 1.0;
    constraints.insets = new Insets(0, 14, 0, 14);

    row.add(txtDetails, constraints);

    return row;
}

private String normalizeStatus(String status) {
    if (status == null) {
        return "";
    }

    if (status.equalsIgnoreCase("In Progress")) {
        return "In progress";
    }

    return status;
}

private String formatDate(java.sql.Timestamp timestamp) {
    if (timestamp == null) {
        return "-";
    }

    java.text.SimpleDateFormat format =
        new java.text.SimpleDateFormat(
            "dd MMM, yyyy · hh:mm a"
        );

    return format.format(timestamp);
}

private void setupRequesterActionCard() {
    pnlRequesterActionCard = new javax.swing.JPanel(
        new java.awt.GridBagLayout()
    );

    pnlRequesterActionCard.setBackground(
        java.awt.Color.white
    );

    pnlRequesterActionCard.setBorder(
        javax.swing.BorderFactory.createEmptyBorder(
            28, 32, 28, 32
        )
    );

    javax.swing.JLabel heading = new javax.swing.JLabel(
        "Is this ticket resolved?"
    );

    heading.setFont(
        new java.awt.Font(
            "Segoe UI Semibold",
            java.awt.Font.PLAIN,
            22
        )
    );

    heading.setForeground(
        new java.awt.Color(18, 36, 59)
    );

    javax.swing.JLabel subtitle = new javax.swing.JLabel(
        "Confirm the solution or reopen the ticket if the problem remains."
    );

    subtitle.setFont(
        new java.awt.Font(
            "Segoe UI",
            java.awt.Font.PLAIN,
            15
        )
    );

    subtitle.setForeground(
        new java.awt.Color(100, 116, 139)
    );

    javax.swing.JLabel noteLabel = new javax.swing.JLabel(
        "Optional note"
    );

    noteLabel.setFont(
        new java.awt.Font(
            "Segoe UI Semibold",
            java.awt.Font.PLAIN,
            14
        )
    );

    noteLabel.setForeground(
        new java.awt.Color(71, 85, 105)
    );

    txtRequesterNote = new javax.swing.JTextArea();
    txtRequesterNote.setFont(
        new java.awt.Font(
            "Segoe UI",
            java.awt.Font.PLAIN,
            15
        )
    );

    txtRequesterNote.setLineWrap(true);
    txtRequesterNote.setWrapStyleWord(true);
    txtRequesterNote.setRows(3);

    javax.swing.JScrollPane noteScroll =
        new javax.swing.JScrollPane(txtRequesterNote);

    noteScroll.setPreferredSize(
        new java.awt.Dimension(0, 85)
    );

    btnCloseTicket = new javax.swing.JButton(
        "Close Ticket"
    );

    btnCloseTicket.setFont(
        new java.awt.Font(
            "Segoe UI",
            java.awt.Font.BOLD,
            15
        )
    );

    btnCloseTicket.setForeground(java.awt.Color.white);
    btnCloseTicket.setBackground(
        new java.awt.Color(17, 124, 128)
    );

    btnCloseTicket.setFocusPainted(false);
    btnCloseTicket.setBorderPainted(false);
    btnCloseTicket.setCursor(
        new java.awt.Cursor(
            java.awt.Cursor.HAND_CURSOR
        )
    );

    btnCloseTicket.addActionListener(
        e -> confirmRequesterAction(false)
    );

    btnReopenTicket = new javax.swing.JButton(
        "Reopen Ticket"
    );

    btnReopenTicket.setFont(
        new java.awt.Font(
            "Segoe UI",
            java.awt.Font.BOLD,
            15
        )
    );

    btnReopenTicket.setForeground(
        new java.awt.Color(180, 83, 9)
    );

    btnReopenTicket.setBackground(
        new java.awt.Color(255, 247, 237)
    );

    btnReopenTicket.setFocusPainted(false);
    btnReopenTicket.setCursor(
        new java.awt.Cursor(
            java.awt.Cursor.HAND_CURSOR
        )
    );

    btnReopenTicket.addActionListener(
        e -> confirmRequesterAction(true)
    );

    javax.swing.JPanel buttonPanel =
        new javax.swing.JPanel(
            new java.awt.FlowLayout(
                java.awt.FlowLayout.LEFT,
                10,
                0
            )
        );

    buttonPanel.setOpaque(false);
    buttonPanel.add(btnCloseTicket);
    buttonPanel.add(btnReopenTicket);

    GridBagConstraints constraints =
        new GridBagConstraints();

    constraints.gridx = 0;
    constraints.gridy = 0;
    constraints.fill = GridBagConstraints.HORIZONTAL;
    constraints.weightx = 1.0;
    constraints.anchor = GridBagConstraints.WEST;

    pnlRequesterActionCard.add(heading, constraints);

    constraints = new GridBagConstraints();
    constraints.gridx = 0;
    constraints.gridy = 1;
    constraints.fill = GridBagConstraints.HORIZONTAL;
    constraints.weightx = 1.0;
    constraints.insets = new Insets(4, 0, 20, 0);

    pnlRequesterActionCard.add(subtitle, constraints);

    constraints = new GridBagConstraints();
    constraints.gridx = 0;
    constraints.gridy = 2;
    constraints.fill = GridBagConstraints.HORIZONTAL;
    constraints.weightx = 1.0;
    constraints.insets = new Insets(0, 0, 8, 0);

    pnlRequesterActionCard.add(noteLabel, constraints);

    constraints = new GridBagConstraints();
    constraints.gridx = 0;
    constraints.gridy = 3;
    constraints.fill = GridBagConstraints.HORIZONTAL;
    constraints.weightx = 1.0;
    constraints.insets = new Insets(0, 0, 20, 0);

    pnlRequesterActionCard.add(noteScroll, constraints);

    constraints = new GridBagConstraints();
    constraints.gridx = 0;
    constraints.gridy = 4;
    constraints.anchor = GridBagConstraints.WEST;

    pnlRequesterActionCard.add(buttonPanel, constraints);

    constraints = new GridBagConstraints();
    constraints.gridx = 0;
    constraints.gridy = 4;
    constraints.fill = GridBagConstraints.HORIZONTAL;
    constraints.weightx = 1.0;
    constraints.anchor = GridBagConstraints.NORTHWEST;
    constraints.insets = new Insets(0, 0, 24, 0);

    pnlMainContent.add(
        pnlRequesterActionCard,
        constraints
    );

    pnlRequesterActionCard.setVisible(false);
}
    
    public RequesterTicketDetailsPanel() {
        initComponents();
        setupHistoryCard();
        setupRequesterActionCard();
        loadLogo();
        loadIconButton("/resolvo/assets/my_tickets_selected.png", btnMyTickets, 20);
        loadIconButton("/resolvo/assets/new_ticket.png", btnNewTickets, 20);
        loadIconButton("/resolvo/assets/arrow_back.png", btnBackButton, 40);
        
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent event) {
                refreshFooterProfile();
                loadSelectedTicket();
            }
        });
    }
    
    public void setStatus(String status) {
        btnStatus.setText(status);

        switch (status) {
            case "Open":
                btnStatus.setBackground(new java.awt.Color(255, 243, 224));
                btnStatus.setForeground(new java.awt.Color(166, 102, 0));
                btnStatus.setText("Open");
                loadIconButton("/resolvo/assets/open.png", btnStatus, 15);
                break;
            case "In progress":
                btnStatus.setBackground(new java.awt.Color(229, 238, 255));
                btnStatus.setForeground(new java.awt.Color(49, 93, 178));
                btnStatus.setText("In progress");
                loadIconButton("/resolvo/assets/in_progress.png", btnStatus, 15);
                break;
            case "Resolved":
                btnStatus.setBackground(new java.awt.Color(225, 245, 230));
                btnStatus.setForeground(new java.awt.Color(42, 132, 71));
                btnStatus.setText("Resolved");
                loadIconButton("/resolvo/assets/resolved.png", btnStatus, 15);
                break;
            case "Closed":
                btnStatus.setBackground(new java.awt.Color(237, 240, 244));
                btnStatus.setForeground(new java.awt.Color(91, 105, 125));
                btnStatus.setText("Closed");
                loadIconButton("/resolvo/assets/closed.png", btnStatus, 15);
                break;

            default:
                btnStatus.setBackground(new java.awt.Color(237, 240, 244));
                btnStatus.setForeground(new java.awt.Color(91, 105, 125));
                btnStatus.setText(status);
        }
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
        splitRequester = new javax.swing.JSplitPane();
        pnlSidebar = new javax.swing.JPanel();
        pnlBrand = new javax.swing.JPanel();
        lblImage = new javax.swing.JLabel();
        lblBrandName = new javax.swing.JLabel();
        pnlNavButtons = new javax.swing.JPanel();
        btnMyTickets = new javax.swing.JButton();
        btnNewTickets = new javax.swing.JButton();
        pnlNavSpacer = new javax.swing.JPanel();
        pnlFooter = new javax.swing.JPanel();
        jSeparator1 = new javax.swing.JSeparator();
        lblAvatar = new javax.swing.JLabel();
        pnlUserText = new javax.swing.JPanel();
        lblUserName = new javax.swing.JLabel();
        lblRole = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        pnlDetailsPage = new javax.swing.JPanel();
        pnlMainContent = new javax.swing.JPanel();
        pnlHeader = new javax.swing.JPanel();
        btnBackButton = new javax.swing.JButton();
        pnlHeading = new javax.swing.JPanel();
        lblTicketTitle = new javax.swing.JLabel();
        lblDetails = new javax.swing.JLabel();
        btnStatus = new javax.swing.JButton();
        pnlTicketSummaryCard = new javax.swing.JPanel();
        lblDescription = new javax.swing.JLabel();
        txtDescription = new javax.swing.JTextArea();
        jSeparator2 = new javax.swing.JSeparator();
        pnlTicketInfo = new javax.swing.JPanel();
        pnlLocationInfo = new javax.swing.JPanel();
        lblLocationTitle = new javax.swing.JLabel();
        lblLocation = new javax.swing.JLabel();
        lblLocationCont = new javax.swing.JLabel();
        pnlReportedInfo = new javax.swing.JPanel();
        lblReportedTitle = new javax.swing.JLabel();
        lblReported = new javax.swing.JLabel();
        pnlUpdatedInfo = new javax.swing.JPanel();
        lblUpdatedInfo = new javax.swing.JLabel();
        lblUpdated = new javax.swing.JLabel();
        pnlProblemsCard = new javax.swing.JPanel();
        lblProblemsHeading = new javax.swing.JLabel();
        lblProblemsSubtitle = new javax.swing.JLabel();
        jSeparator3 = new javax.swing.JSeparator();
        pnlProblemList = new javax.swing.JPanel();
        problem1 = new resolvo.ui.components.RequesterProblemRowPanel();
        problem2 = new resolvo.ui.components.RequesterProblemRowPanel();
        problem3 = new resolvo.ui.components.RequesterProblemRowPanel();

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

        btnNewTickets.setBackground(new java.awt.Color(18, 36, 59));
        btnNewTickets.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        btnNewTickets.setForeground(java.awt.Color.lightGray);
        btnNewTickets.setText("New Ticket");
        btnNewTickets.setBorderPainted(false);
        btnNewTickets.setContentAreaFilled(false);
        btnNewTickets.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnNewTickets.setFocusPainted(false);
        btnNewTickets.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNewTickets.setIconTextGap(12);
        btnNewTickets.setMaximumSize(new java.awt.Dimension(115, 48));
        btnNewTickets.setMinimumSize(new java.awt.Dimension(115, 48));
        btnNewTickets.setPreferredSize(new java.awt.Dimension(98, 48));
        btnNewTickets.addActionListener(this::btnNewTicketsActionPerformed);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 12, 8, 12);
        pnlNavButtons.add(btnNewTickets, gridBagConstraints);

        pnlNavSpacer.setBackground(new java.awt.Color(16, 36, 59));

        javax.swing.GroupLayout pnlNavSpacerLayout = new javax.swing.GroupLayout(pnlNavSpacer);
        pnlNavSpacer.setLayout(pnlNavSpacerLayout);
        pnlNavSpacerLayout.setHorizontalGroup(
            pnlNavSpacerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        pnlNavSpacerLayout.setVerticalGroup(
            pnlNavSpacerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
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
        lblAvatar.setText("VC");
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
        lblUserName.setText("Vic Altaya");
        pnlUserText.add(lblUserName);

        lblRole.setForeground(new java.awt.Color(170, 184, 200));
        lblRole.setText("Requester");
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

        jScrollPane2.setBackground(new java.awt.Color(245, 246, 248));
        jScrollPane2.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        jScrollPane2.setWheelScrollingEnabled(false);

        pnlDetailsPage.setBackground(new java.awt.Color(245, 246, 248));
        pnlDetailsPage.setLayout(new java.awt.GridBagLayout());

        pnlMainContent.setBackground(new java.awt.Color(245, 246, 248));
        pnlMainContent.setLayout(new java.awt.GridBagLayout());

        pnlHeader.setBackground(new java.awt.Color(245, 246, 248));
        pnlHeader.setLayout(new java.awt.GridBagLayout());

        btnBackButton.setBackground(new java.awt.Color(245, 246, 248));
        btnBackButton.setForeground(new java.awt.Color(246, 248, 251));
        btnBackButton.setText("jButton1");
        btnBackButton.setBorderPainted(false);
        btnBackButton.setContentAreaFilled(false);
        btnBackButton.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnBackButton.setPreferredSize(new java.awt.Dimension(40, 40));
        btnBackButton.addActionListener(this::btnBackButtonActionPerformed);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlHeader.add(btnBackButton, gridBagConstraints);

        pnlHeading.setBackground(new java.awt.Color(245, 246, 248));
        pnlHeading.setLayout(new javax.swing.BoxLayout(pnlHeading, javax.swing.BoxLayout.Y_AXIS));

        lblTicketTitle.setFont(new java.awt.Font("Segoe UI Semibold", 0, 32)); // NOI18N
        lblTicketTitle.setForeground(new java.awt.Color(18, 36, 59));
        lblTicketTitle.setText("Station 6 in IT Laboratory 2 is not working");
        pnlHeading.add(lblTicketTitle);

        lblDetails.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        lblDetails.setForeground(new java.awt.Color(100, 116, 139));
        lblDetails.setText("#1042 · Building A · 2nd floor · IT Laboratory 2");
        pnlHeading.add(lblDetails);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 16);
        pnlHeader.add(pnlHeading, gridBagConstraints);

        btnStatus.setBackground(new java.awt.Color(229, 238, 255));
        btnStatus.setFont(new java.awt.Font("Inter 28pt SemiBold", 0, 14)); // NOI18N
        btnStatus.setForeground(new java.awt.Color(49, 93, 178));
        btnStatus.setText("In Progress");
        btnStatus.setBorderPainted(false);
        btnStatus.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnStatus.setPreferredSize(new java.awt.Dimension(130, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.EAST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 16, 0, 0);
        pnlHeader.add(btnStatus, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 24, 0);
        pnlMainContent.add(pnlHeader, gridBagConstraints);

        pnlTicketSummaryCard.setBackground(java.awt.Color.white);
        pnlTicketSummaryCard.setBorder(javax.swing.BorderFactory.createEmptyBorder(28, 32, 28, 32));
        pnlTicketSummaryCard.setLayout(new java.awt.GridBagLayout());

        lblDescription.setFont(new java.awt.Font("Inter 28pt SemiBold", 0, 22)); // NOI18N
        lblDescription.setForeground(new java.awt.Color(18, 36, 59));
        lblDescription.setText("Details");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlTicketSummaryCard.add(lblDescription, gridBagConstraints);

        txtDescription.setBackground(java.awt.Color.white);
        txtDescription.setColumns(20);
        txtDescription.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        txtDescription.setForeground(new java.awt.Color(64, 81, 106));
        txtDescription.setLineWrap(true);
        txtDescription.setRows(3);
        txtDescription.setText("Several things are wrong at station 6 in the laboratory. The other stations work normally.");
        txtDescription.setWrapStyleWord(true);
        txtDescription.setBorder(null);
        txtDescription.setOpaque(false);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 20, 0);
        pnlTicketSummaryCard.add(txtDescription, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 20, 0);
        pnlTicketSummaryCard.add(jSeparator2, gridBagConstraints);

        pnlTicketInfo.setBackground(java.awt.Color.white);
        pnlTicketInfo.setLayout(new java.awt.GridBagLayout());

        pnlLocationInfo.setBackground(java.awt.Color.white);
        pnlLocationInfo.setLayout(new javax.swing.BoxLayout(pnlLocationInfo, javax.swing.BoxLayout.Y_AXIS));

        lblLocationTitle.setFont(new java.awt.Font("Segoe UI Semibold", 0, 14)); // NOI18N
        lblLocationTitle.setForeground(new java.awt.Color(100, 116, 139));
        lblLocationTitle.setText("Location");
        pnlLocationInfo.add(lblLocationTitle);

        lblLocation.setFont(new java.awt.Font("Segoe UI Semibold", 0, 16)); // NOI18N
        lblLocation.setForeground(new java.awt.Color(18, 36, 59));
        lblLocation.setText("IT Laboratory 2");
        pnlLocationInfo.add(lblLocation);

        lblLocationCont.setFont(new java.awt.Font("Segoe UI Semibold", 0, 16)); // NOI18N
        lblLocationCont.setForeground(new java.awt.Color(18, 36, 59));
        lblLocationCont.setText("<html>College of Computer Studies<br>2nd floor</html>");
        pnlLocationInfo.add(lblLocationCont);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlTicketInfo.add(pnlLocationInfo, gridBagConstraints);

        pnlReportedInfo.setBackground(java.awt.Color.white);
        pnlReportedInfo.setLayout(new javax.swing.BoxLayout(pnlReportedInfo, javax.swing.BoxLayout.Y_AXIS));

        lblReportedTitle.setFont(new java.awt.Font("Segoe UI Semibold", 0, 14)); // NOI18N
        lblReportedTitle.setForeground(new java.awt.Color(100, 116, 139));
        lblReportedTitle.setText("Reported");
        pnlReportedInfo.add(lblReportedTitle);

        lblReported.setFont(new java.awt.Font("Segoe UI Semibold", 0, 16)); // NOI18N
        lblReported.setForeground(new java.awt.Color(18, 36, 59));
        lblReported.setText("19 Oct, 9:12 AM");
        pnlReportedInfo.add(lblReported);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlTicketInfo.add(pnlReportedInfo, gridBagConstraints);

        pnlUpdatedInfo.setBackground(java.awt.Color.white);
        pnlUpdatedInfo.setLayout(new javax.swing.BoxLayout(pnlUpdatedInfo, javax.swing.BoxLayout.Y_AXIS));

        lblUpdatedInfo.setFont(new java.awt.Font("Segoe UI Semibold", 0, 14)); // NOI18N
        lblUpdatedInfo.setForeground(new java.awt.Color(100, 116, 139));
        lblUpdatedInfo.setText("Last updated");
        pnlUpdatedInfo.add(lblUpdatedInfo);

        lblUpdated.setFont(new java.awt.Font("Segoe UI Semibold", 0, 16)); // NOI18N
        lblUpdated.setForeground(new java.awt.Color(18, 36, 59));
        lblUpdated.setText("1 hour ago");
        pnlUpdatedInfo.add(lblUpdated);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlTicketInfo.add(pnlUpdatedInfo, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlTicketSummaryCard.add(pnlTicketInfo, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 24, 0);
        pnlMainContent.add(pnlTicketSummaryCard, gridBagConstraints);

        pnlProblemsCard.setBackground(java.awt.Color.white);
        pnlProblemsCard.setBorder(javax.swing.BorderFactory.createEmptyBorder(28, 32, 28, 32));
        pnlProblemsCard.setLayout(new java.awt.GridBagLayout());

        lblProblemsHeading.setFont(new java.awt.Font("Inter 28pt SemiBold", 0, 22)); // NOI18N
        lblProblemsHeading.setForeground(new java.awt.Color(18, 36, 59));
        lblProblemsHeading.setText("Problems in this ticket");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlProblemsCard.add(lblProblemsHeading, gridBagConstraints);

        lblProblemsSubtitle.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        lblProblemsSubtitle.setForeground(new java.awt.Color(100, 116, 139));
        lblProblemsSubtitle.setText("Track the work on each reported problem.");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlProblemsCard.add(lblProblemsSubtitle, gridBagConstraints);

        jSeparator3.setBackground(java.awt.Color.lightGray);
        jSeparator3.setForeground(java.awt.Color.lightGray);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(15, 0, 0, 0);
        pnlProblemsCard.add(jSeparator3, gridBagConstraints);

        pnlProblemList.setBackground(java.awt.Color.white);
        pnlProblemList.setLayout(new java.awt.GridBagLayout());
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlProblemList.add(problem1, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlProblemList.add(problem2, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlProblemList.add(problem3, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        pnlProblemsCard.add(pnlProblemList, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 24, 0);
        pnlMainContent.add(pnlProblemsCard, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(40, 40, 40, 40);
        pnlDetailsPage.add(pnlMainContent, gridBagConstraints);

        jScrollPane2.setViewportView(pnlDetailsPage);

        splitRequester.setRightComponent(jScrollPane2);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(splitRequester)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(splitRequester)
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnNewTicketsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNewTicketsActionPerformed
        java.awt.Window window = javax.swing.SwingUtilities.getWindowAncestor(this);

        if (window instanceof MainFrame) {
        ((MainFrame) window).showPage("REQUESTER_NEW_TICKET");
        }
    }//GEN-LAST:event_btnNewTicketsActionPerformed

    private void btnBackButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackButtonActionPerformed
        java.awt.Window window = javax.swing.SwingUtilities.getWindowAncestor(this);

        if (window instanceof MainFrame) {
        ((MainFrame) window).showPage("REQUESTER_TICKETS");
        }
    }//GEN-LAST:event_btnBackButtonActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBackButton;
    private javax.swing.JButton btnMyTickets;
    private javax.swing.JButton btnNewTickets;
    private javax.swing.JButton btnStatus;
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    private javax.swing.JSeparator jSeparator3;
    private javax.swing.JLabel lblAvatar;
    private javax.swing.JLabel lblBrandName;
    private javax.swing.JLabel lblDescription;
    private javax.swing.JLabel lblDetails;
    private javax.swing.JLabel lblImage;
    private javax.swing.JLabel lblLocation;
    private javax.swing.JLabel lblLocationCont;
    private javax.swing.JLabel lblLocationTitle;
    private javax.swing.JLabel lblProblemsHeading;
    private javax.swing.JLabel lblProblemsSubtitle;
    private javax.swing.JLabel lblReported;
    private javax.swing.JLabel lblReportedTitle;
    private javax.swing.JLabel lblRole;
    private javax.swing.JLabel lblTicketTitle;
    private javax.swing.JLabel lblUpdated;
    private javax.swing.JLabel lblUpdatedInfo;
    private javax.swing.JLabel lblUserName;
    private javax.swing.JPanel pnlBrand;
    private javax.swing.JPanel pnlDetailsPage;
    private javax.swing.JPanel pnlFooter;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlHeading;
    private javax.swing.JPanel pnlLocationInfo;
    private javax.swing.JPanel pnlMainContent;
    private javax.swing.JPanel pnlNavButtons;
    private javax.swing.JPanel pnlNavSpacer;
    private javax.swing.JPanel pnlProblemList;
    private javax.swing.JPanel pnlProblemsCard;
    private javax.swing.JPanel pnlReportedInfo;
    private javax.swing.JPanel pnlSidebar;
    private javax.swing.JPanel pnlTicketInfo;
    private javax.swing.JPanel pnlTicketSummaryCard;
    private javax.swing.JPanel pnlUpdatedInfo;
    private javax.swing.JPanel pnlUserText;
    private resolvo.ui.components.RequesterProblemRowPanel problem1;
    private resolvo.ui.components.RequesterProblemRowPanel problem2;
    private resolvo.ui.components.RequesterProblemRowPanel problem3;
    private javax.swing.JSplitPane splitRequester;
    private javax.swing.JTextArea txtDescription;
    // End of variables declaration//GEN-END:variables
}
