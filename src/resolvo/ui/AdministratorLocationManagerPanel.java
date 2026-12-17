package resolvo.ui;

import java.awt.BorderLayout;
import java.awt.Color;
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
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import resolvo.database.clsConnections;

import javax.swing.ImageIcon;
import javax.swing.JSeparator;
import javax.swing.JSplitPane;
import javax.swing.SwingConstants;
import resolvo.database.UserSession;

public class AdministratorLocationManagerPanel extends JPanel {

    private static final Color PAGE =
        new Color(246, 248, 251);

    private static final Color INK =
        new Color(22, 40, 63);

    private static final Color MUTED =
        new Color(100, 116, 139);

    private static final Color TEAL =
        new Color(13, 123, 125);

    private final JTextField txtSearch =
        new JTextField();

    private final JLabel lblCount =
        new JLabel("0 locations");

    private final DefaultTableModel tableModel =
        new DefaultTableModel(
            new String[] {
                "ID",
                "Campus",
                "Building",
                "Floor",
                "Room / Area",
                "Tickets",
                "Status"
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

    private final JTable tblLocations =
        new JTable(tableModel);
    
    private JLabel footerAvatar;
    private JLabel footerName;
    private JLabel footerRole;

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

public AdministratorLocationManagerPanel() {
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
                loadLocations();
            }

            @Override
            public void removeUpdate(
                    javax.swing.event.DocumentEvent event
            ) {
                loadLocations();
            }

            @Override
            public void changedUpdate(
                    javax.swing.event.DocumentEvent event
            ) {
                loadLocations();
            }
        }
    );

    addComponentListener(new ComponentAdapter() {
        @Override
        public void componentShown(
                ComponentEvent event
        ) {
            refreshFooterProfile();
            loadLocations();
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

        JLabel title = new JLabel(
            "Location Manager"
        );

        title.setFont(
            new Font("Segoe UI", Font.BOLD, 36)
        );

        title.setForeground(INK);

        JLabel subtitle = new JLabel(
            "Add verified campus locations and manage which locations appear in new tickets."
        );

        subtitle.setFont(
            new Font("Segoe UI", Font.PLAIN, 17)
        );

        subtitle.setForeground(MUTED);

        JButton btnAddLocation = new JButton(
            "+ Add Location"
        );

        btnAddLocation.setFont(
            new Font("Segoe UI", Font.BOLD, 15)
        );

        btnAddLocation.setForeground(Color.WHITE);
        btnAddLocation.setBackground(TEAL);
        btnAddLocation.setFocusPainted(false);
        btnAddLocation.setBorderPainted(false);

        btnAddLocation.addActionListener(
            e -> showAddLocationDialog()
        );

        add(
            page,
            title,
            0, 0, 1,
            1.0, 0.0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.WEST,
            new Insets(0, 0, 5, 0)
        );

        add(
            page,
            subtitle,
            0, 1, 1,
            1.0, 0.0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.WEST,
            new Insets(0, 0, 28, 0)
        );

        add(
            page,
            btnAddLocation,
            1, 0, 2,
            0.0, 0.0,
            GridBagConstraints.NONE,
            GridBagConstraints.EAST,
            new Insets(0, 0, 0, 0)
        );

        JPanel searchCard = new JPanel(
            new GridBagLayout()
        );

        searchCard.setBackground(Color.WHITE);
        searchCard.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(226, 232, 240)
                ),
                new EmptyBorder(20, 22, 20, 22)
            )
        );

        JLabel searchLabel = new JLabel(
            "Search location"
        );

        searchLabel.setFont(
            new Font("Segoe UI", Font.BOLD, 13)
        );

        searchLabel.setForeground(MUTED);

        txtSearch.setFont(
            new Font("Segoe UI", Font.PLAIN, 15)
        );

        txtSearch.setToolTipText(
            "Search campus, building, floor, or room"
        );

        txtSearch.setPreferredSize(
            new Dimension(420, 44)
        );

