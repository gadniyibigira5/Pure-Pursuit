package com.school;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Properties;
import javax.mail.*;
import javax.mail.internet.*;

public class TransferStudentDialog extends JDialog {
    private JTextField newSchoolField, newSchoolEmailField, newSchoolPhoneField, newSchoolAddressField;
    private JTextArea transferReasonArea;
    private JComboBox<String> transferDateCombo;
    private JButton confirmBtn, cancelBtn, printBtn;
    private String studentId;
    private String studentName;
    private String studentClass;
    private String studentEmail;
    private JPanel contentCard;
    
    // Email configuration - CHANGE THESE
    // Email configuration - CHANGE THESE
     private static final String FROM_EMAIL = "gadniyibigira5@gmail.com";
     private static final String FROM_PASSWORD = "pergpqjpaxrlbsyh";
    
    public TransferStudentDialog(JFrame parent, String studentId, String studentName, String studentClass, String studentEmail) {
        super(parent, "Transfer Student - " + studentName, true);
        this.studentId = studentId;
        this.studentName = studentName;
        this.studentClass = studentClass;
        this.studentEmail = studentEmail;
        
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
        JLabel titleLabel = new JLabel("🔄 Student Transfer Form");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        titlePanel.add(titleLabel);
        mainPanel.add(titlePanel, BorderLayout.NORTH);
        
        JPanel formPanel = createFormPanel();
        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel footerPanel = createFooterPanel();
        mainPanel.add(footerPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private JPanel createFormPanel() {
        JPanel formPanel = new JPanel(new BorderLayout());
        formPanel.setOpaque(false);
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        
        contentCard = new JPanel();
        contentCard.setLayout(new GridBagLayout());
        contentCard.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(20),
            BorderFactory.createEmptyBorder(25, 25, 25, 25)
        ));
        contentCard.setBackground(new Color(255, 255, 255, 245));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        
        // Student Info Section
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 2;
        JLabel infoLabel = new JLabel("📋 Student Information");
        infoLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        infoLabel.setForeground(new Color(64, 93, 230));
        contentCard.add(infoLabel, gbc);
        
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        JLabel nameLabel = new JLabel("Student Name:");
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        contentCard.add(nameLabel, gbc);
        
        gbc.gridx = 1;
        JLabel nameValue = new JLabel(studentName);
        nameValue.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        contentCard.add(nameValue, gbc);
        
        gbc.gridy = 2;
        gbc.gridx = 0;
        JLabel idLabel = new JLabel("Student ID:");
        idLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        contentCard.add(idLabel, gbc);
        
        gbc.gridx = 1;
        JLabel idValue = new JLabel(studentId);
        idValue.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        contentCard.add(idValue, gbc);
        
        gbc.gridy = 3;
        gbc.gridx = 0;
        JLabel classLabel = new JLabel("Current Class:");
        classLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        contentCard.add(classLabel, gbc);
        
        gbc.gridx = 1;
        JLabel classValue = new JLabel(studentClass);
        classValue.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        contentCard.add(classValue, gbc);
        
        // Separator
        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        JSeparator separator = new JSeparator();
        contentCard.add(separator, gbc);
        
        // Transfer Details Section
        gbc.gridy = 5;
        JLabel transferLabel = new JLabel("🏫 New School Information");
        transferLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        transferLabel.setForeground(new Color(64, 93, 230));
        contentCard.add(transferLabel, gbc);
        
        gbc.gridy = 6;
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        JLabel schoolLabel = new JLabel("New School Name:*");
        schoolLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        contentCard.add(schoolLabel, gbc);
        
        gbc.gridx = 1;
        newSchoolField = new JTextField();
        newSchoolField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        contentCard.add(newSchoolField, gbc);
        
        gbc.gridy = 7;
        gbc.gridx = 0;
        JLabel schoolEmailLabel = new JLabel("School Email:*");
        schoolEmailLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        contentCard.add(schoolEmailLabel, gbc);
        
        gbc.gridx = 1;
        newSchoolEmailField = new JTextField();
        newSchoolEmailField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        contentCard.add(newSchoolEmailField, gbc);
        
        gbc.gridy = 8;
        gbc.gridx = 0;
        JLabel schoolPhoneLabel = new JLabel("School Phone:");
        schoolPhoneLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        contentCard.add(schoolPhoneLabel, gbc);
        
        gbc.gridx = 1;
        newSchoolPhoneField = new JTextField();
        newSchoolPhoneField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        contentCard.add(newSchoolPhoneField, gbc);
        
        gbc.gridy = 9;
        gbc.gridx = 0;
        JLabel schoolAddressLabel = new JLabel("School Address:");
        schoolAddressLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        contentCard.add(schoolAddressLabel, gbc);
        
        gbc.gridx = 1;
        newSchoolAddressField = new JTextField();
        newSchoolAddressField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        contentCard.add(newSchoolAddressField, gbc);
        
        gbc.gridy = 10;
        gbc.gridx = 0;
        JLabel dateLabel = new JLabel("Transfer Date:");
        dateLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        contentCard.add(dateLabel, gbc);
        
        gbc.gridx = 1;
        String[] dates = {"Today", "Tomorrow", "Next Week"};
        transferDateCombo = new JComboBox<>(dates);
        transferDateCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        contentCard.add(transferDateCombo, gbc);
        
        gbc.gridy = 11;
        gbc.gridx = 0;
        JLabel reasonLabel = new JLabel("Transfer Reason:");
        reasonLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        contentCard.add(reasonLabel, gbc);
        
        gbc.gridx = 1;
        transferReasonArea = new JTextArea(4, 20);
        transferReasonArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        transferReasonArea.setLineWrap(true);
        transferReasonArea.setWrapStyleWord(true);
        JScrollPane reasonScroll = new JScrollPane(transferReasonArea);
        reasonScroll.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        contentCard.add(reasonScroll, gbc);
        
        formPanel.add(contentCard, BorderLayout.CENTER);
        return formPanel;
    }
    
