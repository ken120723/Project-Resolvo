/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package resolvo.ui;

import javax.swing.JButton;
import resolvo.database.clsConnections;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import java.sql.*;
import java.util.List;
import resolvo.database.UserSession;

import resolvo.database.NotificationService;

/**
 *
 * @author Ken
 */
public class RequesterNewTicketPanel extends javax.swing.JPanel {
    private boolean loadingLocationChoices;
    
    private final java.util.List<
            resolvo.ui.components.NewTicketProblemPanel
        > problemPanels = new java.util.ArrayList<>();
    
    private String getSelectedPriority() {
    if (rbLow.isSelected()) {
        return "Low";
    }

    if (rbMedium.isSelected()) {
        return "Medium";
    }

    if (rbHigh.isSelected()) {
        return "High";
    }

    if (rbUrgent.isSelected()) {
        return "Urgent";
    }

    return null;
}

private int findId(
        Connection connection,
        String table,
        String idColumn,
        String nameColumn,
        String value
) throws SQLException {

    String sql = "SELECT " + idColumn
            + " FROM " + table
            + " WHERE " + nameColumn + " = ?";

    try (PreparedStatement statement =
            connection.prepareStatement(sql)) {

        statement.setString(1, value);

        try (ResultSet result = statement.executeQuery()) {
            if (result.next()) {
                return result.getInt(idColumn);
            }
        }
    }

    throw new SQLException("Missing database value: " + value);
}

private void configureProblemPanels() {
    problemPanels.add(problem1);

    btnAddProblem.addActionListener(
        event -> addProblemPanel()
    );

    refreshProblemPanels();
}

private void addProblemPanel() {
    resolvo.ui.components.NewTicketProblemPanel panel =
        new resolvo.ui.components.NewTicketProblemPanel();

    problemPanels.add(panel);

    refreshProblemPanels();
}

private void removeProblemPanel(
        resolvo.ui.components.NewTicketProblemPanel panel
) {
    if (problemPanels.size() <= 1) {
        return;
    }

    problemPanels.remove(panel);

    refreshProblemPanels();
}

private void refreshProblemPanels() {
    pnlProblemsList.removeAll();

    for (int index = 0; index < problemPanels.size(); index++) {
        resolvo.ui.components.NewTicketProblemPanel panel =
            problemPanels.get(index);

        panel.setProblemNumber(index + 1);

        panel.setRemoveVisibility(problemPanels.size() > 1);

        panel.setRemoveAction(
            event -> removeProblemPanel(panel)
        );

        java.awt.GridBagConstraints constraints =
            new java.awt.GridBagConstraints();

        constraints.gridx = 0;
        constraints.gridy = index;
        constraints.fill =
            java.awt.GridBagConstraints.HORIZONTAL;
        constraints.anchor =
            java.awt.GridBagConstraints.NORTHWEST;
        constraints.weightx = 1.0;
        constraints.insets =
            new java.awt.Insets(0, 0, 16, 0);

        pnlProblemsList.add(panel, constraints);
    }

    pnlProblemsList.revalidate();
    pnlProblemsList.repaint();
}

/**
 * Restores the new-ticket form to its initial state after a successful
 * submission so a later ticket does not inherit the previous ticket's data.
 */
private void resetTicketForm() {
    txtTitle.setText("");
    txtDescription.setText("");

    loadingLocationChoices = true;
    try {
        if (cbBuilding.getItemCount() > 0) {
            cbBuilding.setSelectedIndex(0);
        }
        setFloorPlaceholder();
        setRoomPlaceholder();
    } finally {
        loadingLocationChoices = false;
    }

    rbLow.setSelected(true);

    problemPanels.clear();
    problem1.resetForm();
    problemPanels.add(problem1);
    refreshProblemPanels();
}

private void submitTicket() {
    int requesterAccountId = UserSession.getAccountId();
    int locationId = getSelectedLocationId();

    String title = txtTitle.getText().trim();
    String description = txtDescription.getText().trim();
    String priorityName = getSelectedPriority();

    if (requesterAccountId == -1) {
        JOptionPane.showMessageDialog(
            this,
            "Your session has expired. Please sign in again."
        );
        return;
    }

    if (locationId == -1) {
        JOptionPane.showMessageDialog(
            this,
            "Please select a building, floor, and room."
        );
        return;
    }

    if (title.isEmpty()) {
        JOptionPane.showMessageDialog(
            this,
            "Please enter a ticket title."
        );
        return;
    }

    if (priorityName == null) {
        JOptionPane.showMessageDialog(
            this,
            "Please select a priority."
        );
        return;
    }

    for (resolvo.ui.components.NewTicketProblemPanel panel
        : problemPanels) {

    if (panel.getSelectedProblemTypeId() == -1) {
        JOptionPane.showMessageDialog(
            this,
            "Please select a problem category and "
            + "problem type for every problem."
        );
        return;
    }
}

    String ticketSql = """
        INSERT INTO ticket (
            requester_account_id,
            location_id,
            ticket_status_id,
            ticket_priority_id,
            title,
            description,
            date_created,
            updated_at
        )
        VALUES (?, ?, ?, ?, ?, ?, NOW(), NOW())
        """;

    String problemSql = """
        INSERT INTO ticket_problem (
            ticket_id,
            problem_type_id,
            problem_status_id,
            problem_description
        )
        VALUES (?, ?, ?, ?)
        """;

    try (Connection connection = openConnection()) {
        connection.setAutoCommit(false);

        try {
            int ticketStatusId = findId(
                connection,
                "ticket_status",
                "ticket_status_id",
                "status_name",
                "Open"
            );

            int ticketPriorityId = findId(
                connection,
                "ticket_priority",
                "ticket_priority_id",
                "priority_name",
                priorityName
            );

            int problemStatusId = findId(
                connection,
                "problem_status",
                "problem_status_id",
                "status_name",
                "Open"
            );

            int ticketId;

            try (
                PreparedStatement ticketStatement =
                    connection.prepareStatement(
                        ticketSql,
                        Statement.RETURN_GENERATED_KEYS
                    )
            ) {
                ticketStatement.setInt(1, requesterAccountId);
                ticketStatement.setInt(2, locationId);
                ticketStatement.setInt(3, ticketStatusId);
                ticketStatement.setInt(4, ticketPriorityId);
                ticketStatement.setString(5, title);
                ticketStatement.setString(6, description);

                ticketStatement.executeUpdate();

                try (ResultSet keys =
                        ticketStatement.getGeneratedKeys()) {

                    if (!keys.next()) {
                        throw new SQLException(
                            "Could not get new ticket ID."
                        );
                    }

                    ticketId = keys.getInt(1);
                }
            }

            try (
                PreparedStatement problemStatement =
                    connection.prepareStatement(problemSql)
            ) {
                for (resolvo.ui.components.NewTicketProblemPanel panel
                        : problemPanels) {

                    problemStatement.setInt(1, ticketId);
                    problemStatement.setInt(
                        2,
                        panel.getSelectedProblemTypeId()
                    );
                    problemStatement.setInt(3, problemStatusId);
                    problemStatement.setString(
                        4,
                        panel.getProblemDetails()
                    );

                    problemStatement.addBatch();
                }

                problemStatement.executeBatch();
            }

            connection.commit();

            NotificationService.notifyRole(
                "Administrator",
                ticketId,
                "New ticket #" + ticketId
                + " was submitted: " + title
            );

            JOptionPane.showMessageDialog(
                this,
                "Ticket submitted successfully."
            );

            resetTicketForm();

            java.awt.Window window =
                javax.swing.SwingUtilities.getWindowAncestor(this);

            if (window instanceof MainFrame) {
                ((MainFrame) window).showPage("REQUESTER_TICKETS");
            }

        } catch (SQLException e) {
            connection.rollback();
            throw e;
        }

    } catch (SQLException e) {
        JOptionPane.showMessageDialog(
            this,
            "Could not submit ticket: " + e.getMessage(),
            "Database Error",
            JOptionPane.ERROR_MESSAGE
        );

        e.printStackTrace();
    }
}

