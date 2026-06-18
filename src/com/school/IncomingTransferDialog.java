package com.school;

import javax.swing.*;
import javax.swing.border.*;
import com.toedter.calendar.JDateChooser;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.sql.*;
import java.time.Year;

public class IncomingTransferDialog extends JDialog implements LanguageManager.LanguageChangeListener {
    private JTextField studentNameField;
    private JLabel studentIdLabel;
    private JTextField previousSchoolField;
    private JTextField previousSchoolContactField;
    private JTextField previousSchoolEmailField;
    private JTextField previousStudentIdField;
    private JTextArea transferReasonArea;
    private JDateChooser transferDateChooser;
    private JButton submitBtn, cancelBtn;
    private JLabel titleLabel;
    private java.util.List<JLabel> dynamicLabels = new java.util.ArrayList<>();
    
    public IncomingTransferDialog(JFrame parent) {
        super(parent, LanguageManager.get("incoming_transfer_title"), true);
        setSize(550, 650);
        setLocationRelativeTo(parent);
        setResizable(false);
        
        JPanel mainPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                ThemeManager.ThemeColors colors = ThemeManager.getCurrentColors();
                GradientPaint gp1 = new GradientPaint(0, 0, colors.primaryColor, getWidth(), getHeight(), colors.secondaryColor);
                g2d.setPaint(gp1);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                g2d.dispose();
            }
        };
        mainPanel.setLayout(new BorderLayout());
        
        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        titleLabel = new JLabel("📥 " + LanguageManager.get("incoming_transfer_title"));
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        titlePanel.add(titleLabel);
        mainPanel.add(titlePanel, BorderLayout.NORTH);
        
        JPanel formPanel = createFormPanel();
        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel footerPanel = createFooterPanel();
        mainPanel.add(footerPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        
        // Register for language changes
        LanguageManager.addLanguageChangeListener(this);
        updateUILanguage();
        
        generateStudentId();
    }
    
    @Override
    public void onLanguageChanged() {
        updateUILanguage();
    }
    
    private void updateUILanguage() {
        if (titleLabel != null) titleLabel.setText("📥 " + LanguageManager.get("incoming_transfer_title"));
        if (submitBtn != null) submitBtn.setText("✅ " + LanguageManager.get("submit_transfer"));
        if (cancelBtn != null) cancelBtn.setText(LanguageManager.get("cancel"));
        
        for (JLabel label : dynamicLabels) {
            String text = label.getText();
            if (text.contains("Student Name") || text.contains("Izina ry'umunyeshuri") || text.contains("Nom étudiant")) {
                label.setText(LanguageManager.get("student_name") + ":*");
            } else if (text.contains("New Student ID") || text.contains("Indangamuntu nshya")) {
                label.setText(LanguageManager.get("new_student_id"));
            } else if (text.contains("Previous School") || text.contains("Ishuri ryabanje")) {
                label.setText(LanguageManager.get("previous_school") + ":*");
            } else if (text.contains("School Contact") || text.contains("Aho washobora kubona ishuri")) {
                label.setText(LanguageManager.get("school_contact"));
            } else if (text.contains("School Email") || text.contains("Imeri y'ishuri")) {
                label.setText(LanguageManager.get("school_email") + ":*");
            } else if (text.contains("Previous Student ID") || text.contains("Indangamuntu yabanje")) {
                label.setText(LanguageManager.get("previous_student_id"));
            } else if (text.contains("Transfer Date") || text.contains("Itariki yo kwimuka")) {
                label.setText(LanguageManager.get("transfer_date") + ":*");
            } else if (text.contains("Transfer Reason") || text.contains("Impamvu yo kwimuka")) {
                label.setText(LanguageManager.get("transfer_reason"));
            }
        }
        
        revalidate();
        repaint();
    }
    
    private void generateStudentId() {
        String year = String.valueOf(Year.now().getValue());
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM students")) {
            rs.next();
            String newId = year + String.format("%04d", rs.getInt(1) + 1);
            studentIdLabel.setText(newId);
        } catch (SQLException e) {
            studentIdLabel.setText(year + "0001");
        }
    }
    
    private JPanel createFormPanel() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(new Color(255, 255, 255, 245));
        card.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(20),
            BorderFactory.createEmptyBorder(25, 25, 25, 25)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 2;
        JLabel section1 = new JLabel("📋 " + LanguageManager.get("student_information"));
        section1.setFont(new Font("Segoe UI", Font.BOLD, 14));
        section1.setForeground(new Color(64, 93, 230));
        card.add(section1, gbc);
        
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        JLabel nameLabel = new JLabel(LanguageManager.get("student_name") + ":*");
        card.add(nameLabel, gbc);
        dynamicLabels.add(nameLabel);
        gbc.gridx = 1;
        studentNameField = new JTextField();
        card.add(studentNameField, gbc);
        
        gbc.gridy = 2;
        gbc.gridx = 0;
        JLabel idLabel = new JLabel(LanguageManager.get("new_student_id"));
        card.add(idLabel, gbc);
        dynamicLabels.add(idLabel);
        gbc.gridx = 1;
        studentIdLabel = new JLabel();
        studentIdLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        studentIdLabel.setForeground(new Color(46, 125, 50));
        card.add(studentIdLabel, gbc);
        
        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        JLabel section2 = new JLabel("🏫 " + LanguageManager.get("previous_school_info"));
        section2.setFont(new Font("Segoe UI", Font.BOLD, 14));
        section2.setForeground(new Color(64, 93, 230));
        card.add(section2, gbc);
        
        gbc.gridy = 4;
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        JLabel schoolLabel = new JLabel(LanguageManager.get("previous_school") + ":*");
        card.add(schoolLabel, gbc);
        dynamicLabels.add(schoolLabel);
        gbc.gridx = 1;
        previousSchoolField = new JTextField();
        card.add(previousSchoolField, gbc);
        
        gbc.gridy = 5;
        gbc.gridx = 0;
        JLabel contactLabel = new JLabel(LanguageManager.get("school_contact"));
        card.add(contactLabel, gbc);
        dynamicLabels.add(contactLabel);
        gbc.gridx = 1;
        previousSchoolContactField = new JTextField();
        card.add(previousSchoolContactField, gbc);
        
        gbc.gridy = 6;
        gbc.gridx = 0;
        JLabel emailLabel = new JLabel(LanguageManager.get("school_email") + ":*");
        card.add(emailLabel, gbc);
        dynamicLabels.add(emailLabel);
        gbc.gridx = 1;
        previousSchoolEmailField = new JTextField();
        card.add(previousSchoolEmailField, gbc);
        
        gbc.gridy = 7;
        gbc.gridx = 0;
        JLabel prevIdLabel = new JLabel(LanguageManager.get("previous_student_id"));
        card.add(prevIdLabel, gbc);
        dynamicLabels.add(prevIdLabel);
        gbc.gridx = 1;
        previousStudentIdField = new JTextField();
        card.add(previousStudentIdField, gbc);
        
        gbc.gridy = 8;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        JLabel section3 = new JLabel("📅 " + LanguageManager.get("transfer_details_section"));
        section3.setFont(new Font("Segoe UI", Font.BOLD, 14));
        section3.setForeground(new Color(64, 93, 230));
        card.add(section3, gbc);
        
        gbc.gridy = 9;
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        JLabel dateLabel = new JLabel(LanguageManager.get("transfer_date") + ":*");
        card.add(dateLabel, gbc);
        dynamicLabels.add(dateLabel);
        gbc.gridx = 1;
        transferDateChooser = new JDateChooser();
        transferDateChooser.setDate(new java.util.Date());
        transferDateChooser.setDateFormatString("yyyy-MM-dd");
        card.add(transferDateChooser, gbc);
        
        gbc.gridy = 10;
        gbc.gridx = 0;
        JLabel reasonLabel = new JLabel(LanguageManager.get("transfer_reason"));
        card.add(reasonLabel, gbc);
        dynamicLabels.add(reasonLabel);
        gbc.gridx = 1;
        transferReasonArea = new JTextArea(3, 20);
        transferReasonArea.setLineWrap(true);
        JScrollPane reasonScroll = new JScrollPane(transferReasonArea);
        card.add(reasonScroll, gbc);
        
        formPanel.add(card, gbc);
        
        return formPanel;
    }
    
    private JPanel createFooterPanel() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        footer.setOpaque(false);
        
        submitBtn = new JButton("✅ " + LanguageManager.get("submit_transfer"));
        submitBtn.setBackground(new Color(46, 125, 50));
        submitBtn.setForeground(Color.WHITE);
        submitBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        submitBtn.setFocusPainted(false);
        submitBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        submitBtn.setPreferredSize(new Dimension(200, 40));
        submitBtn.addActionListener(e -> submitTransfer());
        
        cancelBtn = new JButton(LanguageManager.get("cancel"));
        cancelBtn.setBackground(new Color(108, 117, 125));
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        cancelBtn.setFocusPainted(false);
        cancelBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cancelBtn.setPreferredSize(new Dimension(100, 40));
        cancelBtn.addActionListener(e -> dispose());
        
        footer.add(submitBtn);
        footer.add(cancelBtn);
        
        return footer;
    }
    
    private void submitTransfer() {
        String studentName = studentNameField.getText().trim();
        String studentId = studentIdLabel.getText().trim();
        String previousSchool = previousSchoolField.getText().trim();
        String previousEmail = previousSchoolEmailField.getText().trim();
        
        if (studentName.isEmpty() || previousSchool.isEmpty() || previousEmail.isEmpty()) {
            JOptionPane.showMessageDialog(this, LanguageManager.get("fill_required_fields"), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement checkPs = conn.prepareStatement("SELECT COUNT(*) FROM students WHERE student_id = ?")) {
            checkPs.setString(1, studentId);
            ResultSet rs = checkPs.executeQuery();
            rs.next();
            if (rs.getInt(1) > 0) {
                generateStudentId();
                JOptionPane.showMessageDialog(this, LanguageManager.get("id_conflict") + " " + studentIdLabel.getText(), "Notice", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        
        String sql = "INSERT INTO transfer_requests (student_name, student_id, previous_school, previous_school_contact, previous_school_email, transfer_date, transfer_reason, status) VALUES (?, ?, ?, ?, ?, ?, ?, 'pending')";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, studentName);
            ps.setString(2, studentId);
            ps.setString(3, previousSchool);
            ps.setString(4, previousSchoolContactField.getText().trim());
            ps.setString(5, previousEmail);
            ps.setDate(6, new java.sql.Date(transferDateChooser.getDate().getTime()));
            ps.setString(7, transferReasonArea.getText().trim());
            ps.executeUpdate();
            
            Dashboard.addActivitySimple("transfer_in", LanguageManager.get("transfer_request_submitted") + ": " + studentName + " " + LanguageManager.get("from") + " " + previousSchool);
            
            JOptionPane.showMessageDialog(this, 
                "✅ " + LanguageManager.get("transfer_submitted") + "\n\n" +
                LanguageManager.get("student") + ": " + studentName + "\n" +
                LanguageManager.get("new_student_id") + ": " + studentId + "\n" +
                LanguageManager.get("from") + ": " + previousSchool + "\n" +
                LanguageManager.get("status_pending") + "\n\n" +
                LanguageManager.get("transfer_process_note"),
                LanguageManager.get("request_submitted"), JOptionPane.INFORMATION_MESSAGE);
            dispose();
            
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    class RoundedBorder extends AbstractBorder {
        private int radius;
        RoundedBorder(int radius) { this.radius = radius; }
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(new Color(200, 200, 200));
            g2d.draw(new RoundRectangle2D.Float(x, y, width - 1, height - 1, radius, radius));
            g2d.dispose();
        }
        public Insets getBorderInsets(Component c) { return new Insets(radius/2, radius/2, radius/2, radius/2); }
    }
}