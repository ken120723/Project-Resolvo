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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JSplitPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import resolvo.database.UserSession;
import resolvo.database.clsConnections;

import resolvo.database.NotificationService;

public class AdministratorAssignTicketPanel extends JPanel {
    
    private JLabel footerAvatar;
    private JLabel footerName;
    private JLabel footerRole;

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

    private final JComboBox<TicketChoice> cbTickets =
        new JComboBox<>();

    private final JLabel lblTitle =
        new JLabel("Choose a ticket");

    private final JLabel lblDetails =
        new JLabel("");

    private final JLabel lblSummary =
        new JLabel("");

    private final JPanel pnlProblems =
        new JPanel(new GridBagLayout());

    private final JLabel lblNotice =
        new JLabel(" ");

    private final Map<Integer, JComboBox<TechnicianChoice>>
        technicianBoxes = new LinkedHashMap<>();

    private boolean loadingTickets;

    private int preferredTicketId = -1;
    
    private static class TicketChoice {
        private final int ticketId;
        private final String label;

        public TicketChoice(int ticketId, String label) {
            this.ticketId = ticketId;
            this.label = label;
        }

        public int getTicketId() {
            return ticketId;
        }

        @Override
        public String toString() {
            return label;
        }
    }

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

    public AdministratorAssignTicketPanel() {
        setLayout(new BorderLayout());
        setBackground(PAGE);

        JSplitPane split = new JSplitPane(
            JSplitPane.HORIZONTAL_SPLIT,
            createSidebar(),
            createScrollPage()
        );

        split.setDividerLocation(238);
        split.setDividerSize(0);
        split.setResizeWeight(0);
        split.setBorder(null);

        add(split, BorderLayout.CENTER);

        cbTickets.addActionListener(e -> {
            if (!loadingTickets) {
                loadSelectedTicket();
            }
        });

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent event) {
                refreshFooterProfile();
                loadTickets();
            }
        });
    }
    
    public void selectTicket(int ticketId) {
        preferredTicketId = ticketId;
    }
    
