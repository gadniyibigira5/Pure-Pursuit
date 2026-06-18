package com.school;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicComboBoxEditor;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.sql.*;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;
import javax.swing.filechooser.FileNameExtensionFilter;
import com.github.sarxos.webcam.Webcam;
import com.github.sarxos.webcam.WebcamPanel;
import com.github.sarxos.webcam.WebcamResolution;

public class UpdateStudent extends JFrame {
    private JTextField searchIdField, firstNameField, lastNameField, phoneField, emailField, parentNameField, parentPhoneField;
    private JComboBox<String> genderCombo, classCombo, statusCombo, countryCombo;
    private JTextArea addressArea;
    private JLabel photoLabel;
    private JButton searchBtn, updateBtn, clearBtn, closeBtn, uploadPhotoBtn, takePhotoBtn, deleteBtn;
    private JPanel contentCard;
    private ThemeManager.ThemeChangeListener themeListener;
    private byte[] studentPhoto;
    private Webcam webcam;
    private JDialog cameraDialog;
    private String currentStudentId = "";
    
    // Validation patterns
    private static final Pattern NAME_PATTERN = Pattern.compile("^[a-zA-Z\\s\\-']+$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[0-9]{10,15}$");
    private static final Pattern ID_PATTERN = Pattern.compile("^[0-9]{8}$");
    
    private String[] classOptions = {
        "Senior 1", "Senior 2", "Senior 3",
        "Junior 1", "Junior 2", "Junior 3",
        "Primary 1", "Primary 2", "Primary 3",
        "Primary 4", "Primary 5", "Primary 6"
    };
    private String[] genderOptions = {"Male", "Female", "Other"};
    private String[] statusOptions = {"Active", "Inactive", "Graduated", "Transferred"};
    
    // Complete country list
    private String[] countryOptions = {
        "Afghanistan", "Albania", "Algeria", "Andorra", "Angola", "Antigua and Barbuda", "Argentina", "Armenia", 
        "Australia", "Austria", "Azerbaijan", "Bahamas", "Bahrain", "Bangladesh", "Barbados", "Belarus", 
        "Belgium", "Belize", "Benin", "Bhutan", "Bolivia", "Bosnia and Herzegovina", "Botswana", "Brazil", 
        "Brunei", "Bulgaria", "Burkina Faso", "Burundi", "Cabo Verde", "Cambodia", "Cameroon", "Canada", 
        "Central African Republic", "Chad", "Chile", "China", "Colombia", "Comoros", "Congo", "Costa Rica", 
        "Croatia", "Cuba", "Cyprus", "Czech Republic", "Denmark", "Djibouti", "Dominica", "Dominican Republic", 
        "Ecuador", "Egypt", "El Salvador", "Equatorial Guinea", "Eritrea", "Estonia", "Eswatini", "Ethiopia", 
        "Fiji", "Finland", "France", "Gabon", "Gambia", "Georgia", "Germany", "Ghana", "Greece", "Grenada", 
        "Guatemala", "Guinea", "Guinea-Bissau", "Guyana", "Haiti", "Honduras", "Hungary", "Iceland", "India", 
        "Indonesia", "Iran", "Iraq", "Ireland", "Israel", "Italy", "Jamaica", "Japan", "Jordan", "Kazakhstan", 
        "Kenya", "Kiribati", "Korea, North", "Korea, South", "Kosovo", "Kuwait", "Kyrgyzstan", "Laos", "Latvia", 
        "Lebanon", "Lesotho", "Liberia", "Libya", "Liechtenstein", "Lithuania", "Luxembourg", "Madagascar", 
        "Malawi", "Malaysia", "Maldives", "Mali", "Malta", "Marshall Islands", "Mauritania", "Mauritius", 
        "Mexico", "Micronesia", "Moldova", "Monaco", "Mongolia", "Montenegro", "Morocco", "Mozambique", 
        "Myanmar", "Namibia", "Nauru", "Nepal", "Netherlands", "New Zealand", "Nicaragua", "Niger", "Nigeria", 
        "North Macedonia", "Norway", "Oman", "Pakistan", "Palau", "Palestine", "Panama", "Papua New Guinea", 
        "Paraguay", "Peru", "Philippines", "Poland", "Portugal", "Qatar", "Romania", "Russia", "Rwanda", 
        "Saint Kitts and Nevis", "Saint Lucia", "Saint Vincent and the Grenadines", "Samoa", "San Marino", 
        "Sao Tome and Principe", "Saudi Arabia", "Senegal", "Serbia", "Seychelles", "Sierra Leone", "Singapore", 
        "Slovakia", "Slovenia", "Solomon Islands", "Somalia", "South Africa", "South Sudan", "Spain", 
        "Sri Lanka", "Sudan", "Suriname", "Sweden", "Switzerland", "Syria", "Taiwan", "Tajikistan", "Tanzania", 
        "Thailand", "Timor-Leste", "Togo", "Tonga", "Trinidad and Tobago", "Tunisia", "Turkey", "Turkmenistan", 
        "Tuvalu", "Uganda", "Ukraine", "United Arab Emirates", "United Kingdom", "United States", "Uruguay", 
        "Uzbekistan", "Vanuatu", "Vatican City", "Venezuela", "Vietnam", "Yemen", "Zambia", "Zimbabwe"
    };
    