        txtSearch.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(203, 213, 225)
                ),
                new EmptyBorder(0, 12, 0, 12)
            )
        );

        add(
            searchCard,
            searchLabel,
            0, 0, 1,
            1.0, 0.0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.WEST,
            new Insets(0, 0, 5, 0)
        );

        add(
            searchCard,
            txtSearch,
            0, 1, 1,
            1.0, 0.0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.WEST,
            new Insets(0, 0, 0, 0)
        );

        add(
            page,
            searchCard,
            0, 2, 3,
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

        JPanel tableHeader = new JPanel(
            new BorderLayout()
        );

        tableHeader.setBackground(Color.WHITE);
        tableHeader.setBorder(
            new EmptyBorder(20, 22, 16, 22)
        );

        JLabel tableTitle = new JLabel(
            "Valid ticket locations"
        );

        tableTitle.setFont(
            new Font("Segoe UI", Font.BOLD, 20)
        );

        tableTitle.setForeground(INK);

        lblCount.setFont(
            new Font("Segoe UI", Font.PLAIN, 15)
        );

        lblCount.setForeground(MUTED);

        tableHeader.add(
            tableTitle,
            BorderLayout.WEST
        );

        tableHeader.add(
            lblCount,
            BorderLayout.EAST
        );

        tableCard.add(
            tableHeader,
            BorderLayout.NORTH
        );

        tblLocations.setFont(
            new Font("Segoe UI", Font.PLAIN, 14)
        );

        tblLocations.setForeground(INK);
        tblLocations.setRowHeight(46);

        tblLocations.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        tblLocations.setShowVerticalLines(false);

        tblLocations.getTableHeader().setFont(
            new Font("Segoe UI", Font.BOLD, 13)
        );

        tblLocations.getTableHeader().setForeground(
            MUTED
        );

        tblLocations.getTableHeader().setBackground(
            new Color(248, 250, 252)
        );

        tblLocations.getColumnModel()
            .getColumn(0)
            .setPreferredWidth(45);

        tblLocations.getColumnModel()
            .getColumn(1)
            .setPreferredWidth(150);

        tblLocations.getColumnModel()
            .getColumn(2)
            .setPreferredWidth(220);

        tblLocations.getColumnModel()
            .getColumn(3)
            .setPreferredWidth(130);

        tblLocations.getColumnModel()
            .getColumn(4)
            .setPreferredWidth(190);

        tblLocations.getColumnModel()
            .getColumn(5)
            .setPreferredWidth(65);

        tblLocations.getColumnModel()
            .getColumn(6)
            .setPreferredWidth(85);

        JScrollPane tableScroll =
            new JScrollPane(tblLocations);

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

        JPanel actions = new JPanel(
            new java.awt.FlowLayout(
                java.awt.FlowLayout.RIGHT,
                10,
                0
            )
        );

        actions.setBackground(Color.WHITE);
        actions.setBorder(
            new EmptyBorder(14, 22, 18, 22)
        );

        JButton btnToggle = new JButton(
            "Activate / Deactivate"
        );

        btnToggle.setFont(
            new Font("Segoe UI", Font.BOLD, 14)
        );

        btnToggle.setForeground(
            new Color(180, 83, 9)
        );

        btnToggle.setBackground(
            new Color(255, 247, 237)
        );

        btnToggle.setFocusPainted(false);

        btnToggle.addActionListener(
            e -> toggleSelectedLocation()
        );

        JButton btnEdit = new JButton(
            "Edit selected location"
        );

        btnEdit.setFont(
            new Font("Segoe UI", Font.BOLD, 14)
        );

        btnEdit.setForeground(Color.WHITE);
        btnEdit.setBackground(TEAL);
        btnEdit.setFocusPainted(false);
        btnEdit.setBorderPainted(false);

        btnEdit.addActionListener(
            e -> showEditLocationDialog()
        );

        actions.add(btnToggle);
        actions.add(btnEdit);

        tableCard.add(
            actions,
            BorderLayout.SOUTH
        );

        add(
            page,
            tableCard,
            0, 3, 3,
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

    private void loadLocations() {
        tableModel.setRowCount(0);

        String search = txtSearch.getText().trim();

        String sql = """
            SELECT
                l.location_id,
                c.campus_name,
                b.building_name,
                f.floor_name,
                r.room_name,
                l.is_active,
                COUNT(t.ticket_id) AS ticket_count
            FROM location l
            JOIN building b
                ON b.building_id = l.building_id
            JOIN campus c
                ON c.campus_id = b.campus_id
            JOIN floor f
                ON f.floor_id = l.floor_id
            JOIN room r
                ON r.room_id = l.room_id
            LEFT JOIN ticket t
                ON t.location_id = l.location_id
            WHERE (
                c.campus_name LIKE ?
                OR b.building_name LIKE ?
                OR f.floor_name LIKE ?
                OR r.room_name LIKE ?
            )
            GROUP BY
                l.location_id,
                c.campus_name,
                b.building_name,
                f.floor_name,
                r.room_name,
                l.is_active
            ORDER BY
                c.campus_name,
                b.building_name,
                f.floor_name,
                r.room_name
            """;

        String searchValue = "%" + search + "%";

        try (
            Connection connection = openConnection();
            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {
            statement.setString(1, searchValue);
            statement.setString(2, searchValue);
            statement.setString(3, searchValue);
            statement.setString(4, searchValue);

            try (ResultSet result =
                    statement.executeQuery()) {

                while (result.next()) {
                    boolean active =
                        result.getBoolean("is_active");

                    tableModel.addRow(
                        new Object[] {
                            result.getInt("location_id"),
                            result.getString("campus_name"),
                            result.getString(
                                "building_name"
                            ),
                            result.getString("floor_name"),
                            result.getString("room_name"),
                            result.getInt("ticket_count"),
                            active
                                ? "Active"
                                : "Inactive"
                        }
                    );
                }
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Could not load locations: "
                + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }

        int count = tableModel.getRowCount();

        lblCount.setText(
            count + " location"
            + (count == 1 ? "" : "s")
        );
    }

    private void showAddLocationDialog() {
        JComboBox<Choice> cbCampus =
            new JComboBox<>();

        JTextField txtBuilding =
            new JTextField();

        JTextField txtFloor =
            new JTextField();

        JTextField txtRoom =
            new JTextField();
        
        txtBuilding.addActionListener(event -> txtFloor.requestFocusInWindow());
        txtFloor.addActionListener(event -> txtRoom.requestFocusInWindow());

        try (
            Connection connection = openConnection();
            PreparedStatement statement =
                connection.prepareStatement(
                    """
                    SELECT campus_id, campus_name
                    FROM campus
                    ORDER BY campus_name
                    """
                );
            ResultSet result =
                statement.executeQuery()
        ) {
            while (result.next()) {
                cbCampus.addItem(
                    new Choice(
                        result.getInt("campus_id"),
                        result.getString("campus_name")
                    )
                );
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Could not load campuses: "
                + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        JPanel form = new JPanel(
            new GridBagLayout()
        );

        form.setPreferredSize(
            new Dimension(420, 315)
        );

        addFormRow(
            form,
            "Campus *",
            cbCampus,
            0
        );

        addFormRow(
            form,
            "Building *",
            txtBuilding,
            1
        );

        addFormRow(
            form,
            "Floor *",
            txtFloor,
            2
        );

        addFormRow(
            form,
            "Room / common area *",
            txtRoom,
            3
        );

        JLabel formError = new JLabel();
        formError.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        formError.setForeground(new Color(180, 35, 24));

        GridBagConstraints errorConstraints = new GridBagConstraints();
        errorConstraints.gridx = 0;
        errorConstraints.gridy = 8;
        errorConstraints.fill = GridBagConstraints.HORIZONTAL;
        errorConstraints.weightx = 1.0;
        errorConstraints.anchor = GridBagConstraints.WEST;
        errorConstraints.insets = new Insets(0, 0, 8, 0);
        form.add(formError, errorConstraints);

        while (true) {
            int choice = JOptionPane.showConfirmDialog(
                this,
                form,
                "Add verified location",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
            );

            if (choice != JOptionPane.OK_OPTION) {
                return;
            }

            Choice campus = (Choice) cbCampus.getSelectedItem();
            String building = txtBuilding.getText().trim();
            String floor = txtFloor.getText().trim();
            String room = txtRoom.getText().trim();

            if (campus == null || building.isEmpty()
                    || floor.isEmpty() || room.isEmpty()) {
                formError.setText("Complete every required field.");
                continue;
            }

            try {
                saveLocation(
                    campus.getId(),
                    building,
                    floor,
                    room
                );

                JOptionPane.showMessageDialog(
                    this,
                    "Location saved successfully."
                );
                loadLocations();
                return;

            } catch (SQLException e) {
                formError.setText("Could not save the location. Try again.");
            }
        }
    }

    private void saveLocation(
            int campusId,
            String buildingName,
            String floorName,
            String roomName
    ) throws SQLException {
        try (Connection connection = openConnection()) {
            connection.setAutoCommit(false);

            try {
                int buildingId = findOrCreateBuilding(
                    connection,
                    campusId,
                    buildingName
                );

                int floorId = findOrCreateNamedItem(
                    connection,
                    "floor",
                    "floor_id",
                    "floor_name",
                    floorName
                );

                int roomId = findOrCreateNamedItem(
                    connection,
                    "room",
                    "room_id",
                    "room_name",
                    roomName
                );

                String locationSql = """
                    INSERT INTO location (
                        building_id,
                        floor_id,
                        room_id,
                        is_active
                    )
                    VALUES (?, ?, ?, 1)
                    ON DUPLICATE KEY UPDATE
                        is_active = 1
                    """;

                try (
                    PreparedStatement statement =
                        connection.prepareStatement(
                            locationSql
                        )
                ) {
                    statement.setInt(1, buildingId);
                    statement.setInt(2, floorId);
                    statement.setInt(3, roomId);

                    statement.executeUpdate();
                }

                connection.commit();

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    private int findOrCreateBuilding(
            Connection connection,
            int campusId,
            String buildingName
    ) throws SQLException {

        String findSql = """
            SELECT building_id
            FROM building
            WHERE campus_id = ?
              AND building_name = ?
            """;

        try (
            PreparedStatement statement =
                connection.prepareStatement(findSql)
        ) {
            statement.setInt(1, campusId);
            statement.setString(2, buildingName);

            try (ResultSet result =
                    statement.executeQuery()) {

                if (result.next()) {
                    return result.getInt("building_id");
                }
            }
        }

        String insertSql = """
            INSERT INTO building (
                campus_id,
                building_name
            )
            VALUES (?, ?)
            """;

        try (
            PreparedStatement statement =
                connection.prepareStatement(
                    insertSql,
                    PreparedStatement.RETURN_GENERATED_KEYS
                )
        ) {
            statement.setInt(1, campusId);
            statement.setString(2, buildingName);

            statement.executeUpdate();

            try (ResultSet keys =
                    statement.getGeneratedKeys()) {

                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }

        throw new SQLException(
            "Could not create building."
        );
    }

    private int findOrCreateNamedItem(
            Connection connection,
            String tableName,
            String idColumn,
            String nameColumn,
            String itemName
    ) throws SQLException {

        String findSql = """
            SELECT %s
            FROM %s
            WHERE %s = ?
            """.formatted(
                idColumn,
                tableName,
                nameColumn
            );

        try (
            PreparedStatement statement =
                connection.prepareStatement(findSql)
        ) {
            statement.setString(1, itemName);

            try (ResultSet result =
                    statement.executeQuery()) {

                if (result.next()) {
                    return result.getInt(idColumn);
                }
            }
        }

        String insertSql = """
            INSERT INTO %s (%s)
            VALUES (?)
            """.formatted(
                tableName,
                nameColumn
            );

        try (
            PreparedStatement statement =
                connection.prepareStatement(
                    insertSql,
                    PreparedStatement.RETURN_GENERATED_KEYS
                )
        ) {
            statement.setString(1, itemName);

            statement.executeUpdate();

            try (ResultSet keys =
                    statement.getGeneratedKeys()) {

                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }

        throw new SQLException(
            "Could not create " + tableName + "."
        );
    }

    private void showEditLocationDialog() {
        int row = tblLocations.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Select a location first."
            );
            return;
        }

        int locationId = (Integer) tableModel.getValueAt(row, 0);
        String currentCampus = String.valueOf(tableModel.getValueAt(row, 1));

        JComboBox<Choice> cbCampus = new JComboBox<>();
        JTextField txtBuilding = new JTextField(
            String.valueOf(tableModel.getValueAt(row, 2))
        );
        JTextField txtFloor = new JTextField(
            String.valueOf(tableModel.getValueAt(row, 3))
        );
        JTextField txtRoom = new JTextField(
            String.valueOf(tableModel.getValueAt(row, 4))
        );

        try (
            Connection connection = openConnection();
            PreparedStatement statement = connection.prepareStatement(
                """
                SELECT campus_id, campus_name
                FROM campus
                ORDER BY campus_name
                """
            );
            ResultSet result = statement.executeQuery()
        ) {
            while (result.next()) {
                Choice campus = new Choice(
                    result.getInt("campus_id"),
                    result.getString("campus_name")
                );

                cbCampus.addItem(campus);

                if (campus.toString().equals(currentCampus)) {
                    cbCampus.setSelectedItem(campus);
                }
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Could not load campuses: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        JPanel form = new JPanel(new GridBagLayout());
        form.setPreferredSize(new Dimension(420, 310));

        addFormRow(form, "Campus *", cbCampus, 0);
        addFormRow(form, "Building *", txtBuilding, 1);
        addFormRow(form, "Floor *", txtFloor, 2);
        addFormRow(form, "Room / common area *", txtRoom, 3);

        JLabel formError = new JLabel();
        formError.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        formError.setForeground(new Color(180, 35, 24));

        GridBagConstraints errorConstraints = new GridBagConstraints();
        errorConstraints.gridx = 0;
        errorConstraints.gridy = 8;
        errorConstraints.fill = GridBagConstraints.HORIZONTAL;
        errorConstraints.weightx = 1.0;
        errorConstraints.anchor = GridBagConstraints.WEST;
        errorConstraints.insets = new Insets(0, 0, 8, 0);
        form.add(formError, errorConstraints);

        while (true) {
            int choice = JOptionPane.showConfirmDialog(
                this,
                form,
                "Edit location",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
            );

            if (choice != JOptionPane.OK_OPTION) {
                return;
            }

            Choice campus = (Choice) cbCampus.getSelectedItem();
            String building = txtBuilding.getText().trim();
            String floor = txtFloor.getText().trim();
            String room = txtRoom.getText().trim();

            if (campus == null || building.isEmpty()
                    || floor.isEmpty() || room.isEmpty()) {
                formError.setText("Complete every required field.");
                continue;
            }

            try {
                updateLocation(
                    locationId,
                    campus.getId(),
                    building,
                    floor,
                    room
                );

                JOptionPane.showMessageDialog(
                    this,
                    "Location updated successfully."
                );
                loadLocations();
                return;

            } catch (SQLException e) {
                formError.setText("Could not update the location. Try again.");
            }
        }
    }

    private void updateLocation(
            int locationId,
            int campusId,
            String buildingName,
            String floorName,
            String roomName
    ) throws SQLException {
        try (Connection connection = openConnection()) {
            connection.setAutoCommit(false);

            try {
                int buildingId = findOrCreateBuilding(
                    connection,
                    campusId,
                    buildingName
                );

                int floorId = findOrCreateNamedItem(
                    connection,
                    "floor",
                    "floor_id",
                    "floor_name",
                    floorName
                );

                int roomId = findOrCreateNamedItem(
                    connection,
                    "room",
                    "room_id",
                    "room_name",
                    roomName
                );

                try (
                    PreparedStatement statement = connection.prepareStatement(
                        """
                        UPDATE location
                        SET building_id = ?,
                            floor_id = ?,
                            room_id = ?
                        WHERE location_id = ?
                        """
                    )
                ) {
                    statement.setInt(1, buildingId);
                    statement.setInt(2, floorId);
                    statement.setInt(3, roomId);
                    statement.setInt(4, locationId);
                    statement.executeUpdate();
                }

                connection.commit();

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    private void toggleSelectedLocation() {
        int row = tblLocations.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Select a location first."
            );

            return;
        }

        int locationId = (Integer)
            tableModel.getValueAt(row, 0);

        String currentStatus = String.valueOf(
            tableModel.getValueAt(row, 6)
        );

        boolean shouldActivate =
            "Inactive".equals(currentStatus);

        int choice = JOptionPane.showConfirmDialog(
            this,
            shouldActivate
                ? "Activate this location for new tickets?"
                : "Deactivate this location? "
                  + "Old tickets will keep their history.",
            "Confirm location action",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try (
            Connection connection = openConnection();
            PreparedStatement statement =
                connection.prepareStatement(
                    """
                    UPDATE location
                    SET is_active = ?
                    WHERE location_id = ?
                    """
                )
        ) {
            statement.setBoolean(1, shouldActivate);
            statement.setInt(2, locationId);

            statement.executeUpdate();

            loadLocations();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Could not update location: "
                + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
    
    private JPanel createSidebar() {
    JPanel side = new JPanel(
        new GridBagLayout()
    );

    side.setBackground(new Color(16, 36, 59));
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

    addAdminNavigation(
        side,
        "Dashboard",
        "/resolvo/assets/dashboard.png",
        false,
        "ADMIN_DASHBOARD",
        1
    );

    addAdminNavigation(
        side,
        "Tickets",
        "/resolvo/assets/my_tickets.png",
        false,
        "ADMIN_TICKETS",
        2
    );

    addAdminNavigation(
        side,
        "Users",
        "/resolvo/assets/users.png",
        false,
        "ADMIN_USERS",
        3
    );

    addAdminNavigation(
        side,
        "Locations",
        "/resolvo/assets/location_selected.png",
        true,
        "ADMIN_LOCATIONS",
        4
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

    JPanel userText = new JPanel(
        new GridBagLayout()
    );

    userText.setOpaque(false);

    footerName = new JLabel();
    footerName.setFont(
        new Font("Segoe UI", Font.BOLD, 16)
    );

    footerName.setForeground(Color.WHITE);

    footerRole = new JLabel();
    footerRole.setFont(
        new Font("Segoe UI", Font.PLAIN, 15)
    );

    footerRole.setForeground(
        new Color(172, 186, 202)
    );

    add(
        userText,
        footerName,
        0, 0, 1,
        1.0, 0.0,
        GridBagConstraints.HORIZONTAL,
        GridBagConstraints.WEST,
        new Insets(0, 0, 2, 0)
    );

    add(
        userText,
        footerRole,
        0, 1, 1,
        1.0, 0.0,
        GridBagConstraints.HORIZONTAL,
        GridBagConstraints.WEST,
        new Insets(0, 0, 0, 0)
    );

    add(
        footer,
        userText,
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

private void addAdminNavigation(
        JPanel sidebar,
        String text,
        String iconPath,
        boolean selected,
        String pageName,
        int row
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
        selected
            ? new Color(38, 60, 84)
            : new Color(16, 36, 59)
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

    button.addActionListener(
        e -> go(pageName)
    );

    add(
        sidebar,
        button,
        0, row, 1,
        1.0, 0.0,
        GridBagConstraints.HORIZONTAL,
        GridBagConstraints.NORTHWEST,
        new Insets(0, 0, 7, 0)
    );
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

    private void addFormRow(
            JPanel panel,
            String labelText,
            java.awt.Component field,
            int row
    ) {
        JLabel label = new JLabel(labelText);

        label.setFont(
            new Font("Segoe UI", Font.BOLD, 14)
        );

        label.setForeground(INK);

        GridBagConstraints constraints =
            new GridBagConstraints();

        constraints.gridx = 0;
        constraints.gridy = row * 2;

        constraints.anchor =
            GridBagConstraints.WEST;

        constraints.insets =
            new Insets(0, 0, 4, 0);

        panel.add(label, constraints);

        field.setPreferredSize(
            new Dimension(330, 34)
        );

        constraints = new GridBagConstraints();

        constraints.gridx = 0;
        constraints.gridy = row * 2 + 1;

        constraints.fill =
            GridBagConstraints.HORIZONTAL;

        constraints.weightx = 1.0;

        constraints.insets =
            new Insets(0, 0, 12, 0);

        panel.add(field, constraints);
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
