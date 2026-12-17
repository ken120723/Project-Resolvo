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
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import resolvo.database.UserSession;
import resolvo.database.clsConnections;

public class AdministratorUsersPanel extends JPanel {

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

    private final JComboBox<Choice> cbRole =
        new JComboBox<>();

    private final JComboBox<String> cbStatus =
        new JComboBox<>(
            new String[] {
                "All statuses",
                "Active",
                "Inactive"
            }
        );

    private final JLabel lblCount =
        new JLabel("0 users");

    private boolean loadingFilters;

    private final DefaultTableModel tableModel =
        new DefaultTableModel(
            new String[] {
                "ID",
                "Name",
                "Email",
                "Role",
                "Department",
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

    private final JTable tblUsers =
        new JTable(tableModel);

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

    public AdministratorUsersPanel() {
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
                    loadUsers();
                }

                @Override
                public void removeUpdate(
                        javax.swing.event.DocumentEvent event
                ) {
                    loadUsers();
                }

                @Override
                public void changedUpdate(
                        javax.swing.event.DocumentEvent event
                ) {
                    loadUsers();
                }
            }
        );

        cbRole.addActionListener(e -> loadUsers());
        cbStatus.addActionListener(e -> loadUsers());

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(
                    ComponentEvent event
            ) {
                refreshFooterProfile();
                loadRoles();
                loadUsers();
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

        JPanel header = new JPanel(
            new GridBagLayout()
        );

        header.setOpaque(false);

        JLabel title = new JLabel("Users");

        title.setFont(
            new Font("Segoe UI", Font.BOLD, 36)
        );

        title.setForeground(INK);

        JLabel subtitle = new JLabel(
            "Manage administrators, technicians, and requesters."
        );

        subtitle.setFont(
            new Font("Segoe UI", Font.PLAIN, 17)
        );

        subtitle.setForeground(MUTED);

        add(
            header,
            title,
            0, 0, 1,
            1.0, 0.0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.WEST,
            new Insets(0, 0, 5, 0)
        );

        add(
            header,
            subtitle,
            0, 1, 1,
            1.0, 0.0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.WEST,
            new Insets(0, 0, 0, 0)
        );

        JButton btnAddUser = new JButton("+ Add user");

        btnAddUser.setFont(BOLD);
        btnAddUser.setForeground(Color.WHITE);
        btnAddUser.setBackground(TEAL);
        btnAddUser.setFocusPainted(false);
        btnAddUser.setBorderPainted(false);

        btnAddUser.addActionListener(
            e -> showAddUserDialog()
        );

        add(
            header,
            btnAddUser,
            1, 0, 2,
            0.0, 0.0,
            GridBagConstraints.NONE,
            GridBagConstraints.EAST,
            new Insets(0, 0, 0, 0)
        );

        add(
            page,
            header,
            0, 0, 1,
            1.0, 0.0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.NORTHWEST,
            new Insets(0, 0, 28, 0)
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
        txtSearch.setToolTipText(
            "Search name or email"
        );

        txtSearch.setPreferredSize(
            new Dimension(320, 44)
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
            "Search",
            txtSearch,
            0,
            2.0
        );

        addFilter(
            filterCard,
            "Role",
            cbRole,
            1,
            1.0
        );

        addFilter(
            filterCard,
            "Status",
            cbStatus,
            2,
            1.0
        );

        JButton btnClear = new JButton("Clear");

        btnClear.setFont(BOLD);
        btnClear.setForeground(TEAL);
        btnClear.setContentAreaFilled(false);
        btnClear.setBorderPainted(false);
        btnClear.setFocusPainted(false);

        btnClear.addActionListener(
            e -> clearFilters()
        );

        GridBagConstraints clearConstraints =
            new GridBagConstraints();

        clearConstraints.gridx = 3;
        clearConstraints.gridy = 1;
        clearConstraints.anchor =
            GridBagConstraints.SOUTHWEST;

        clearConstraints.insets =
            new Insets(0, 10, 0, 0);

        filterCard.add(
            btnClear,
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

        JPanel tableHeader = new JPanel(
            new BorderLayout()
        );

        tableHeader.setBackground(Color.WHITE);
        tableHeader.setBorder(
            new EmptyBorder(20, 22, 16, 22)
        );

        JLabel tableTitle = new JLabel("User accounts");

        tableTitle.setFont(
            new Font("Segoe UI", Font.BOLD, 20)
        );

        tableTitle.setForeground(INK);

        lblCount.setFont(BODY);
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

        tblUsers.setFont(
            new Font("Segoe UI", Font.PLAIN, 14)
        );

        tblUsers.setForeground(INK);
        tblUsers.setRowHeight(46);
        tblUsers.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        tblUsers.setShowVerticalLines(false);

        tblUsers.getTableHeader().setFont(
            new Font("Segoe UI", Font.BOLD, 13)
        );

        tblUsers.getTableHeader().setForeground(MUTED);
        tblUsers.getTableHeader().setBackground(
            new Color(248, 250, 252)
        );

        tblUsers.getColumnModel()
            .getColumn(0)
            .setPreferredWidth(45);

        tblUsers.getColumnModel()
            .getColumn(1)
            .setPreferredWidth(180);

        tblUsers.getColumnModel()
            .getColumn(2)
            .setPreferredWidth(230);

        tblUsers.getColumnModel()
            .getColumn(3)
            .setPreferredWidth(130);

        tblUsers.getColumnModel()
            .getColumn(4)
            .setPreferredWidth(220);

        tblUsers.getColumnModel()
            .getColumn(5)
            .setPreferredWidth(95);

        JScrollPane tableScroll =
            new JScrollPane(tblUsers);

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

        btnToggle.setFont(BOLD);
        btnToggle.setForeground(
            new Color(180, 83, 9)
        );

        btnToggle.setBackground(
            new Color(255, 247, 237)
        );

        btnToggle.setFocusPainted(false);

        btnToggle.addActionListener(
            e -> toggleSelectedUser()
        );

        JButton btnEdit = new JButton(
            "Edit selected user"
        );

        btnEdit.setFont(BOLD);
        btnEdit.setForeground(Color.WHITE);
        btnEdit.setBackground(TEAL);
        btnEdit.setFocusPainted(false);
        btnEdit.setBorderPainted(false);

        btnEdit.addActionListener(
            e -> showEditUserDialog()
        );

        actions.add(btnToggle);
        JButton btnResetPassword = new JButton(
            "Reset password"
        );

        btnResetPassword.setFont(BOLD);
        btnResetPassword.setForeground(TEAL);
        btnResetPassword.setBackground(Color.WHITE);
        btnResetPassword.setFocusPainted(false);

        btnResetPassword.addActionListener(
            e -> showResetPasswordDialog()
        );

        JButton btnDelete = new JButton(
            "Delete selected user"
        );

        btnDelete.setFont(BOLD);
        btnDelete.setForeground(
            new Color(185, 28, 28)
        );
        btnDelete.setBackground(
            new Color(254, 242, 242)
        );
        btnDelete.setFocusPainted(false);

        btnDelete.addActionListener(
            e -> deleteSelectedUser()
        );

        actions.add(btnResetPassword);
        actions.add(btnEdit);
        actions.add(btnDelete);

        tableCard.add(
            actions,
            BorderLayout.SOUTH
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
            String labelText,
            Component component,
            int column,
            double weightX
    ) {
        JLabel label = new JLabel(labelText);

        label.setFont(
            new Font("Segoe UI", Font.BOLD, 13)
        );

        label.setForeground(MUTED);

        if (component instanceof JComboBox) {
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

        constraints.insets = new Insets(
            0,
            column == 0 ? 0 : 10,
            5,
            0
        );

        panel.add(label, constraints);

        constraints = new GridBagConstraints();

        constraints.gridx = column;
        constraints.gridy = 1;

        constraints.weightx = weightX;

        constraints.fill =
            GridBagConstraints.HORIZONTAL;

        constraints.insets = new Insets(
            0,
            column == 0 ? 0 : 10,
            0,
            0
        );

        panel.add(component, constraints);
    }

    private void loadRoles() {
        loadingFilters = true;

        cbRole.removeAllItems();
        cbRole.addItem(
            new Choice(-1, "All roles")
        );

        try (
            Connection connection = openConnection();
            PreparedStatement statement =
                connection.prepareStatement(
                    """
                    SELECT role_id, role_name
                    FROM role
                    ORDER BY role_name
                    """
                );
            ResultSet result =
                statement.executeQuery()
        ) {
            while (result.next()) {
                cbRole.addItem(
                    new Choice(
                        result.getInt("role_id"),
                        result.getString("role_name")
                    )
                );
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Could not load roles: "
                + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        } finally {
            loadingFilters = false;
        }
    }

    private void loadUsers() {
        if (loadingFilters) {
            return;
        }

        Choice role =
            (Choice) cbRole.getSelectedItem();

        if (role == null) {
            return;
        }

        tableModel.setRowCount(0);

        StringBuilder sql = new StringBuilder(
            """
            SELECT
                a.account_id,
                a.first_name,
                a.last_name,
                a.email,
                r.role_name,
                d.department_name,
                a.is_active
            FROM account a
            JOIN role r
                ON r.role_id = a.role_id
            LEFT JOIN department d
                ON d.department_id = a.department_id
            WHERE 1 = 1
            """
        );

        ArrayList<Object> values =
            new ArrayList<>();

        String search = txtSearch.getText().trim();

        if (!search.isEmpty()) {
            sql.append(
                """
                 AND (
                    CONCAT(
                        a.first_name,
                        ' ',
                        a.last_name
                    ) LIKE ?
                    OR a.email LIKE ?
                 )
                """
            );

            String value = "%" + search + "%";

            values.add(value);
            values.add(value);
        }

        if (role.getId() != -1) {
            sql.append(" AND a.role_id = ? ");
            values.add(role.getId());
        }

        String status =
            String.valueOf(
                cbStatus.getSelectedItem()
            );

        if ("Active".equals(status)) {
            sql.append(" AND a.is_active = 1 ");
        }

        if ("Inactive".equals(status)) {
            sql.append(" AND a.is_active = 0 ");
        }

        sql.append(
            """
            ORDER BY
                a.first_name,
                a.last_name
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
                    boolean active =
                        result.getBoolean("is_active");

                    tableModel.addRow(
                        new Object[] {
                            result.getInt("account_id"),
                            result.getString(
                                "first_name"
                            )
                            + " "
                            + result.getString(
                                "last_name"
                            ),
                            result.getString("email"),
                            result.getString("role_name"),
                            result.getString(
                                "department_name"
                            ),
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
                "Could not load users: "
                + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }

        int count = tableModel.getRowCount();

        lblCount.setText(
            count + " user"
            + (count == 1 ? "" : "s")
        );
    }

    private void clearFilters() {
        txtSearch.setText("");
        cbRole.setSelectedIndex(0);
        cbStatus.setSelectedIndex(0);

        loadUsers();
    }

    private int getSelectedAccountId() {
        int row = tblUsers.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Select a user first."
            );

            return -1;
        }

        return (Integer) tableModel.getValueAt(
            row,
            0
        );
    }

    private String getSelectedStatus() {
        int row = tblUsers.getSelectedRow();

        if (row == -1) {
            return "";
        }

        return String.valueOf(
            tableModel.getValueAt(row, 5)
        );
    }

    private void toggleSelectedUser() {
        int accountId = getSelectedAccountId();

        if (accountId == -1) {
            return;
        }

        if (accountId == UserSession.getAccountId()) {
            JOptionPane.showMessageDialog(
                this,
                "You cannot deactivate your own account."
            );

            return;
        }

        boolean shouldActivate =
            "Inactive".equals(getSelectedStatus());

        String action = shouldActivate
            ? "activate"
            : "deactivate";

        int choice = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to "
            + action
            + " this account?",
            "Confirm account action",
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
                    UPDATE account
                    SET is_active = ?
                    WHERE account_id = ?
                    """
                )
        ) {
            statement.setBoolean(1, shouldActivate);
            statement.setInt(2, accountId);

            statement.executeUpdate();

            JOptionPane.showMessageDialog(
                this,
                "Account "
                + (shouldActivate
                    ? "activated."
                    : "deactivated.")
            );

            loadUsers();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Could not update account: "
                + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void deleteSelectedUser() {
        int accountId = getSelectedAccountId();

        if (accountId == -1) {
            return;
        }

        if (accountId == UserSession.getAccountId()) {
            JOptionPane.showMessageDialog(
                this,
                "You cannot delete the account you are signed in with.",
                "Delete account",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int row = tblUsers.getSelectedRow();
        String userName = String.valueOf(
            tableModel.getValueAt(row, 1)
        );

        int choice = JOptionPane.showConfirmDialog(
            this,
            "Delete the account for "
            + userName
            + " permanently?\n\n"
            + "This cannot be undone. Accounts with ticket or "
            + "notification history cannot be deleted.",
            "Delete account",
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
                    "DELETE FROM account WHERE account_id = ?"
                )
        ) {
            statement.setInt(1, accountId);

            if (statement.executeUpdate() == 0) {
                JOptionPane.showMessageDialog(
                    this,
                    "The selected account no longer exists.",
                    "Delete account",
                    JOptionPane.INFORMATION_MESSAGE
                );

                loadUsers();
                return;
            }

            JOptionPane.showMessageDialog(
                this,
                "Account deleted successfully."
            );

            loadUsers();

        } catch (SQLException e) {
            String sqlState = e.getSQLState();

            boolean hasRelatedRecords = sqlState != null
                && sqlState.startsWith("23");

            JOptionPane.showMessageDialog(
                this,
                hasRelatedRecords
                    ? "The account could not be deleted because it is "
                    + "referenced by tickets, notifications, or other "
                    + "history. Deactivate it instead."
                    : "Could not delete account: "
                    + e.getMessage(),
                "Delete account",
                hasRelatedRecords
                    ? JOptionPane.WARNING_MESSAGE
                    : JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private ArrayList<Choice> loadChoices(
            Connection connection,
            String sql,
            String idColumn,
            String nameColumn
    ) throws SQLException {

        ArrayList<Choice> choices =
            new ArrayList<>();

        try (
            PreparedStatement statement =
                connection.prepareStatement(sql);
            ResultSet result =
                statement.executeQuery()
        ) {
            while (result.next()) {
                choices.add(
                    new Choice(
                        result.getInt(idColumn),
                        result.getString(nameColumn)
                    )
                );
            }
        }

        return choices;
    }

    private void showAddUserDialog() {
        JTextField txtFirstName =
            new JTextField();

        JTextField txtLastName =
            new JTextField();

        JTextField txtEmail =
            new JTextField();

        JTextField txtPhone =
            new JTextField();

        JPasswordField txtPassword =
            new JPasswordField();

        JComboBox<Choice> roleBox =
            new JComboBox<>();

        JComboBox<Choice> departmentBox =
            new JComboBox<>();
        
        txtFirstName.addActionListener(event ->
            txtLastName.requestFocusInWindow()
        );
        
        txtLastName.addActionListener(event ->
            txtEmail.requestFocusInWindow()
        );
        
        txtEmail.addActionListener(event ->
            txtPhone.requestFocusInWindow()
        );
        
        txtPhone.addActionListener(event ->
            roleBox.requestFocusInWindow()
        );
        
        roleBox.addActionListener(event ->
            departmentBox.requestFocusInWindow()
        );
        
        departmentBox.addActionListener(event ->
            txtPassword.requestFocusInWindow()
        );
        
        try (Connection connection = openConnection()) {
            for (Choice role : loadChoices(
                    connection,
                    """
                    SELECT role_id, role_name
                    FROM role
                    ORDER BY role_name
                    """,
                    "role_id",
                    "role_name"
            )) {
                roleBox.addItem(role);
            }

            for (Choice department : loadChoices(
                    connection,
                    """
                    SELECT department_id, department_name
                    FROM department
                    ORDER BY department_name
                    """,
                    "department_id",
                    "department_name"
            )) {
                departmentBox.addItem(department);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Could not load form data: "
                + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        JLabel formError = createFormErrorLabel();

        JPanel form = createUserForm(
            txtFirstName,
            txtLastName,
            txtEmail,
            txtPhone,
            txtPassword,
            roleBox,
            departmentBox,
            true,
            formError
        );

        String sql = """
            INSERT INTO account (
                role_id,
                department_id,
                first_name,
                last_name,
                email,
                password_hash,
                must_change_password,
                phone_number,
                is_active,
                created_at
            )
            VALUES (?, ?, ?, ?, ?, MD5(?), 1, ?, 1, NOW())
            """;

        while (true) {
            int choice = JOptionPane.showConfirmDialog(
                this,
                form,
                "Add user",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
            );

            if (choice != JOptionPane.OK_OPTION) {
                return;
            }

            String firstName = txtFirstName.getText().trim();
            String lastName = txtLastName.getText().trim();
            String email = txtEmail.getText().trim();
            String phone = txtPhone.getText().trim();
            String password = new String(txtPassword.getPassword());
            Choice role = (Choice) roleBox.getSelectedItem();
            Choice department = (Choice) departmentBox.getSelectedItem();

            if (firstName.isEmpty() || lastName.isEmpty()
                    || email.isEmpty() || password.isEmpty()
                    || role == null || department == null) {
                formError.setText("Complete all required fields.");
                continue;
            }

            try (
                Connection connection = openConnection();
                PreparedStatement statement =
                    connection.prepareStatement(sql)
            ) {
                statement.setInt(1, role.getId());
                statement.setInt(2, department.getId());
                statement.setString(3, firstName);
                statement.setString(4, lastName);
                statement.setString(5, email);
                statement.setString(6, password);

                if (phone.isEmpty()) {
                    statement.setNull(7, java.sql.Types.VARCHAR);
                } else {
                    statement.setString(7, phone);
                }

                statement.executeUpdate();

                JOptionPane.showMessageDialog(
                    this,
                    "User created successfully."
                );
                loadUsers();
                return;

            } catch (SQLException e) {
                formError.setText(
                    "Could not create user. Email may already exist."
                );
            }
        }
    }

    private void showEditUserDialog() {
        int accountId = getSelectedAccountId();

        if (accountId == -1) {
            return;
        }

        JTextField txtFirstName =
            new JTextField();

        JTextField txtLastName =
            new JTextField();

        JTextField txtEmail =
            new JTextField();

        JTextField txtPhone =
            new JTextField();

        JComboBox<Choice> roleBox =
            new JComboBox<>();

        JComboBox<Choice> departmentBox =
            new JComboBox<>();

        int currentRoleId = -1;
        int currentDepartmentId = -1;

        try (Connection connection = openConnection()) {
            String userSql = """
                SELECT
                    first_name,
                    last_name,
                    email,
                    phone_number,
                    role_id,
                    department_id
                FROM account
                WHERE account_id = ?
                """;

            try (
                PreparedStatement statement =
                    connection.prepareStatement(userSql)
            ) {
                statement.setInt(1, accountId);

                try (ResultSet result =
                        statement.executeQuery()) {

                    if (!result.next()) {
                        throw new SQLException(
                            "User not found."
                        );
                    }

                    txtFirstName.setText(
                        result.getString("first_name")
                    );

                    txtLastName.setText(
                        result.getString("last_name")
                    );

                    txtEmail.setText(
                        result.getString("email")
                    );

                    txtPhone.setText(
                        result.getString(
                            "phone_number"
                        )
                    );

                    currentRoleId =
                        result.getInt("role_id");

                    currentDepartmentId =
                        result.getInt(
                            "department_id"
                        );
                }
            }

            for (Choice role : loadChoices(
                    connection,
                    """
                    SELECT role_id, role_name
                    FROM role
                    ORDER BY role_name
                    """,
                    "role_id",
                    "role_name"
            )) {
                roleBox.addItem(role);

                if (role.getId() == currentRoleId) {
                    roleBox.setSelectedItem(role);
                }
            }

            for (Choice department : loadChoices(
                    connection,
                    """
                    SELECT department_id, department_name
                    FROM department
                    ORDER BY department_name
                    """,
                    "department_id",
                    "department_name"
            )) {
                departmentBox.addItem(department);

                if (department.getId()
                        == currentDepartmentId) {
                    departmentBox.setSelectedItem(
                        department
                    );
                }
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Could not load user: "
                + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        if (accountId == UserSession.getAccountId()) {
            roleBox.setEnabled(false);
        }

        JLabel formError = createFormErrorLabel();

        JPanel form = createUserForm(
            txtFirstName,
            txtLastName,
            txtEmail,
            txtPhone,
            null,
            roleBox,
            departmentBox,
            false,
            formError
        );

        while (true) {
            int choice = JOptionPane.showConfirmDialog(
                this,
                form,
                "Edit user",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
            );

            if (choice != JOptionPane.OK_OPTION) {
                return;
            }

            Choice role =
                (Choice) roleBox.getSelectedItem();

            Choice department =
                (Choice) departmentBox.getSelectedItem();

            if (txtFirstName.getText().trim().isEmpty()
                    || txtLastName.getText().trim().isEmpty()
                    || txtEmail.getText().trim().isEmpty()
                    || role == null
                    || department == null) {

                formError.setText("Complete all required fields.");
                continue;
            }

            String phone = txtPhone.getText().trim();

            String updateSql = """
                UPDATE account
                SET role_id = ?,
                    department_id = ?,
                    first_name = ?,
                    last_name = ?,
                    email = ?,
                    phone_number = ?
                WHERE account_id = ?
                """;

            try (
                Connection connection = openConnection();
                PreparedStatement statement =
                    connection.prepareStatement(updateSql)
            ) {
                statement.setInt(1, role.getId());
                statement.setInt(2, department.getId());
                statement.setString(3, txtFirstName.getText().trim());
                statement.setString(4, txtLastName.getText().trim());
                statement.setString(5, txtEmail.getText().trim());

                if (phone.isEmpty()) {
                    statement.setNull(6, java.sql.Types.VARCHAR);
                } else {
                    statement.setString(6, phone);
                }

                statement.setInt(7, accountId);
                statement.executeUpdate();

                JOptionPane.showMessageDialog(
                    this,
                    "User updated successfully."
                );

                loadUsers();
                return;

            } catch (SQLException e) {
                formError.setText(
                    "Could not update user. Email may already exist."
                );
            }
        }
    }

    private void showResetPasswordDialog() {
        int accountId = getSelectedAccountId();

        if (accountId == -1) {
            return;
        }

        String userName = String.valueOf(
            tableModel.getValueAt(
                tblUsers.getSelectedRow(),
                1
            )
        );

        JPasswordField txtNewPassword =
            new JPasswordField();

        JPasswordField txtConfirmPassword =
            new JPasswordField();

        JCheckBox chkShowPasswords =
            new JCheckBox("Show passwords");

        char passwordEcho = txtNewPassword.getEchoChar();

        chkShowPasswords.addActionListener(event -> {
            char echo = chkShowPasswords.isSelected()
                ? (char) 0
                : passwordEcho;

            txtNewPassword.setEchoChar(echo);
            txtConfirmPassword.setEchoChar(echo);
        });

        txtNewPassword.addActionListener(event ->
            txtConfirmPassword.requestFocusInWindow()
        );

        JPanel form = new JPanel(new GridBagLayout());
        form.setPreferredSize(new Dimension(420, 260));

        JLabel formError = createFormErrorLabel();

        JLabel instructions = new JLabel(
            "Set a temporary password for " + userName + "."
        );

        instructions.setForeground(MUTED);

        GridBagConstraints constraints =
            new GridBagConstraints();

        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.anchor = GridBagConstraints.WEST;
        constraints.insets = new Insets(0, 0, 16, 0);

        form.add(instructions, constraints);

        addFormRow(
            form,
            "New temporary password *",
            txtNewPassword,
            1
        );

        addFormRow(
            form,
            "Confirm password *",
            txtConfirmPassword,
            2
        );

        GridBagConstraints errorConstraints =
            new GridBagConstraints();

        errorConstraints.gridx = 0;
        errorConstraints.gridy = 6;
        errorConstraints.fill = GridBagConstraints.HORIZONTAL;
        errorConstraints.weightx = 1.0;
        errorConstraints.anchor = GridBagConstraints.WEST;
        errorConstraints.insets = new Insets(0, 0, 8, 0);

        form.add(formError, errorConstraints);

        constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 7;
        constraints.anchor = GridBagConstraints.WEST;
        constraints.insets = new Insets(0, 0, 0, 0);

        form.add(chkShowPasswords, constraints);

        while (true) {
            int choice = JOptionPane.showConfirmDialog(
                this,
                form,
                "Reset password",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
            );

            if (choice != JOptionPane.OK_OPTION) {
                return;
            }

            String newPassword =
                new String(txtNewPassword.getPassword());

            String confirmPassword =
                new String(txtConfirmPassword.getPassword());

            if (newPassword.length() < 8) {
                formError.setText(
                    "The temporary password must contain at least 8 characters."
                );
                continue;
            }

            if (!newPassword.equals(confirmPassword)) {
                formError.setText("The passwords do not match.");
                continue;
            }

            try (
                Connection connection = openConnection();
                PreparedStatement statement =
                    connection.prepareStatement(
                        """
                        UPDATE account
                        SET password_hash = MD5(?),
                            must_change_password = 1
                        WHERE account_id = ?
                        """
                    )
            ) {
                statement.setString(1, newPassword);
                statement.setInt(2, accountId);
                statement.executeUpdate();

                JOptionPane.showMessageDialog(
                    this,
                    "Password reset. "
                    + userName
                    + " must change it at the next sign-in."
                );

                return;

            } catch (SQLException e) {
                formError.setText("Could not reset the password. Try again.");
            }
        }
    }

    private JPanel createUserForm(
            JTextField txtFirstName,
            JTextField txtLastName,
            JTextField txtEmail,
            JTextField txtPhone,
            JPasswordField txtPassword,
            JComboBox<Choice> roleBox,
            JComboBox<Choice> departmentBox,
            boolean includePassword,
            JLabel formError
    ) {
        JPanel form = new JPanel(
            new GridBagLayout()
        );

        form.setPreferredSize(
            new Dimension(
                420,
                formError != null && includePassword ? 535
                    : includePassword ? 510 : 455
            )
        );

        addFormRow(
            form,
            "First name *",
            txtFirstName,
            0
        );

        addFormRow(
            form,
            "Last name *",
            txtLastName,
            1
        );

        addFormRow(
            form,
            "Email *",
            txtEmail,
            2
        );

        addFormRow(
            form,
            "Phone number",
            txtPhone,
            3
        );

        addFormRow(
            form,
            "Role *",
            roleBox,
            4
        );

        addFormRow(
            form,
            "Department *",
            departmentBox,
            5
        );

        if (includePassword) {
            addFormRow(
                form,
                "Temporary password *",
                txtPassword,
                6
            );
        }

        if (formError != null) {
            addFormError(
                form,
                formError,
                includePassword ? 7 : 6
            );
        }

        return form;
    }

    private JLabel createFormErrorLabel() {
        JLabel error = new JLabel();
        error.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        error.setForeground(new Color(180, 35, 24));
        return error;
    }

    private void addFormError(
            JPanel panel,
            JLabel error,
            int row
    ) {
        GridBagConstraints constraints =
            new GridBagConstraints();

        constraints.gridx = 0;
        constraints.gridy = row * 2;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.weightx = 1.0;
        constraints.anchor = GridBagConstraints.WEST;
        constraints.insets = new Insets(0, 0, 8, 0);

        panel.add(error, constraints);
    }

    private void addFormRow(
            JPanel panel,
            String labelText,
            Component field,
            int row
    ) {
        JLabel label = new JLabel(labelText);

        label.setFont(BOLD);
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

        if (field instanceof JTextField) {
            ((JTextField) field).setPreferredSize(
                new Dimension(330, 34)
            );
        }

        if (field instanceof JComboBox) {
            field.setPreferredSize(
                new Dimension(330, 34)
            );
        }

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
            "/resolvo/assets/my_tickets.png",
            false
        );

        tickets.addActionListener(
            e -> go("ADMIN_TICKETS")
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
            "/resolvo/assets/users_selected.png",
            true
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

        JPanel profile = new JPanel(
            new GridBagLayout()
        );

        profile.setOpaque(false);

        footerName = new JLabel();
        footerName.setFont(BOLD);
        footerName.setForeground(Color.WHITE);

        footerRole = new JLabel();
        footerRole.setFont(BODY);

        footerRole.setForeground(
            new Color(172, 186, 202)
        );

        add(
            profile,
            footerName,
            0, 0, 1,
            1.0, 0.0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.WEST,
            new Insets(0, 0, 2, 0)
        );

        add(
            profile,
            footerRole,
            0, 1, 1,
            1.0, 0.0,
            GridBagConstraints.HORIZONTAL,
            GridBagConstraints.WEST,
            new Insets(0, 0, 0, 0)
        );

        add(
            footer,
            profile,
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
