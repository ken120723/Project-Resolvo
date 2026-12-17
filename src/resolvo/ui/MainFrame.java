/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package resolvo.ui;

/**
 *
 * @author Ken
 */
import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.UIManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import resolvo.database.UserSession;
import resolvo.database.clsConnections;

public class MainFrame extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(MainFrame.class.getName());
    
    private JMenu adminMenu;
    private JButton btnNotifications;
    private JButton btnReload;
    private JButton btnLogout;
    private final SignInPanel signInPanel;
    private String currentPage = "SIGN_IN";
    
    private final ChangeTemporaryPasswordPanel changeTemporaryPasswordPanel;
    
    private AdministratorTicketDetailsPanel
        administratorTicketDetailsPanel;
    /**
     * Creates new form MainFrame
     */
    public MainFrame() {
        initComponents();
        
        java.net.URL iconUrl = getClass().getResource(
            "/resolvo/assets/resolvo_icon_white.png"
        );

        if (iconUrl != null) {
            setIconImage(new javax.swing.ImageIcon(iconUrl).getImage());
        }
        
        setMinimumSize(new java.awt.Dimension(1024, 650));
        setSize(1280, 720);
        setLocationRelativeTo(null);

        pnlCards.setLayout(cards);
        pnlCards.add(new javax.swing.JPanel(), "REFRESH_HOLDER");
        
        changeTemporaryPasswordPanel =
            new ChangeTemporaryPasswordPanel();

        pnlCards.add(
            changeTemporaryPasswordPanel,
            "CHANGE_TEMPORARY_PASSWORD"
        );

        signInPanel = new SignInPanel();
        pnlCards.add(signInPanel, "SIGN_IN");
        pnlCards.add(new CreateAccountPanel(), "CREATE_ACCOUNT");
        pnlCards.add(new RequesterMyTicketsPanel(), "REQUESTER_TICKETS");
        pnlCards.add(new RequesterTicketDetailsPanel(), "REQUESTER_DETAIL_TICKET");
        pnlCards.add(new RequesterNewTicketPanel(), "REQUESTER_NEW_TICKET");
        pnlCards.add(new TechnicianMyTicketPanel(), "TECHNICIAN_TICKETS");
        pnlCards.add(new TechnicianUpdateTicketPanel(), "TECHNICIAN_UPDATE");
        pnlCards.add(new TechnicianHistoryPanel(), "TECHNICIAN_HISTORY");
        pnlCards.add(new AdministratorDashboardPanel(), "ADMIN_DASHBOARD");
        
        administratorAssignPanel = new AdministratorAssignTicketPanel();
        pnlCards.add(administratorAssignPanel, "ADMIN_ASSIGN");
        
        pnlCards.add(
            new AdministratorTicketOverviewPanel(),
            "ADMIN_TICKETS"
        );

        administratorTicketDetailsPanel =
            new AdministratorTicketDetailsPanel();

        pnlCards.add(
            administratorTicketDetailsPanel,
            "ADMIN_TICKET_DETAILS"
        );
        
        pnlCards.add(new AdministratorLocationManagerPanel(),"ADMIN_LOCATIONS");
        pnlCards.add(new AdministratorUsersPanel(), "ADMIN_USERS");
        pnlCards.add(new NotificationPanel(), "NOTIFICATIONS");

        adminMenu = new JMenu("Admin");

        JMenuItem manageLocations =
            new JMenuItem("Location manager");

        manageLocations.addActionListener(
            e -> showPage("ADMIN_LOCATIONS")
        );

        adminMenu.add(manageLocations);

        btnNotifications = new JButton();

        btnNotifications.setFont(
            new java.awt.Font(
                "Segoe UI",
                java.awt.Font.BOLD,
                13
            )
        );

        btnNotifications.setFocusPainted(false);
        btnNotifications.setBorderPainted(false);

        btnNotifications.setContentAreaFilled(false);

        btnNotifications.setCursor(
            new java.awt.Cursor(
                java.awt.Cursor.HAND_CURSOR
            )
        );

        btnNotifications.addActionListener(
            e -> showPage("NOTIFICATIONS")
        );

        btnReload = new JButton("Reload");
        btnReload.setIcon(new javax.swing.ImageIcon(
            getClass().getResource("/resolvo/assets/refresh.png")
        ));
        btnReload.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 13));
        btnReload.setFocusPainted(false);
        btnReload.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnReload.setToolTipText("Reload the current page with the latest data");
        btnReload.addActionListener(e -> reloadCurrentPage());

        btnLogout = new JButton("Log out");
        btnLogout.setIcon(new javax.swing.ImageIcon(
            getClass().getResource("/resolvo/assets/logout.png")
        )); 
        btnLogout.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 13));
        btnLogout.setFocusPainted(false);
        btnLogout.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnLogout.addActionListener(e -> logOut());

        JMenuBar menuBar = new JMenuBar();

        menuBar.add(btnNotifications);
        menuBar.add(btnReload);
        menuBar.add(btnLogout);
        menuBar.add(adminMenu);

        setJMenuBar(menuBar);

        refreshTopNavigation();

        showPage("SIGN_IN");
    }
    
    private final java.awt.CardLayout cards = new java.awt.CardLayout();
    
    private AdministratorAssignTicketPanel
        administratorAssignPanel;
    
    public void showPage(String pageName) {
        if (UserSession.mustChangePassword()
                && !"CHANGE_TEMPORARY_PASSWORD".equals(pageName)) {

            refreshTopNavigation();
            currentPage = "CHANGE_TEMPORARY_PASSWORD";
            cards.show(pnlCards, "CHANGE_TEMPORARY_PASSWORD");
            return;
        }
        
        String role = UserSession.getRoleName();

        boolean isAdministrator =
            "Administrator".equalsIgnoreCase(role);

        if (pageName.startsWith("ADMIN_")
                && !isAdministrator) {
            return;
        }

        refreshTopNavigation();

        currentPage = pageName;
        cards.show(pnlCards, pageName);
    }

    /**
     * Re-shows the active card so its componentShown handler reloads the
     * latest data from the shared database without requiring navigation.
     */
    private void reloadCurrentPage() {
        if (UserSession.getAccountId() == -1
                || currentPage == null
                || "SIGN_IN".equals(currentPage)
                || "CREATE_ACCOUNT".equals(currentPage)) {
            return;
        }

        cards.show(pnlCards, "REFRESH_HOLDER");
        cards.show(pnlCards, currentPage);
        refreshTopNavigation();
    }
    
