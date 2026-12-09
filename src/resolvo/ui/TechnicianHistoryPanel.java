/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package resolvo.ui;

import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import javax.swing.JButton;
import resolvo.ui.components.TechnicianTicketRowPanel;

import java.awt.Color;
import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import resolvo.database.UserSession;
import resolvo.database.clsConnections;
import resolvo.ui.components.TechnicianHistoryRowPanel;

import resolvo.database.UserSession;

/**
 *
 * @author Ken
 */
public class TechnicianHistoryPanel extends javax.swing.JPanel {

    /**
     * Creates new form RequesterNewTicketPanel
     */
    private final java.util.List<TechnicianTicketRowPanel> ticketRows =
        new java.util.ArrayList<>();
    
    private String selectedStatusFilter = "ALL";
    private String selectedPriorityFilter = "ALL";
    
    private boolean historyLoaded = false;
    
    public TechnicianHistoryPanel() {
        initComponents();
        loadLogo();
        loadIconButton("/resolvo/assets/my_tickets.png", btnMyTickets, 20);
        loadIconButton("/resolvo/assets/history_selected.png", btnHistory, 20);
        
        tglAllHistory.setSelected(true);

        tglAllHistory.addActionListener(e -> setHistoryFilter("ALL"));
        tglResolvedHistory.addActionListener(e -> setHistoryFilter("RESOLVED"));
        tglReassignedHistory.addActionListener(e -> setHistoryFilter("REASSIGNED"));

        txtSearchHistory.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                loadHistory();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                loadHistory();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                loadHistory();
            }
        });
        
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent event) {
                refreshFooterProfile();
                loadHistory();
                loadStatistics();
            }
        });
    }
    
private void refreshFooterProfile() {
    lblAvatar.setText(UserSession.getInitials());
    lblUserName.setText(UserSession.getFullName());
    lblRole.setText(UserSession.getRoleName());

    lblAvatar.revalidate();
    lblAvatar.repaint();
}

private Connection openConnection() {
    return new clsConnections().setConnection();
}

private void setHistoryFilter(String filter) {
    selectedStatusFilter = filter;

    styleHistoryFilter(tglAllHistory, "ALL".equals(filter));
    styleHistoryFilter(tglResolvedHistory, "RESOLVED".equals(filter));
    styleHistoryFilter(tglReassignedHistory, "REASSIGNED".equals(filter));

    loadHistory();
}

private void styleHistoryFilter(
        javax.swing.JToggleButton button,
        boolean selected
) {
    button.setBackground(selected
            ? new Color(18, 36, 59)
            : Color.WHITE);

    button.setForeground(selected
            ? Color.WHITE
            : new Color(18, 36, 59));
}

