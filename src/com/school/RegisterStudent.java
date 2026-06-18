package com.school;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.awt.print.PrinterJob;
import java.awt.print.Printable;
import java.awt.print.PageFormat;
import java.io.*;
import java.sql.*;
import java.time.Year;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;
import javax.swing.filechooser.FileNameExtensionFilter;
import com.github.sarxos.webcam.Webcam;
import com.github.sarxos.webcam.WebcamPanel;
import com.github.sarxos.webcam.WebcamResolution;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;
import com.toedter.calendar.JDateChooser;

public class RegisterStudent extends JFrame implements LanguageManager.LanguageChangeListener {
    // Step 1 - Personal Info
    private JTextField firstNameField, lastNameField;
    private JComboBox<String> genderCombo;
    private JDateChooser dobChooser;
    private JLabel photoLabel;
    private byte[] studentPhoto;
    private JButton uploadPhotoBtn, takePhotoBtn;
    
    // Step 2 - Academic Info
    private JTextField studentIdField;
    private JComboBox<String> classCombo, statusCombo;
    private JTextField academicYearField;
    
    // Step 3 - Contact Info
    private JTextField phoneField, emailField, parentNameField, parentPhoneField;
    private JTextArea addressArea;
    
    // Common
    private JPanel cardPanel;
    private JButton nextBtn, prevBtn, saveBtn, clearBtn, closeBtn, printCardBtn, sendEmailBtn;
    private JLabel step1Label, step2Label, step3Label;
    private JLabel titleLabel;
    private int currentStep = 1;
    private String lastSavedId;
    private Webcam webcam;
    private JDialog cameraDialog;
    private ThemeManager.ThemeChangeListener themeListener;
    
    private String[] classOptions = {"Senior 1", "Senior 2", "Senior 3", "Junior 1", "Junior 2", "Junior 3", 
                                      "Primary 1", "Primary 2", "Primary 3", "Primary 4", "Primary 5", "Primary 6"};
    private String[] genderOptions = {"Male", "Female", "Other"};
    private String[] statusOptions = {"Active", "Inactive", "Graduated", "Transferred"};
    
    private static final Pattern NAME_PATTERN = Pattern.compile("^[a-zA-Z\\s\\-']+$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[0-9]{10,15}$");
    