    private JPanel createFooterPanel() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        footer.setOpaque(false);
        
        confirmBtn = new JButton("✅ Confirm Transfer");
        confirmBtn.setBackground(new Color(255, 152, 0));
        confirmBtn.setForeground(Color.WHITE);
        confirmBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        confirmBtn.setFocusPainted(false);
        confirmBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        confirmBtn.setPreferredSize(new Dimension(160, 40));
        confirmBtn.addActionListener(e -> confirmTransfer());
        
        printBtn = new JButton("🖨️ Print Transfer Letter");
        printBtn.setBackground(new Color(64, 93, 230));
        printBtn.setForeground(Color.WHITE);
        printBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        printBtn.setFocusPainted(false);
        printBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        printBtn.setPreferredSize(new Dimension(180, 40));
        printBtn.addActionListener(e -> printTransferLetter());
        printBtn.setEnabled(false);
        
        cancelBtn = new JButton("Cancel");
        cancelBtn.setBackground(new Color(108, 117, 125));
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        cancelBtn.setFocusPainted(false);
        cancelBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cancelBtn.setPreferredSize(new Dimension(100, 40));
        cancelBtn.addActionListener(e -> dispose());
        
        footer.add(confirmBtn);
        footer.add(printBtn);
        footer.add(cancelBtn);
        