private void loadHistory() {
    int technicianId = UserSession.getAccountId();

    if (technicianId == -1) {
        return;
    }

    clearHistoryTable();

    Connection connection = openConnection();

    if (connection == null) {
        showEmptyHistoryMessage("Database connection unavailable.");
        return;
    }

    String searchText = txtSearchHistory.getText().trim();

    StringBuilder sql = new StringBuilder("""
        SELECT
            assignment.ticket_assignment_id,
            ticket.ticket_id,
            ticket.title,
            problem_type.problem_name,
            category.category_name,
            problem.problem_description,
            building.building_name,
            floor.floor_name,
            room.room_name,
            assignment.assigned_at,
            assignment.unassigned_at,
            problem.resolved_at,
            problem_status.status_name AS problem_status,
            CASE
                WHEN assignment.unassigned_at IS NOT NULL
                    THEN 'Reassigned'
                ELSE problem_status.status_name
            END AS history_status
        FROM ticket_assignment assignment
        JOIN ticket_problem problem
            ON problem.ticket_problem_id =
               assignment.ticket_problem_id
        JOIN ticket
            ON ticket.ticket_id = problem.ticket_id
        JOIN problem_type
            ON problem_type.problem_type_id =
               problem.problem_type_id
        JOIN problem_category category
            ON category.problem_category_id =
               problem_type.problem_category_id
        JOIN problem_status
            ON problem_status.problem_status_id =
               problem.problem_status_id
        JOIN location
            ON location.location_id = ticket.location_id
        JOIN building
            ON building.building_id = location.building_id
        JOIN floor
            ON floor.floor_id = location.floor_id
        JOIN room
            ON room.room_id = location.room_id
        WHERE assignment.technician_account_id = ?
        """);

    if ("RESOLVED".equals(selectedStatusFilter)) {
        sql.append("""
            AND LOWER(problem_status.status_name) = 'resolved'
            AND assignment.unassigned_at IS NULL
            """);
    } else if ("REASSIGNED".equals(selectedStatusFilter)) {
        sql.append("""
            AND assignment.unassigned_at IS NOT NULL
            """);
    }

    if (!searchText.isEmpty()) {
        sql.append("""
            AND (
                ticket.title LIKE ?
                OR problem_type.problem_name LIKE ?
                OR building.building_name LIKE ?
                OR floor.floor_name LIKE ?
                OR room.room_name LIKE ?
            )
            """);
    }

    sql.append("""
        ORDER BY COALESCE(
            problem.resolved_at,
            assignment.unassigned_at,
            assignment.assigned_at
        ) DESC
        """);

    int row = 1;
    boolean hasRows = false;

    try (
        Connection con = connection;
        PreparedStatement statement = con.prepareStatement(sql.toString())
    ) {
        int parameter = 1;
        statement.setInt(parameter++, technicianId);

        if (!searchText.isEmpty()) {
            String keyword = "%" + searchText + "%";

            statement.setString(parameter++, keyword);
            statement.setString(parameter++, keyword);
            statement.setString(parameter++, keyword);
            statement.setString(parameter++, keyword);
            statement.setString(parameter++, keyword);
        }

        try (ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                hasRows = true;

                TechnicianHistoryRowPanel historyRow =
                        new TechnicianHistoryRowPanel();

                Timestamp assignedAt =
                        result.getTimestamp("assigned_at");

                Timestamp resolvedAt =
                        result.getTimestamp("resolved_at");

                historyRow.setHistoryData(
                        result.getString("problem_name"),
                        result.getString("category_name"),
                        result.getString("problem_description"),
                        result.getString("title"),
                        result.getInt("ticket_id"),
                        result.getString("room_name"),
                        result.getString("building_name")
                                + " · "
                                + result.getString("floor_name"),
                        formatDateTime(assignedAt),
                        resolvedAt == null
                                ? "—"
                                : formatDateTime(resolvedAt),
                        formatDuration(assignedAt, resolvedAt),
                        result.getString("history_status")
                );

                addHistoryRow(historyRow, row++);
            }
        }

        if (!hasRows) {
            showEmptyHistoryMessage(
                    "No technician history matches this filter."
            );
        }

        historyLoaded = true;
    } catch (Exception error) {
        error.printStackTrace();
        showEmptyHistoryMessage("Unable to load technician history.");
    }

    pnlHistoryTableCard.revalidate();
    pnlHistoryTableCard.repaint();
}

private void clearHistoryTable() {
    pnlHistoryTableCard.removeAll();
    pnlHistoryTableCard.setLayout(new GridBagLayout());

    GridBagConstraints headerConstraints =
            new GridBagConstraints();

    headerConstraints.gridx = 0;
    headerConstraints.gridy = 0;
    headerConstraints.fill = GridBagConstraints.HORIZONTAL;
    headerConstraints.anchor = GridBagConstraints.NORTHWEST;
    headerConstraints.weightx = 1.0;

    pnlHistoryTableCard.add(pnlTableHeader, headerConstraints);
}

private void addHistoryRow(
        TechnicianHistoryRowPanel rowPanel,
        int row
) {
    GridBagConstraints constraints =
            new GridBagConstraints();

    constraints.gridx = 0;
    constraints.gridy = row;
    constraints.fill = GridBagConstraints.HORIZONTAL;
    constraints.anchor = GridBagConstraints.NORTHWEST;
    constraints.weightx = 1.0;

    pnlHistoryTableCard.add(rowPanel, constraints);
}

