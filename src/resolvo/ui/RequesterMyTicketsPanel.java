/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package resolvo.ui;

import javax.swing.JButton;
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
import resolvo.ui.components.RequesterTicketCardPanel;

/**
 *
 * @author Ken
 */
public class RequesterMyTicketsPanel extends javax.swing.JPanel {
    
    private Connection openConnection() {
    return new clsConnections().setConnection();
}

private void loadTickets() {
    int accountId = UserSession.getAccountId();

    if (accountId == -1) {
        return;
    }

    pnlTicketList.removeAll();
    
    pnlTicketList.setMinimumSize(
        new java.awt.Dimension(0, 0)
    );

    pnlTicketList.setPreferredSize(null);

    String sql = """
        SELECT
            t.ticket_id,
            t.title,
            b.building_name,
            f.floor_name,
            r.room_name,
            ts.status_name,
            COUNT(tp.ticket_problem_id) AS total_problems,
            SUM(
                CASE
                    WHEN ps.status_name = 'Resolved' THEN 1
                    ELSE 0
                END
            ) AS resolved_problems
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
        LEFT JOIN ticket_problem tp
            ON tp.ticket_id = t.ticket_id
        LEFT JOIN problem_status ps
            ON ps.problem_status_id = tp.problem_status_id
        WHERE t.requester_account_id = ?
        GROUP BY
            t.ticket_id,
            t.title,
            b.building_name,
            f.floor_name,
            r.room_name,
            ts.status_name,
            t.date_created
        ORDER BY t.date_created DESC
        """;

    int row = 0;

    try (
        Connection connection = openConnection();
        PreparedStatement statement = connection.prepareStatement(sql)
    ) {
        if (connection == null) {
            throw new SQLException("Database connection failed.");
        }

        statement.setInt(1, accountId);

        try (ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                int ticketId = result.getInt("ticket_id");
                String title = result.getString("title");

                String details =
                    "#" + ticketId
                    + " · " + result.getString("building_name")
                    + " · " + result.getString("floor_name")
                    + " · " + result.getString("room_name");

                String status = result.getString("status_name");
                int totalProblems = result.getInt("total_problems");
                int resolvedProblems = result.getInt("resolved_problems");

                RequesterTicketCardPanel card =
                    new RequesterTicketCardPanel();

                card.setTicketData(
                    title,
                    details,
                    status,
                    resolvedProblems,
                    totalProblems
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
                            UserSession.setSelectedTicketId(ticketId);

                            java.awt.Window window =
                                javax.swing.SwingUtilities.getWindowAncestor(
                                    RequesterMyTicketsPanel.this
                                );

                            if (window instanceof MainFrame) {
                                ((MainFrame) window).showPage(
                                    "REQUESTER_DETAIL_TICKET"
                                );
                            }
                        }
                    }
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
                    new Insets(0, 0, 18, 0);

                pnlTicketList.add(card, constraints);
            }
        }

        if (row == 0) {
            JLabel emptyLabel = new JLabel(
                "You have not submitted any tickets yet."
            );

            emptyLabel.setFont(
                new java.awt.Font(
                    "Segoe UI",
                    java.awt.Font.PLAIN,
                    16
                )
            );

            emptyLabel.setForeground(
                new java.awt.Color(100, 116, 139)
            );

            GridBagConstraints constraints =
                new GridBagConstraints();

            constraints.gridx = 0;
            constraints.gridy = 0;
            constraints.anchor =
                GridBagConstraints.NORTHWEST;
            constraints.weightx = 1.0;

            pnlTicketList.add(emptyLabel, constraints);
        }

    } catch (SQLException e) {
        e.printStackTrace();

        JLabel errorLabel = new JLabel(
            "Could not load your tickets."
        );

        errorLabel.setForeground(
            new java.awt.Color(180, 35, 24)
        );

        pnlTicketList.add(errorLabel);
    }

    GridBagConstraints spacerConstraints =
        new GridBagConstraints();

    spacerConstraints.gridx = 0;
    spacerConstraints.gridy = row + 1;
    spacerConstraints.fill = GridBagConstraints.BOTH;
    spacerConstraints.weightx = 1.0;
    spacerConstraints.weighty = 1.0;

    javax.swing.JPanel dynamicSpacer =
        new javax.swing.JPanel();

    dynamicSpacer.setOpaque(false);

    pnlTicketList.add(
        dynamicSpacer,
        spacerConstraints
    );

    pnlTicketList.revalidate();
    pnlTicketList.repaint();
}

