/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package resolvo.ui;

import javax.swing.JButton;
import resolvo.ui.components.TechnicianTicketRowPanel;

import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import resolvo.database.UserSession;
import resolvo.database.clsConnections;

/**
 *
 * @author Ken
 */
public class TechnicianMyTicketPanel extends javax.swing.JPanel {

    /**
     * Creates new form RequesterNewTicketPanel
     */
    private final java.util.List<TechnicianTicketRowPanel> ticketRows =
        new java.util.ArrayList<>();
    
    private String selectedStatusFilter = "ALL";
    private String selectedPriorityFilter = "ALL";
    
    public TechnicianMyTicketPanel() {
        initComponents();
        loadLogo();
        loadIconButton("/resolvo/assets/my_tickets_selected.png", btnMyTickets, 20);
        loadIconButton("/resolvo/assets/history.png", btnHistory, 20);
        
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent event) {
                refreshFooterProfile();
                loadRealTickets();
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
    
    private void showTickets() {
        pnlTicketListCard.removeAll();

        int row = 0;

        for (TechnicianTicketRowPanel ticketRow : ticketRows) {
            if (ticketRow.matchesFilters(
                selectedStatusFilter,
                selectedPriorityFilter
            )) {
                java.awt.GridBagConstraints gbc =
                    new java.awt.GridBagConstraints();

                gbc.gridx = 0;
                gbc.gridy = row;
                gbc.weightx = 1.0;
                gbc.fill = java.awt.GridBagConstraints.HORIZONTAL;
                gbc.anchor = java.awt.GridBagConstraints.NORTHWEST;

                pnlTicketListCard.add(ticketRow, gbc);
                row++;
            }
        }

        pnlTicketListCard.revalidate();
        pnlTicketListCard.repaint();
    }
    
    private Connection openConnection() {
        return new clsConnections().setConnection();
    }

private String databaseNameToKey(String value) {
    if (value == null) {
        return "OPEN";
    }

    return value
        .toUpperCase()
        .replace(" ", "_");
}

private void loadRealTickets() {
    int technicianId = UserSession.getAccountId();

    if (technicianId == -1) {
        return;
    }

    ticketRows.clear();
    
    int ticketCount = 0;
    int unresolvedProblemCount = 0;
    int urgentTicketCount = 0;

    String sql = """
    SELECT
        t.ticket_id,
        t.title,
        t.date_created,
        r.room_name,
        requester.first_name AS requester_first_name,
        requester.last_name AS requester_last_name,
        priority.priority_name,
        ticket_status.status_name,
        COUNT(DISTINCT problem.ticket_problem_id)
            AS unresolved_problem_count,
        GROUP_CONCAT(
            DISTINCT problem_type.problem_name
            ORDER BY problem_type.problem_name
            SEPARATOR ', '
        ) AS assigned_problems
    FROM ticket_assignment assignment
    JOIN ticket_problem problem
        ON problem.ticket_problem_id =
           assignment.ticket_problem_id
    JOIN problem_status problem_status
        ON problem_status.problem_status_id =
           problem.problem_status_id
    JOIN ticket t
        ON t.ticket_id = problem.ticket_id
    JOIN account requester
        ON requester.account_id =
           t.requester_account_id
    JOIN location location_data
        ON location_data.location_id = t.location_id
    JOIN room r
        ON r.room_id = location_data.room_id
    JOIN ticket_priority priority
        ON priority.ticket_priority_id =
           t.ticket_priority_id
    JOIN ticket_status ticket_status
        ON ticket_status.ticket_status_id =
           t.ticket_status_id
    JOIN problem_type
        ON problem_type.problem_type_id =
           problem.problem_type_id
    WHERE assignment.technician_account_id = ?
      AND assignment.unassigned_at IS NULL
      AND LOWER(problem_status.status_name) <> 'resolved'
    GROUP BY
        t.ticket_id,
        t.title,
        t.date_created,
        r.room_name,
        requester.first_name,
        requester.last_name,
        priority.priority_name,
        ticket_status.status_name
    ORDER BY
        FIELD(
            UPPER(priority.priority_name),
            'URGENT',
            'HIGH',
            'MEDIUM',
            'LOW'
        ),
        t.updated_at DESC
    """;

    try (
        Connection connection = openConnection();
        PreparedStatement statement =
            connection.prepareStatement(sql)
    ) {
        if (connection == null) {
            throw new SQLException(
                "Database connection failed."
            );
        }

        statement.setInt(1, technicianId);

        try (ResultSet result =
                statement.executeQuery()) {

            while (result.next()) {
                int ticketId =
                    result.getInt("ticket_id");
                
                ticketCount++;

                unresolvedProblemCount += result.getInt(
                    "unresolved_problem_count"
                );

                if ("Urgent".equalsIgnoreCase(
                    result.getString("priority_name")
                )) {
                    urgentTicketCount++;
                }

                TechnicianTicketRowPanel card =
                    new TechnicianTicketRowPanel();

                String meta =
                    "#" + ticketId
                    + " · "
                    + result.getString("room_name")
                    + " · "
                    + result.getString(
                        "requester_first_name"
                    )
                    + " "
                    + result.getString(
                        "requester_last_name"
                    );

                String assignedProblems =
                    result.getString(
                        "assigned_problems"
                    );

                card.setTicketData(
                    ticketId,
                    result.getString("title"),
                    meta,
                    assignedProblems,
                    databaseNameToKey(
                        result.getString("priority_name")
                    ),
                    databaseNameToKey(
                        result.getString("status_name")
                    ),
                    "Assigned ticket"
                );

                card.setCursor(
                    new java.awt.Cursor(
                        java.awt.Cursor.HAND_CURSOR
                    )
                );

                card.addMouseListener(
                    new java.awt.event.MouseAdapter() {
                        @Override
                        public void mouseClicked(
                                java.awt.event.MouseEvent event
                        ) {
                            UserSession.setSelectedTicketId(
                                ticketId
                            );

                            java.awt.Window window =
                                javax.swing.SwingUtilities
                                    .getWindowAncestor(
                                        TechnicianMyTicketPanel.this
                                    );

                            if (window instanceof MainFrame) {
                                ((MainFrame) window).showPage(
                                    "TECHNICIAN_UPDATE"
                                );
                            }
                        }
                    }
                );

                ticketRows.add(card);
            }
        }

    } catch (SQLException e) {
        e.printStackTrace();

        javax.swing.JOptionPane.showMessageDialog(
            this,
            "Could not load technician tickets: "
            + e.getMessage(),
            "Database Error",
            javax.swing.JOptionPane.ERROR_MESSAGE
        );
    }
    
    lblTicketsNum.setText(String.valueOf(ticketCount));
    lblProblemNum.setText(
        String.valueOf(unresolvedProblemCount)
    );
    lblUrgentNum.setText(String.valueOf(urgentTicketCount));

    jLabel1.setText(
        ticketCount + " ticket"
        + (ticketCount == 1 ? "" : "s")
        + " with "
        + unresolvedProblemCount
        + " unresolved problem"
        + (unresolvedProblemCount == 1 ? "" : "s")
        + " assigned to you"
    );

    showTickets();
}
    
    private void loadDemoTickets() {
        ticket1.setTicketData(
            1039,
            "Faculty email login keeps failing",
            "#1039 · Faculty Office · Diego Ramos",
            "Email login fails",
            "URGENT",
            "IN_PROGRESS",
            "Assigned 3 h ago"
        );

        ticket2.setTicketData(
            1042,
            "Station 6 in IT Laboratory 2 is not working",
            "#1042 · IT Laboratory 2 · Jenna Cruz",
            "Cannot connect to the internet, Keyboard keys not responding",
            "HIGH",
            "IN_PROGRESS",
            "Assigned 1 h ago"
        );

        ticket3.setTicketData(
            1031,
            "Room 301 equipment problems",
            "#1031 · Room 301 · Marco Reyes",
            "Smart TV will not power on, HDMI port not working",
            "MEDIUM",
            "OPEN",
            "Assigned 1 day ago"
        );

        ticket4.setTicketData(
            1029,
            "Install design software on lab computers",
            "#1029 · IT Laboratory 1 · Lea Torres",
            "Install design software",
            "LOW",
            "IN_PROGRESS",
            "Assigned 2 days ago"
        );

        ticketRows.add(ticket1);
        ticketRows.add(ticket2);
        ticketRows.add(ticket3);
        ticketRows.add(ticket4);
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
        pnlTicketsPage = new javax.swing.JPanel();
        pnlMainContent = new javax.swing.JPanel();
        pnlPageHeader = new javax.swing.JPanel();
        lblMyTickets = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        pnlSummaryRow = new javax.swing.JPanel();
        pnlTicketStat = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        lblTicketsNum = new javax.swing.JLabel();
        pnlProblemStat = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        lblProblemNum = new javax.swing.JLabel();
        pnlUrgentStat = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        lblUrgentNum = new javax.swing.JLabel();
        pnlFilters = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        tglAll = new javax.swing.JToggleButton();
        tglOpen = new javax.swing.JToggleButton();
        tglInProgress = new javax.swing.JToggleButton();
        pnlPriorityFilter = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        tglAllPriority = new javax.swing.JToggleButton();
        tglUrgent = new javax.swing.JToggleButton();
        tglHigh = new javax.swing.JToggleButton();
        tglMedium = new javax.swing.JToggleButton();
        tglLow = new javax.swing.JToggleButton();
        pnlTicketListCard = new javax.swing.JPanel();
        ticket1 = new resolvo.ui.components.TechnicianTicketRowPanel();
        ticket2 = new resolvo.ui.components.TechnicianTicketRowPanel();
        ticket3 = new resolvo.ui.components.TechnicianTicketRowPanel();
        ticket4 = new resolvo.ui.components.TechnicianTicketRowPanel();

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

        btnHistory.setBackground(new java.awt.Color(18, 36, 59));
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

        pnlTicketsPage.setBackground(new java.awt.Color(245, 246, 248));
        pnlTicketsPage.setLayout(new java.awt.GridBagLayout());

        pnlMainContent.setBackground(new java.awt.Color(245, 246, 248));
        pnlMainContent.setLayout(new java.awt.GridBagLayout());

        pnlPageHeader.setBackground(new java.awt.Color(245, 246, 248));
        pnlPageHeader.setLayout(new javax.swing.BoxLayout(pnlPageHeader, javax.swing.BoxLayout.Y_AXIS));

        lblMyTickets.setFont(new java.awt.Font("Segoe UI Semibold", 0, 32)); // NOI18N
        lblMyTickets.setForeground(new java.awt.Color(18, 36, 59));
        lblMyTickets.setText("My Tickets");
        pnlPageHeader.add(lblMyTickets);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(100, 116, 139));
        jLabel1.setText("4 tickets with 6 problems assigned to you, most urgent first");
        pnlPageHeader.add(jLabel1);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 28, 0);
        pnlMainContent.add(pnlPageHeader, gridBagConstraints);