private void showEmptyHistoryMessage(String message) {
    JLabel emptyLabel = new JLabel(message);
    emptyLabel.setFont(new java.awt.Font("Segoe UI", 0, 15));
    emptyLabel.setForeground(new Color(100, 116, 139));
    emptyLabel.setBorder(
            javax.swing.BorderFactory.createEmptyBorder(
                    28, 28, 28, 28
            )
    );

    GridBagConstraints constraints =
            new GridBagConstraints();

    constraints.gridx = 0;
    constraints.gridy = 1;
    constraints.fill = GridBagConstraints.HORIZONTAL;
    constraints.anchor = GridBagConstraints.NORTHWEST;
    constraints.weightx = 1.0;

    pnlHistoryTableCard.add(emptyLabel, constraints);
}

private void loadStatistics() {
    int technicianId = UserSession.getAccountId();

    if (technicianId == -1) {
        return;
    }

    String sql = """
        SELECT
            COUNT(DISTINCT CASE
                WHEN LOWER(problem_status.status_name) = 'resolved'
                 AND problem.resolved_at >=
                     DATE_FORMAT(CURDATE(), '%Y-%m-01')
                 AND assignment.unassigned_at IS NULL
                THEN problem.ticket_problem_id
            END) AS resolved_this_month,

            COUNT(DISTINCT CASE
                WHEN assignment.assigned_at >=
                     DATE_FORMAT(CURDATE(), '%Y-%m-01')
                THEN ticket.ticket_id
            END) AS tickets_worked_this_month,

            AVG(CASE
                WHEN LOWER(problem_status.status_name) = 'resolved'
                 AND problem.resolved_at IS NOT NULL
                 AND assignment.unassigned_at IS NULL
                THEN TIMESTAMPDIFF(
                    MINUTE,
                    assignment.assigned_at,
                    problem.resolved_at
                )
            END) AS average_minutes
        FROM ticket_assignment assignment
        JOIN ticket_problem problem
            ON problem.ticket_problem_id =
               assignment.ticket_problem_id
        JOIN ticket
            ON ticket.ticket_id = problem.ticket_id
        JOIN problem_status
            ON problem_status.problem_status_id =
               problem.problem_status_id
        WHERE assignment.technician_account_id = ?
        """;

    Connection connection = openConnection();

    if (connection == null) {
        return;
    }

    try (
        Connection con = connection;
        PreparedStatement statement = con.prepareStatement(sql)
    ) {
        statement.setInt(1, technicianId);

        try (ResultSet result = statement.executeQuery()) {
            if (result.next()) {
                lblTicketsNum.setText(
                        String.valueOf(
                                result.getInt(
                                        "resolved_this_month"
                                )
                        )
                );

                lblTicketsNum1.setText(
                        String.valueOf(
                                result.getInt(
                                        "tickets_worked_this_month"
                                )
                        )
                );

                long averageMinutes =
                        result.getLong("average_minutes");

                if (result.wasNull()) {
                    lblTicketsNum2.setText("—");
                } else {
                    lblTicketsNum2.setText(
                            formatMinutes(averageMinutes)
                    );
                }
            }
        }
    } catch (Exception error) {
        error.printStackTrace();
    }
}

private String formatDateTime(Timestamp value) {
    if (value == null) {
        return "—";
    }

    java.text.SimpleDateFormat formatter =
            new java.text.SimpleDateFormat(
                    "dd MMM yyyy, hh:mm a"
            );

    return formatter.format(value);
}

private String formatDuration(
        Timestamp assignedAt,
        Timestamp resolvedAt
) {
    if (assignedAt == null || resolvedAt == null) {
        return "Not resolved";
    }

    long minutes = Math.max(
            0,
            (resolvedAt.getTime() - assignedAt.getTime())
                    / 60000L
    );

    return formatMinutes(minutes);
}

