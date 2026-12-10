/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package resolvo.ui.components;

import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.border.Border;

/**
 *
 * @author Ken
 */
public class TechnicianProblemOverviewRowPanel extends javax.swing.JPanel {

    private int ticketProblemId = -1;
    private String savedStatus;
    private String resolutionNote = "";
    private JComboBox<String> cmbStatus;
    private JButton btnSaveStatus;
    private JPanel pnlStatusUpdate;
    private boolean adjustingStatus;

    /**
     * Creates new form TechnicianProblemOverviewRowPanel
     */
    public TechnicianProblemOverviewRowPanel() {
        initComponents();
        
        loadIconButton("/resolvo/assets/in_progress.png", btnStatus, 10);
    }
    
    public void setProblemData(String problemName,String category,String technician,String status,String details){
        lblProblemName.setText(problemName);
        lblProblemMeta.setText(category + " - " + technician);
        setStatus(status);
        lblProblemNote.setText(details);
    }
    
    public void setStatus(String status) {
        btnStatus.setText(status);

        switch (status) {
            case "Open":
                btnStatus.setBackground(new java.awt.Color(255, 243, 224));
                btnStatus.setForeground(new java.awt.Color(166, 102, 0));
                btnStatus.setText("Open");
                loadIconButton("/resolvo/assets/open.png", btnStatus,10);
                break;
            case "In progress":
                btnStatus.setBackground(new java.awt.Color(229, 238, 255));
                btnStatus.setForeground(new java.awt.Color(49, 93, 178));
                btnStatus.setText("In progress");
                loadIconButton("/resolvo/assets/in_progress.png", btnStatus,10);
                break;
            case "Resolved":
                btnStatus.setBackground(new java.awt.Color(225, 245, 230));
                btnStatus.setForeground(new java.awt.Color(42, 132, 71));
                btnStatus.setText("Resolved");
                loadIconButton("/resolvo/assets/resolved.png", btnStatus,10);
                break;
            case "Closed":
                btnStatus.setBackground(new java.awt.Color(237, 240, 244));
                btnStatus.setForeground(new java.awt.Color(91, 105, 125));
                btnStatus.setText("Closed");
                loadIconButton("/resolvo/assets/closed.png", btnStatus,10);
                break;

            default:
                btnStatus.setBackground(new java.awt.Color(237, 240, 244));
                btnStatus.setForeground(new java.awt.Color(91, 105, 125));
                btnStatus.setText(status);
        }
    }
    
    public void isProblemAssigned(boolean problemAssigned){
        if(problemAssigned){
            Border lineBorder = BorderFactory.createLineBorder(new Color(17,124,128), 2);
            Border padding = BorderFactory.createEmptyBorder(18, 20, 18, 20);
            
            Border compound = BorderFactory.createCompoundBorder(lineBorder, padding);
            
            this.setBorder(compound);
            this.setBackground(new Color(195, 222, 223));
        } else{
            Border lineBorder = BorderFactory.createLineBorder(new Color(192,192,192,255), 2);
            Border padding = BorderFactory.createEmptyBorder(18, 20, 18, 20);
            
            Border compound = BorderFactory.createCompoundBorder(lineBorder, padding);
            
            this.setBorder(compound);
        }
    }

    /**
     * Replaces the read-only status badge with controls for the technician
     * currently assigned to this active problem.
     */
    public void enableStatusUpdate(
            int problemId,
            String status,
            ActionListener saveListener
    ) {
        ticketProblemId = problemId;
        savedStatus = normalizeStatus(status);
        btnStatus.setVisible(false);

        if (pnlStatusUpdate != null) {
            remove(pnlStatusUpdate);
        }

        pnlStatusUpdate = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pnlStatusUpdate.setOpaque(false);

        cmbStatus = new JComboBox<>(
                new String[]{"Open", "In Progress", "Resolved"}
        );
        cmbStatus.setSelectedItem(savedStatus);
        cmbStatus.setFont(new java.awt.Font("Segoe UI", 0, 14));

        cmbStatus.addActionListener(event -> promptForResolutionNote());

        btnSaveStatus = new JButton("Save");
        btnSaveStatus.setBackground(new Color(17, 124, 128));
        btnSaveStatus.setForeground(Color.WHITE);
        btnSaveStatus.setFont(new java.awt.Font("Segoe UI", 1, 14));
        btnSaveStatus.setBorderPainted(false);
        btnSaveStatus.setFocusPainted(false);
        btnSaveStatus.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnSaveStatus.addActionListener(saveListener);

        pnlStatusUpdate.add(cmbStatus);
        pnlStatusUpdate.add(btnSaveStatus);

        java.awt.GridBagConstraints constraints =
                new java.awt.GridBagConstraints();
        constraints.gridx = 1;
        constraints.gridy = 0;
        constraints.anchor = java.awt.GridBagConstraints.EAST;
        add(pnlStatusUpdate, constraints);

        revalidate();
        repaint();
    }

