/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package resolvo.ui;

/**
 *
 * @author Ken
 */
import java.awt.Image;
import javax.swing.ImageIcon;
import resolvo.database.clsConnections;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import resolvo.database.NotificationService;
import resolvo.database.UserSession;

public class SignInPanel extends javax.swing.JPanel {

    /**
     * Creates new form SignInPanel
     */
    public SignInPanel() {
        initComponents();
        loadLogo();
    }

    /** Resets the sign-in form when the current user logs out. */
    public void resetForm() {
        txtEmail.setText("you@foundationu.com");
        txtPassword.setText("");
        txtEmail.setBackground(java.awt.Color.WHITE);
        txtPassword.setBackground(java.awt.Color.WHITE);
        lblLoginError.setText("");
        lblLoginError.setForeground(new java.awt.Color(180, 35, 24));
        tglShowPassword.setSelected(false);
        txtPassword.setEchoChar('•');
        tglShowPassword.setToolTipText("Show password");
    }

    private void requestPasswordReset() {
        String email = txtEmail.getText().trim();

        txtEmail.setBackground(java.awt.Color.WHITE);
        lblLoginError.setText("");

        if (email.isEmpty()
                || email.equalsIgnoreCase("you@foundationu.com")) {
            txtEmail.setBackground(new java.awt.Color(255, 235, 235));
            lblLoginError.setText(
                "Enter your Foundation University email first."
            );
            txtEmail.requestFocusInWindow();
            txtEmail.selectAll();
            return;
        }

        String sql = """
            SELECT
                a.first_name,
                a.last_name,
                r.role_name
            FROM account a
            JOIN role r
                ON r.role_id = a.role_id
            WHERE a.email = ?
              AND a.is_active = 1
            """;

        try (
            Connection connection =
                new clsConnections().setConnection();
            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {
            statement.setString(1, email);

            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    showPasswordResetRequestResult();
                    return;
                }

                String roleName = result.getString("role_name");

                if (!"Requester".equalsIgnoreCase(roleName)
                        && !"Technician".equalsIgnoreCase(roleName)) {
                    showPasswordResetRequestResult();
                    return;
                }

                String message =
                    "Password reset request: "
                    + result.getString("first_name")
                    + " "
                    + result.getString("last_name")
                    + " ("
                    + email
                    + ") needs a temporary password.";

                NotificationService.notifyRole(
                    "Administrator",
                    -1,
                    message
                );
            }

            showPasswordResetRequestResult();

        } catch (SQLException e) {
            lblLoginError.setForeground(
                new java.awt.Color(180, 35, 24)
            );
            lblLoginError.setText(
                "Could not send the password-reset request."
            );
        }
    }

    private void showPasswordResetRequestResult() {
        lblLoginError.setForeground(
            new java.awt.Color(20, 124, 128)
        );
        lblLoginError.setText(
            "If eligible, your request was sent to an administrator."
        );
    }
    
    public void loadLogo(){
        java.net.URL logoUrl = getClass().getResource(
            "/resolvo/assets/resolvo_icon_white.png"
        );
        
        if (logoUrl == null) {
            return;
        }
        
        javax.swing.ImageIcon original = new javax.swing.ImageIcon(logoUrl);
        
        int maxWidth = 56;
        int maxHeight = 56;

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

        splitSignIn = new javax.swing.JSplitPane();
        pnlBranding = new javax.swing.JPanel();
        lblImage = new javax.swing.JLabel();
        lblBrandName = new javax.swing.JLabel();
        lblHook = new javax.swing.JLabel();
        jTextArea2 = new javax.swing.JTextArea();
        jLabel1 = new javax.swing.JLabel();
        pnlForm = new javax.swing.JPanel();
        pnlSignIn = new javax.swing.JPanel();
        lblSignIn = new javax.swing.JLabel();
        lblSubtitle = new javax.swing.JLabel();
        lblEmail = new javax.swing.JLabel();
        txtEmail = new javax.swing.JTextField();
        lblPassword = new javax.swing.JLabel();
        btnSignIn = new javax.swing.JButton();
        txtPassword = new javax.swing.JPasswordField();
        tglShowPassword = new javax.swing.JToggleButton();
        lblForgotPassword = new javax.swing.JLabel();
        lblLoginError = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        lblBtnChangeAccount = new javax.swing.JLabel();

        setMinimumSize(new java.awt.Dimension(1280, 720));
        setPreferredSize(new java.awt.Dimension(1280, 720));

        splitSignIn.setDividerLocation(640);
        splitSignIn.setDividerSize(0);

        pnlBranding.setBackground(new java.awt.Color(16, 36, 59));

        lblImage.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblImage.setMinimumSize(new java.awt.Dimension(40, 40));
        lblImage.setPreferredSize(new java.awt.Dimension(56, 56));

        lblBrandName.setFont(new java.awt.Font("Inter Medium", 0, 36)); // NOI18N
        lblBrandName.setForeground(java.awt.Color.white);
        lblBrandName.setText("Resolvo");

        lblHook.setFont(new java.awt.Font("Inter Medium", 0, 50)); // NOI18N
        lblHook.setForeground(java.awt.Color.white);
        lblHook.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblHook.setText("<html>Every problem,<br>tracked until it is<br>fixed.</html>");
        lblHook.setVerticalAlignment(javax.swing.SwingConstants.TOP);

        jTextArea2.setEditable(false);
        jTextArea2.setBackground(new java.awt.Color(16, 36, 59));
        jTextArea2.setColumns(20);
        jTextArea2.setFont(new java.awt.Font("Segoe UI", 0, 17)); // NOI18N
        jTextArea2.setForeground(new java.awt.Color(176, 189, 206));
        jTextArea2.setLineWrap(true);
        jTextArea2.setRows(5);
        jTextArea2.setText("One place for students and employees to report technical problems, and for IT technicians to resolve them.");
        jTextArea2.setWrapStyleWord(true);
        jTextArea2.setBorder(null);
        jTextArea2.setOpaque(false);

        jLabel1.setFont(new java.awt.Font("Inter Medium", 0, 13)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(126, 144, 166));
        jLabel1.setText("Campus IT Support");

        javax.swing.GroupLayout pnlBrandingLayout = new javax.swing.GroupLayout(pnlBranding);
        pnlBranding.setLayout(pnlBrandingLayout);
        pnlBrandingLayout.setHorizontalGroup(
            pnlBrandingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBrandingLayout.createSequentialGroup()
                .addGap(34, 34, 34)
                .addGroup(pnlBrandingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlBrandingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addComponent(lblHook, javax.swing.GroupLayout.PREFERRED_SIZE, 497, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jTextArea2, javax.swing.GroupLayout.PREFERRED_SIZE, 495, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlBrandingLayout.createSequentialGroup()
                        .addComponent(lblImage, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(lblBrandName))
                    .addComponent(jLabel1))
                .addContainerGap(109, Short.MAX_VALUE))
        );
        pnlBrandingLayout.setVerticalGroup(
            pnlBrandingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBrandingLayout.createSequentialGroup()
                .addGap(36, 36, 36)
                .addGroup(pnlBrandingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlBrandingLayout.createSequentialGroup()
                        .addGap(11, 11, 11)
                        .addComponent(lblBrandName, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(lblImage, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(138, 138, 138)
                .addComponent(lblHook, javax.swing.GroupLayout.PREFERRED_SIZE, 188, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(26, 26, 26)
                .addComponent(jTextArea2, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 167, Short.MAX_VALUE)
                .addComponent(jLabel1)
                .addGap(38, 38, 38))
        );

        splitSignIn.setLeftComponent(pnlBranding);

        pnlForm.setBackground(new java.awt.Color(245, 246, 248));
        pnlForm.setForeground(new java.awt.Color(18, 36, 59));
        pnlForm.setLayout(new java.awt.GridBagLayout());

        pnlSignIn.setBackground(new java.awt.Color(245, 246, 248));
        pnlSignIn.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        // Leave room for the reset status message and the account-creation link.
        // The original height only accommodated the sign-in fields, so adding the
        // "Forgot password?" row caused the bottom link to be clipped.
        pnlSignIn.setMinimumSize(new java.awt.Dimension(320, 430));
        pnlSignIn.setPreferredSize(new java.awt.Dimension(400, 440));
        pnlSignIn.setLayout(new java.awt.GridBagLayout());

        lblSignIn.setFont(new java.awt.Font("Inter Medium", 0, 36)); // NOI18N
        lblSignIn.setForeground(new java.awt.Color(18, 36, 59));
        lblSignIn.setText("Sign In");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        pnlSignIn.add(lblSignIn, gridBagConstraints);

        lblSubtitle.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        lblSubtitle.setForeground(new java.awt.Color(100, 116, 139));
        lblSubtitle.setText("Use your Foundation Email account.");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 20, 0);
        pnlSignIn.add(lblSubtitle, gridBagConstraints);

        lblEmail.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblEmail.setForeground(new java.awt.Color(32, 48, 71));
        lblEmail.setText("Email");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        pnlSignIn.add(lblEmail, gridBagConstraints);

        txtEmail.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtEmail.setText("you@foundationu.com");
        txtEmail.setActionCommand("<Not Set>");
        txtEmail.setCursor(new java.awt.Cursor(java.awt.Cursor.TEXT_CURSOR));
        txtEmail.setPreferredSize(new java.awt.Dimension(400, 48));
        txtEmail.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                txtEmailFocusGained(evt);
            }
        });
        txtEmail.addActionListener(this::txtEmailActionPerformed);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.ipadx = 336;
        gridBagConstraints.ipady = 22;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 16, 0);
        pnlSignIn.add(txtEmail, gridBagConstraints);

        lblPassword.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblPassword.setForeground(new java.awt.Color(32, 48, 71));
        lblPassword.setText("Password");
        lblPassword.setPreferredSize(new java.awt.Dimension(56, 18));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.ipadx = 22;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        pnlSignIn.add(lblPassword, gridBagConstraints);

        btnSignIn.setBackground(new java.awt.Color(17, 124, 128));
        btnSignIn.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        btnSignIn.setForeground(java.awt.Color.white);
        btnSignIn.setText("Sign in");
        btnSignIn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnSignIn.setPreferredSize(new java.awt.Dimension(400, 48));
        btnSignIn.addActionListener(this::btnSignInActionPerformed);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.ipadx = 318;
        gridBagConstraints.ipady = 19;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(8, 0, 16, 0);
        pnlSignIn.add(btnSignIn, gridBagConstraints);

        txtPassword.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtPassword.setPreferredSize(new java.awt.Dimension(358, 48));
        txtPassword.addActionListener(this::txtPasswordActionPerformed);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.ipadx = 294;
        gridBagConstraints.ipady = 22;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 16, 0);
        pnlSignIn.add(txtPassword, gridBagConstraints);

        tglShowPassword.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resolvo/assets/visibility_off.png"))); // NOI18N
        tglShowPassword.setToolTipText("Show Password");
        tglShowPassword.setBorderPainted(false);
        tglShowPassword.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        tglShowPassword.setFocusPainted(false);
        tglShowPassword.setPreferredSize(new java.awt.Dimension(50, 48));
        tglShowPassword.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/resolvo/assets/visibility.png"))); // NOI18N
        tglShowPassword.addActionListener(this::tglShowPasswordActionPerformed);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.ipadx = 20;
        gridBagConstraints.ipady = 17;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 3, 16, 0);
        pnlSignIn.add(tglShowPassword, gridBagConstraints);

        lblLoginError.setForeground(new java.awt.Color(180, 35, 24));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 8;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(6, 0, 6, 0);
        pnlSignIn.add(lblLoginError, gridBagConstraints);

        lblForgotPassword.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblForgotPassword.setForeground(new java.awt.Color(17, 124, 128));
        lblForgotPassword.setText("Forgot password?");
        lblForgotPassword.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        lblForgotPassword.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lblForgotPasswordMouseClicked(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 7;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHEAST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 0);
        pnlSignIn.add(lblForgotPassword, gridBagConstraints);

        jPanel1.setBackground(new java.awt.Color(245, 246, 248));
        jPanel1.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        jPanel1.setPreferredSize(new java.awt.Dimension(400, 20));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(100, 116, 139));
        jLabel2.setText("Don't have an account?");
        jLabel2.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));

        lblBtnChangeAccount.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblBtnChangeAccount.setForeground(new java.awt.Color(17, 124, 128));
        lblBtnChangeAccount.setText("Create Account");
        lblBtnChangeAccount.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        lblBtnChangeAccount.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lblBtnChangeAccountMouseClicked(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblBtnChangeAccount)
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                .addComponent(jLabel2)
                .addComponent(lblBtnChangeAccount))
        );

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 9;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        pnlSignIn.add(jPanel1, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.ipadx = 100;
        gridBagConstraints.ipady = 8;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlForm.add(pnlSignIn, gridBagConstraints);

        splitSignIn.setRightComponent(pnlForm);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(splitSignIn, javax.swing.GroupLayout.DEFAULT_SIZE, 1280, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(splitSignIn)
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnSignInActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSignInActionPerformed
        String email = txtEmail.getText().trim();
        String password = new String(txtPassword.getPassword());

        // Clear old errors.
        txtEmail.setBackground(java.awt.Color.WHITE);
        txtPassword.setBackground(java.awt.Color.WHITE);
        lblLoginError.setText("");

        // Check that an email was entered.
        if (email.isEmpty() || email.equalsIgnoreCase("you@foundationu.com")) {
            txtEmail.setBackground(new java.awt.Color(255, 235, 235));
            lblLoginError.setText("Enter your Foundation University email.");

            txtEmail.requestFocusInWindow();
            txtEmail.selectAll();
            return;
        }

        String sql = """
            SELECT
                a.account_id,
                a.first_name,
                a.last_name,
                a.must_change_password,
                r.role_name
            FROM account a
            JOIN `role` r ON r.role_id = a.role_id
            WHERE a.email = ?
              AND a.password_hash = MD5(?)
              AND a.is_active = 1
            """;
        
        String roleName = null;
        int accountId = 0;
        
        boolean mustChangePassword = false;
        
        try (
            Connection conn = new clsConnections().setConnection();
            PreparedStatement statement = conn.prepareStatement(sql)
        ) {
            statement.setString(1, email);
            statement.setString(2, password);

            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    txtPassword.setBackground(new java.awt.Color(255, 235, 235));
                    lblLoginError.setText("Incorrect email or password.");
                    return;
                }
                
                roleName = result.getString("role_name");
                accountId = result.getInt("account_id");
                mustChangePassword = result.getBoolean("must_change_password");
                UserSession.signIn(
                    accountId,
                    result.getString("first_name"),
                    result.getString("last_name"),
                    result.getString("role_name"),
                    mustChangePassword
                );
            }

        } catch (SQLException e) {
            lblLoginError.setText("Could not connect to the database.");
            e.printStackTrace();
            return;
        }
        // Successful sign-in.
        lblLoginError.setForeground(new java.awt.Color(20, 124, 128));
        lblLoginError.setText("Sign in successful.");
        

        String pageName;
        
        if (mustChangePassword) {
            java.awt.Window window =
                javax.swing.SwingUtilities.getWindowAncestor(this);

            if (window instanceof MainFrame) {
                ((MainFrame) window).showPage(
                    "CHANGE_TEMPORARY_PASSWORD"
                );
            }

            return;
        }

        switch (roleName.toLowerCase()) {
            case "requester":
                pageName = "REQUESTER_TICKETS";
                break;

            case "technician":
                pageName = "TECHNICIAN_TICKETS";
                break;

            case "administrator":
                pageName = "ADMIN_DASHBOARD";
                break;

            default:
                lblLoginError.setText("Your account has an unknown role.");
                return;
        }

        java.awt.Window window = javax.swing.SwingUtilities.getWindowAncestor(this);

        if (window instanceof MainFrame) {
            ((MainFrame) window).showPage(pageName);
        }
    }//GEN-LAST:event_btnSignInActionPerformed

    private void txtEmailActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtEmailActionPerformed
        txtPassword.requestFocusInWindow();
        txtPassword.selectAll();
    }//GEN-LAST:event_txtEmailActionPerformed

    private void txtEmailFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtEmailFocusGained
        txtEmail.selectAll();
    }//GEN-LAST:event_txtEmailFocusGained

    private void txtPasswordActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtPasswordActionPerformed
        btnSignIn.doClick();
    }//GEN-LAST:event_txtPasswordActionPerformed

    private void tglShowPasswordActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tglShowPasswordActionPerformed
        boolean showPassword = tglShowPassword.isSelected();

        if (showPassword) {
            txtPassword.setEchoChar((char) 0);
            tglShowPassword.setToolTipText("Hide password");
        } else {
            txtPassword.setEchoChar('•');
            tglShowPassword.setToolTipText("Show password");
        }
    }//GEN-LAST:event_tglShowPasswordActionPerformed

    private void lblForgotPasswordMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lblForgotPasswordMouseClicked
        requestPasswordReset();
    }//GEN-LAST:event_lblForgotPasswordMouseClicked

    private void lblBtnChangeAccountMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lblBtnChangeAccountMouseClicked
        java.awt.Window window = javax.swing.SwingUtilities.getWindowAncestor(this);

        if (window instanceof MainFrame) {
        ((MainFrame) window).showPage("CREATE_ACCOUNT");
    }
    }//GEN-LAST:event_lblBtnChangeAccountMouseClicked


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnSignIn;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JTextArea jTextArea2;
    private javax.swing.JLabel lblBrandName;
    private javax.swing.JLabel lblBtnChangeAccount;
    private javax.swing.JLabel lblEmail;
    private javax.swing.JLabel lblForgotPassword;
    private javax.swing.JLabel lblHook;
    private javax.swing.JLabel lblImage;
    private javax.swing.JLabel lblLoginError;
    private javax.swing.JLabel lblPassword;
    private javax.swing.JLabel lblSignIn;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JPanel pnlBranding;
    private javax.swing.JPanel pnlForm;
    private javax.swing.JPanel pnlSignIn;
    private javax.swing.JSplitPane splitSignIn;
    private javax.swing.JToggleButton tglShowPassword;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JPasswordField txtPassword;
    // End of variables declaration//GEN-END:variables
}
