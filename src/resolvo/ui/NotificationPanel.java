package resolvo.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import resolvo.database.UserSession;
import resolvo.database.clsConnections;

public class NotificationPanel extends JPanel {

    private final JLabel lblCount =
        new JLabel("0 notifications");

    private final DefaultTableModel tableModel =
        new DefaultTableModel(
            new String[] {
                "ID",
                "Ticket",
                "Message",
                "Date",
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

    private final JTable tblNotifications =
        new JTable(tableModel);

    public NotificationPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(246, 248, 251));

        add(createPage(), BorderLayout.CENTER);

        addComponentListener(
            new java.awt.event.ComponentAdapter() {
                @Override
                public void componentShown(
                        java.awt.event.ComponentEvent event
                ) {
                    loadNotifications();
                }
            }
        );
    }
    
    private void refreshMainNotificationButton() {
    java.awt.Window window =
        javax.swing.SwingUtilities.getWindowAncestor(this);

    if (window instanceof MainFrame) {
        ((MainFrame) window).refreshTopNavigation();
    }
}

    private Connection openConnection() {
        return new clsConnections().setConnection();
    }

    private JScrollPane createPage() {
        JPanel page = new JPanel(
            new GridBagLayout()
        );

        page.setBackground(
            new Color(246, 248, 251)
        );

        page.setBorder(
            new EmptyBorder(42, 40, 48, 40)
        );

        JLabel title = new JLabel("Notifications");
        
        JButton btnBack = new JButton();
        
        loadIconButton("/resolvo/assets/arrow_back.png", btnBack, 40);
        
        btnBack.setCursor(
        Cursor.getPredefinedCursor(
            Cursor.HAND_CURSOR
            )
        );

btnBack.addActionListener(
    e -> goBackToHome()
);

        title.setFont(
            new Font("Segoe UI", Font.BOLD, 36)
        );

        title.setForeground(
            new Color(22, 40, 63)
        );

        JLabel subtitle = new JLabel(
            "Updates about your tickets and work."
        );

        subtitle.setFont(
            new Font("Segoe UI", Font.PLAIN, 17)
        );

        subtitle.setForeground(
            new Color(100, 116, 139)
        );

        GridBagConstraints constraints =
            new GridBagConstraints();

constraints.gridx = 0;
constraints.gridy = 0;
constraints.fill = GridBagConstraints.NONE;
constraints.anchor = GridBagConstraints.WEST;
constraints.insets = new Insets(0, 0, 12, 0);

page.add(btnBack, constraints);

constraints = new GridBagConstraints();

constraints.gridx = 0;
constraints.gridy = 1;

        constraints.fill =
            GridBagConstraints.HORIZONTAL;

        constraints.weightx = 1.0;

        constraints.insets =
            new Insets(0, 0, 5, 0);

        page.add(title, constraints);

        constraints = new GridBagConstraints();

        constraints.gridx = 0;
        constraints.gridy = 2;

        constraints.fill =
            GridBagConstraints.HORIZONTAL;

        constraints.weightx = 1.0;

        constraints.insets =
            new Insets(0, 0, 28, 0);

        page.add(subtitle, constraints);

        JPanel card = new JPanel(
            new BorderLayout()
        );

        card.setBackground(Color.WHITE);

        card.setBorder(
            BorderFactory.createLineBorder(
                new Color(226, 232, 240)
            )
        );

        JPanel header = new JPanel(
            new BorderLayout()
        );

        header.setBackground(Color.WHITE);

        header.setBorder(
            new EmptyBorder(20, 22, 16, 22)
        );

        JLabel heading = new JLabel(
            "Your updates"
        );

        heading.setFont(
            new Font("Segoe UI", Font.BOLD, 20)
        );

        heading.setForeground(
            new Color(22, 40, 63)
        );

        lblCount.setFont(
            new Font("Segoe UI", Font.PLAIN, 15)
        );

        lblCount.setForeground(
            new Color(100, 116, 139)
        );

        header.add(heading, BorderLayout.WEST);
        header.add(lblCount, BorderLayout.EAST);

        card.add(header, BorderLayout.NORTH);

        tblNotifications.setFont(
            new Font("Segoe UI", Font.PLAIN, 14)
        );

        tblNotifications.setRowHeight(46);

        tblNotifications.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        tblNotifications.setShowVerticalLines(false);

        tblNotifications.getTableHeader().setFont(
            new Font("Segoe UI", Font.BOLD, 13)
        );

        tblNotifications.getTableHeader().setForeground(
            new Color(100, 116, 139)
        );

        tblNotifications.getTableHeader().setBackground(
            new Color(248, 250, 252)
        );

        tblNotifications.getColumnModel()
            .getColumn(0)
            .setPreferredWidth(45);

        tblNotifications.getColumnModel()
            .getColumn(1)
            .setPreferredWidth(70);

        tblNotifications.getColumnModel()
            .getColumn(2)
            .setPreferredWidth(620);

        tblNotifications.getColumnModel()
            .getColumn(3)
            .setPreferredWidth(170);

        tblNotifications.getColumnModel()
            .getColumn(4)
            .setPreferredWidth(90);

        JScrollPane tableScroll =
            new JScrollPane(tblNotifications);

        tableScroll.setBorder(
            BorderFactory.createMatteBorder(
                1,
                0,
                0,
                0,
                new Color(226, 232, 240)
            )
        );

        card.add(tableScroll, BorderLayout.CENTER);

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

        JButton btnMarkRead = new JButton(
            "Mark selected as read"
        );

        btnMarkRead.addActionListener(
            e -> markSelectedAsRead()
        );

        JButton btnMarkAllRead = new JButton(
            "Mark all as read"
        );

        btnMarkAllRead.setForeground(Color.WHITE);

        btnMarkAllRead.setBackground(
            new Color(13, 123, 125)
        );

        btnMarkAllRead.setBorderPainted(false);

        btnMarkAllRead.addActionListener(
            e -> markAllAsRead()
        );

        actions.add(btnMarkRead);
        actions.add(btnMarkAllRead);

        card.add(actions, BorderLayout.SOUTH);

        constraints = new GridBagConstraints();

        constraints.gridx = 0;
        constraints.gridy = 3;

        constraints.fill =
            GridBagConstraints.BOTH;

        constraints.weightx = 1.0;
        constraints.weighty = 1.0;

        page.add(card, constraints);

        JScrollPane scroll = new JScrollPane(page);

        scroll.setBorder(null);

        scroll.getViewport().setBackground(
            new Color(246, 248, 251)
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
    
    private void goBackToHome() {
    java.awt.Window window =
        javax.swing.SwingUtilities.getWindowAncestor(this);

    if (!(window instanceof MainFrame)) {
        return;
    }

    String role = UserSession.getRoleName();

    if ("Administrator".equalsIgnoreCase(role)) {
        ((MainFrame) window).showPage("ADMIN_DASHBOARD");

    } else if ("Technician".equalsIgnoreCase(role)) {
        ((MainFrame) window).showPage("TECHNICIAN_TICKETS");

    } else {
        ((MainFrame) window).showPage("REQUESTER_TICKETS");
    }
}

    private void loadNotifications() {
        int accountId = UserSession.getAccountId();

        if (accountId == -1) {
            return;
        }

        tableModel.setRowCount(0);

        String sql = """
            SELECT
                notification_id,
                ticket_id,
                message,
                created_at,
                is_read
            FROM notification
            WHERE account_id = ?
            ORDER BY
                is_read ASC,
                created_at DESC
            """;

        try (
            Connection connection = openConnection();
            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {
            statement.setInt(1, accountId);

            try (ResultSet result =
                    statement.executeQuery()) {

                while (result.next()) {
                    tableModel.addRow(
                        new Object[] {
                            result.getInt(
                                "notification_id"
                            ),
                            result.getObject("ticket_id")
                                == null
                                    ? "-"
                                    : "#" + result.getInt(
                                        "ticket_id"
                                    ),
                            result.getString("message"),
                            formatDate(
                                result.getTimestamp(
                                    "created_at"
                                )
                            ),
                            result.getBoolean("is_read")
                                ? "Read"
                                : "Unread"
                        }
                    );
                }
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Could not load notifications: "
                + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }

        int count = tableModel.getRowCount();

        lblCount.setText(
            count + " notification"
            + (count == 1 ? "" : "s")
        );
    }

    private void markSelectedAsRead() {
        int row = tblNotifications.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Select a notification first."
            );

            return;
        }

        int notificationId = (Integer)
            tableModel.getValueAt(row, 0);

        updateReadStatus(notificationId);
    }

    private void markAllAsRead() {
        int accountId = UserSession.getAccountId();

        String sql = """
            UPDATE notification
            SET is_read = 1
            WHERE account_id = ?
            """;

        try (
            Connection connection = openConnection();
            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {
            statement.setInt(1, accountId);

            statement.executeUpdate();

            loadNotifications();
            refreshMainNotificationButton();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Could not update notifications: "
                + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void updateReadStatus(
            int notificationId
    ) {
        String sql = """
            UPDATE notification
            SET is_read = 1
            WHERE notification_id = ?
              AND account_id = ?
            """;

        try (
            Connection connection = openConnection();
            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {
            statement.setInt(1, notificationId);

            statement.setInt(
                2,
                UserSession.getAccountId()
            );

            statement.executeUpdate();

            loadNotifications();
            refreshMainNotificationButton();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Could not update notification: "
                + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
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
}