        pnlSummaryRow.setBackground(new java.awt.Color(245, 246, 248));
        pnlSummaryRow.setLayout(new java.awt.GridBagLayout());

        pnlTicketStat.setBackground(java.awt.Color.white);
        pnlTicketStat.setBorder(new javax.swing.border.LineBorder(java.awt.Color.lightGray, 1, true));
        pnlTicketStat.setPreferredSize(new java.awt.Dimension(100, 156));
        pnlTicketStat.setLayout(new java.awt.GridBagLayout());

        jPanel3.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 28, 24, 28));
        jPanel3.setOpaque(false);
        jPanel3.setLayout(new javax.swing.BoxLayout(jPanel3, javax.swing.BoxLayout.Y_AXIS));

        jLabel5.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(100, 116, 139));
        jLabel5.setText("Tickets");
        jPanel3.add(jLabel5);

        lblTicketsNum.setFont(new java.awt.Font("Segoe UI", 1, 48)); // NOI18N
        lblTicketsNum.setForeground(new java.awt.Color(18, 36, 59));
        lblTicketsNum.setText("4");
        jPanel3.add(lblTicketsNum);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlTicketStat.add(jPanel3, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 20);
        pnlSummaryRow.add(pnlTicketStat, gridBagConstraints);

        pnlProblemStat.setBackground(java.awt.Color.white);
        pnlProblemStat.setBorder(new javax.swing.border.LineBorder(java.awt.Color.lightGray, 1, true));
        pnlProblemStat.setPreferredSize(new java.awt.Dimension(100, 156));
        pnlProblemStat.setLayout(new java.awt.GridBagLayout());

        jPanel2.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 28, 24, 28));
        jPanel2.setOpaque(false);
        jPanel2.setLayout(new javax.swing.BoxLayout(jPanel2, javax.swing.BoxLayout.Y_AXIS));

        jLabel6.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(100, 116, 139));
        jLabel6.setText("Problems to resolve");
        jPanel2.add(jLabel6);

        lblProblemNum.setFont(new java.awt.Font("Segoe UI", 1, 48)); // NOI18N
        lblProblemNum.setForeground(new java.awt.Color(18, 36, 59));
        lblProblemNum.setText("6");
        jPanel2.add(lblProblemNum);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlProblemStat.add(jPanel2, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 20);
        pnlSummaryRow.add(pnlProblemStat, gridBagConstraints);

        pnlUrgentStat.setBackground(new java.awt.Color(255, 247, 247));
        pnlUrgentStat.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 147, 147)));
        pnlUrgentStat.setPreferredSize(new java.awt.Dimension(100, 156));
        pnlUrgentStat.setLayout(new java.awt.GridBagLayout());

        jPanel1.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 28, 24, 28));
        jPanel1.setOpaque(false);
        jPanel1.setLayout(new javax.swing.BoxLayout(jPanel1, javax.swing.BoxLayout.Y_AXIS));

        jLabel7.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(184, 42, 42));
        jLabel7.setText("Urgent");
        jPanel1.add(jLabel7);

        lblUrgentNum.setFont(new java.awt.Font("Segoe UI", 1, 48)); // NOI18N
        lblUrgentNum.setForeground(new java.awt.Color(170, 32, 32));
        lblUrgentNum.setText("1");
        jPanel1.add(lblUrgentNum);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlUrgentStat.add(jPanel1, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlSummaryRow.add(pnlUrgentStat, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 28, 0);
        pnlMainContent.add(pnlSummaryRow, gridBagConstraints);

        pnlFilters.setBackground(new java.awt.Color(245, 246, 248));
        pnlFilters.setLayout(new java.awt.GridBagLayout());

        jLabel2.setFont(new java.awt.Font("Segoe UI Semibold", 0, 20)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(18, 36, 59));
        jLabel2.setText("Status: ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 15);
        pnlFilters.add(jLabel2, gridBagConstraints);

        tglAll.setBackground(new java.awt.Color(18, 36, 59));
        groupTicketFilter.add(tglAll);
        tglAll.setFont(new java.awt.Font("Segoe UI Semibold", 0, 15)); // NOI18N
        tglAll.setForeground(java.awt.Color.white);
        tglAll.setSelected(true);
        tglAll.setText("All");
        tglAll.setBorder(new javax.swing.border.LineBorder(java.awt.Color.lightGray, 2, true));
        tglAll.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        tglAll.setFocusPainted(false);
        tglAll.setMinimumSize(new java.awt.Dimension(61, 48));
        tglAll.setPreferredSize(new java.awt.Dimension(50, 28));
        tglAll.addActionListener(this::tglAllActionPerformed);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 10);
        pnlFilters.add(tglAll, gridBagConstraints);

        tglOpen.setBackground(java.awt.Color.white);
        groupTicketFilter.add(tglOpen);
        tglOpen.setFont(new java.awt.Font("Segoe UI Semibold", 0, 15)); // NOI18N
        tglOpen.setForeground(new java.awt.Color(18, 36, 59));
        tglOpen.setText("Open");
        tglOpen.setBorder(new javax.swing.border.LineBorder(java.awt.Color.lightGray, 2, true));
        tglOpen.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        tglOpen.setFocusPainted(false);
        tglOpen.setPreferredSize(new java.awt.Dimension(60, 28));
        tglOpen.addActionListener(this::tglOpenActionPerformed);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 10);
        pnlFilters.add(tglOpen, gridBagConstraints);

        tglInProgress.setBackground(java.awt.Color.white);
        groupTicketFilter.add(tglInProgress);
        tglInProgress.setFont(new java.awt.Font("Segoe UI Semibold", 0, 15)); // NOI18N
        tglInProgress.setForeground(new java.awt.Color(18, 36, 59));
        tglInProgress.setText("In progress");
        tglInProgress.setBorder(new javax.swing.border.LineBorder(java.awt.Color.lightGray, 2, true));
        tglInProgress.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        tglInProgress.setFocusPainted(false);
        tglInProgress.setPreferredSize(new java.awt.Dimension(95, 28));
        tglInProgress.addActionListener(this::tglInProgressActionPerformed);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        pnlFilters.add(tglInProgress, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 20, 0);
        pnlMainContent.add(pnlFilters, gridBagConstraints);

        pnlPriorityFilter.setBackground(new java.awt.Color(245, 246, 248));
        pnlPriorityFilter.setLayout(new java.awt.GridBagLayout());

        jLabel3.setFont(new java.awt.Font("Segoe UI Semibold", 0, 20)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(18, 36, 59));
        jLabel3.setText("Priority:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 15);
        pnlPriorityFilter.add(jLabel3, gridBagConstraints);

        tglAllPriority.setBackground(new java.awt.Color(18, 36, 59));
        groupPriorityFIlter.add(tglAllPriority);
        tglAllPriority.setFont(new java.awt.Font("Segoe UI Semibold", 0, 15)); // NOI18N
        tglAllPriority.setForeground(java.awt.Color.white);
        tglAllPriority.setSelected(true);
        tglAllPriority.setText("All");
        tglAllPriority.setBorder(new javax.swing.border.LineBorder(java.awt.Color.lightGray, 2, true));
        tglAllPriority.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        tglAllPriority.setFocusPainted(false);
        tglAllPriority.setMinimumSize(new java.awt.Dimension(61, 48));
        tglAllPriority.setPreferredSize(new java.awt.Dimension(50, 28));
        tglAllPriority.addActionListener(this::tglAllPriorityActionPerformed);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 10);
        pnlPriorityFilter.add(tglAllPriority, gridBagConstraints);

        tglUrgent.setBackground(java.awt.Color.white);
        groupPriorityFIlter.add(tglUrgent);
        tglUrgent.setFont(new java.awt.Font("Segoe UI Semibold", 0, 15)); // NOI18N
        tglUrgent.setForeground(new java.awt.Color(18, 36, 59));
        tglUrgent.setText("Urgent");
        tglUrgent.setBorder(new javax.swing.border.LineBorder(java.awt.Color.lightGray, 2, true));
        tglUrgent.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        tglUrgent.setFocusPainted(false);
        tglUrgent.setPreferredSize(new java.awt.Dimension(70, 28));
        tglUrgent.addActionListener(this::tglUrgentActionPerformed);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 10);
        pnlPriorityFilter.add(tglUrgent, gridBagConstraints);

        tglHigh.setBackground(java.awt.Color.white);
        groupPriorityFIlter.add(tglHigh);
        tglHigh.setFont(new java.awt.Font("Segoe UI Semibold", 0, 15)); // NOI18N
        tglHigh.setForeground(new java.awt.Color(18, 36, 59));
        tglHigh.setText("High");
        tglHigh.setBorder(new javax.swing.border.LineBorder(java.awt.Color.lightGray, 2, true));
        tglHigh.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        tglHigh.setFocusPainted(false);
        tglHigh.setPreferredSize(new java.awt.Dimension(55, 28));
        tglHigh.addActionListener(this::tglHighActionPerformed);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 10);
        pnlPriorityFilter.add(tglHigh, gridBagConstraints);

        tglMedium.setBackground(java.awt.Color.white);
        groupPriorityFIlter.add(tglMedium);
        tglMedium.setFont(new java.awt.Font("Segoe UI Semibold", 0, 15)); // NOI18N
        tglMedium.setForeground(new java.awt.Color(18, 36, 59));
        tglMedium.setText("Medium");
        tglMedium.setBorder(new javax.swing.border.LineBorder(java.awt.Color.lightGray, 2, true));
        tglMedium.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        tglMedium.setFocusPainted(false);
        tglMedium.setPreferredSize(new java.awt.Dimension(80, 28));
        tglMedium.addActionListener(this::tglMediumActionPerformed);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 4;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 10);
        pnlPriorityFilter.add(tglMedium, gridBagConstraints);

        tglLow.setBackground(java.awt.Color.white);
        groupPriorityFIlter.add(tglLow);
        tglLow.setFont(new java.awt.Font("Segoe UI Semibold", 0, 15)); // NOI18N
        tglLow.setForeground(new java.awt.Color(18, 36, 59));
        tglLow.setText("Low");
        tglLow.setBorder(new javax.swing.border.LineBorder(java.awt.Color.lightGray, 2, true));
        tglLow.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        tglLow.setFocusPainted(false);
        tglLow.setPreferredSize(new java.awt.Dimension(50, 28));
        tglLow.addActionListener(this::tglLowActionPerformed);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 5;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        pnlPriorityFilter.add(tglLow, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 20, 0);
        pnlMainContent.add(pnlPriorityFilter, gridBagConstraints);

        pnlTicketListCard.setBackground(java.awt.Color.white);
        pnlTicketListCard.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        pnlTicketListCard.setLayout(new java.awt.GridBagLayout());
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlTicketListCard.add(ticket1, gridBagConstraints);

        ticket2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                ticket2MouseClicked(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlTicketListCard.add(ticket2, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlTicketListCard.add(ticket3, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlTicketListCard.add(ticket4, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlMainContent.add(pnlTicketListCard, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(40, 40, 40, 40);
        pnlTicketsPage.add(pnlMainContent, gridBagConstraints);

        jScrollPane1.setViewportView(pnlTicketsPage);

        splitRequester.setRightComponent(jScrollPane1);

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

    private void btnHistoryActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHistoryActionPerformed
        java.awt.Window window = javax.swing.SwingUtilities.getWindowAncestor(this);

        if (window instanceof MainFrame) {
        ((MainFrame) window).showPage("TECHNICIAN_HISTORY");
        }
    }//GEN-LAST:event_btnHistoryActionPerformed

    private void tglAllPriorityActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tglAllPriorityActionPerformed
        selectedPriorityFilter = "ALL";
        showTickets();
        
        tglAllPriority.setBackground(
                new java.awt.Color(18, 36, 59)
        );
        tglAllPriority.setForeground(
                new java.awt.Color(255, 255, 255)
        );
        
        tglUrgent.setBackground(
                new java.awt.Color(255, 255, 255)
        );
        tglUrgent.setForeground(
                new java.awt.Color(18, 36, 59)
        );
        
        tglHigh.setBackground(
                new java.awt.Color(255, 255, 255)
        );
        tglHigh.setForeground(
                new java.awt.Color(18, 36, 59)
        );
        
        tglMedium.setBackground(
                new java.awt.Color(255, 255, 255)
        );
        tglMedium.setForeground(
                new java.awt.Color(18, 36, 59)
        );
        
        tglLow.setBackground(
                new java.awt.Color(255, 255, 255)
        );
        tglLow.setForeground(
                new java.awt.Color(18, 36, 59)
        );
    }//GEN-LAST:event_tglAllPriorityActionPerformed

    private void tglAllActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tglAllActionPerformed
        selectedStatusFilter = "ALL";
        showTickets();
        
        tglAll.setBackground(
                new java.awt.Color(18, 36, 59)
        );
        tglAll.setForeground(
                new java.awt.Color(255, 255, 255)
        );
        
        tglInProgress.setBackground(
                new java.awt.Color(255, 255, 255)
        );
        tglInProgress.setForeground(
                new java.awt.Color(18, 36, 59)
        );
        
        tglOpen.setBackground(
                new java.awt.Color(255, 255, 255)
        );
        tglOpen.setForeground(
                new java.awt.Color(18, 36, 59)
        );
    }//GEN-LAST:event_tglAllActionPerformed

    private void tglOpenActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tglOpenActionPerformed
        selectedStatusFilter = "OPEN";
        showTickets();
        
        tglAll.setBackground(
                new java.awt.Color(255, 255, 255)
        );
        tglAll.setForeground(
                new java.awt.Color(18, 36, 59)
        );
        
        tglInProgress.setBackground(
                new java.awt.Color(255, 255, 255)
        );
        tglInProgress.setForeground(
                new java.awt.Color(18, 36, 59)
        );
        
        tglOpen.setBackground(
                new java.awt.Color(18, 36, 59)
        );
        tglOpen.setForeground(
                new java.awt.Color(255, 255, 255)
        );
    }//GEN-LAST:event_tglOpenActionPerformed

    private void tglInProgressActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tglInProgressActionPerformed
        selectedStatusFilter = "IN_PROGRESS";
        showTickets();
        
        tglAll.setBackground(
                new java.awt.Color(255, 255, 255)
        );
        tglAll.setForeground(
                new java.awt.Color(18, 36, 59)
        );
        
        tglInProgress.setBackground(
                new java.awt.Color(18, 36, 59)
        );
        tglInProgress.setForeground(
                new java.awt.Color(255, 255, 255)
        );
        
        tglOpen.setBackground(
                new java.awt.Color(255, 255, 255)
        );
        tglOpen.setForeground(
                new java.awt.Color(18, 36, 59)
        );
    }//GEN-LAST:event_tglInProgressActionPerformed

    private void tglUrgentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tglUrgentActionPerformed
        selectedPriorityFilter = "URGENT";
        showTickets();
        
        tglAllPriority.setBackground(
                new java.awt.Color(255, 255, 255)
        );
        tglAllPriority.setForeground(
                new java.awt.Color(18, 36, 59)
        );
        
        tglUrgent.setBackground(
                new java.awt.Color(18, 36, 59)
        );
        tglUrgent.setForeground(
                new java.awt.Color(255, 255, 255)
        );
        
        tglHigh.setBackground(
                new java.awt.Color(255, 255, 255)
        );
        tglHigh.setForeground(
                new java.awt.Color(18, 36, 59)
        );
        
        tglMedium.setBackground(
                new java.awt.Color(255, 255, 255)
        );
        tglMedium.setForeground(
                new java.awt.Color(18, 36, 59)
        );
        
        tglLow.setBackground(
                new java.awt.Color(255, 255, 255)
        );
        tglLow.setForeground(
                new java.awt.Color(18, 36, 59)
        );
    }//GEN-LAST:event_tglUrgentActionPerformed

    private void tglHighActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tglHighActionPerformed
        selectedPriorityFilter = "HIGH";
        showTickets();
        
        tglAllPriority.setBackground(
                new java.awt.Color(255, 255, 255)
        );
        tglAllPriority.setForeground(
                new java.awt.Color(18, 36, 59)
        );
        
        tglUrgent.setBackground(
                new java.awt.Color(255, 255, 255)
        );
        tglUrgent.setForeground(
                new java.awt.Color(18, 36, 59)
        );
        
        tglHigh.setBackground(
                new java.awt.Color(18, 36, 59)
        );
        tglHigh.setForeground(
                new java.awt.Color(255, 255, 255)
        );
        
        tglMedium.setBackground(
                new java.awt.Color(255, 255, 255)
        );
        tglMedium.setForeground(
                new java.awt.Color(18, 36, 59)
        );
        
        tglLow.setBackground(
                new java.awt.Color(255, 255, 255)
        );
        tglLow.setForeground(
                new java.awt.Color(18, 36, 59)
        );
    }//GEN-LAST:event_tglHighActionPerformed

    private void tglMediumActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tglMediumActionPerformed
        selectedPriorityFilter = "MEDIUM";
        showTickets();
        
        tglAllPriority.setBackground(
                new java.awt.Color(255, 255, 255)
        );
        tglAllPriority.setForeground(
                new java.awt.Color(18, 36, 59)
        );
        
        tglUrgent.setBackground(
                new java.awt.Color(255, 255, 255)
        );
        tglUrgent.setForeground(
                new java.awt.Color(18, 36, 59)
        );
        
        tglHigh.setBackground(
                new java.awt.Color(255, 255, 255)
        );
        tglHigh.setForeground(
                new java.awt.Color(18, 36, 59)
        );
        
        tglMedium.setBackground(
                new java.awt.Color(18, 36, 59)
        );
        tglMedium.setForeground(
                new java.awt.Color(255, 255, 255)
        );
        
        tglLow.setBackground(
                new java.awt.Color(255, 255, 255)
        );
        tglLow.setForeground(
                new java.awt.Color(18, 36, 59)
        );
    }//GEN-LAST:event_tglMediumActionPerformed

    private void tglLowActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tglLowActionPerformed
        selectedPriorityFilter = "LOW";
        showTickets();
        
        tglAllPriority.setBackground(
                new java.awt.Color(255, 255, 255)
        );
        tglAllPriority.setForeground(
                new java.awt.Color(18, 36, 59)
        );
        
        tglUrgent.setBackground(
                new java.awt.Color(255, 255, 255)
        );
        tglUrgent.setForeground(
                new java.awt.Color(18, 36, 59)
        );
        
        tglHigh.setBackground(
                new java.awt.Color(255, 255, 255)
        );
        tglHigh.setForeground(
                new java.awt.Color(18, 36, 59)
        );
        
        tglMedium.setBackground(
                new java.awt.Color(255, 255, 255)
        );
        tglMedium.setForeground(
                new java.awt.Color(18, 36, 59)
        );
        
        tglLow.setBackground(
                new java.awt.Color(18, 36, 59)
        );
        tglLow.setForeground(
                new java.awt.Color(255, 255, 255)
        );
    }//GEN-LAST:event_tglLowActionPerformed

    private void ticket2MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_ticket2MouseClicked
        java.awt.Window window =
        javax.swing.SwingUtilities.getWindowAncestor(this);

        if (window instanceof MainFrame) {
            ((MainFrame) window).showPage("TECHNICIAN_UPDATE");
        }
    }//GEN-LAST:event_ticket2MouseClicked


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnHistory;
    private javax.swing.JButton btnMyTickets;
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.ButtonGroup groupPriorityFIlter;
    private javax.swing.ButtonGroup groupTicketFilter;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JLabel lblAvatar;
    private javax.swing.JLabel lblBrandName;
    private javax.swing.JLabel lblImage;
    private javax.swing.JLabel lblMyTickets;
    private javax.swing.JLabel lblProblemNum;
    private javax.swing.JLabel lblRole;
    private javax.swing.JLabel lblTicketsNum;
    private javax.swing.JLabel lblUrgentNum;
    private javax.swing.JLabel lblUserName;
    private javax.swing.JPanel pnlBrand;
    private javax.swing.JPanel pnlFilters;
    private javax.swing.JPanel pnlFooter;
    private javax.swing.JPanel pnlMainContent;
    private javax.swing.JPanel pnlNavButtons;
    private javax.swing.JPanel pnlNavSpacer;
    private javax.swing.JPanel pnlPageHeader;
    private javax.swing.JPanel pnlPriorityFilter;
    private javax.swing.JPanel pnlProblemStat;
    private javax.swing.JPanel pnlSidebar;
    private javax.swing.JPanel pnlSummaryRow;
    private javax.swing.JPanel pnlTicketListCard;
    private javax.swing.JPanel pnlTicketStat;
    private javax.swing.JPanel pnlTicketsPage;
    private javax.swing.JPanel pnlUrgentStat;
    private javax.swing.JPanel pnlUserText;
    private javax.swing.JSplitPane splitRequester;
    private javax.swing.JToggleButton tglAll;
    private javax.swing.JToggleButton tglAllPriority;
    private javax.swing.JToggleButton tglHigh;
    private javax.swing.JToggleButton tglInProgress;
    private javax.swing.JToggleButton tglLow;
    private javax.swing.JToggleButton tglMedium;
    private javax.swing.JToggleButton tglOpen;
    private javax.swing.JToggleButton tglUrgent;
    private resolvo.ui.components.TechnicianTicketRowPanel ticket1;
    private resolvo.ui.components.TechnicianTicketRowPanel ticket2;
    private resolvo.ui.components.TechnicianTicketRowPanel ticket3;
    private resolvo.ui.components.TechnicianTicketRowPanel ticket4;
    // End of variables declaration//GEN-END:variables
}