public void openHomePage() {
    String role = UserSession.getRoleName();

    if ("Requester".equalsIgnoreCase(role)) {
        showPage("REQUESTER_TICKETS");
    } else if ("Technician".equalsIgnoreCase(role)) {
        showPage("TECHNICIAN_TICKETS");
    } else if ("Administrator".equalsIgnoreCase(role)) {
        showPage("ADMIN_DASHBOARD");
    }
}
    
    public void openAssignmentForTicket(int ticketId) {
        if (administratorAssignPanel == null) {
            return;
        }

        administratorAssignPanel.selectTicket(ticketId);

        showPage("ADMIN_ASSIGN");
    }
    
public void openTicketDetails(int ticketId) {
    if (administratorTicketDetailsPanel == null) {
        return;
    }

    administratorTicketDetailsPanel.setTicketId(ticketId);

    showPage("ADMIN_TICKET_DETAILS");
}
    
    public void refreshTopNavigation() {
    if (adminMenu == null
            || btnNotifications == null) {
        return;
    }

    boolean isSignedIn =
        UserSession.getAccountId() != -1;

    boolean isAdministrator =
        "Administrator".equalsIgnoreCase(
            UserSession.getRoleName()
        );

    adminMenu.setVisible(isAdministrator);

    btnNotifications.setVisible(isSignedIn);
    btnReload.setVisible(isSignedIn);
    btnLogout.setVisible(isSignedIn);

    if (!isSignedIn) {
        return;
    }

    int unreadCount = getUnreadNotificationCount();
    
    btnNotifications.setText(
        unreadCount == 0
            ? "Notifications"
            : "Notifications ("
              + unreadCount
              + ")"
    );
    
    btnNotifications.setIcon(
        unreadCount == 0
            ? new javax.swing.ImageIcon(
                getClass().getResource(
                    "/resolvo/assets/notifications.png"
                )
            )
            : new javax.swing.ImageIcon(
                getClass().getResource(
                    "/resolvo/assets/notifications_active.png"
                )
            )
    );

    btnNotifications.setForeground(
        unreadCount > 0
            ? new java.awt.Color(13, 123, 125)
            : new java.awt.Color(100, 116, 139)
    );
}

private void logOut() {
    UserSession.clear();
    signInPanel.resetForm();
    changeTemporaryPasswordPanel.resetForm();
    refreshTopNavigation();
    currentPage = "SIGN_IN";
    cards.show(pnlCards, "SIGN_IN");
}

private int getUnreadNotificationCount() {
    String sql = """
        SELECT COUNT(*) AS unread_count
        FROM notification
        WHERE account_id = ?
          AND is_read = 0
        """;

    try (
        Connection connection =
            new clsConnections().setConnection();

        PreparedStatement statement =
            connection.prepareStatement(sql)
    ) {
        statement.setInt(
            1,
            UserSession.getAccountId()
        );

        try (ResultSet result =
                statement.executeQuery()) {

            if (result.next()) {
                return result.getInt(
                    "unread_count"
                );
            }
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }

    return 0;
}
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlCards = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Resolvo");
        setMinimumSize(new java.awt.Dimension(1024, 650));
        setPreferredSize(new java.awt.Dimension(1280, 720));

        pnlCards.setPreferredSize(new java.awt.Dimension(1440, 810));

        javax.swing.GroupLayout pnlCardsLayout = new javax.swing.GroupLayout(pnlCards);
        pnlCards.setLayout(pnlCardsLayout);
        pnlCardsLayout.setHorizontalGroup(
            pnlCardsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1200, Short.MAX_VALUE)
        );
        pnlCardsLayout.setVerticalGroup(
            pnlCardsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 675, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlCards, javax.swing.GroupLayout.DEFAULT_SIZE, 1200, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlCards, javax.swing.GroupLayout.DEFAULT_SIZE, 675, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        FlatLightLaf.setup();

        UIManager.put("Component.arc", 16);
        UIManager.put("Button.arc", 16);
        UIManager.put("TextComponent.arc", 14);
        UIManager.put("Component.focusWidth", 1);

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new MainFrame().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel pnlCards;
    // End of variables declaration//GEN-END:variables
}