        return footer;
    }
    
    private void confirmTransfer() {
        String schoolName = newSchoolField.getText().trim();
        String schoolEmail = newSchoolEmailField.getText().trim();
        
        if (schoolName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter the new school name", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (schoolEmail.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter the school email address", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (!isValidEmail(schoolEmail)) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "⚠️ Are you sure you want to transfer " + studentName + "?\n\n" +
            "This will:\n" +
            "• Change student status to 'Transferred'\n" +
            "• Send notification email to the new school\n" +
            "• Generate a transfer letter\n\n" +
            "This action can be reversed by updating the student status.",
            "Confirm Transfer", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        
        if (confirm != JOptionPane.YES_OPTION) return;
        
        String sql = "UPDATE students SET status = 'Transferred' WHERE student_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId);
            int result = ps.executeUpdate();
            
            if (result > 0) {
                Dashboard.addActivitySimple("transfer", "Student transferred: " + studentName + " (ID: " + studentId + ") to " + schoolName);
                sendTransferEmail(schoolName, schoolEmail);
                printBtn.setEnabled(true);
                
                JOptionPane.showMessageDialog(this, 
                    "✅ Student transfer completed successfully!\n\n" +
                    "Student: " + studentName + "\n" +
                    "New School: " + schoolName + "\n" +
                    "Status updated to 'Transferred'\n\n" +
                    "Email notification sent to the school.\n" +
                    "Click 'Print Transfer Letter' to generate a reference copy.",
                    "Transfer Complete", JOptionPane.INFORMATION_MESSAGE);
                
                confirmBtn.setEnabled(false);
                newSchoolField.setEnabled(false);
                newSchoolEmailField.setEnabled(false);
                newSchoolPhoneField.setEnabled(false);
                newSchoolAddressField.setEnabled(false);
                transferDateCombo.setEnabled(false);
                transferReasonArea.setEnabled(false);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error processing transfer: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private boolean isValidEmail(String email) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@(.+)$";
        return email.matches(emailRegex);
    }
    
    private void sendTransferEmail(String schoolName, String schoolEmail) {
        new Thread(() -> {
            try {
                Properties props = new Properties();
                props.put("mail.smtp.host", "smtp.gmail.com");
                props.put("mail.smtp.port", "587");
                props.put("mail.smtp.auth", "true");
                props.put("mail.smtp.starttls.enable", "true");
                props.put("mail.smtp.ssl.trust", "smtp.gmail.com");
                
                Session session = Session.getInstance(props, new Authenticator() {
                    @Override
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(FROM_EMAIL, FROM_PASSWORD);
                    }
                });
                
                String transferDate = getTransferDate();
                String reason = transferReasonArea.getText().trim();
                
                String message = "Dear " + schoolName + " Administration,\n\n" +
                    "This is to officially notify you that the following student is being transferred to your institution:\n\n" +
                    "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n" +
                    "STUDENT TRANSFER INFORMATION\n" +
                    "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n\n" +
                    "Student Name: " + studentName + "\n" +
                    "Student ID: " + studentId + "\n" +
                    "Current Class: " + studentClass + "\n" +
                    "Transfer Date: " + transferDate + "\n" +
                    "Reason: " + (reason.isEmpty() ? "Not specified" : reason) + "\n\n" +
                    "Please contact our administration office for complete academic records.\n\n" +
                    "Regards,\nStudent Management System";
                
                Message msg = new MimeMessage(session);
                msg.setFrom(new InternetAddress(FROM_EMAIL));
                msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(schoolEmail));
                msg.setSubject("Student Transfer Notification - " + studentName);
                msg.setText(message);
                
                Transport.send(msg);
                System.out.println("Transfer email sent to: " + schoolEmail);
            } catch (Exception e) {
                System.out.println("Email failed: " + e.getMessage());
            }
        }).start();
    }
    
    private String getTransferDate() {
        String selected = (String) transferDateCombo.getSelectedItem();
        LocalDate today = LocalDate.now();
        switch(selected) {
            case "Today": return today.toString();
            case "Tomorrow": return today.plusDays(1).toString();
            case "Next Week": return today.plusWeeks(1).toString();
            default: return today.toString();
        }
    }
    
    private void printTransferLetter() {
        String schoolName = newSchoolField.getText().trim();
        String transferDate = getTransferDate();
        String reason = transferReasonArea.getText().trim();
        
        String letter = "═══════════════════════════════════════════════════════════════\n";
        letter += "                      STUDENT TRANSFER LETTER                         \n";
        letter += "═══════════════════════════════════════════════════════════════\n\n";
        letter += "Date: " + LocalDate.now().format(DateTimeFormatter.ofPattern("MMMM dd, yyyy")) + "\n\n";
        letter += "TO: " + schoolName + "\n\n";
        letter += "RE: STUDENT TRANSFER - " + studentName + "\n\n";
        letter += "Dear Sir/Madam,\n\n";
        letter += "This letter serves as official notification that the following student is being\n";
        letter += "transferred from our institution to your esteemed school.\n\n";
        letter += "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n";
        letter += "STUDENT INFORMATION\n";
        letter += "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n";
        letter += "Full Name: " + studentName + "\n";
        letter += "Student ID: " + studentId + "\n";
        letter += "Current Class: " + studentClass + "\n";
        letter += "Transfer Date: " + transferDate + "\n";
        if (!reason.isEmpty()) letter += "Reason: " + reason + "\n";
        letter += "\nWe wish the student continued success in their future academic endeavors.\n\n";
        letter += "Sincerely,\n\n";
        letter += "______________________________\n";
        letter += "Administration Office\n";
        letter += "Student Management System\n";
        letter += "═══════════════════════════════════════════════════════════════\n";
        
        JTextArea textArea = new JTextArea(letter);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        textArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(600, 400));
        
        int option = JOptionPane.showConfirmDialog(this, scrollPane, "Transfer Letter - Review & Print", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                textArea.print();
                JOptionPane.showMessageDialog(this, "Print job sent to printer!", "Print", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Print error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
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