private void loadProfile() {
    lblUserName.setText(UserSession.getFullName());
    lblRole.setText(UserSession.getRoleName());
    lblAvatar.setText(UserSession.getInitials());
}
private void loadProfileFooter() {
    lblAvatar.setText(UserSession.getInitials());
    lblUserName.setText(UserSession.getFullName());
    lblRole.setText(UserSession.getRoleName());
}

private void restoreFooterStyle() {
    java.awt.Color sidebarColor =
        new java.awt.Color(16, 36, 59);

    java.awt.Color separatorColor =
        new java.awt.Color(58, 80, 104);

    pnlFooter.setBackground(sidebarColor);

    pnlFooter.setMinimumSize(
        new java.awt.Dimension(248, 112)
    );

    pnlFooter.setPreferredSize(
        new java.awt.Dimension(248, 112)
    );

    jSeparator1.setForeground(separatorColor);
    jSeparator1.setBackground(separatorColor);

    lblAvatar.setOpaque(true);

    lblAvatar.setBackground(
        new java.awt.Color(39, 61, 85)
    );

    lblAvatar.setForeground(java.awt.Color.WHITE);

    lblAvatar.setHorizontalAlignment(
        javax.swing.SwingConstants.CENTER
    );

    lblAvatar.setMinimumSize(
        new java.awt.Dimension(40, 40)
    );

    lblAvatar.setPreferredSize(
        new java.awt.Dimension(40, 40)
    );

    lblAvatar.setMaximumSize(
        new java.awt.Dimension(40, 40)
    );

    pnlFooter.revalidate();
    pnlFooter.repaint();
}
    /**
     * Creates new form RequesterNewTicketPanel
     */
    public RequesterMyTicketsPanel() {
        initComponents();
        loadProfileFooter();
        restoreFooterStyle();
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent event) {
                loadProfileFooter();
                loadTickets();
                
                javax.swing.SwingUtilities.invokeLater(() -> {
                    jScrollPane2.getVerticalScrollBar().setValue(0);
                });
            }
        });
        loadLogo();
        loadIconButton("/resolvo/assets/my_tickets_selected.png", btnMyTickets);
        loadIconButton("/resolvo/assets/new_ticket.png", btnNewTickets);
        loadIconButton("/resolvo/assets/new_ticket_selected.png", btnCreateTicket);
    }
    
    public void loadIconButton(String filePath, JButton button){
        java.net.URL iconUrl = getClass().getResource(
            filePath
        );
        
        if (iconUrl == null) {
            return;
        }
        
        javax.swing.ImageIcon original = new javax.swing.ImageIcon(iconUrl);
        
        int maxWidth = 20;
        int maxHeight = 20;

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
        pnlTicketsPage = new javax.swing.JPanel();
        pnlMainContent = new javax.swing.JPanel();
        pnlHeader = new javax.swing.JPanel();
        pnlHeading = new javax.swing.JPanel();
        lblMyTickets = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        btnCreateTicket = new javax.swing.JButton();
        pnlTicketList = new javax.swing.JPanel();
        ticketCard1 = new resolvo.ui.components.RequesterTicketCardPanel();
        ticketCard2 = new resolvo.ui.components.RequesterTicketCardPanel();
        ticketCard3 = new resolvo.ui.components.RequesterTicketCardPanel();
        pnlListSpacer = new javax.swing.JPanel();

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
            .addGap(0, 248, Short.MAX_VALUE)
        );
        pnlNavSpacerLayout.setVerticalGroup(
            pnlNavSpacerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 621, Short.MAX_VALUE)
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
        lblUserName.setText("Shiercane Brent Albaran");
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

        pnlTicketsPage.setBackground(new java.awt.Color(245, 246, 248));
        pnlTicketsPage.setLayout(new java.awt.GridBagLayout());

        pnlMainContent.setBackground(new java.awt.Color(245, 246, 248));
        pnlMainContent.setLayout(new java.awt.GridBagLayout());

        pnlHeader.setBackground(new java.awt.Color(245, 246, 248));
        pnlHeader.setLayout(new java.awt.GridBagLayout());

        pnlHeading.setBackground(new java.awt.Color(245, 246, 248));
        pnlHeading.setLayout(new javax.swing.BoxLayout(pnlHeading, javax.swing.BoxLayout.Y_AXIS));

        lblMyTickets.setFont(new java.awt.Font("Segoe UI Semibold", 0, 32)); // NOI18N
        lblMyTickets.setForeground(new java.awt.Color(18, 36, 59));
        lblMyTickets.setText("My Tickets");
        pnlHeading.add(lblMyTickets);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(100, 116, 139));
        jLabel1.setText("These are the tickets that you reported");
        pnlHeading.add(jLabel1);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 16);
        pnlHeader.add(pnlHeading, gridBagConstraints);

        btnCreateTicket.setBackground(new java.awt.Color(17, 124, 128));
        btnCreateTicket.setFont(new java.awt.Font("Segoe UI Semibold", 0, 16)); // NOI18N
        btnCreateTicket.setForeground(java.awt.Color.white);
        btnCreateTicket.setText("New Ticket");
        btnCreateTicket.setToolTipText("");
        btnCreateTicket.setBorderPainted(false);
        btnCreateTicket.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnCreateTicket.setFocusPainted(false);
        btnCreateTicket.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnCreateTicket.setIconTextGap(12);
        btnCreateTicket.setPreferredSize(new java.awt.Dimension(170, 48));
        btnCreateTicket.addActionListener(this::btnCreateTicketActionPerformed);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.EAST;
        pnlHeader.add(btnCreateTicket, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 24, 0);
        pnlMainContent.add(pnlHeader, gridBagConstraints);

        pnlTicketList.setBackground(new java.awt.Color(245, 246, 248));
        pnlTicketList.setLayout(new java.awt.GridBagLayout());

        ticketCard1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                ticketCard1MouseClicked(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 18, 0);
        pnlTicketList.add(ticketCard1, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 18, 0);
        pnlTicketList.add(ticketCard2, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlTicketList.add(ticketCard3, gridBagConstraints);

        pnlListSpacer.setBackground(new java.awt.Color(245, 246, 248));

        javax.swing.GroupLayout pnlListSpacerLayout = new javax.swing.GroupLayout(pnlListSpacer);
        pnlListSpacer.setLayout(pnlListSpacerLayout);
        pnlListSpacerLayout.setHorizontalGroup(
            pnlListSpacerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1110, Short.MAX_VALUE)
        );
        pnlListSpacerLayout.setVerticalGroup(
            pnlListSpacerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlTicketList.add(pnlListSpacer, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlMainContent.add(pnlTicketList, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(40, 40, 40, 40);
        pnlTicketsPage.add(pnlMainContent, gridBagConstraints);

        jScrollPane2.setViewportView(pnlTicketsPage);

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

    private void ticketCard1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_ticketCard1MouseClicked
        java.awt.Window window = javax.swing.SwingUtilities.getWindowAncestor(this);

        if (window instanceof MainFrame) {
        ((MainFrame) window).showPage("REQUESTER_DETAIL_TICKET");
        }
    }//GEN-LAST:event_ticketCard1MouseClicked

    private void btnCreateTicketActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCreateTicketActionPerformed
        java.awt.Window window =
        javax.swing.SwingUtilities.getWindowAncestor(this);

        if (window instanceof MainFrame) {
            ((MainFrame) window).showPage("REQUESTER_NEW_TICKET");
        }
    }//GEN-LAST:event_btnCreateTicketActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCreateTicket;
    private javax.swing.JButton btnMyTickets;
    private javax.swing.JButton btnNewTickets;
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JLabel lblAvatar;
    private javax.swing.JLabel lblBrandName;
    private javax.swing.JLabel lblImage;
    private javax.swing.JLabel lblMyTickets;
    private javax.swing.JLabel lblRole;
    private javax.swing.JLabel lblUserName;
    private javax.swing.JPanel pnlBrand;
    private javax.swing.JPanel pnlFooter;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlHeading;
    private javax.swing.JPanel pnlListSpacer;
    private javax.swing.JPanel pnlMainContent;
    private javax.swing.JPanel pnlNavButtons;
    private javax.swing.JPanel pnlNavSpacer;
    private javax.swing.JPanel pnlSidebar;
    private javax.swing.JPanel pnlTicketList;
    private javax.swing.JPanel pnlTicketsPage;
    private javax.swing.JPanel pnlUserText;
    private javax.swing.JSplitPane splitRequester;
    private resolvo.ui.components.RequesterTicketCardPanel ticketCard1;
    private resolvo.ui.components.RequesterTicketCardPanel ticketCard2;
    private resolvo.ui.components.RequesterTicketCardPanel ticketCard3;
    // End of variables declaration//GEN-END:variables
}