    public RegisterStudent() {
        setTitle("Register New Student");
        setSize(950, 720);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        
        JPanel mainPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                ThemeManager.ThemeColors colors = ThemeManager.getCurrentColors();
                GradientPaint gp = new GradientPaint(0, 0, colors.primaryColor, getWidth(), getHeight(), colors.secondaryColor);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                g2d.dispose();
            }
        };
        mainPanel.setLayout(new BorderLayout());
        
        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        titleLabel = new JLabel("📝 Register New Student");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titlePanel.add(titleLabel);
        mainPanel.add(titlePanel, BorderLayout.NORTH);
        
        JPanel stepPanel = createStepIndicator();
        mainPanel.add(stepPanel, BorderLayout.NORTH);
        
        cardPanel = new JPanel(new CardLayout());
        cardPanel.setOpaque(false);
        cardPanel.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));
        
        cardPanel.add(createPersonalInfoPanel(), "step1");
        cardPanel.add(createAcademicInfoPanel(), "step2");
        cardPanel.add(createContactInfoPanel(), "step3");
        
        mainPanel.add(cardPanel, BorderLayout.CENTER);
        
        JPanel navPanel = createNavigationPanel();
        mainPanel.add(navPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        
        generateStudentId();
        dobChooser.setDate(new Date());
        
        LanguageManager.addLanguageChangeListener(this);
        
        applyTheme(ThemeManager.getCurrentColors());
        themeListener = colors -> applyTheme(colors);
        ThemeManager.addThemeChangeListener(themeListener);
    }
    
    private JPanel createStepIndicator() {
        JPanel stepPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 40, 10));
        stepPanel.setOpaque(false);
        stepPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 15, 0));
        
        JPanel step1Container = new JPanel(new BorderLayout());
        step1Container.setOpaque(false);
        step1Label = new JLabel("1");
        step1Label.setFont(new Font("Segoe UI", Font.BOLD, 16));
        step1Label.setForeground(Color.WHITE);
        step1Label.setBackground(new Color(64, 93, 230));
        step1Label.setOpaque(true);
        step1Label.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        JLabel step1Text = new JLabel("Personal Info");
        step1Text.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        step1Text.setForeground(Color.WHITE);
        step1Container.add(step1Label, BorderLayout.NORTH);
        step1Container.add(step1Text, BorderLayout.SOUTH);
        
        JPanel step2Container = new JPanel(new BorderLayout());
        step2Container.setOpaque(false);
        step2Label = new JLabel("2");
        step2Label.setFont(new Font("Segoe UI", Font.BOLD, 16));
        step2Label.setForeground(Color.WHITE);
        step2Label.setBackground(new Color(150, 150, 150));
        step2Label.setOpaque(true);
        step2Label.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        JLabel step2Text = new JLabel("Academic Info");
        step2Text.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        step2Text.setForeground(Color.WHITE);
        step2Container.add(step2Label, BorderLayout.NORTH);
        step2Container.add(step2Text, BorderLayout.SOUTH);
        
        JPanel step3Container = new JPanel(new BorderLayout());
        step3Container.setOpaque(false);
        step3Label = new JLabel("3");
        step3Label.setFont(new Font("Segoe UI", Font.BOLD, 16));
        step3Label.setForeground(Color.WHITE);
        step3Label.setBackground(new Color(150, 150, 150));
        step3Label.setOpaque(true);
        step3Label.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        JLabel step3Text = new JLabel("Contact Info");
        step3Text.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        step3Text.setForeground(Color.WHITE);
        step3Container.add(step3Label, BorderLayout.NORTH);
        step3Container.add(step3Text, BorderLayout.SOUTH);
        
        stepPanel.add(step1Container);
        stepPanel.add(step2Container);
        stepPanel.add(step3Container);
        
        return stepPanel;
    }
    
    private void updateStepIndicator() {
        step1Label.setBackground(new Color(150, 150, 150));
        step2Label.setBackground(new Color(150, 150, 150));
        step3Label.setBackground(new Color(150, 150, 150));
        
        if (currentStep == 1) step1Label.setBackground(new Color(64, 93, 230));
        else if (currentStep == 2) step2Label.setBackground(new Color(64, 93, 230));
        else if (currentStep == 3) step3Label.setBackground(new Color(64, 93, 230));
    }
    
    private JPanel createPersonalInfoPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        
        JPanel card = createGlassCard();
        card.setLayout(new GridBagLayout());
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 2;
        JLabel sectionTitle = new JLabel("👤 PERSONAL INFORMATION");
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        sectionTitle.setForeground(new Color(64, 93, 230));
        card.add(sectionTitle, gbc);
        
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        card.add(new JLabel("First Name:*"), gbc);
        gbc.gridx = 1;
        firstNameField = new JTextField(15);
        firstNameField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        card.add(firstNameField, gbc);
        
        gbc.gridy = 2;
        gbc.gridx = 0;
        card.add(new JLabel("Last Name:*"), gbc);
        gbc.gridx = 1;
        lastNameField = new JTextField(15);
        lastNameField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        card.add(lastNameField, gbc);
        
        gbc.gridy = 3;
        gbc.gridx = 0;
        card.add(new JLabel("Gender:*"), gbc);
        gbc.gridx = 1;
        genderCombo = new JComboBox<>(genderOptions);
        genderCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        card.add(genderCombo, gbc);
        
        gbc.gridy = 4;
        gbc.gridx = 0;
        card.add(new JLabel("Date of Birth:*"), gbc);
        gbc.gridx = 1;
        dobChooser = new JDateChooser();
        dobChooser.setDateFormatString("yyyy-MM-dd");
        dobChooser.setPreferredSize(new Dimension(200, 35));
        card.add(dobChooser, gbc);
        
        gbc.gridy = 5;
        gbc.gridx = 0;
        card.add(new JLabel("Student Photo:"), gbc);
        gbc.gridx = 1;
        JPanel photoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        photoPanel.setOpaque(false);
        photoLabel = new JLabel();
        photoLabel.setPreferredSize(new Dimension(80, 80));
        photoLabel.setBorder(BorderFactory.createLineBorder(new Color(180, 180, 180)));
        photoLabel.setHorizontalAlignment(SwingConstants.CENTER);
        photoLabel.setText("📷 No Photo");
        photoLabel.setFont(new Font("Segoe UI", Font.ITALIC, 10));
        uploadPhotoBtn = new JButton("📁 Upload");
        uploadPhotoBtn.setBackground(new Color(64, 93, 230));
        uploadPhotoBtn.setForeground(Color.WHITE);
        takePhotoBtn = new JButton("📷 Camera");
        takePhotoBtn.setBackground(new Color(88, 28, 135));
        takePhotoBtn.setForeground(Color.WHITE);
        uploadPhotoBtn.addActionListener(e -> uploadPhoto());
        takePhotoBtn.addActionListener(e -> openCamera());
        photoPanel.add(photoLabel);
        photoPanel.add(uploadPhotoBtn);
        photoPanel.add(takePhotoBtn);
        card.add(photoPanel, gbc);
        
        panel.add(card);
        return panel;
    }
    
    private JPanel createAcademicInfoPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        
        JPanel card = createGlassCard();
        card.setLayout(new GridBagLayout());
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 2;
        JLabel sectionTitle = new JLabel("📚 ACADEMIC INFORMATION");
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        sectionTitle.setForeground(new Color(64, 93, 230));
        card.add(sectionTitle, gbc);
        
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        card.add(new JLabel("Student ID (Auto):"), gbc);
        gbc.gridx = 1;
        studentIdField = new JTextField(15);
        studentIdField.setEditable(false);
        studentIdField.setFont(new Font("Segoe UI", Font.BOLD, 14));
        studentIdField.setForeground(new Color(46, 125, 50));
        card.add(studentIdField, gbc);
        
        gbc.gridy = 2;
        gbc.gridx = 0;
        card.add(new JLabel("Class:*"), gbc);
        gbc.gridx = 1;
        classCombo = new JComboBox<>(classOptions);
        classCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        card.add(classCombo, gbc);
        
        gbc.gridy = 3;
        gbc.gridx = 0;
        card.add(new JLabel("Academic Year:"), gbc);
        gbc.gridx = 1;
        academicYearField = new JTextField(String.valueOf(Year.now().getValue()));
        academicYearField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        card.add(academicYearField, gbc);
        
        gbc.gridy = 4;
        gbc.gridx = 0;
        card.add(new JLabel("Status:"), gbc);
        gbc.gridx = 1;
        statusCombo = new JComboBox<>(statusOptions);
        statusCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        card.add(statusCombo, gbc);
        
        panel.add(card);
        return panel;
    }
    
    private JPanel createContactInfoPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        
        JPanel card = createGlassCard();
        card.setLayout(new GridBagLayout());
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 2;
        JLabel sectionTitle = new JLabel("📞 CONTACT INFORMATION");
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        sectionTitle.setForeground(new Color(64, 93, 230));
        card.add(sectionTitle, gbc);
        
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        card.add(new JLabel("Phone Number:*"), gbc);
        gbc.gridx = 1;
        phoneField = new JTextField(15);
        phoneField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        card.add(phoneField, gbc);
        
        gbc.gridy = 2;
        gbc.gridx = 0;
        card.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        emailField = new JTextField(15);
        emailField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        card.add(emailField, gbc);
        
        gbc.gridy = 3;
        gbc.gridx = 0;
        card.add(new JLabel("Address:"), gbc);
        gbc.gridx = 1;
        addressArea = new JTextArea(3, 15);
        addressArea.setLineWrap(true);
        addressArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        JScrollPane addressScroll = new JScrollPane(addressArea);
        addressScroll.setPreferredSize(new Dimension(300, 60));
        card.add(addressScroll, gbc);
        
        gbc.gridy = 4;
        gbc.gridx = 0;
        card.add(new JLabel("Parent/Guardian:"), gbc);
        gbc.gridx = 1;
        parentNameField = new JTextField(15);
        parentNameField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        card.add(parentNameField, gbc);
        
        gbc.gridy = 5;
        gbc.gridx = 0;
        card.add(new JLabel("Parent Phone:"), gbc);
        gbc.gridx = 1;
        parentPhoneField = new JTextField(15);
        parentPhoneField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        card.add(parentPhoneField, gbc);
        
        panel.add(card);
        return panel;
    }
    
    private JPanel createGlassCard() {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(new Color(255, 255, 255, 245));
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2d.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        return card;
    }
    
    private JPanel createNavigationPanel() {
        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        navPanel.setOpaque(false);
        navPanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 20, 0));
        
        prevBtn = createNavButton("◀ Previous", new Color(108, 117, 125));
        nextBtn = createNavButton("Next ▶", new Color(64, 93, 230));
        saveBtn = createNavButton("💾 Save Student", new Color(46, 125, 50));
        printCardBtn = createNavButton("🖨️ Print ID Card", new Color(255, 152, 0));
        sendEmailBtn = createNavButton("📧 Send Email", new Color(156, 39, 176));
        clearBtn = createNavButton("🗑️ Clear", new Color(220, 53, 69));
        closeBtn = createNavButton("❌ Close", new Color(108, 117, 125));
        
        prevBtn.addActionListener(e -> goToPreviousStep());
        nextBtn.addActionListener(e -> goToNextStep());
        saveBtn.addActionListener(e -> saveStudent());
        printCardBtn.addActionListener(e -> printSchoolCard());
        sendEmailBtn.addActionListener(e -> sendEmailManually());
        clearBtn.addActionListener(e -> clearForm());
        closeBtn.addActionListener(e -> dispose());
        
        saveBtn.setVisible(false);
        printCardBtn.setVisible(false);
        sendEmailBtn.setVisible(false);
        
        navPanel.add(prevBtn);
        navPanel.add(nextBtn);
        navPanel.add(saveBtn);
        navPanel.add(printCardBtn);
        navPanel.add(sendEmailBtn);
        navPanel.add(clearBtn);
        navPanel.add(closeBtn);
        
        return navPanel;
    }
    
    private JButton createNavButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(120, 38));
        return btn;
    }
    
    private void goToNextStep() {
        if (currentStep == 1 && !validatePersonalInfo()) return;
        
        currentStep++;
        updateStepIndicator();
        
        if (currentStep == 3) {
            nextBtn.setVisible(false);
            saveBtn.setVisible(true);
            printCardBtn.setVisible(true);
            sendEmailBtn.setVisible(true);
        }
        
        CardLayout cl = (CardLayout) cardPanel.getLayout();
        cl.show(cardPanel, "step" + currentStep);
    }
    
    private void goToPreviousStep() {
        if (currentStep == 3) {
            saveBtn.setVisible(false);
            printCardBtn.setVisible(false);
            sendEmailBtn.setVisible(false);
            nextBtn.setVisible(true);
        }
        
        currentStep--;
        updateStepIndicator();
        
        CardLayout cl = (CardLayout) cardPanel.getLayout();
        cl.show(cardPanel, "step" + currentStep);
    }
    
    private boolean validatePersonalInfo() {
        String firstName = firstNameField.getText().trim();
        if (firstName.isEmpty()) {
            showError("First Name is required");
            return false;
        }
        if (!NAME_PATTERN.matcher(firstName).matches()) {
            showError("First Name: letters only");
            return false;
        }
        
        String lastName = lastNameField.getText().trim();
        if (lastName.isEmpty()) {
            showError("Last Name is required");
            return false;
        }
        if (!NAME_PATTERN.matcher(lastName).matches()) {
            showError("Last Name: letters only");
            return false;
        }
        
        if (dobChooser.getDate() == null) {
            showError("Date of Birth is required");
            return false;
        }
        
        return true;
    }
    
    private boolean validateContactInfo() {
        String phone = phoneField.getText().trim();
        if (phone.isEmpty()) {
            showError("Phone Number is required");
            return false;
        }
        if (!PHONE_PATTERN.matcher(phone).matches()) {
            showError("Phone: 10-15 digits");
            return false;
        }
        
        String email = emailField.getText().trim();
        if (!email.isEmpty() && !EMAIL_PATTERN.matcher(email).matches()) {
            showError("Invalid email");
            return false;
        }
        
        return true;
    }
    
    private void generateStudentId() {
        String year = String.valueOf(Year.now().getValue());
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM students")) {
            rs.next();
            studentIdField.setText(year + String.format("%04d", rs.getInt(1) + 1));
        } catch (SQLException e) {
            studentIdField.setText(year + "0001");
        }
    }
    
    private void saveStudent() {
        if (!validateContactInfo()) return;
        
        String id = studentIdField.getText();
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String gender = (String) genderCombo.getSelectedItem();
        String dob = new java.sql.Date(dobChooser.getDate().getTime()).toString();
        String className = (String) classCombo.getSelectedItem();
        String address = addressArea.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();
        String parentName = parentNameField.getText().trim();
        String parentPhone = parentPhoneField.getText().trim();
        String status = (String) statusCombo.getSelectedItem();
        String academicYear = academicYearField.getText().trim();
        
        String sql = "INSERT INTO students (student_id, first_name, last_name, gender, dob, class, address, phone, email, parent_name, parent_phone, status, photo, academic_year) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, id);
            ps.setString(2, firstName);
            ps.setString(3, lastName);
            ps.setString(4, gender);
            ps.setString(5, dob);
            ps.setString(6, className);
            ps.setString(7, address);
            ps.setString(8, phone);
            ps.setString(9, email);
            ps.setString(10, parentName);
            ps.setString(11, parentPhone);
            ps.setString(12, status);
            ps.setBytes(13, studentPhoto);
            ps.setString(14, academicYear);
            
            ps.executeUpdate();
            
            String studentName = firstName + " " + lastName;
            lastSavedId = id;
            Dashboard.addActivity("registration", "New student registered: " + studentName, id, studentName, studentPhoto);
            
            JOptionPane.showMessageDialog(this, "Student registered successfully!\nID: " + id, "Success", JOptionPane.INFORMATION_MESSAGE);
            
            int printOption = JOptionPane.showConfirmDialog(this, "Do you want to print the ID card now?", "Print ID Card", JOptionPane.YES_NO_OPTION);
            if (printOption == JOptionPane.YES_OPTION) {
                printSchoolCard();
            }
            
            clearForm();
            generateStudentId();
            
        } catch (SQLException ex) {
            showError("Error: " + ex.getMessage());
        }
    }
    
    private BufferedImage generateQRCode(String data, int size) {
        try {
            MultiFormatWriter writer = new MultiFormatWriter();
            BitMatrix matrix = writer.encode(data, BarcodeFormat.QR_CODE, size, size);
            
            BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);
            for (int x = 0; x < size; x++) {
                for (int y = 0; y < size; y++) {
                    image.setRGB(x, y, matrix.get(x, y) ? 0x000000 : 0xFFFFFF);
                }
            }
            return image;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    private byte[] getPhotoFromDatabase(String studentId) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT photo FROM students WHERE student_id = ?")) {
            ps.setString(1, studentId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getBytes("photo");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return null;
    }
    
    private void printSchoolCard() {
        if (lastSavedId == null && studentIdField.getText().isEmpty()) {
            showError("Save student first or select a student");
            return;
        }
        
        String studentIdToPrint = lastSavedId != null ? lastSavedId : studentIdField.getText();
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String fullName = (firstName.isEmpty() ? "Student" : firstName) + " " + (lastName.isEmpty() ? "" : lastName);
        String studentClass = (String) classCombo.getSelectedItem();
        String gender = (String) genderCombo.getSelectedItem();
        String phone = phoneField.getText().trim();
        String parent = parentNameField.getText().trim();
        
        byte[] photoToUse = studentPhoto;
        if (photoToUse == null || photoToUse.length == 0) {
            photoToUse = getPhotoFromDatabase(studentIdToPrint);
        }
        
        JDialog cardDialog = new JDialog(this, "Student ID Card", true);
        cardDialog.setSize(500, 720);
        cardDialog.setLocationRelativeTo(this);
        cardDialog.setResizable(false);
        
        JPanel cardPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                g2d.setColor(Color.WHITE);
                g2d.fillRoundRect(15, 15, getWidth() - 30, getHeight() - 30, 25, 25);
                g2d.setColor(new Color(220, 220, 220));
                g2d.setStroke(new BasicStroke(2));
                g2d.drawRoundRect(15, 15, getWidth() - 30, getHeight() - 30, 25, 25);
                g2d.setColor(new Color(20, 30, 60));
                g2d.fillRoundRect(15, 15, getWidth() - 30, 85, 25, 25);
                g2d.fillRect(15, 70, getWidth() - 30, 30);
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Segoe UI", Font.BOLD, 28));
                String schoolName = "GREENWOOD";
                int sw = g2d.getFontMetrics().stringWidth(schoolName);
                g2d.drawString(schoolName, (getWidth() - sw) / 2, 55);
                g2d.setFont(new Font("Segoe UI", Font.BOLD, 16));
                String schoolSub = "SCHOOL";
                int ssw = g2d.getFontMetrics().stringWidth(schoolSub);
                g2d.drawString(schoolSub, (getWidth() - ssw) / 2, 80);
            }
        };
        cardPanel.setLayout(null);
        cardPanel.setPreferredSize(new Dimension(460, 680));
        cardPanel.setBackground(new Color(245, 245, 250));
        
        // Rounded photo frame
        JPanel photoWrapper = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(Color.WHITE);
                g2d.fillOval(0, 0, getWidth(), getHeight());
                g2d.setColor(new Color(200, 200, 200));
                g2d.setStroke(new BasicStroke(2));
                g2d.drawOval(2, 2, getWidth() - 4, getHeight() - 4);
                g2d.dispose();
            }
        };
        photoWrapper.setBounds(50, 120, 130, 130);
        photoWrapper.setLayout(new BorderLayout());
        photoWrapper.setOpaque(false);
        
        JLabel photoDisplay = new JLabel();
        photoDisplay.setHorizontalAlignment(SwingConstants.CENTER);
        photoDisplay.setVerticalAlignment(SwingConstants.CENTER);
        
        if (photoToUse != null && photoToUse.length > 0) {
            try {
                BufferedImage originalImage = ImageIO.read(new ByteArrayInputStream(photoToUse));
                if (originalImage != null) {
                    Image scaledPhoto = originalImage.getScaledInstance(126, 126, Image.SCALE_SMOOTH);
                    BufferedImage circularImage = new BufferedImage(126, 126, BufferedImage.TYPE_INT_ARGB);
                    Graphics2D g2d = circularImage.createGraphics();
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2d.setClip(new java.awt.geom.Ellipse2D.Float(0, 0, 126, 126));
                    g2d.drawImage(scaledPhoto, 0, 0, null);
                    g2d.dispose();
                    photoDisplay.setIcon(new ImageIcon(circularImage));
                } else {
                    photoDisplay.setText("📷");
                    photoDisplay.setFont(new Font("Segoe UI", Font.PLAIN, 50));
                    photoDisplay.setForeground(new Color(150, 150, 150));
                }
            } catch (Exception e) {
                e.printStackTrace();
                photoDisplay.setText("📷");
                photoDisplay.setFont(new Font("Segoe UI", Font.PLAIN, 50));
                photoDisplay.setForeground(new Color(150, 150, 150));
            }
        } else {
            photoDisplay.setText("📷");
            photoDisplay.setFont(new Font("Segoe UI", Font.PLAIN, 50));
            photoDisplay.setForeground(new Color(150, 150, 150));
        }
        photoWrapper.add(photoDisplay, BorderLayout.CENTER);
        cardPanel.add(photoWrapper);
        
        JLabel nameLabel = new JLabel(fullName.toUpperCase());
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        nameLabel.setForeground(new Color(20, 30, 60));
        nameLabel.setBounds(50, 270, 360, 35);
        nameLabel.setHorizontalAlignment(SwingConstants.CENTER);
        cardPanel.add(nameLabel);
        
        JLabel studentLabel = new JLabel("STUDENT");
        studentLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        studentLabel.setForeground(new Color(100, 100, 120));
        studentLabel.setBounds(50, 305, 360, 25);
        studentLabel.setHorizontalAlignment(SwingConstants.CENTER);
        cardPanel.add(studentLabel);
        
        JSeparator separator = new JSeparator();
        separator.setForeground(new Color(200, 200, 210));
        separator.setBounds(50, 340, 360, 2);
        cardPanel.add(separator);
        
        int yStart = 360;
        int lineHeight = 38;
        int labelX = 70;
        int valueX = 180;
        
        addDetailOnCard(cardPanel, "ID NUMBER", studentIdToPrint, labelX, yStart, valueX);
        addDetailOnCard(cardPanel, "GRADE", studentClass != null ? studentClass : "N/A", labelX, yStart + lineHeight, valueX);
        addDetailOnCard(cardPanel, "GENDER", gender != null ? gender : "N/A", labelX, yStart + lineHeight * 2, valueX);
        addDetailOnCard(cardPanel, "PHONE", !phone.isEmpty() ? phone : "N/A", labelX, yStart + lineHeight * 3, valueX);
        addDetailOnCard(cardPanel, "PARENT", !parent.isEmpty() ? parent : "N/A", labelX, yStart + lineHeight * 4, valueX);
        
        String qrData = "Student ID: " + studentIdToPrint + "\n" +
                        "Name: " + fullName + "\n" +
                        "Class: " + (studentClass != null ? studentClass : "N/A") + "\n" +
                        "Phone: " + (!phone.isEmpty() ? phone : "N/A") + "\n" +
                        "School: GREENWOOD SCHOOL";
        
        BufferedImage qrImage = generateQRCode(qrData, 120);
        if (qrImage != null) {
            Image scaledQr = qrImage.getScaledInstance(100, 100, Image.SCALE_SMOOTH);
            JLabel qrLabel = new JLabel(new ImageIcon(scaledQr));
            qrLabel.setBounds(310, 470, 100, 100);
            qrLabel.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));
            cardPanel.add(qrLabel);
        }
        
        JLabel issueLabel = new JLabel("Issued: " + LocalDate.now().format(DateTimeFormatter.ofPattern("MM/dd/yyyy")));
        issueLabel.setFont(new Font("Segoe UI", Font.ITALIC, 10));
        issueLabel.setForeground(Color.GRAY);
        issueLabel.setBounds(50, 580, 200, 20);
        cardPanel.add(issueLabel);
        
        JLabel expiryLabel = new JLabel("Expires: " + LocalDate.now().plusYears(1).format(DateTimeFormatter.ofPattern("MM/dd/yyyy")));
        expiryLabel.setFont(new Font("Segoe UI", Font.ITALIC, 10));
        expiryLabel.setForeground(Color.GRAY);
        expiryLabel.setBounds(50, 600, 200, 20);
        cardPanel.add(expiryLabel);
        
        JButton printButton = new JButton("🖨️ PRINT ID CARD");
        printButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        printButton.setBackground(new Color(20, 30, 60));
        printButton.setForeground(Color.WHITE);
        printButton.setFocusPainted(false);
        printButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        printButton.setBounds(140, 635, 180, 40);
        printButton.addActionListener(e -> {
            try {
                PrinterJob job = PrinterJob.getPrinterJob();
                job.setPrintable(new Printable() {
                    @Override
                    public int print(Graphics graphics, PageFormat pageFormat, int pageIndex) {
                        if (pageIndex > 0) return Printable.NO_SUCH_PAGE;
                        Graphics2D g2d = (Graphics2D) graphics;
                        g2d.translate(pageFormat.getImageableX(), pageFormat.getImageableY());
                        double scale = Math.min(pageFormat.getImageableWidth() / 460, pageFormat.getImageableHeight() / 680);
                        g2d.scale(scale, scale);
                        cardPanel.print(g2d);
                        return Printable.PAGE_EXISTS;
                    }
                });
                if (job.printDialog()) {
                    job.print();
                    JOptionPane.showMessageDialog(cardDialog, "ID Card sent to printer!", "Print Success", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (Exception ex) {
                showError("Print error: " + ex.getMessage());
            }
        });
        cardPanel.add(printButton);
        
        JScrollPane scrollPane = new JScrollPane(cardPanel);
        scrollPane.setBorder(null);
        cardDialog.add(scrollPane);
        cardDialog.setVisible(true);
    }
    
    private void addDetailOnCard(JPanel panel, String label, String value, int labelX, int y, int valueX) {
        JLabel labelComp = new JLabel(label);
        labelComp.setFont(new Font("Segoe UI", Font.BOLD, 12));
        labelComp.setForeground(new Color(100, 100, 120));
        labelComp.setBounds(labelX, y, 100, 25);
        panel.add(labelComp);
        
        JLabel valueComp = new JLabel(value);
        valueComp.setFont(new Font("Segoe UI", Font.BOLD, 15));
        valueComp.setForeground(new Color(20, 30, 60));
        valueComp.setBounds(valueX, y, 200, 25);
        panel.add(valueComp);
    }
    
    // ========== UPDATED EMAIL METHOD WITH PROPER ERROR HANDLING ==========
    private void sendEmailManually() {
        String toEmail = emailField.getText().trim();
        if (toEmail.isEmpty()) {
            showError("Please enter an email address first");
            return;
        }
        
        String studentName = firstNameField.getText().trim() + " " + lastNameField.getText().trim();
        if (firstNameField.getText().trim().isEmpty()) {
            showError("Please fill student name first");
            return;
        }
        
        String studentClass = (String) classCombo.getSelectedItem();
        String studentId = studentIdField.getText();
        
        JOptionPane.showMessageDialog(this, "Sending email to: " + toEmail + "\nPlease wait...", "Sending Email", JOptionPane.INFORMATION_MESSAGE);
        
        new Thread(() -> {
            boolean success = EmailSender.sendRegistrationEmail(toEmail, studentName, studentId, studentClass);
            SwingUtilities.invokeLater(() -> {
                if (success) {
                    JOptionPane.showMessageDialog(RegisterStudent.this, 
                        "Email sent successfully to " + toEmail, 
                        "Email Sent", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(RegisterStudent.this, 
                        "Failed to send email.\n\nPlease check:\n" +
                        "1. Internet connection\n" +
                        "2. Email address is valid\n" +
                        "3. Gmail App Password is correct in EmailSender.java\n" +
                        "4. 2-Step Verification is enabled on your Google account", 
                        "Email Failed", JOptionPane.ERROR_MESSAGE);
                }
            });
        }).start();
    }
    // ================================================================
    
    private void uploadPhoto() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("Images", "jpg", "jpeg", "png"));
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                BufferedImage img = ImageIO.read(fileChooser.getSelectedFile());
                Image scaled = img.getScaledInstance(80, 80, Image.SCALE_SMOOTH);
                photoLabel.setIcon(new ImageIcon(scaled));
                photoLabel.setText("");
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                ImageIO.write(img, "jpg", baos);
                studentPhoto = baos.toByteArray();
                JOptionPane.showMessageDialog(this, "Photo uploaded successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                showError("Error loading image: " + ex.getMessage());
            }
        }
    }
    
    private void openCamera() {
        webcam = Webcam.getDefault();
        if (webcam == null) {
            showError("No webcam detected!");
            return;
        }
        
        webcam.setViewSize(WebcamResolution.VGA.getSize());
        WebcamPanel panel = new WebcamPanel(webcam);
        panel.setFPSDisplayed(true);
        
        cameraDialog = new JDialog(this, "Take Photo", true);
        cameraDialog.setLayout(new BorderLayout());
        cameraDialog.add(panel, BorderLayout.CENTER);
        
        JButton captureBtn = new JButton("📸 CAPTURE");
        captureBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        captureBtn.setBackground(new Color(64, 93, 230));
        captureBtn.setForeground(Color.WHITE);
        captureBtn.addActionListener(e -> {
            BufferedImage img = webcam.getImage();
            Image scaled = img.getScaledInstance(80, 80, Image.SCALE_SMOOTH);
            photoLabel.setIcon(new ImageIcon(scaled));
            photoLabel.setText("");
            try {
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                ImageIO.write(img, "jpg", baos);
                studentPhoto = baos.toByteArray();
                JOptionPane.showMessageDialog(RegisterStudent.this, "Photo captured successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {}
            webcam.close();
            cameraDialog.dispose();
        });
        
        cameraDialog.add(captureBtn, BorderLayout.SOUTH);
        cameraDialog.setSize(640, 520);
        cameraDialog.setLocationRelativeTo(this);
        webcam.open();
        cameraDialog.setVisible(true);
    }
    
    private void clearForm() {
        firstNameField.setText("");
        lastNameField.setText("");
        genderCombo.setSelectedIndex(0);
        dobChooser.setDate(new Date());
        classCombo.setSelectedIndex(0);
        statusCombo.setSelectedIndex(0);
        academicYearField.setText(String.valueOf(Year.now().getValue()));
        addressArea.setText("");
        phoneField.setText("");
        emailField.setText("");
        parentNameField.setText("");
        parentPhoneField.setText("");
        photoLabel.setIcon(null);
        photoLabel.setText("📷 No Photo");
        studentPhoto = null;
        firstNameField.requestFocus();
        
        if (currentStep != 1) {
            currentStep = 1;
            updateStepIndicator();
            CardLayout cl = (CardLayout) cardPanel.getLayout();
            cl.show(cardPanel, "step1");
            saveBtn.setVisible(false);
            printCardBtn.setVisible(false);
            sendEmailBtn.setVisible(false);
            nextBtn.setVisible(true);
        }
        generateStudentId();
    }
    
    @Override
    public void onLanguageChanged() {
        if (titleLabel != null) titleLabel.setText(LanguageManager.get("register_student"));
        revalidate();
        repaint();
    }
    
    private void applyTheme(ThemeManager.ThemeColors colors) {
        repaint();
    }
    
    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}