    public UpdateStudent() {
        setTitle("Update Student Information");
        setSize(850, 880);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        
        // Main panel with gradient background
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
        
        // Title Panel
        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        JLabel titleLabel = new JLabel("Update Student Information");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titlePanel.add(titleLabel);
        mainPanel.add(titlePanel, BorderLayout.NORTH);
        
        // Form Card
        JPanel formPanel = createFormPanel();
        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Footer Panel
        JPanel footerPanel = createFooterPanel();
        mainPanel.add(footerPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        
        // Apply theme
        applyTheme(ThemeManager.getCurrentColors());
        
        // Listen for theme changes
        themeListener = colors -> applyTheme(colors);
        ThemeManager.addThemeChangeListener(themeListener);
        
        // Setup search with Enter key
        searchIdField.addActionListener(e -> searchStudent());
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
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        
        // Search Section
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 3;
        JLabel searchLabel = new JLabel("🔍 SEARCH STUDENT");
        searchLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        searchLabel.setForeground(new Color(64, 93, 230));
        contentCard.add(searchLabel, gbc);
        
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        JLabel idLabel = new JLabel("Student ID:");
        idLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        contentCard.add(idLabel, gbc);
        
        gbc.gridx = 1;
        searchIdField = new JTextField(15);
        searchIdField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        contentCard.add(searchIdField, gbc);
        
        gbc.gridx = 2;
        searchBtn = createStyledButton("Search", new Color(64, 93, 230));
        searchBtn.addActionListener(e -> searchStudent());
        contentCard.add(searchBtn, gbc);
        
        // Separator
        gbc.gridy = 2;
        gbc.gridx = 0;
        gbc.gridwidth = 3;
        JSeparator separator = new JSeparator();
        separator.setForeground(new Color(200, 200, 200));
        contentCard.add(separator, gbc);
        
        // Student Photo Section
        gbc.gridy = 3;
        JLabel photoSectionLabel = new JLabel("📸 STUDENT PHOTO");
        photoSectionLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        photoSectionLabel.setForeground(new Color(64, 93, 230));
        contentCard.add(photoSectionLabel, gbc);
        
        gbc.gridy = 4;
        JPanel photoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        photoPanel.setOpaque(false);
        
        photoLabel = new JLabel();
        photoLabel.setPreferredSize(new Dimension(120, 120));
        photoLabel.setBorder(BorderFactory.createLineBorder(new Color(180, 180, 180), 2));
        photoLabel.setHorizontalAlignment(SwingConstants.CENTER);
        photoLabel.setVerticalAlignment(SwingConstants.CENTER);
        photoLabel.setText("No Photo");
        photoLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        
        JPanel btnPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        btnPanel.setOpaque(false);
        uploadPhotoBtn = createSmallButton("📁 Upload Photo", new Color(64, 93, 230));
        takePhotoBtn = createSmallButton("📷 Take Photo", new Color(88, 28, 135));
        uploadPhotoBtn.addActionListener(e -> uploadPhoto());
        takePhotoBtn.addActionListener(e -> openCamera());
        btnPanel.add(uploadPhotoBtn);
        btnPanel.add(takePhotoBtn);
        
        photoPanel.add(photoLabel);
        photoPanel.add(btnPanel);
        contentCard.add(photoPanel, gbc);
        
        // Student Information Section
        gbc.gridy = 5;
        JLabel infoLabel = new JLabel("📋 STUDENT INFORMATION");
        infoLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        infoLabel.setForeground(new Color(64, 93, 230));
        contentCard.add(infoLabel, gbc);
        
        // First Name
        gbc.gridy = 6;
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        JLabel firstNameLabel = new JLabel("First Name:*");
        firstNameLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        contentCard.add(firstNameLabel, gbc);
        
        gbc.gridx = 1;
        firstNameField = new JTextField();
        firstNameField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        contentCard.add(firstNameField, gbc);
        
        // Last Name
        gbc.gridy = 7;
        gbc.gridx = 0;
        JLabel lastNameLabel = new JLabel("Last Name:*");
        lastNameLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        contentCard.add(lastNameLabel, gbc);
        
        gbc.gridx = 1;
        lastNameField = new JTextField();
        lastNameField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        contentCard.add(lastNameField, gbc);
        
        // Gender
        gbc.gridy = 8;
        gbc.gridx = 0;
        JLabel genderLabel = new JLabel("Gender:");
        genderLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        contentCard.add(genderLabel, gbc);
        
        gbc.gridx = 1;
        genderCombo = new JComboBox<>(genderOptions);
        genderCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        contentCard.add(genderCombo, gbc);
        
        // Class
        gbc.gridy = 9;
        gbc.gridx = 0;
        JLabel classLabel = new JLabel("Class:");
        classLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        contentCard.add(classLabel, gbc);
        
        gbc.gridx = 1;
        classCombo = new JComboBox<>(classOptions);
        classCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        contentCard.add(classCombo, gbc);
        
        // Phone
        gbc.gridy = 10;
        gbc.gridx = 0;
        JLabel phoneLabel = new JLabel("Phone Number:*");
        phoneLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        contentCard.add(phoneLabel, gbc);
        
        gbc.gridx = 1;
        phoneField = new JTextField();
        phoneField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        contentCard.add(phoneField, gbc);
        
        // Email
        gbc.gridy = 11;
        gbc.gridx = 0;
        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        contentCard.add(emailLabel, gbc);
        
        gbc.gridx = 1;
        emailField = new JTextField();
        emailField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        contentCard.add(emailField, gbc);
        
        // Address
        gbc.gridy = 12;
        gbc.gridx = 0;
        JLabel addressLabel = new JLabel("Address:");
        addressLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        contentCard.add(addressLabel, gbc);
        
        gbc.gridx = 1;
        addressArea = new JTextArea(3, 20);
        addressArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        addressArea.setLineWrap(true);
        addressArea.setWrapStyleWord(true);
        JScrollPane addressScroll = new JScrollPane(addressArea);
        addressScroll.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        contentCard.add(addressScroll, gbc);
        
        // Country
        gbc.gridy = 13;
        gbc.gridx = 0;
        JLabel countryLabel = new JLabel("Country:");
        countryLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        contentCard.add(countryLabel, gbc);
        
        gbc.gridx = 1;
        countryCombo = createSearchableComboBox(countryOptions);
        countryCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        contentCard.add(countryCombo, gbc);
        
        // Parent/Guardian
        gbc.gridy = 14;
        gbc.gridx = 0;
        JLabel parentLabel = new JLabel("Parent/Guardian:");
        parentLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        contentCard.add(parentLabel, gbc);
        
        gbc.gridx = 1;
        parentNameField = new JTextField();
        parentNameField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        contentCard.add(parentNameField, gbc);
        
        // Parent Phone
        gbc.gridy = 15;
        gbc.gridx = 0;
        JLabel parentPhoneLabel = new JLabel("Parent Phone:");
        parentPhoneLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        contentCard.add(parentPhoneLabel, gbc);
        
        gbc.gridx = 1;
        parentPhoneField = new JTextField();
        parentPhoneField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        contentCard.add(parentPhoneField, gbc);
        
        // Status
        gbc.gridy = 16;
        gbc.gridx = 0;
        JLabel statusLabel = new JLabel("Status:");
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        contentCard.add(statusLabel, gbc);
        
        gbc.gridx = 1;
        statusCombo = new JComboBox<>(statusOptions);
        statusCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        contentCard.add(statusCombo, gbc);
        
        // Buttons
        gbc.gridy = 17;
        gbc.gridx = 0;
        gbc.gridwidth = 3;
        gbc.anchor = GridBagConstraints.CENTER;
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setOpaque(false);
        
        updateBtn = createStyledButton("Update Student", new Color(46, 125, 50));
        deleteBtn = createStyledButton("Delete Student", new Color(220, 53, 69));
        clearBtn = createStyledButton("Clear Form", new Color(108, 117, 125));
        
        updateBtn.addActionListener(e -> updateStudent());
        deleteBtn.addActionListener(e -> deleteStudent());
        clearBtn.addActionListener(e -> clearForm());
        
        buttonPanel.add(updateBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(clearBtn);
        contentCard.add(buttonPanel, gbc);
        
        formPanel.add(contentCard, BorderLayout.CENTER);
        return formPanel;
    }
    
    // ========== DELETE STUDENT METHOD ==========
    
    private void deleteStudent() {
        String id = searchIdField.getText().trim();
        if (id.isEmpty()) {
            showError("Please search for a student first");
            return;
        }
        
        // Get student name for confirmation message
        String studentName = firstNameField.getText().trim() + " " + lastNameField.getText().trim();
        if (studentName.trim().isEmpty()) {
            studentName = id;
        }
        
        // Confirmation dialog with warning
        int confirm = JOptionPane.showConfirmDialog(this, 
            "<html><body style='width: 300px;'>" +
            "⚠️ <b>WARNING: This action cannot be undone!</b><br><br>" +
            "Are you sure you want to delete student:<br>" +
            "<b>" + studentName + "</b><br>" +
            "Student ID: <b>" + id + "</b><br><br>" +
            "This will also delete:<br>" +
            "• All marks records<br>" +
            "• All activity history<br>" +
            "• Student photo<br><br>" +
            "Click YES to permanently delete.</body></html>", 
            "Confirm Delete", 
            JOptionPane.YES_NO_OPTION, 
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm != JOptionPane.YES_OPTION) return;
        
        // Second confirmation for safety
        int finalConfirm = JOptionPane.showConfirmDialog(this, 
            "Type 'DELETE' to confirm permanent deletion:", 
            "Final Confirmation", 
            JOptionPane.OK_CANCEL_OPTION);
        
        if (finalConfirm != JOptionPane.OK_OPTION) return;
        
        // Delete from database (marks will be deleted automatically due to CASCADE)
        String sql = "DELETE FROM students WHERE student_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, id);
            int result = ps.executeUpdate();
            
            if (result > 0) {
                // Add activity log
                Dashboard.addActivitySimple("delete", "Student deleted: " + studentName + " (ID: " + id + ")");
                
                showSuccess("Student deleted successfully!");
                clearForm();
                searchIdField.setText("");
                currentStudentId = "";
            } else {
                showError("Student not found or could not be deleted");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            showError("Error deleting student: " + ex.getMessage());
        }
    }
    
    // ========== DATA VALIDATION METHODS ==========
    
    private boolean validateSearchId() {
        String id = searchIdField.getText().trim();
        if (id.isEmpty()) {
            showError("Please enter Student ID to search");
            searchIdField.requestFocus();
            return false;
        }
        if (!ID_PATTERN.matcher(id).matches()) {
            showError("Student ID must be 8 digits (e.g., 20260001)");
            searchIdField.requestFocus();
            return false;
        }
        return true;
    }
    
    private boolean validateForm() {
        // First Name validation
        String firstName = firstNameField.getText().trim();
        if (firstName.isEmpty()) {
            showError("First Name is required");
            firstNameField.requestFocus();
            return false;
        }
        if (!NAME_PATTERN.matcher(firstName).matches()) {
            showError("First Name should contain only letters, spaces, hyphens, or apostrophes");
            firstNameField.requestFocus();
            return false;
        }
        
        // Last Name validation
        String lastName = lastNameField.getText().trim();
        if (lastName.isEmpty()) {
            showError("Last Name is required");
            lastNameField.requestFocus();
            return false;
        }
        if (!NAME_PATTERN.matcher(lastName).matches()) {
            showError("Last Name should contain only letters, spaces, hyphens, or apostrophes");
            lastNameField.requestFocus();
            return false;
        }
        
        // Phone validation
        String phone = phoneField.getText().trim();
        if (phone.isEmpty()) {
            showError("Phone Number is required");
            phoneField.requestFocus();
            return false;
        }
        if (!PHONE_PATTERN.matcher(phone).matches()) {
            showError("Phone Number must be 10-15 digits (numbers only)");
            phoneField.requestFocus();
            return false;
        }
        
        // Email validation (if provided)
        String email = emailField.getText().trim();
        if (!email.isEmpty() && !EMAIL_PATTERN.matcher(email).matches()) {
            showError("Please enter a valid email address (e.g., name@example.com)");
            emailField.requestFocus();
            return false;
        }
        
        // Parent Phone validation (if provided)
        String parentPhone = parentPhoneField.getText().trim();
        if (!parentPhone.isEmpty() && !PHONE_PATTERN.matcher(parentPhone).matches()) {
            showError("Parent Phone must be 10-15 digits (numbers only)");
            parentPhoneField.requestFocus();
            return false;
        }
        
        return true;
    }
    
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Validation Error", JOptionPane.ERROR_MESSAGE);
    }
    
    private void showSuccess(String message) {
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Warning", JOptionPane.WARNING_MESSAGE);
    }
    
    // ========== END OF VALIDATION METHODS ==========
    
    private JButton createSmallButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(120, 30));
        return btn;
    }
    
    private void openCamera() {
        webcam = Webcam.getDefault();
        if (webcam == null) {
            showWarning("No webcam detected! Please use Upload Photo instead.");
            return;
        }
        
        webcam.setViewSize(WebcamResolution.VGA.getSize());
        WebcamPanel panel = new WebcamPanel(webcam);
        panel.setFPSDisplayed(true);
        panel.setDisplayDebugInfo(false);
        panel.setImageSizeDisplayed(true);
        
        cameraDialog = new JDialog(this, "Take Photo - Click button to capture", true);
        cameraDialog.setLayout(new BorderLayout());
        cameraDialog.add(panel, BorderLayout.CENTER);
        
        JButton captureBtn = new JButton("CAPTURE PHOTO");
        captureBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        captureBtn.setBackground(new Color(64, 93, 230));
        captureBtn.setForeground(Color.WHITE);
        captureBtn.setFocusPainted(false);
        captureBtn.addActionListener(e -> capturePhoto());
        
        JButton closeCameraBtn = new JButton("Close");
        closeCameraBtn.addActionListener(e -> closeCamera());
        
        JPanel btnPanel = new JPanel(new FlowLayout());
        btnPanel.add(captureBtn);
        btnPanel.add(closeCameraBtn);
        cameraDialog.add(btnPanel, BorderLayout.SOUTH);
        
        cameraDialog.setSize(650, 550);
        cameraDialog.setLocationRelativeTo(this);
        
        webcam.open();
        cameraDialog.setVisible(true);
    }
    
    private void capturePhoto() {
        if (webcam != null && webcam.isOpen()) {
            BufferedImage image = webcam.getImage();
            int maxSize = 200;
            int w = image.getWidth(), h = image.getHeight();
            if (w > h) { w = maxSize; h = (int)((double)image.getHeight() / image.getWidth() * maxSize); }
            else { h = maxSize; w = (int)((double)image.getWidth() / image.getHeight() * maxSize); }
            
            Image scaledImage = image.getScaledInstance(w, h, Image.SCALE_SMOOTH);
            BufferedImage compressed = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = compressed.createGraphics();
            g2d.drawImage(scaledImage, 0, 0, null);
            g2d.dispose();
            
            photoLabel.setIcon(new ImageIcon(compressed.getScaledInstance(120, 120, Image.SCALE_SMOOTH)));
            photoLabel.setText("");
            
            try {
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                ImageIO.write(compressed, "jpg", baos);
                studentPhoto = baos.toByteArray();
                if (studentPhoto.length > 300000) {
                    int newW = w / 2; int newH = h / 2;
                    Image smaller = compressed.getScaledInstance(newW, newH, Image.SCALE_SMOOTH);
                    BufferedImage finalImg = new BufferedImage(newW, newH, BufferedImage.TYPE_INT_RGB);
                    Graphics2D g = finalImg.createGraphics();
                    g.drawImage(smaller, 0, 0, null);
                    g.dispose();
                    baos = new ByteArrayOutputStream();
                    ImageIO.write(finalImg, "jpg", baos);
                    studentPhoto = baos.toByteArray();
                }
                showSuccess("Photo captured! Size: " + (studentPhoto.length / 1024.0) + " KB");
            } catch (Exception ex) { ex.printStackTrace(); }
            closeCamera();
        }
    }
    
    private void closeCamera() {
        if (webcam != null && webcam.isOpen()) webcam.close();
        if (cameraDialog != null) cameraDialog.dispose();
    }
    
    private void uploadPhoto() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("Images", "jpg", "jpeg", "png", "gif"));
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                BufferedImage original = ImageIO.read(fileChooser.getSelectedFile());
                int maxSize = 200;
                int w = original.getWidth(), h = original.getHeight();
                if (w > h) { w = maxSize; h = (int)((double)original.getHeight() / original.getWidth() * maxSize); }
                else { h = maxSize; w = (int)((double)original.getWidth() / original.getHeight() * maxSize); }
                
                Image scaled = original.getScaledInstance(w, h, Image.SCALE_SMOOTH);
                BufferedImage compressed = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
                Graphics2D g2d = compressed.createGraphics();
                g2d.drawImage(scaled, 0, 0, null);
                g2d.dispose();
                
                photoLabel.setIcon(new ImageIcon(compressed.getScaledInstance(120, 120, Image.SCALE_SMOOTH)));
                photoLabel.setText("");
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                ImageIO.write(compressed, "jpg", baos);
                studentPhoto = baos.toByteArray();
                
                if (studentPhoto.length > 300000) {
                    int newW = w / 2; int newH = h / 2;
                    Image smaller = compressed.getScaledInstance(newW, newH, Image.SCALE_SMOOTH);
                    BufferedImage finalImg = new BufferedImage(newW, newH, BufferedImage.TYPE_INT_RGB);
                    Graphics2D g = finalImg.createGraphics();
                    g.drawImage(smaller, 0, 0, null);
                    g.dispose();
                    baos = new ByteArrayOutputStream();
                    ImageIO.write(finalImg, "jpg", baos);
                    studentPhoto = baos.toByteArray();
                }
                showSuccess("Photo uploaded! Size: " + (studentPhoto.length / 1024.0) + " KB");
            } catch (Exception ex) { 
                showError("Error loading image: " + ex.getMessage()); 
            }
        }
    }
    
    private JComboBox<String> createSearchableComboBox(String[] items) {
        JComboBox<String> combo = new JComboBox<>(items);
        combo.setEditable(true);
        combo.setEditor(new BasicComboBoxEditor() {
            @Override
            public void setItem(Object item) {
                if (item != null) {
                    super.setItem(item.toString());
                }
            }
        });
        
        JTextField editor = (JTextField) combo.getEditor().getEditorComponent();
        editor.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                String text = editor.getText().toLowerCase();
                combo.hidePopup();
                combo.removeAllItems();
                for (String item : items) {
                    if (item.toLowerCase().contains(text) || text.isEmpty()) {
                        combo.addItem(item);
                    }
                }
                combo.showPopup();
                editor.setText(text);
            }
        });
        
        return combo;
    }
    
    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(140, 40));
        return button;
    }
    
    private JPanel createFooterPanel() {
        JPanel footer = new JPanel();
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(10, 20, 15, 20));
        closeBtn = createStyledButton("Close", new Color(108, 117, 125));
        closeBtn.addActionListener(e -> dispose());
        footer.add(closeBtn);
        return footer;
    }
    
    private void searchStudent() {
        if (!validateSearchId()) return;
        
        String id = searchIdField.getText().trim();
        currentStudentId = id;
        
        String sql = "SELECT * FROM students WHERE student_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                firstNameField.setText(rs.getString("first_name"));
                lastNameField.setText(rs.getString("last_name"));
                genderCombo.setSelectedItem(rs.getString("gender"));
                classCombo.setSelectedItem(rs.getString("class"));
                phoneField.setText(rs.getString("phone"));
                emailField.setText(rs.getString("email"));
                addressArea.setText(rs.getString("address"));
                
                String country = rs.getString("country");
                if (country != null && !country.isEmpty()) {
                    countryCombo.setSelectedItem(country);
                } else {
                    countryCombo.setSelectedItem("Rwanda");
                }
                
                parentNameField.setText(rs.getString("parent_name"));
                parentPhoneField.setText(rs.getString("parent_phone"));
                statusCombo.setSelectedItem(rs.getString("status"));
                
                // Load photo
                byte[] photo = rs.getBytes("photo");
                if (photo != null && photo.length > 0) {
                    ImageIcon photoIcon = new ImageIcon(photo);
                    Image scaledPhoto = photoIcon.getImage().getScaledInstance(120, 120, Image.SCALE_SMOOTH);
                    photoLabel.setIcon(new ImageIcon(scaledPhoto));
                    photoLabel.setText("");
                    studentPhoto = photo;
                } else {
                    photoLabel.setIcon(null);
                    photoLabel.setText("No Photo");
                    studentPhoto = null;
                }
                
                showSuccess("Student found!");
            } else {
                showWarning("Student not found!\nID: " + id);
                clearForm();
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            showError("Error searching: " + ex.getMessage());
        }
    }
    
    private void updateStudent() {
        String id = searchIdField.getText().trim();
        if (id.isEmpty()) {
            showError("Please search for a student first");
            return;
        }
        
        if (!validateForm()) return;
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to update this student?", 
            "Confirm Update", 
            JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        
        String sql = "UPDATE students SET first_name=?, last_name=?, gender=?, class=?, phone=?, email=?, address=?, country=?, parent_name=?, parent_phone=?, status=?, photo=? WHERE student_id=?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, firstNameField.getText().trim());
            ps.setString(2, lastNameField.getText().trim());
            ps.setString(3, (String) genderCombo.getSelectedItem());
            ps.setString(4, (String) classCombo.getSelectedItem());
            ps.setString(5, phoneField.getText().trim());
            ps.setString(6, emailField.getText().trim());
            ps.setString(7, addressArea.getText().trim());
            ps.setString(8, (String) countryCombo.getSelectedItem());
            ps.setString(9, parentNameField.getText().trim());
            ps.setString(10, parentPhoneField.getText().trim());
            ps.setString(11, (String) statusCombo.getSelectedItem());
            ps.setBytes(12, studentPhoto);
            ps.setString(13, id);
            
            int result = ps.executeUpdate();
            if (result > 0) {
                Dashboard.addActivitySimple("update", "Student updated: " + id);
                showSuccess("Student updated successfully!");
                clearForm();
                searchIdField.setText("");
                currentStudentId = "";
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            showError("Error updating: " + ex.getMessage());
        }
    }
    
    private void clearForm() {
        searchIdField.setText("");
        firstNameField.setText("");
        lastNameField.setText("");
        genderCombo.setSelectedIndex(0);
        classCombo.setSelectedIndex(0);
        phoneField.setText("");
        emailField.setText("");
        addressArea.setText("");
        countryCombo.setSelectedItem("Rwanda");
        parentNameField.setText("");
        parentPhoneField.setText("");
        statusCombo.setSelectedIndex(0);
        photoLabel.setIcon(null);
        photoLabel.setText("No Photo");
        studentPhoto = null;
        currentStudentId = "";
    }
    
    private void applyTheme(ThemeManager.ThemeColors colors) {
        if (contentCard != null) {
            contentCard.setBackground(colors.cardBackground);
            updateComponentColors(contentCard, colors);
        }
        repaint();
    }
    
    private void updateComponentColors(Container container, ThemeManager.ThemeColors colors) {
        for (Component comp : container.getComponents()) {
            if (comp instanceof JLabel) {
                JLabel label = (JLabel) comp;
                if (label.getText().contains(":")) {
                    label.setForeground(colors.cardTextColor);
                }
            } else if (comp instanceof JTextField) {
                ((JTextField) comp).setBackground(colors.inputBackground);
                ((JTextField) comp).setForeground(colors.inputTextColor);
            } else if (comp instanceof JTextArea) {
                ((JTextArea) comp).setBackground(colors.inputBackground);
                ((JTextArea) comp).setForeground(colors.inputTextColor);
            } else if (comp instanceof JComboBox) {
                ((JComboBox<?>) comp).setBackground(colors.inputBackground);
                ((JComboBox<?>) comp).setForeground(colors.inputTextColor);
            } else if (comp instanceof JPanel) {
                ((JPanel) comp).setBackground(colors.cardBackground);
                updateComponentColors((Container) comp, colors);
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