private String formatMinutes(long minutes) {
    long hours = minutes / 60;
    long remainingMinutes = minutes % 60;

    if (hours == 0) {
        return remainingMinutes + " min";
    }

    if (remainingMinutes == 0) {
        return hours + " h";
    }

    return hours + " h " + remainingMinutes + " min";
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
        groupTicketFilter = new javax.swing.ButtonGroup();
        groupPriorityFIlter = new javax.swing.ButtonGroup();
        groupHistoryFilters = new javax.swing.ButtonGroup();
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
        pnlHistoryPage = new javax.swing.JPanel();
        pnMainContent = new javax.swing.JPanel();
        pnlPageHeader = new javax.swing.JPanel();
        pnlTitleArea = new javax.swing.JPanel();
        lblPageTitle = new javax.swing.JLabel();
        lblPageSubtitle = new javax.swing.JLabel();
        pnlSearchArea = new javax.swing.JPanel();
        txtSearchHistory = new javax.swing.JTextField();
        pnlStatsRow = new javax.swing.JPanel();
        pnlResolvedStat = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        lblTicketsNum = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        pnlTicketsStat = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        lblTicketsNum1 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        pnlAverageTimeStat = new javax.swing.JPanel();
        jLabel9 = new javax.swing.JLabel();
        lblTicketsNum2 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        pnlFilterRow = new javax.swing.JPanel();
        tglAllHistory = new javax.swing.JToggleButton();
        tglResolvedHistory = new javax.swing.JToggleButton();
        tglReassignedHistory = new javax.swing.JToggleButton();
        pnlHistoryTableCard = new javax.swing.JPanel();
        pnlTableHeader = new javax.swing.JPanel();
        lblColumnProblem = new javax.swing.JLabel();
        lblColumnTicket = new javax.swing.JLabel();
        lblColumnLocation = new javax.swing.JLabel();
        lblColumnAssigned = new javax.swing.JLabel();
        lblColumnResolved = new javax.swing.JLabel();
        lblColumnStatus = new javax.swing.JLabel();
        technicianHistoryRowPanel1 = new resolvo.ui.components.TechnicianHistoryRowPanel();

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
        btnMyTickets.setForeground(java.awt.Color.lightGray);
        btnMyTickets.setText("My tickets");
        btnMyTickets.setBorderPainted(false);
        btnMyTickets.setContentAreaFilled(false);
        btnMyTickets.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnMyTickets.setFocusPainted(false);
        btnMyTickets.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnMyTickets.setIconTextGap(12);
        btnMyTickets.setMaximumSize(new java.awt.Dimension(98, 48));
        btnMyTickets.setMinimumSize(new java.awt.Dimension(98, 48));
        btnMyTickets.setPreferredSize(new java.awt.Dimension(98, 48));
        btnMyTickets.addActionListener(this::btnMyTicketsActionPerformed);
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
        btnHistory.setForeground(java.awt.Color.white);
        btnHistory.setText("History");
        btnHistory.setBorderPainted(false);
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
            .addGap(0, 700, Short.MAX_VALUE)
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

        pnlHistoryPage.setBackground(new java.awt.Color(245, 246, 248));
        pnlHistoryPage.setBorder(javax.swing.BorderFactory.createEmptyBorder(48, 56, 48, 56));
        pnlHistoryPage.setLayout(new java.awt.GridBagLayout());

        pnMainContent.setBackground(new java.awt.Color(245, 246, 248));
        pnMainContent.setLayout(new java.awt.GridBagLayout());

        pnlPageHeader.setBackground(new java.awt.Color(245, 246, 248));
        pnlPageHeader.setOpaque(false);
        pnlPageHeader.setLayout(new java.awt.GridBagLayout());

        pnlTitleArea.setOpaque(false);
        pnlTitleArea.setLayout(new javax.swing.BoxLayout(pnlTitleArea, javax.swing.BoxLayout.Y_AXIS));

        lblPageTitle.setFont(new java.awt.Font("Segoe UI Semibold", 0, 32)); // NOI18N
        lblPageTitle.setForeground(new java.awt.Color(18, 36, 59));
        lblPageTitle.setText("History");
        pnlTitleArea.add(lblPageTitle);

        lblPageSubtitle.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        lblPageSubtitle.setForeground(new java.awt.Color(100, 116, 139));
        lblPageSubtitle.setText("Your recent ticket activity and updates.");
        pnlTitleArea.add(lblPageSubtitle);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlPageHeader.add(pnlTitleArea, gridBagConstraints);

        pnlSearchArea.setOpaque(false);
        pnlSearchArea.setLayout(new java.awt.BorderLayout());

        txtSearchHistory.setBackground(java.awt.Color.white);
        txtSearchHistory.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        txtSearchHistory.setForeground(new java.awt.Color(16, 36, 59));
        txtSearchHistory.setToolTipText("Search problems or tickets");
        txtSearchHistory.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 227, 236)));
        txtSearchHistory.setPreferredSize(new java.awt.Dimension(365, 52));
        pnlSearchArea.add(txtSearchHistory, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.EAST;
        pnlPageHeader.add(pnlSearchArea, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 28, 0);
        pnMainContent.add(pnlPageHeader, gridBagConstraints);

        pnlStatsRow.setBackground(java.awt.Color.white);
        pnlStatsRow.setOpaque(false);
        pnlStatsRow.setLayout(new java.awt.GridBagLayout());

        pnlResolvedStat.setBackground(java.awt.Color.white);
        pnlResolvedStat.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)), javax.swing.BorderFactory.createEmptyBorder(24, 28, 24, 28)));
        pnlResolvedStat.setPreferredSize(new java.awt.Dimension(100, 172));
        pnlResolvedStat.setLayout(new javax.swing.BoxLayout(pnlResolvedStat, javax.swing.BoxLayout.Y_AXIS));

        jLabel5.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(100, 116, 139));
        jLabel5.setText("Problems resolved");
        pnlResolvedStat.add(jLabel5);

        lblTicketsNum.setFont(new java.awt.Font("Segoe UI", 1, 48)); // NOI18N
        lblTicketsNum.setForeground(new java.awt.Color(18, 36, 59));
        lblTicketsNum.setText("1");
        pnlResolvedStat.add(lblTicketsNum);

        jLabel6.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(100, 116, 139));
        jLabel6.setText("This Month");
        pnlResolvedStat.add(jLabel6);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 20);
        pnlStatsRow.add(pnlResolvedStat, gridBagConstraints);

        pnlTicketsStat.setBackground(java.awt.Color.white);
        pnlTicketsStat.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)), javax.swing.BorderFactory.createEmptyBorder(24, 28, 24, 28)));
        pnlTicketsStat.setPreferredSize(new java.awt.Dimension(100, 172));
        pnlTicketsStat.setLayout(new javax.swing.BoxLayout(pnlTicketsStat, javax.swing.BoxLayout.Y_AXIS));

        jLabel7.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(100, 116, 139));
        jLabel7.setText("Tickets worked on");
        pnlTicketsStat.add(jLabel7);

        lblTicketsNum1.setFont(new java.awt.Font("Segoe UI", 1, 48)); // NOI18N
        lblTicketsNum1.setForeground(new java.awt.Color(18, 36, 59));
        lblTicketsNum1.setText("2");
        pnlTicketsStat.add(lblTicketsNum1);

        jLabel8.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(100, 116, 139));
        jLabel8.setText("This Month");
        pnlTicketsStat.add(jLabel8);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 20);
        pnlStatsRow.add(pnlTicketsStat, gridBagConstraints);

        pnlAverageTimeStat.setBackground(java.awt.Color.white);
        pnlAverageTimeStat.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)), javax.swing.BorderFactory.createEmptyBorder(24, 28, 24, 28)));
        pnlAverageTimeStat.setPreferredSize(new java.awt.Dimension(100, 172));
        pnlAverageTimeStat.setLayout(new javax.swing.BoxLayout(pnlAverageTimeStat, javax.swing.BoxLayout.Y_AXIS));

        jLabel9.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(100, 116, 139));
        jLabel9.setText("Average time to resolve");
        pnlAverageTimeStat.add(jLabel9);

        lblTicketsNum2.setFont(new java.awt.Font("Segoe UI", 1, 48)); // NOI18N
        lblTicketsNum2.setForeground(new java.awt.Color(18, 36, 59));
        lblTicketsNum2.setText("1h 25min");
        pnlAverageTimeStat.add(lblTicketsNum2);

        jLabel10.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(100, 116, 139));
        jLabel10.setText("From assigned to resolved");
        pnlAverageTimeStat.add(jLabel10);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlStatsRow.add(pnlAverageTimeStat, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 34, 0);
        pnMainContent.add(pnlStatsRow, gridBagConstraints);

        pnlFilterRow.setOpaque(false);
        pnlFilterRow.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 0));

        tglAllHistory.setBackground(new java.awt.Color(18, 36, 59));
        groupHistoryFilters.add(tglAllHistory);
        tglAllHistory.setFont(new java.awt.Font("Segoe UI Semibold", 0, 15)); // NOI18N
        tglAllHistory.setForeground(java.awt.Color.white);
        tglAllHistory.setText("All");
        tglAllHistory.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        tglAllHistory.setFocusPainted(false);
        pnlFilterRow.add(tglAllHistory);

        tglResolvedHistory.setBackground(java.awt.Color.white);
        groupHistoryFilters.add(tglResolvedHistory);
        tglResolvedHistory.setFont(new java.awt.Font("Segoe UI Semibold", 0, 15)); // NOI18N
        tglResolvedHistory.setForeground(new java.awt.Color(18, 36, 59));
        tglResolvedHistory.setText("Resolved");
        tglResolvedHistory.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        tglResolvedHistory.setFocusPainted(false);
        pnlFilterRow.add(tglResolvedHistory);

        tglReassignedHistory.setBackground(java.awt.Color.white);
        groupHistoryFilters.add(tglReassignedHistory);
        tglReassignedHistory.setFont(new java.awt.Font("Segoe UI Semibold", 0, 15)); // NOI18N
        tglReassignedHistory.setForeground(new java.awt.Color(18, 36, 59));
        tglReassignedHistory.setText("Reassigned");
        tglReassignedHistory.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        tglReassignedHistory.setFocusPainted(false);
        pnlFilterRow.add(tglReassignedHistory);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 20, 0);
        pnMainContent.add(pnlFilterRow, gridBagConstraints);

        pnlHistoryTableCard.setBackground(java.awt.Color.white);
        pnlHistoryTableCard.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        pnlHistoryTableCard.setLayout(new java.awt.GridBagLayout());

        pnlTableHeader.setBackground(new java.awt.Color(251, 252, 254));
        pnlTableHeader.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(233, 238, 243)), javax.swing.BorderFactory.createEmptyBorder(16, 28, 16, 28)));
        pnlTableHeader.setLayout(new java.awt.GridBagLayout());

        lblColumnProblem.setFont(new java.awt.Font("Segoe UI Semibold", 0, 14)); // NOI18N
        lblColumnProblem.setForeground(new java.awt.Color(100, 116, 139));
        lblColumnProblem.setText("Problem");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 2.45;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 18);
        pnlTableHeader.add(lblColumnProblem, gridBagConstraints);

        lblColumnTicket.setFont(new java.awt.Font("Segoe UI Semibold", 0, 14)); // NOI18N
        lblColumnTicket.setForeground(new java.awt.Color(100, 116, 139));
        lblColumnTicket.setText("Ticket");
        lblColumnTicket.setToolTipText("");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.9;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 18);
        pnlTableHeader.add(lblColumnTicket, gridBagConstraints);

        lblColumnLocation.setFont(new java.awt.Font("Segoe UI Semibold", 0, 14)); // NOI18N
        lblColumnLocation.setForeground(new java.awt.Color(100, 116, 139));
        lblColumnLocation.setText("Location");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.9;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 18);
        pnlTableHeader.add(lblColumnLocation, gridBagConstraints);

        lblColumnAssigned.setFont(new java.awt.Font("Segoe UI Semibold", 0, 14)); // NOI18N
        lblColumnAssigned.setForeground(new java.awt.Color(100, 116, 139));
        lblColumnAssigned.setText("Assigned");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.35;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 18);
        pnlTableHeader.add(lblColumnAssigned, gridBagConstraints);

        lblColumnResolved.setFont(new java.awt.Font("Segoe UI Semibold", 0, 14)); // NOI18N
        lblColumnResolved.setForeground(new java.awt.Color(100, 116, 139));
        lblColumnResolved.setText("Resolved");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 4;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.55;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 18);
        pnlTableHeader.add(lblColumnResolved, gridBagConstraints);

        lblColumnStatus.setFont(new java.awt.Font("Segoe UI Semibold", 0, 14)); // NOI18N
        lblColumnStatus.setForeground(new java.awt.Color(100, 116, 139));
        lblColumnStatus.setText("Status");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 5;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.15;
        pnlTableHeader.add(lblColumnStatus, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlHistoryTableCard.add(pnlTableHeader, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlHistoryTableCard.add(technicianHistoryRowPanel1, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnMainContent.add(pnlHistoryTableCard, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlHistoryPage.add(pnMainContent, gridBagConstraints);

        jScrollPane1.setViewportView(pnlHistoryPage);

        splitRequester.setRightComponent(jScrollPane1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(splitRequester, javax.swing.GroupLayout.DEFAULT_SIZE, 1459, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(splitRequester)
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnHistoryActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHistoryActionPerformed
        java.awt.Window window = javax.swing.SwingUtilities.getWindowAncestor(this);

        if (window instanceof MainFrame) {
        ((MainFrame) window).showPage("TECHNICIAN_HISTORY");
        }
    }//GEN-LAST:event_btnHistoryActionPerformed

    private void btnMyTicketsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMyTicketsActionPerformed
        java.awt.Window window = javax.swing.SwingUtilities.getWindowAncestor(this);

        if (window instanceof MainFrame) {
        ((MainFrame) window).showPage("TECHNICIAN_TICKETS");
        }
    }//GEN-LAST:event_btnMyTicketsActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnHistory;
    private javax.swing.JButton btnMyTickets;
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.ButtonGroup groupHistoryFilters;
    private javax.swing.ButtonGroup groupPriorityFIlter;
    private javax.swing.ButtonGroup groupTicketFilter;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JLabel lblAvatar;
    private javax.swing.JLabel lblBrandName;
    private javax.swing.JLabel lblColumnAssigned;
    private javax.swing.JLabel lblColumnLocation;
    private javax.swing.JLabel lblColumnProblem;
    private javax.swing.JLabel lblColumnResolved;
    private javax.swing.JLabel lblColumnStatus;
    private javax.swing.JLabel lblColumnTicket;
    private javax.swing.JLabel lblImage;
    private javax.swing.JLabel lblPageSubtitle;
    private javax.swing.JLabel lblPageTitle;
    private javax.swing.JLabel lblRole;
    private javax.swing.JLabel lblTicketsNum;
    private javax.swing.JLabel lblTicketsNum1;
    private javax.swing.JLabel lblTicketsNum2;
    private javax.swing.JLabel lblUserName;
    private javax.swing.JPanel pnMainContent;
    private javax.swing.JPanel pnlAverageTimeStat;
    private javax.swing.JPanel pnlBrand;
    private javax.swing.JPanel pnlFilterRow;
    private javax.swing.JPanel pnlFooter;
    private javax.swing.JPanel pnlHistoryPage;
    private javax.swing.JPanel pnlHistoryTableCard;
    private javax.swing.JPanel pnlNavButtons;
    private javax.swing.JPanel pnlNavSpacer;
    private javax.swing.JPanel pnlPageHeader;
    private javax.swing.JPanel pnlResolvedStat;
    private javax.swing.JPanel pnlSearchArea;
    private javax.swing.JPanel pnlSidebar;
    private javax.swing.JPanel pnlStatsRow;
    private javax.swing.JPanel pnlTableHeader;
    private javax.swing.JPanel pnlTicketsStat;
    private javax.swing.JPanel pnlTitleArea;
    private javax.swing.JPanel pnlUserText;
    private javax.swing.JSplitPane splitRequester;
    private resolvo.ui.components.TechnicianHistoryRowPanel technicianHistoryRowPanel1;
    private javax.swing.JToggleButton tglAllHistory;
    private javax.swing.JToggleButton tglReassignedHistory;
    private javax.swing.JToggleButton tglResolvedHistory;
    private javax.swing.JTextField txtSearchHistory;
    // End of variables declaration//GEN-END:variables
}