    /**
     * Creates new form RequesterNewTicketPanel
     */
    public RequesterNewTicketPanel() {
        initComponents();
        loadLogo();
        loadIconButton("/resolvo/assets/my_tickets.png", btnMyTickets,20);
        loadIconButton("/resolvo/assets/new_ticket_selected.png", btnNewTickets,20);
        loadIconButton("/resolvo/assets/add_problem.png", btnAddProblem,20);
        
        configureLocationDropdowns();
        configureProblemPanels();
        
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentShown(
                java.awt.event.ComponentEvent event
            ) {
                refreshFooterProfile();
            }
        });
        
        btnSubmitTicket.addActionListener(e -> submitTicket());
    }
    
private void refreshFooterProfile() {
    lblAvatar.setText(UserSession.getInitials());
    lblUserName.setText(UserSession.getFullName());
    lblRole.setText(UserSession.getRoleName());

    lblAvatar.revalidate();
    lblAvatar.repaint();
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
    
    private static class ComboChoice {
    private final int id;
    private final String label;

    public ComboChoice(int id, String label) {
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

private Connection openConnection() {
    clsConnections database = new clsConnections();
    return database.setConnection();
}

private void configureLocationDropdowns() {
    cbBuilding.addActionListener(e -> {
        if (!loadingLocationChoices) {
            loadFloors();
        }
    });

    cbFloor.addActionListener(e -> {
        if (!loadingLocationChoices) {
            loadRooms();
        }
    });

    loadBuildings();
}

private void setBuildingPlaceholder() {
    cbBuilding.setModel(new DefaultComboBoxModel<>());
    cbBuilding.addItem(new ComboChoice(-1, "Select building"));
}

private void setFloorPlaceholder() {
    cbFloor.setModel(new DefaultComboBoxModel<>());
    cbFloor.addItem(new ComboChoice(-1, "Select floor"));
}

private void setRoomPlaceholder() {
    cbRoom.setModel(new DefaultComboBoxModel<>());
    cbRoom.addItem(new ComboChoice(-1, "Select room"));
}

private int selectedId(javax.swing.JComboBox comboBox) {
    Object selected = comboBox.getSelectedItem();

    if (selected instanceof ComboChoice) {
        return ((ComboChoice) selected).getId();
    }

    return -1;
}

private void loadBuildings() {
    loadingLocationChoices = true;

    setBuildingPlaceholder();
    setFloorPlaceholder();
    setRoomPlaceholder();

    String sql =
        "SELECT b.building_id, " +
        "CONCAT(c.campus_name, ' - ', b.building_name) AS building_label " +
        "FROM building b " +
        "JOIN campus c ON b.campus_id = c.campus_id " +
        "JOIN location l ON l.building_id = b.building_id " +
        "WHERE l.is_active = 1 " +
        "GROUP BY b.building_id, c.campus_name, b.building_name " +
        "ORDER BY c.campus_name, b.building_name";

    try (Connection connection = openConnection();
         PreparedStatement statement = connection.prepareStatement(sql);
         ResultSet result = statement.executeQuery()) {

        while (result.next()) {
            cbBuilding.addItem(new ComboChoice(
                result.getInt("building_id"),
                result.getString("building_label")
            ));
        }

    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(
            this,
            "Could not load buildings: " + ex.getMessage(),
            "Database Error",
            JOptionPane.ERROR_MESSAGE
        );
    } finally {
        loadingLocationChoices = false;
    }
}

private void loadFloors() {
    loadingLocationChoices = true;

    setFloorPlaceholder();
    setRoomPlaceholder();

    int buildingId = selectedId(cbBuilding);

    if (buildingId == -1) {
        loadingLocationChoices = false;
        return;
    }

    String sql =
        "SELECT DISTINCT f.floor_id, f.floor_name " +
        "FROM location l " +
        "JOIN floor f ON l.floor_id = f.floor_id " +
        "WHERE l.building_id = ? " +
        "AND l.is_active = 1 " +
        "ORDER BY CASE f.floor_name " +
        "WHEN 'Ground Floor' THEN 0 " +
        "WHEN 'First Floor' THEN 1 " +
        "WHEN 'Second Floor' THEN 2 " +
        "WHEN 'Third Floor' THEN 3 " +
        "WHEN 'Fourth Floor' THEN 4 " +
        "WHEN 'Fifth Floor' THEN 5 " +
        "WHEN 'Sixth Floor' THEN 6 " +
        "WHEN 'Seventh Floor' THEN 7 " +
        "ELSE 99 END";

    try (Connection connection = openConnection();
         PreparedStatement statement = connection.prepareStatement(sql)) {

        statement.setInt(1, buildingId);

        try (ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                cbFloor.addItem(new ComboChoice(
                    result.getInt("floor_id"),
                    result.getString("floor_name")
                ));
            }
        }

    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(
            this,
            "Could not load floors: " + ex.getMessage(),
            "Database Error",
            JOptionPane.ERROR_MESSAGE
        );
    } finally {
        loadingLocationChoices = false;
    }
}

private void loadRooms() {
    loadingLocationChoices = true;

    setRoomPlaceholder();

    int buildingId = selectedId(cbBuilding);
    int floorId = selectedId(cbFloor);

    if (buildingId == -1 || floorId == -1) {
        loadingLocationChoices = false;
        return;
    }

    String sql =
        "SELECT r.room_id, r.room_name " +
        "FROM location l " +
        "JOIN room r ON l.room_id = r.room_id " +
        "WHERE l.building_id = ? " +
        "AND l.floor_id = ? " +
        "AND l.is_active = 1 " +
        "ORDER BY r.room_name";

    try (Connection connection = openConnection();
         PreparedStatement statement = connection.prepareStatement(sql)) {

        statement.setInt(1, buildingId);
        statement.setInt(2, floorId);

        try (ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                cbRoom.addItem(new ComboChoice(
                    result.getInt("room_id"),
                    result.getString("room_name")
                ));
            }
        }

    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(
            this,
            "Could not load rooms: " + ex.getMessage(),
            "Database Error",
            JOptionPane.ERROR_MESSAGE
        );
    } finally {
        loadingLocationChoices = false;
    }
}

private int getSelectedLocationId() {
    int buildingId = selectedId(cbBuilding);
    int floorId = selectedId(cbFloor);
    int roomId = selectedId(cbRoom);

    if (buildingId == -1 || floorId == -1 || roomId == -1) {
        return -1;
    }

    String sql =
        "SELECT location_id " +
        "FROM location " +
        "WHERE building_id = ? " +
        "AND floor_id = ? " +
        "AND room_id = ? " +
        "AND is_active = 1";

    try (Connection connection = openConnection();
         PreparedStatement statement = connection.prepareStatement(sql)) {

        statement.setInt(1, buildingId);
        statement.setInt(2, floorId);
        statement.setInt(3, roomId);

        try (ResultSet result = statement.executeQuery()) {
            if (result.next()) {
                return result.getInt("location_id");
            }
        }

    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(
            this,
            "Could not find the selected location: " + ex.getMessage(),
            "Database Error",
            JOptionPane.ERROR_MESSAGE
        );
    }

    return -1;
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
        groupUrgency = new javax.swing.ButtonGroup();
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
        pnlNewTicketPage = new javax.swing.JPanel();
        pnlMainContent = new javax.swing.JPanel();
        pnlPageHeader = new javax.swing.JPanel();
        lblPageTitle = new javax.swing.JLabel();
        lblSubtitle = new javax.swing.JLabel();
        pnlColumns = new javax.swing.JPanel();
        pnlTicketFormCard = new javax.swing.JPanel();
        lblAboutHeading = new javax.swing.JLabel();
        lblTitle = new javax.swing.JLabel();
        txtTitle = new javax.swing.JTextField();
        lblDescription = new javax.swing.JLabel();
        scrollDescription = new javax.swing.JScrollPane();
        txtDescription = new javax.swing.JTextArea();
        jSeparator2 = new javax.swing.JSeparator();
        lblLocationHeading = new javax.swing.JLabel();
        lblLocationSubtitle = new javax.swing.JLabel();
        pnlLocation = new javax.swing.JPanel();
        lblBuilding = new javax.swing.JLabel();
        lblFloor = new javax.swing.JLabel();
        lblRoom = new javax.swing.JLabel();
        cbBuilding = new javax.swing.JComboBox<>();
        cbFloor = new javax.swing.JComboBox<>();
        cbRoom = new javax.swing.JComboBox<>();
        jSeparator3 = new javax.swing.JSeparator();
        lblProblemsHeading = new javax.swing.JLabel();
        lblProblemsSubtitle = new javax.swing.JLabel();
        pnlProblemsList = new javax.swing.JPanel();
        problem1 = new resolvo.ui.components.NewTicketProblemPanel();
        btnAddProblem = new javax.swing.JButton();
        jSeparator4 = new javax.swing.JSeparator();
        lblUrgencyHeading = new javax.swing.JLabel();
        rbLow = new javax.swing.JRadioButton();
        rbMedium = new javax.swing.JRadioButton();
        rbHigh = new javax.swing.JRadioButton();
        rbUrgent = new javax.swing.JRadioButton();
        jSeparator5 = new javax.swing.JSeparator();
        btnSubmitTicket = new javax.swing.JButton();
        btnCancel = new javax.swing.JButton();
        pnlWhatsNextCard = new javax.swing.JPanel();
        lblWhatNextHeading = new javax.swing.JLabel();
        lblNum1 = new javax.swing.JLabel();
        lblNum2 = new javax.swing.JLabel();
        lblNum3 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();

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
        btnMyTickets.setForeground(java.awt.Color.gray);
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

        btnNewTickets.setBackground(new java.awt.Color(38, 60, 84));
        btnNewTickets.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        btnNewTickets.setForeground(java.awt.Color.white);
        btnNewTickets.setText("New Ticket");
        btnNewTickets.setBorderPainted(false);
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
            .addGap(0, 1021, Short.MAX_VALUE)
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

        pnlNewTicketPage.setBackground(new java.awt.Color(245, 246, 248));
        pnlNewTicketPage.setLayout(new java.awt.GridBagLayout());

        pnlMainContent.setBackground(new java.awt.Color(245, 246, 248));
        pnlMainContent.setLayout(new java.awt.GridBagLayout());

        pnlPageHeader.setBackground(new java.awt.Color(245, 246, 248));
        pnlPageHeader.setLayout(new javax.swing.BoxLayout(pnlPageHeader, javax.swing.BoxLayout.Y_AXIS));

        lblPageTitle.setFont(new java.awt.Font("Segoe UI Semibold", 0, 32)); // NOI18N
        lblPageTitle.setForeground(new java.awt.Color(18, 36, 59));
        lblPageTitle.setText("New Ticket");
        pnlPageHeader.add(lblPageTitle);

        lblSubtitle.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        lblSubtitle.setForeground(new java.awt.Color(100, 116, 139));
        lblSubtitle.setText("Report everything that is wrong in one place with a single ticket.");
        pnlPageHeader.add(lblSubtitle);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 28, 0);
        pnlMainContent.add(pnlPageHeader, gridBagConstraints);

        pnlColumns.setBackground(new java.awt.Color(245, 246, 248));
        pnlColumns.setLayout(new java.awt.GridBagLayout());

        pnlTicketFormCard.setBackground(java.awt.Color.white);
        pnlTicketFormCard.setBorder(javax.swing.BorderFactory.createEmptyBorder(28, 32, 32, 32));
        pnlTicketFormCard.setLayout(new java.awt.GridBagLayout());

        lblAboutHeading.setFont(new java.awt.Font("Segoe UI Semibold", 0, 20)); // NOI18N
        lblAboutHeading.setForeground(new java.awt.Color(18, 36, 59));
        lblAboutHeading.setText("1. About the ticket");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridwidth = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 18, 0);
        pnlTicketFormCard.add(lblAboutHeading, gridBagConstraints);

        lblTitle.setFont(new java.awt.Font("Segoe UI Semibold", 0, 13)); // NOI18N
        lblTitle.setForeground(new java.awt.Color(18, 36, 59));
        lblTitle.setText("Title");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridwidth = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        pnlTicketFormCard.add(lblTitle, gridBagConstraints);

        txtTitle.setPreferredSize(new java.awt.Dimension(64, 48));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 16, 0);
        pnlTicketFormCard.add(txtTitle, gridBagConstraints);

        lblDescription.setFont(new java.awt.Font("Segoe UI Semibold", 0, 13)); // NOI18N
        lblDescription.setForeground(new java.awt.Color(18, 36, 59));
        lblDescription.setText("Description(Optional)");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.gridwidth = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        pnlTicketFormCard.add(lblDescription, gridBagConstraints);

        txtDescription.setColumns(20);
        txtDescription.setLineWrap(true);
        txtDescription.setRows(4);
        txtDescription.setWrapStyleWord(true);
        scrollDescription.setViewportView(txtDescription);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.gridwidth = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 24, 0);
        pnlTicketFormCard.add(scrollDescription, gridBagConstraints);

        jSeparator2.setBackground(java.awt.Color.lightGray);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.gridwidth = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 24, 0);
        pnlTicketFormCard.add(jSeparator2, gridBagConstraints);

        lblLocationHeading.setFont(new java.awt.Font("Segoe UI Semibold", 0, 20)); // NOI18N
        lblLocationHeading.setForeground(new java.awt.Color(18, 36, 59));
        lblLocationHeading.setText("2. Where is it?");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.gridwidth = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlTicketFormCard.add(lblLocationHeading, gridBagConstraints);

        lblLocationSubtitle.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblLocationSubtitle.setForeground(new java.awt.Color(100, 116, 139));
        lblLocationSubtitle.setText("Choose from the Foundation University list. Floors and rooms depend on the building.");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 7;
        gridBagConstraints.gridwidth = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 18, 0);
        pnlTicketFormCard.add(lblLocationSubtitle, gridBagConstraints);

        pnlLocation.setBackground(java.awt.Color.white);
        pnlLocation.setLayout(new java.awt.GridBagLayout());

        lblBuilding.setFont(new java.awt.Font("Segoe UI Semibold", 0, 13)); // NOI18N
        lblBuilding.setForeground(new java.awt.Color(18, 36, 59));
        lblBuilding.setText("Building");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(14, 0, 0, 0);
        pnlLocation.add(lblBuilding, gridBagConstraints);

        lblFloor.setFont(new java.awt.Font("Segoe UI Semibold", 0, 13)); // NOI18N
        lblFloor.setForeground(new java.awt.Color(18, 36, 59));
        lblFloor.setText("Floor");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(14, 12, 0, 0);
        pnlLocation.add(lblFloor, gridBagConstraints);

        lblRoom.setFont(new java.awt.Font("Segoe UI Semibold", 0, 13)); // NOI18N
        lblRoom.setForeground(new java.awt.Color(18, 36, 59));
        lblRoom.setText("Room");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(14, 12, 0, 0);
        pnlLocation.add(lblRoom, gridBagConstraints);

        cbBuilding.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cbBuilding.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        cbBuilding.setPreferredSize(new java.awt.Dimension(72, 48));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(6, 0, 14, 0);
        pnlLocation.add(cbBuilding, gridBagConstraints);

        cbFloor.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cbFloor.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        cbFloor.setPreferredSize(new java.awt.Dimension(72, 48));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(6, 12, 14, 0);
        pnlLocation.add(cbFloor, gridBagConstraints);

        cbRoom.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cbRoom.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        cbRoom.setPreferredSize(new java.awt.Dimension(72, 48));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(6, 12, 14, 0);
        pnlLocation.add(cbRoom, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 8;
        gridBagConstraints.gridwidth = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 24, 0);
        pnlTicketFormCard.add(pnlLocation, gridBagConstraints);

        jSeparator3.setBackground(java.awt.Color.lightGray);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 10;
        gridBagConstraints.gridwidth = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 24, 0);
        pnlTicketFormCard.add(jSeparator3, gridBagConstraints);

        lblProblemsHeading.setFont(new java.awt.Font("Segoe UI Semibold", 0, 20)); // NOI18N
        lblProblemsHeading.setForeground(new java.awt.Color(18, 36, 59));
        lblProblemsHeading.setText("3. What is wrong?");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 11;
        gridBagConstraints.gridwidth = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlTicketFormCard.add(lblProblemsHeading, gridBagConstraints);

        lblProblemsSubtitle.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblProblemsSubtitle.setForeground(new java.awt.Color(100, 116, 139));
        lblProblemsSubtitle.setText("Add one problem for each thing that is wrong. A ticket can hold several.");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 12;
        gridBagConstraints.gridwidth = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 18, 0);
        pnlTicketFormCard.add(lblProblemsSubtitle, gridBagConstraints);

        pnlProblemsList.setBackground(java.awt.Color.white);
        pnlProblemsList.setLayout(new java.awt.GridBagLayout());
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridwidth = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 16, 0);
        pnlProblemsList.add(problem1, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 13;
        gridBagConstraints.gridwidth = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlTicketFormCard.add(pnlProblemsList, gridBagConstraints);

        btnAddProblem.setBackground(java.awt.Color.white);
        btnAddProblem.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        btnAddProblem.setForeground(new java.awt.Color(17, 124, 128));
        btnAddProblem.setText("Add another problem");
        btnAddProblem.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnAddProblem.setPreferredSize(new java.awt.Dimension(178, 48));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 14;
        gridBagConstraints.gridwidth = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 24, 0);
        pnlTicketFormCard.add(btnAddProblem, gridBagConstraints);

        jSeparator4.setBackground(java.awt.Color.lightGray);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 15;
        gridBagConstraints.gridwidth = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 24, 0);
        pnlTicketFormCard.add(jSeparator4, gridBagConstraints);

        lblUrgencyHeading.setFont(new java.awt.Font("Segoe UI Semibold", 0, 20)); // NOI18N
        lblUrgencyHeading.setForeground(new java.awt.Color(18, 36, 59));
        lblUrgencyHeading.setText("4. How urgent is it?");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 16;
        gridBagConstraints.gridwidth = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlTicketFormCard.add(lblUrgencyHeading, gridBagConstraints);

        groupUrgency.add(rbLow);
        rbLow.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        rbLow.setSelected(true);
        rbLow.setText("Low");
        rbLow.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        rbLow.setIconTextGap(10);
        rbLow.setPreferredSize(new java.awt.Dimension(0, 48));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 17;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 24, 0);
        pnlTicketFormCard.add(rbLow, gridBagConstraints);

        groupUrgency.add(rbMedium);
        rbMedium.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        rbMedium.setText("Medium");
        rbMedium.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        rbMedium.setIconTextGap(10);
        rbMedium.setPreferredSize(new java.awt.Dimension(0, 48));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 17;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 24, 0);
        pnlTicketFormCard.add(rbMedium, gridBagConstraints);

        groupUrgency.add(rbHigh);
        rbHigh.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        rbHigh.setText("High");
        rbHigh.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        rbHigh.setIconTextGap(10);
        rbHigh.setPreferredSize(new java.awt.Dimension(0, 48));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 17;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 24, 0);
        pnlTicketFormCard.add(rbHigh, gridBagConstraints);

        groupUrgency.add(rbUrgent);
        rbUrgent.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        rbUrgent.setText("Urgent");
        rbUrgent.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        rbUrgent.setIconTextGap(10);
        rbUrgent.setPreferredSize(new java.awt.Dimension(0, 48));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 17;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 24, 0);
        pnlTicketFormCard.add(rbUrgent, gridBagConstraints);

        jSeparator5.setBackground(java.awt.Color.lightGray);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 18;
        gridBagConstraints.gridwidth = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 24, 0);
        pnlTicketFormCard.add(jSeparator5, gridBagConstraints);

        btnSubmitTicket.setBackground(new java.awt.Color(17, 124, 128));
        btnSubmitTicket.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        btnSubmitTicket.setForeground(java.awt.Color.white);
        btnSubmitTicket.setText("Submit Ticket");
        btnSubmitTicket.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnSubmitTicket.setPreferredSize(new java.awt.Dimension(102, 48));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 19;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        pnlTicketFormCard.add(btnSubmitTicket, gridBagConstraints);

        btnCancel.setBackground(java.awt.Color.white);
        btnCancel.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        btnCancel.setForeground(new java.awt.Color(107, 122, 144));
        btnCancel.setText("Cancel");
        btnCancel.setBorderPainted(false);
        btnCancel.setPreferredSize(new java.awt.Dimension(50, 48));
        btnCancel.addActionListener(this::btnCancelActionPerformed);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 19;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        pnlTicketFormCard.add(btnCancel, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 24);
        pnlColumns.add(pnlTicketFormCard, gridBagConstraints);

        pnlWhatsNextCard.setBackground(java.awt.Color.white);
        pnlWhatsNextCard.setBorder(javax.swing.BorderFactory.createEmptyBorder(48, 28, 28, 28));
        pnlWhatsNextCard.setPreferredSize(new java.awt.Dimension(280, 300));
        pnlWhatsNextCard.setLayout(new java.awt.GridBagLayout());

        lblWhatNextHeading.setFont(new java.awt.Font("Segoe UI Semibold", 0, 20)); // NOI18N
        lblWhatNextHeading.setForeground(new java.awt.Color(18, 36, 59));
        lblWhatNextHeading.setText("What's happens next?");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 20, 0);
        pnlWhatsNextCard.add(lblWhatNextHeading, gridBagConstraints);

        lblNum1.setBackground(new java.awt.Color(217, 240, 241));
        lblNum1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblNum1.setForeground(new java.awt.Color(17, 124, 128));
        lblNum1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblNum1.setText("1");
        lblNum1.setMinimumSize(new java.awt.Dimension(30, 30));
        lblNum1.setOpaque(true);
        lblNum1.setPreferredSize(new java.awt.Dimension(40, 40));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        pnlWhatsNextCard.add(lblNum1, gridBagConstraints);

        lblNum2.setBackground(new java.awt.Color(217, 240, 241));
        lblNum2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblNum2.setForeground(new java.awt.Color(17, 124, 128));
        lblNum2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblNum2.setText("2");
        lblNum2.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        lblNum2.setMinimumSize(new java.awt.Dimension(30, 30));
        lblNum2.setOpaque(true);
        lblNum2.setPreferredSize(new java.awt.Dimension(40, 40));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        pnlWhatsNextCard.add(lblNum2, gridBagConstraints);

        lblNum3.setBackground(new java.awt.Color(217, 240, 241));
        lblNum3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblNum3.setForeground(new java.awt.Color(17, 124, 128));
        lblNum3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblNum3.setText("3");
        lblNum3.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        lblNum3.setMinimumSize(new java.awt.Dimension(30, 30));
        lblNum3.setOpaque(true);
        lblNum3.setPreferredSize(new java.awt.Dimension(40, 40));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        pnlWhatsNextCard.add(lblNum3, gridBagConstraints);

        jLabel1.setForeground(new java.awt.Color(18, 36, 59));
        jLabel1.setText("<html>An administrator reviews your ticket and assigns a technician to each problem.</html>");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 15, 20, 0);
        pnlWhatsNextCard.add(jLabel1, gridBagConstraints);

        jLabel2.setForeground(new java.awt.Color(18, 36, 59));
        jLabel2.setText("<html>Each problem moves from Open to In progress to Resolved. Different problems may go to different technicians..</html>");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 15, 20, 0);
        pnlWhatsNextCard.add(jLabel2, gridBagConstraints);

        jLabel3.setForeground(new java.awt.Color(18, 36, 59));
        jLabel3.setText("<html>You can follow every problem under My tickets. The ticket is resolved when all of its problems are.</html>");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 15, 20, 0);
        pnlWhatsNextCard.add(jLabel3, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTH;
        pnlColumns.add(pnlWhatsNextCard, gridBagConstraints);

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
        gridBagConstraints.insets = new java.awt.Insets(32, 40, 40, 40);
        pnlNewTicketPage.add(pnlMainContent, gridBagConstraints);

        jScrollPane2.setViewportView(pnlNewTicketPage);

        splitRequester.setRightComponent(jScrollPane2);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(splitRequester, javax.swing.GroupLayout.DEFAULT_SIZE, 1291, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(splitRequester, javax.swing.GroupLayout.DEFAULT_SIZE, 1349, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnNewTicketsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNewTicketsActionPerformed
        java.awt.Window window = javax.swing.SwingUtilities.getWindowAncestor(this);

        if (window instanceof MainFrame) {
        ((MainFrame) window).showPage("REQUESTER_NEW_TICKET");
        }
    }//GEN-LAST:event_btnNewTicketsActionPerformed

    private void btnCancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelActionPerformed
        java.awt.Window window =
        javax.swing.SwingUtilities.getWindowAncestor(this);

        if (window instanceof MainFrame) {
            ((MainFrame) window).showPage("REQUESTER_TICKETS");
        }
    }//GEN-LAST:event_btnCancelActionPerformed

    private void btnMyTicketsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMyTicketsActionPerformed
        java.awt.Window window =
        javax.swing.SwingUtilities.getWindowAncestor(this);

        if (window instanceof MainFrame) {
            ((MainFrame) window).showPage("REQUESTER_TICKETS");
        }
    }//GEN-LAST:event_btnMyTicketsActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAddProblem;
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnMyTickets;
    private javax.swing.JButton btnNewTickets;
    private javax.swing.JButton btnSubmitTicket;
    private javax.swing.ButtonGroup buttonGroup1;
    @SuppressWarnings("rawtypes") private javax.swing.JComboBox cbBuilding;
    @SuppressWarnings("rawtypes") private javax.swing.JComboBox cbFloor;
    @SuppressWarnings("rawtypes") private javax.swing.JComboBox cbRoom;
    private javax.swing.ButtonGroup groupUrgency;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    private javax.swing.JSeparator jSeparator3;
    private javax.swing.JSeparator jSeparator4;
    private javax.swing.JSeparator jSeparator5;
    private javax.swing.JLabel lblAboutHeading;
    private javax.swing.JLabel lblAvatar;
    private javax.swing.JLabel lblBrandName;
    private javax.swing.JLabel lblBuilding;
    private javax.swing.JLabel lblDescription;
    private javax.swing.JLabel lblFloor;
    private javax.swing.JLabel lblImage;
    private javax.swing.JLabel lblLocationHeading;
    private javax.swing.JLabel lblLocationSubtitle;
    private javax.swing.JLabel lblNum1;
    private javax.swing.JLabel lblNum2;
    private javax.swing.JLabel lblNum3;
    private javax.swing.JLabel lblPageTitle;
    private javax.swing.JLabel lblProblemsHeading;
    private javax.swing.JLabel lblProblemsSubtitle;
    private javax.swing.JLabel lblRole;
    private javax.swing.JLabel lblRoom;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblUrgencyHeading;
    private javax.swing.JLabel lblUserName;
    private javax.swing.JLabel lblWhatNextHeading;
    private javax.swing.JPanel pnlBrand;
    private javax.swing.JPanel pnlColumns;
    private javax.swing.JPanel pnlFooter;
    private javax.swing.JPanel pnlLocation;
    private javax.swing.JPanel pnlMainContent;
    private javax.swing.JPanel pnlNavButtons;
    private javax.swing.JPanel pnlNavSpacer;
    private javax.swing.JPanel pnlNewTicketPage;
    private javax.swing.JPanel pnlPageHeader;
    private javax.swing.JPanel pnlProblemsList;
    private javax.swing.JPanel pnlSidebar;
    private javax.swing.JPanel pnlTicketFormCard;
    private javax.swing.JPanel pnlUserText;
    private javax.swing.JPanel pnlWhatsNextCard;
    private resolvo.ui.components.NewTicketProblemPanel problem1;
    private javax.swing.JRadioButton rbHigh;
    private javax.swing.JRadioButton rbLow;
    private javax.swing.JRadioButton rbMedium;
    private javax.swing.JRadioButton rbUrgent;
    private javax.swing.JScrollPane scrollDescription;
    private javax.swing.JSplitPane splitRequester;
    private javax.swing.JTextArea txtDescription;
    private javax.swing.JTextField txtTitle;
    // End of variables declaration//GEN-END:variables
}