    private void promptForResolutionNote() {
        if (adjustingStatus || cmbStatus == null) {
            return;
        }

        String selectedStatus = getSelectedStatusName();
        if (!"Resolved".equals(selectedStatus)) {
            resolutionNote = "";
            return;
        }

        JTextArea resolutionNoteArea = new JTextArea(resolutionNote, 5, 34);
        resolutionNoteArea.setLineWrap(true);
        resolutionNoteArea.setWrapStyleWord(true);
        resolutionNoteArea.setFont(new java.awt.Font("Segoe UI", 0, 14));

        int result = JOptionPane.showConfirmDialog(
                this,
                new JScrollPane(resolutionNoteArea),
                "Resolution note",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        String note = resolutionNoteArea.getText().trim();
        if (result == JOptionPane.OK_OPTION && !note.isEmpty()) {
            resolutionNote = note;
            return;
        }

        if (result == JOptionPane.OK_OPTION) {
            JOptionPane.showMessageDialog(
                    this,
                    "A resolution note is required before marking a problem as Resolved."
            );
        }

        adjustingStatus = true;
        cmbStatus.setSelectedItem(savedStatus);
        adjustingStatus = false;
    }

    public int getTicketProblemId() {
        return ticketProblemId;
    }

    public String getSelectedStatusName() {
        if (cmbStatus == null) {
            return normalizeStatus(btnStatus.getText());
        }
        return normalizeStatus((String) cmbStatus.getSelectedItem());
    }

    public String getResolutionNote() {
        return resolutionNote;
    }

    public void markStatusSaved() {
        savedStatus = getSelectedStatusName();
    }

    private String normalizeStatus(String status) {
        return "In progress".equalsIgnoreCase(status)
                ? "In Progress"
                : status;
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

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        pnlProblemText = new javax.swing.JPanel();
        lblProblemName = new javax.swing.JLabel();
        lblProblemMeta = new javax.swing.JLabel();
        lblProblemNote = new javax.swing.JLabel();
        btnStatus = new javax.swing.JButton();

        setBackground(java.awt.Color.white);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(18, 20, 18, 20));
        setLayout(new java.awt.GridBagLayout());

        pnlProblemText.setBackground(java.awt.Color.white);
        pnlProblemText.setOpaque(false);
        pnlProblemText.setLayout(new javax.swing.BoxLayout(pnlProblemText, javax.swing.BoxLayout.Y_AXIS));

        lblProblemName.setFont(new java.awt.Font("Segoe UI Semibold", 0, 16)); // NOI18N
        lblProblemName.setForeground(new java.awt.Color(18, 36, 59));
        lblProblemName.setText("Cannot connect to the internet");
        pnlProblemText.add(lblProblemName);

        lblProblemMeta.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblProblemMeta.setForeground(new java.awt.Color(100, 116, 139));
        lblProblemMeta.setText("Network · Seanne Adrian");
        pnlProblemText.add(lblProblemMeta);

        lblProblemNote.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblProblemNote.setForeground(new java.awt.Color(100, 116, 139));
        lblProblemNote.setText("Note: Restarting the computer did not help.");
        pnlProblemText.add(lblProblemNote);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 16);
        add(pnlProblemText, gridBagConstraints);

        btnStatus.setBackground(new java.awt.Color(229, 238, 255));
        btnStatus.setFont(new java.awt.Font("Inter 28pt SemiBold", 0, 14)); // NOI18N
        btnStatus.setForeground(new java.awt.Color(49, 93, 178));
        btnStatus.setText("In progress");
        btnStatus.setBorderPainted(false);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.EAST;
        add(btnStatus, gridBagConstraints);
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnStatus;
    private javax.swing.JLabel lblProblemMeta;
    private javax.swing.JLabel lblProblemName;
    private javax.swing.JLabel lblProblemNote;
    private javax.swing.JPanel pnlProblemText;
    // End of variables declaration//GEN-END:variables
}