private void selectPreferredTicket() {
    if (preferredTicketId == -1) {
        return;
    }

    for (int index = 0;
            index < cbTickets.getItemCount();
            index++) {

        TicketChoice choice =
            cbTickets.getItemAt(index);

        if (choice.getTicketId()
                == preferredTicketId) {

            cbTickets.setSelectedIndex(index);
            preferredTicketId = -1;
            return;
        }
    }
    cbTickets.setSelectedItem(null);
    
    preferredTicketId = -1;
}

    private Connection openConnection() {
        return new clsConnections().setConnection();
    }

    private JScrollPane createScrollPage() {
        JPanel page = new JPanel(new GridBagLayout());

        page.setBackground(PAGE);

        page.setBorder(
            new EmptyBorder(42, 40, 48, 40)
        );

        GridBagConstraints constraints =
            new GridBagConstraints();

        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.anchor = GridBagConstraints.NORTHWEST;
        constraints.weightx = 1.0;
        constraints.insets = new Insets(0, 0, 24, 0);

        page.add(createHeader(), constraints);

        constraints.gridy = 1;
        constraints.insets = new Insets(0, 0, 24, 0);

        page.add(createTicketCard(), constraints);

        constraints.gridy = 2;
        constraints.weighty = 1.0;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.insets = new Insets(0, 0, 0, 0);

        page.add(createProblemsCard(), constraints);
        
        JPanel spacer = new JPanel();
        spacer.setOpaque(false);

        constraints = new GridBagConstraints();

        constraints.gridx = 0;
        constraints.gridy = 3;
        constraints.weightx = 1.0;
        constraints.weighty = 1.0;
        constraints.fill = GridBagConstraints.BOTH;

        page.add(spacer, constraints);

        JScrollPane scroll = new JScrollPane(page);

        scroll.setBorder(null);
        scroll.getViewport().setBackground(PAGE);

        scroll.setHorizontalScrollBarPolicy(
            JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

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
    
private JPanel createHeader() {
    JPanel panel = new JPanel(new GridBagLayout());

    panel.setOpaque(false);

    JButton btnBack = new JButton("");

    loadIconButton("/resolvo/assets/arrow_back.png", btnBack, 40);

    btnBack.setCursor(
        Cursor.getPredefinedCursor(
            Cursor.HAND_CURSOR
        )
    );

    btnBack.addActionListener(
        e -> go("ADMIN_TICKETS")
    );

    JLabel heading = new JLabel("Assign Ticket");

    heading.setFont(
        new Font("Segoe UI", Font.BOLD, 36)
    );

    heading.setForeground(INK);

    JLabel subtitle = new JLabel(
        "Assign a technician to each unassigned problem."
    );

    subtitle.setFont(
        new Font("Segoe UI", Font.PLAIN, 17)
    );

    subtitle.setForeground(MUTED);

    GridBagConstraints constraints =
        new GridBagConstraints();

    constraints.gridx = 0;
    constraints.gridy = 0;
    constraints.anchor = GridBagConstraints.WEST;
    constraints.insets = new Insets(0, 0, 14, 0);

    panel.add(btnBack, constraints);

    constraints = new GridBagConstraints();

    constraints.gridx = 0;
    constraints.gridy = 1;
    constraints.fill = GridBagConstraints.HORIZONTAL;
    constraints.anchor = GridBagConstraints.WEST;
    constraints.weightx = 1.0;

    panel.add(heading, constraints);

    constraints.gridy = 2;
    constraints.insets = new Insets(4, 0, 0, 0);

    panel.add(subtitle, constraints);

    return panel;
}

private JPanel createTicketCard() {
    JPanel card = new JPanel(new GridBagLayout());

    card.setBackground(Color.WHITE);

    card.setBorder(
        BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(
                new Color(226, 232, 240)
            ),
            new EmptyBorder(26, 28, 26, 28)
        )
    );

    JLabel ticketLabel = new JLabel("Ticket");

    ticketLabel.setFont(BOLD);
    ticketLabel.setForeground(MUTED);

    lblTitle.setFont(
        new Font("Segoe UI", Font.BOLD, 24)
    );

    lblTitle.setForeground(INK);

    lblDetails.setFont(BODY);
    lblDetails.setForeground(MUTED);

    lblSummary.setFont(BODY);
    lblSummary.setForeground(MUTED);

    GridBagConstraints constraints =
        new GridBagConstraints();

    constraints.gridx = 0;
    constraints.gridy = 0;
    constraints.fill = GridBagConstraints.HORIZONTAL;
    constraints.weightx = 1.0;
    constraints.anchor = GridBagConstraints.WEST;
    constraints.insets = new Insets(0, 0, 8, 0);

    card.add(ticketLabel, constraints);

    constraints.gridy = 1;
    constraints.insets = new Insets(0, 0, 5, 0);

    card.add(lblTitle, constraints);

    constraints.gridy = 2;
    constraints.insets = new Insets(0, 0, 8, 0);

    card.add(lblDetails, constraints);

    constraints.gridy = 3;
    constraints.insets = new Insets(0, 0, 0, 0);

    card.add(lblSummary, constraints);

    return card;
}

    private JPanel createProblemsCard() {
        JPanel card = new JPanel(new GridBagLayout());

        card.setBackground(Color.WHITE);

        card.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(226, 232, 240)
                ),
                new EmptyBorder(26, 28, 26, 28)
            )
        );

        JLabel heading = new JLabel(
            "Unassigned Problems"
        );

        heading.setFont(
            new Font("Segoe UI", Font.BOLD, 22)
        );

        heading.setForeground(INK);

        JLabel subtitle = new JLabel(
            "Choose a technician, then save assignments."
        );

        subtitle.setFont(BODY);
        subtitle.setForeground(MUTED);

        GridBagConstraints constraints =
            new GridBagConstraints();

        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.anchor = GridBagConstraints.WEST;
        constraints.weightx = 1.0;

        card.add(heading, constraints);

        constraints.gridy = 1;
        constraints.insets = new Insets(4, 0, 18, 0);

        card.add(subtitle, constraints);

        JSeparator separator = new JSeparator();

        constraints.gridy = 2;
        constraints.insets = new Insets(0, 0, 18, 0);

        card.add(separator, constraints);

        pnlProblems.setBackground(Color.WHITE);

        constraints.gridy = 3;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.insets = new Insets(0, 0, 20, 0);

        card.add(pnlProblems, constraints);

        JButton btnSave =
            new JButton("Save assignments");

        btnSave.setFont(BOLD);
        btnSave.setForeground(Color.WHITE);
        btnSave.setBackground(TEAL);
        btnSave.setFocusPainted(false);

        btnSave.setCursor(
            Cursor.getPredefinedCursor(
                Cursor.HAND_CURSOR
            )
        );

        btnSave.addActionListener(
            e -> saveAssignments()
        );

        constraints.gridy = 4;
        constraints.fill = GridBagConstraints.NONE;
        constraints.anchor = GridBagConstraints.WEST;
        constraints.insets = new Insets(0, 0, 10, 0);

        card.add(btnSave, constraints);

        lblNotice.setFont(BODY);
        lblNotice.setForeground(TEAL);

        constraints.gridy = 5;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.insets = new Insets(0, 0, 0, 0);

        card.add(lblNotice, constraints);

        return card;
    }

    private void loadTickets() {
        loadingTickets = true;

        cbTickets.removeAllItems();

        String sql = """
            SELECT
                t.ticket_id,
                t.title
            FROM ticket t
            WHERE EXISTS (
                SELECT 1
                FROM ticket_problem tp
                JOIN problem_status ps
                    ON ps.problem_status_id =
                       tp.problem_status_id
                WHERE tp.ticket_id = t.ticket_id
                  AND LOWER(ps.status_name) <> 'resolved'
                  AND NOT EXISTS (
                      SELECT 1
                      FROM ticket_assignment ta
                      WHERE ta.ticket_problem_id =
                        tp.ticket_problem_id
                    AND ta.unassigned_at IS NULL
                  )
            )
            ORDER BY t.date_created ASC
            """;

        try (
            Connection connection = openConnection();
            PreparedStatement statement =
                connection.prepareStatement(sql);
            ResultSet result = statement.executeQuery()
        ) {
            while (result.next()) {
                int ticketId =
                    result.getInt("ticket_id");

                cbTickets.addItem(
                    new TicketChoice(
                        ticketId,
                        "#" + ticketId
                        + " · "
                        + result.getString("title")
                    )
                );
            }

        } catch (SQLException e) {
            lblNotice.setForeground(
                new Color(180, 35, 24)
            );

            lblNotice.setText(
                "Could not load tickets: "
                + e.getMessage()
            );

            e.printStackTrace();
        } finally {
            if (preferredTicketId != -1) {
                selectPreferredTicket();
            } else {
                cbTickets.setSelectedItem(null);
            }

            loadingTickets = false;
        }

        loadSelectedTicket();
    }

    private void loadSelectedTicket() {
        TicketChoice selected =
            (TicketChoice) cbTickets.getSelectedItem();

        pnlProblems.removeAll();
        technicianBoxes.clear();

        if (selected == null) {
            lblTitle.setText(
                "No tickets need assignment"
            );

            lblDetails.setText("");

            lblSummary.setText(
                "All reported problems are assigned."
            );

            pnlProblems.revalidate();
            pnlProblems.repaint();

            return;
        }

        int ticketId = selected.getTicketId();

        loadTicketInformation(ticketId);
        loadUnassignedProblems(ticketId);

        pnlProblems.revalidate();
        pnlProblems.repaint();
    }

    private void loadTicketInformation(int ticketId) {
        String sql = """
            SELECT
                t.title,
                a.first_name,
                a.last_name,
                b.building_name,
                f.floor_name,
                r.room_name,
                priority.priority_name
            FROM ticket t
            JOIN account a
                ON a.account_id =
                   t.requester_account_id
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
            WHERE t.ticket_id = ?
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
                    lblTitle.setText(
                        result.getString("title")
                    );

                    lblDetails.setText(
                        "#" + ticketId
                        + " · "
                        + result.getString("building_name")
                        + " · "
                        + result.getString("floor_name")
                        + " · "
                        + result.getString("room_name")
                    );

                    lblSummary.setText(
                        "Requester: "
                        + result.getString("first_name")
                        + " "
                        + result.getString("last_name")
                        + " · "
                        + result.getString("priority_name")
                        + " priority"
                    );
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private List<TechnicianChoice> loadTechnicians() {
        List<TechnicianChoice> technicians =
            new ArrayList<>();

        technicians.add(
            new TechnicianChoice(
                -1,
                "Choose a technician"
            )
        );

        String sql = """
            SELECT
                a.account_id,
                a.first_name,
                a.last_name,
                COUNT(ta.ticket_assignment_id)
                    AS active_problems
            FROM account a
            JOIN `role` r
                ON r.role_id = a.role_id
            LEFT JOIN ticket_assignment ta
                ON ta.technician_account_id =
                   a.account_id
               AND ta.unassigned_at IS NULL
            WHERE r.role_name = 'Technician'
              AND a.is_active = 1
            GROUP BY
                a.account_id,
                a.first_name,
                a.last_name
            ORDER BY
                active_problems,
                a.last_name,
                a.first_name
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

    private void loadUnassignedProblems(int ticketId) {
        List<TechnicianChoice> technicians =
            loadTechnicians();

        String sql = """
            SELECT
                tp.ticket_problem_id,
                pt.problem_name,
                pc.category_name,
                tp.problem_description
            FROM ticket_problem tp
            JOIN problem_type pt
                ON pt.problem_type_id =
                   tp.problem_type_id
            JOIN problem_category pc
                ON pc.problem_category_id =
                   pt.problem_category_id
            JOIN problem_status ps
                ON ps.problem_status_id =
                   tp.problem_status_id
            WHERE tp.ticket_id = ?
              AND LOWER(ps.status_name) <> 'resolved'
              AND NOT EXISTS (
                  SELECT 1
                  FROM ticket_assignment ta
                  WHERE ta.ticket_problem_id =
                        tp.ticket_problem_id
                    AND ta.unassigned_at IS NULL
              )
            ORDER BY tp.ticket_problem_id
            """;

        int row = 0;

        try (
            Connection connection = openConnection();
            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {
            statement.setInt(1, ticketId);

            try (ResultSet result =
                    statement.executeQuery()) {

                while (result.next()) {
                    int ticketProblemId =
                        result.getInt(
                            "ticket_problem_id"
                        );

                    JPanel problemPanel =
                        new JPanel(new GridBagLayout());

                    problemPanel.setBackground(
                        new Color(250, 252, 253)
                    );

                    problemPanel.setBorder(
                        BorderFactory.createEmptyBorder(
                            16, 16, 16, 16
                        )
                    );

                    JLabel title = new JLabel(
                        result.getString("problem_name")
                    );

                    title.setFont(BOLD);
                    title.setForeground(INK);

                    JLabel details = new JLabel(
                        "<html>"
                        + result.getString(
                            "category_name"
                        )
                        + "<br>"
                        + safeText(
                            result.getString(
                                "problem_description"
                            )
                        )
                        + "</html>"
                    );

                    details.setFont(BODY);
                    details.setForeground(MUTED);

                    JComboBox<TechnicianChoice> cbTechnician =
                        new JComboBox<>();

                    for (TechnicianChoice technician :
                            technicians) {
                        cbTechnician.addItem(technician);
                    }

                    cbTechnician.setPreferredSize(
                        new Dimension(300, 48)
                    );

                    GridBagConstraints constraints =
                        new GridBagConstraints();

                    constraints.gridx = 0;
                    constraints.gridy = 0;
                    constraints.fill =
                        GridBagConstraints.HORIZONTAL;
                    constraints.anchor =
                        GridBagConstraints.WEST;
                    constraints.weightx = 1.0;

                    problemPanel.add(title, constraints);

                    constraints.gridy = 1;
                    constraints.insets =
                        new Insets(4, 0, 0, 14);

                    problemPanel.add(
                        details,
                        constraints
                    );

                    constraints.gridx = 1;
                    constraints.gridy = 0;
                    constraints.gridheight = 2;
                    constraints.fill =
                        GridBagConstraints.NONE;
                    constraints.anchor =
                        GridBagConstraints.EAST;
                    constraints.weightx = 0.0;
                    constraints.insets =
                        new Insets(0, 16, 0, 0);

                    problemPanel.add(
                        cbTechnician,
                        constraints
                    );

                    GridBagConstraints rowConstraints =
                        new GridBagConstraints();

                    rowConstraints.gridx = 0;
                    rowConstraints.gridy = row++;
                    rowConstraints.fill =
                        GridBagConstraints.HORIZONTAL;
                    rowConstraints.anchor =
                        GridBagConstraints.NORTHWEST;
                    rowConstraints.weightx = 1.0;
                    rowConstraints.insets =
                        new Insets(0, 0, 12, 0);

                    pnlProblems.add(
                        problemPanel,
                        rowConstraints
                    );

                    technicianBoxes.put(
                        ticketProblemId,
                        cbTechnician
                    );
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        if (row == 0) {
            JLabel emptyLabel = new JLabel(
                "All problems on this ticket are assigned."
            );

            emptyLabel.setForeground(MUTED);

            pnlProblems.add(emptyLabel);
        }
    }

    private void saveAssignments() {
        if (technicianBoxes.isEmpty()) {
            lblNotice.setForeground(MUTED);

            lblNotice.setText(
                "There are no unassigned problems to save."
            );

            return;
        }

        int administratorId =
            UserSession.getAccountId();

        TicketChoice selectedTicket =
            (TicketChoice) cbTickets.getSelectedItem();

        if (administratorId == -1
                || selectedTicket == null) {
            lblNotice.setForeground(
                new Color(180, 35, 24)
            );

            lblNotice.setText(
                "Please sign in again."
            );

            return;
        }

        int selectedCount = 0;

        for (JComboBox<TechnicianChoice> comboBox :
                technicianBoxes.values()) {

            TechnicianChoice technician =
                (TechnicianChoice)
                    comboBox.getSelectedItem();

            if (technician != null
                    && technician.getAccountId() != -1) {
                selectedCount++;
            }
        }

        if (selectedCount == 0) {
            lblNotice.setForeground(
                new Color(180, 35, 24)
            );

            lblNotice.setText(
                "Choose at least one technician."
            );

            return;
        }

        try (Connection connection = openConnection()) {
            connection.setAutoCommit(false);

            try {
                for (
                    Map.Entry<
                        Integer,
                        JComboBox<TechnicianChoice>
                    > entry : technicianBoxes.entrySet()
                ) {
                    TechnicianChoice technician =
                        (TechnicianChoice)
                            entry.getValue()
                                .getSelectedItem();

                    if (technician == null
                            || technician.getAccountId() == -1) {
                        continue;
                    }

                    String assignmentSql = """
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
                                assignmentSql
                            )
                    ) {
                        statement.setInt(
                            1,
                            entry.getKey()
                        );

                        statement.setInt(
                            2,
                            technician.getAccountId()
                        );

                        statement.setInt(
                            3,
                            administratorId
                        );

                        statement.executeUpdate();
                        
                        NotificationService.notifyAccount(
                            technician.getAccountId(),
                            selectedTicket.getTicketId(),
                            "You were assigned to ticket #"
                            + selectedTicket.getTicketId()
                            + ": "
                            + selectedTicket.toString()
                        );
                    }

                    int inProgressStatusId =
                        findStatusId(
                            connection,
                            "problem_status",
                            "problem_status_id",
                            "In Progress"
                        );

                    try (
                        PreparedStatement statement =
                            connection.prepareStatement(
                                """
                                UPDATE ticket_problem
                                SET problem_status_id = ?
                                WHERE ticket_problem_id = ?
                                """
                            )
                    ) {
                        statement.setInt(
                            1,
                            inProgressStatusId
                        );

                        statement.setInt(
                            2,
                            entry.getKey()
                        );

                        statement.executeUpdate();
                    }
                }

                int oldTicketStatusId =
                    findCurrentTicketStatusId(
                        connection,
                        selectedTicket.getTicketId()
                    );

                int inProgressTicketStatusId =
                    findStatusId(
                        connection,
                        "ticket_status",
                        "ticket_status_id",
                        "In Progress"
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
                        inProgressTicketStatusId
                    );

                    statement.setInt(
                        2,
                        selectedTicket.getTicketId()
                    );

                    statement.executeUpdate();
                }

                if (oldTicketStatusId
                        != inProgressTicketStatusId) {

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
                        statement.setInt(
                            1,
                            selectedTicket.getTicketId()
                        );

                        statement.setInt(
                            2,
                            administratorId
                        );

                        statement.setInt(
                            3,
                            oldTicketStatusId
                        );

                        statement.setInt(
                            4,
                            inProgressTicketStatusId
                        );

                        statement.setString(
                            5,
                            "Technician assignment saved."
                        );

                        statement.executeUpdate();
                    }
                }

                connection.commit();

                lblNotice.setForeground(TEAL);

                lblNotice.setText(
                    "Assignments saved. "
                    + "Assigned problems are now In Progress."
                );

                loadTickets();

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }

        } catch (SQLException e) {
            lblNotice.setForeground(
                new Color(180, 35, 24)
            );

            lblNotice.setText(
                "Could not save assignments: "
                + e.getMessage()
            );

            e.printStackTrace();
        }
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
    
private void refreshFooterProfile() {
    if (footerAvatar == null) {
        return;
    }

    footerAvatar.setText(UserSession.getInitials());
    footerName.setText(UserSession.getFullName());
    footerRole.setText(UserSession.getRoleName());

    footerAvatar.repaint();
    footerName.repaint();
    footerRole.repaint();
}

    private int findCurrentTicketStatusId(
            Connection connection,
            int ticketId
    ) throws SQLException {

        String sql = """
            SELECT ticket_status_id
            FROM ticket
            WHERE ticket_id = ?
            """;

        try (
            PreparedStatement statement =
                connection.prepareStatement(sql)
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

        throw new SQLException(
            "Ticket was not found."
        );
    }

    private String safeText(String text) {
        if (text == null || text.trim().isEmpty()) {
            return "No extra problem details.";
        }

        return text;
    }

    private JPanel createSidebar() {
        JPanel side = new JPanel(new GridBagLayout());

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

        JLabel logo = new JLabel();

        loadLogoIcon(
            "/resolvo/assets/resolvo_icon_white.png",
            logo,
            42
        );

        JLabel brandName = new JLabel("Resolvo");

        brandName.setFont(
            new Font("Segoe UI", Font.BOLD, 22)
        );

        brandName.setForeground(Color.WHITE);

        brand.add(logo);
        brand.add(brandName);
        
        GridBagConstraints constraints =
            new GridBagConstraints();

        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.anchor = GridBagConstraints.NORTHWEST;
        constraints.weightx = 1.0;
        constraints.insets = new Insets(0, 6, 42, 6);

        side.add(brand, constraints);

        JButton dashboard =
            createNavButton(
                "Dashboard",
                "/resolvo/assets/dashboard.png",
                false
            );

        dashboard.addActionListener(
            e -> go("ADMIN_DASHBOARD")
        );

        constraints.gridy = 1;
        constraints.insets = new Insets(0, 0, 7, 0);

        side.add(dashboard, constraints);

        JButton tickets =
            createNavButton(
                "Tickets",
                "/resolvo/assets/my_tickets_selected.png",
                false
            );
        tickets.addActionListener(
            e -> go("ADMIN_TICKETS")
        );

        constraints.gridy = 2;

        side.add(tickets, constraints);

        JButton users =
            createNavButton(
                "Users",
                "/resolvo/assets/users.png",
                false
            );

        users.addActionListener(
            e -> go("ADMIN_USERS")
        );

        constraints.gridy = 3;

        side.add(users, constraints);
        
JButton locations =
    createNavButton(
        "Locations",
        "/resolvo/assets/new_ticket.png",
        false
    );

locations.addActionListener(
    e -> go("ADMIN_LOCATIONS")
);

constraints.gridy = 4;

side.add(locations, constraints);

        JPanel footer = new JPanel(
            new GridBagLayout()
        );

        footer.setOpaque(false);

        JSeparator separator = new JSeparator();

        separator.setForeground(
            new Color(41, 65, 91)
        );

        GridBagConstraints footerConstraints =
            new GridBagConstraints();

        footerConstraints.gridx = 0;
        footerConstraints.gridy = 0;
        footerConstraints.gridwidth = 2;
        footerConstraints.fill =
            GridBagConstraints.HORIZONTAL;
        footerConstraints.weightx = 1.0;
        footerConstraints.insets =
            new Insets(0, 0, 18, 0);

        footer.add(separator, footerConstraints);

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

        footerConstraints.gridx = 0;
        footerConstraints.gridy = 1;
        footerConstraints.gridwidth = 1;
        footerConstraints.fill = GridBagConstraints.NONE;
        footerConstraints.insets =
            new Insets(0, 0, 0, 12);

        footer.add(footerAvatar, footerConstraints);

        JPanel user = new JPanel(
            new GridBagLayout()
        );

        user.setOpaque(false);

        footerName = new JLabel();

        footerName.setFont(BOLD);
        footerName.setForeground(Color.WHITE);

        footerRole = new JLabel();

        footerRole.setFont(BODY);

        footerRole.setForeground(
            new Color(172, 186, 202)
        );

        GridBagConstraints userConstraints =
            new GridBagConstraints();

        userConstraints.gridx = 0;
        userConstraints.gridy = 0;
        userConstraints.anchor =
            GridBagConstraints.WEST;

        user.add(footerName, userConstraints);

        userConstraints.gridy = 1;
        userConstraints.insets =
            new Insets(2, 0, 0, 0);

        user.add(footerRole, userConstraints);

        footerConstraints.gridx = 1;
        footerConstraints.gridy = 1;
        footerConstraints.fill =
            GridBagConstraints.HORIZONTAL;
        footerConstraints.weightx = 1.0;
        footerConstraints.insets =
            new Insets(0, 0, 0, 0);

        footer.add(user, footerConstraints);

        constraints.gridy = 5;
        constraints.weighty = 1.0;
        constraints.anchor =
            GridBagConstraints.SOUTHWEST;
        constraints.insets = new Insets(0, 6, 0, 6);

        side.add(footer, constraints);

        return side;
    }

private JButton createNavButton(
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

    button.setContentAreaFilled(selected);
    button.setBorderPainted(false);
    button.setFocusPainted(false);

    button.setHorizontalAlignment(
        SwingConstants.LEFT
    );

    button.setIconTextGap(12);

    button.setBorder(
        new EmptyBorder(0, 16, 0, 10)
    );

    button.setPreferredSize(
        new Dimension(196, 50)
    );

    button.setCursor(
        Cursor.getPredefinedCursor(
            Cursor.HAND_CURSOR
        )
    );

    loadNavIcon(iconPath, button, 20);

    return button;
}

private void loadNavIcon(
        String iconPath,
        JButton button,
        int size
) {
    java.net.URL iconUrl =
        getClass().getResource(iconPath);

    if (iconUrl == null) {
        return;
    }

    javax.swing.ImageIcon original =
        new javax.swing.ImageIcon(iconUrl);

    java.awt.Image resized =
        original.getImage().getScaledInstance(
            size,
            size,
            java.awt.Image.SCALE_SMOOTH
        );

    button.setIcon(
        new javax.swing.ImageIcon(resized)
    );
}

private void loadLogoIcon(
        String iconPath,
        JLabel label,
        int size
) {
    java.net.URL iconUrl =
        getClass().getResource(iconPath);

    if (iconUrl == null) {
        return;
    }

    javax.swing.ImageIcon original =
        new javax.swing.ImageIcon(iconUrl);

    java.awt.Image resized =
        original.getImage().getScaledInstance(
            size,
            size,
            java.awt.Image.SCALE_SMOOTH
        );

    label.setIcon(
        new javax.swing.ImageIcon(resized)
    );
}

    private void go(String pageName) {
        Window window =
            SwingUtilities.getWindowAncestor(this);

        if (window instanceof MainFrame) {
            ((MainFrame) window).showPage(pageName);
        }
    }
}