package resolvo.ui;

import java.awt.Color;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import resolvo.database.UserSession;
import resolvo.database.clsConnections;
import javax.swing.*;

public class ChangeTemporaryPasswordPanel extends JPanel {

    private final JPasswordField txtNewPassword =
        new JPasswordField(22);

    private final JPasswordField txtConfirmPassword =
        new JPasswordField(22);

    private final JLabel lblError = new JLabel(" ");

    public ChangeTemporaryPasswordPanel() {
        setBackground(new Color(245, 246, 248));
        setLayout(new GridBagLayout());

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(
            javax.swing.BorderFactory.createEmptyBorder(
                32, 36, 32, 36
            )
        );

        JLabel title = new JLabel("Change your password");
        title.setFont(
            new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 26)
        );
        title.setForeground(new Color(18, 36, 59));

        JLabel subtitle = new JLabel(
            "<html>Your administrator gave you a temporary password. "
            + "Create a new password before continuing.</html>"
        );
        subtitle.setForeground(new Color(100, 116, 139));

        JLabel lblNewPassword = new JLabel("New password");
        JLabel lblConfirmPassword = new JLabel("Confirm new password");

        JButton btnSave = new JButton("Save new password");
        btnSave.setBackground(new Color(17, 124, 128));
        btnSave.setForeground(Color.WHITE);
        btnSave.setFocusPainted(false);
        btnSave.addActionListener(event -> savePassword());

        txtNewPassword.addActionListener(event ->
            txtConfirmPassword.requestFocusInWindow()
        );

        txtConfirmPassword.addActionListener(event ->
            savePassword()
        );

        lblError.setForeground(new Color(180, 35, 24));

        addToCard(card, title, 0);
        addToCard(card, subtitle, 1);
        addToCard(card, lblNewPassword, 2);
        addToCard(card, txtNewPassword, 3);
        addToCard(card, lblConfirmPassword, 4);
        addToCard(card, txtConfirmPassword, 5);
        addToCard(card, btnSave, 6);
        addToCard(card, lblError, 7);

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.anchor = GridBagConstraints.CENTER;
        add(card, constraints);
    }

    private void addToCard(
            JPanel card,
            java.awt.Component component,
            int row
    ) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = row;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.weightx = 1.0;
        constraints.insets = new Insets(
            row == 0 ? 0 : 10,
            0,
            0,
            0
        );

        card.add(component, constraints);
    }

    public void resetForm() {
        txtNewPassword.setText("");
        txtConfirmPassword.setText("");
        lblError.setForeground(new Color(180, 35, 24));
        lblError.setText(" ");
    }

    private void savePassword() {
        String newPassword =
            new String(txtNewPassword.getPassword());

        String confirmPassword =
            new String(txtConfirmPassword.getPassword());

        if (newPassword.length() < 8) {
            lblError.setText(
                "Your password must contain at least 8 characters."
            );
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            lblError.setText("Passwords do not match.");
            return;
        }

        String sql = """
            UPDATE account
            SET password_hash = MD5(?),
                must_change_password = 0
            WHERE account_id = ?
            """;

        try (
            Connection connection =
                new clsConnections().setConnection();

            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {
            statement.setString(1, newPassword);
            statement.setInt(2, UserSession.getAccountId());

            statement.executeUpdate();

        } catch (SQLException exception) {
            lblError.setText(
                "Could not update your password. Please try again."
            );
            exception.printStackTrace();
            return;
        }

        UserSession.markPasswordChanged();
        resetForm();

        java.awt.Window window =
            javax.swing.SwingUtilities.getWindowAncestor(this);

        if (window instanceof MainFrame) {
            ((MainFrame) window).openHomePage();
        }
    }
}
