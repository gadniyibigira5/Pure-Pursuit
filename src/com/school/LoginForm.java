package com.school;

import javax.swing.*;
import javax.swing.border.*;
import com.formdev.flatlaf.FlatLightLaf;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.sql.*;
import java.util.prefs.Preferences;

public class LoginForm extends JFrame implements LanguageManager.LanguageChangeListener {
    // Login fields
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JToggleButton showPasswordBtn;
    private JCheckBox rememberMeCheckbox;
    private JButton loginBtn;
    private JLabel capsLockLabel;
    private JLabel appTitleLabel;
    private JLabel titleLabel;
    
    // Sign Up fields
    private JTextField signupFullNameField;
    private JTextField signupUsernameField;
    private JTextField signupEmailField;
    private JPasswordField signupPasswordField;
    private JPasswordField signupConfirmPasswordField;
    private JLabel passwordStrengthLabel;
    private JButton signupBtn;
    
    // Common
    private JPanel loginPanel;
    private JScrollPane signupScrollPane;
    private JPanel signupContentPanel;
    private boolean isLoginMode = true;
    
    private static int loginAttempts = 0;
    private static final int MAX_ATTEMPTS = 3;
    private static final long LOCK_DURATION = 300000;
    private static long lockUntil = 0;
    private Preferences prefs;
    private JPanel backgroundPanel;
    private JPanel cardPanel;
    private ThemeManager.ThemeChangeListener themeListener;
    
    public LoginForm() {
        prefs = Preferences.userNodeForPackage(LoginForm.class);
        
        setTitle("Student Management System");
        setSize(420, 580);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        
        createUsersTable();
        
        backgroundPanel = new BackgroundPanel();
        backgroundPanel.setLayout(new GridBagLayout());
        
        cardPanel = createGlassCardPanel();
        backgroundPanel.add(cardPanel);
        setContentPane(backgroundPanel);
        
        setupLoginPanel();
        setupSignupPanel();
        
        showLoginPanel();
        
        setupEventListeners();
        loadSavedCredentials();
        getRootPane().setDefaultButton(loginBtn);
        checkCapsLock();
        
        ThemeManager.loadThemeFromDatabase();
        applyTheme(ThemeManager.getCurrentColors());
        
        themeListener = colors -> applyTheme(colors);
        ThemeManager.addThemeChangeListener(themeListener);
        
        // IMPORTANT: Listen for language changes
        LanguageManager.loadLanguageFromDatabase();
        LanguageManager.addLanguageChangeListener(this);
        updateUILanguage();
    }
    
    @Override
    public void onLanguageChanged() {
        updateUILanguage();
    }
    
    private void updateUILanguage() {
        // Update title label
        if (appTitleLabel != null) {
            appTitleLabel.setText("Student MS");
        }
        if (titleLabel != null) {
            titleLabel.setText(isLoginMode ? "WELCOME BACK" : "CREATE ACCOUNT");
        }
        
        // Update button texts
        if (loginBtn != null) loginBtn.setText("LOG IN");
        if (signupBtn != null) signupBtn.setText("SIGN UP");
        if (rememberMeCheckbox != null) rememberMeCheckbox.setText("Remember me");
        
        // Update signup link texts
        updateLoginPanelText();
        updateSignupPanelText();
        
        revalidate();
        repaint();
    }
    
    private void updateLoginPanelText() {
        // The login panel will be recreated when toggling
        // For dynamic updates, we can refresh the panel
        if (isLoginMode && loginPanel != null) {
            // Refresh would require rebuilding - simpler approach is to retoggle
        }
    }
    
    private void updateSignupPanelText() {
        // Similar
    }
    
    private void createUsersTable() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS users (" +
                "id INT PRIMARY KEY AUTO_INCREMENT, " +
                "username VARCHAR(50) UNIQUE NOT NULL, " +
                "password VARCHAR(255) NOT NULL, " +
                "full_name VARCHAR(100), " +
                "email VARCHAR(100), " +
                "role VARCHAR(20) DEFAULT 'admin', " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ")");
            
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
    
    private void setupLoginPanel() {
        loginPanel = new JPanel(new GridBagLayout());
        loginPanel.setOpaque(false);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 0, 6, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        
        // Username
        gbc.gridy = 0;
        JLabel userLabel = new JLabel("USERNAME");
        userLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        userLabel.setForeground(new Color(100, 100, 100));
        loginPanel.add(userLabel, gbc);
        
        gbc.gridy = 1;
        usernameField = createCompactTextField();
        loginPanel.add(usernameField, gbc);
        
        // Password
        gbc.gridy = 2;
        JLabel passLabel = new JLabel("PASSWORD");
        passLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        passLabel.setForeground(new Color(100, 100, 100));
        loginPanel.add(passLabel, gbc);
        
        gbc.gridy = 3;
        JPanel passwordWrapper = new JPanel(new BorderLayout(5, 0));
        passwordWrapper.setOpaque(false);
        passwordField = createCompactPasswordField();
        showPasswordBtn = createCompactEyeButton();
        passwordWrapper.add(passwordField, BorderLayout.CENTER);
        passwordWrapper.add(showPasswordBtn, BorderLayout.EAST);
        loginPanel.add(passwordWrapper, gbc);
        
        // Caps Lock
        gbc.gridy = 4;
        capsLockLabel = new JLabel("Caps Lock is on");
        capsLockLabel.setFont(new Font("Segoe UI", Font.PLAIN, 9));
        capsLockLabel.setForeground(new Color(220, 53, 69));
        capsLockLabel.setVisible(false);
        JPanel capsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        capsPanel.setOpaque(false);
        capsPanel.add(capsLockLabel);
        loginPanel.add(capsPanel, gbc);
        
        // Remember Me
        gbc.gridy = 5;
        gbc.insets = new Insets(5, 0, 5, 0);
        JPanel rowPanel = new JPanel(new BorderLayout());
        rowPanel.setOpaque(false);
        rememberMeCheckbox = new JCheckBox("Remember me");
        rememberMeCheckbox.setOpaque(false);
        rememberMeCheckbox.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        rowPanel.add(rememberMeCheckbox, BorderLayout.WEST);
        loginPanel.add(rowPanel, gbc);
        
        // Login Button
        gbc.gridy = 6;
        gbc.insets = new Insets(15, 0, 5, 0);
        loginBtn = createGradientButton("LOG IN");
        loginPanel.add(loginBtn, gbc);
        
        // Toggle text
        gbc.gridy = 7;
        gbc.insets = new Insets(10, 0, 5, 0);
        JPanel togglePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        togglePanel.setOpaque(false);
        
        JLabel noAccountLabel = new JLabel("Don't have an account?");
        noAccountLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        noAccountLabel.setForeground(new Color(120, 120, 120));
        
        JLabel signupLink = new JLabel("Sign up");
        signupLink.setFont(new Font("Segoe UI", Font.BOLD, 11));
        signupLink.setForeground(new Color(64, 93, 230));
        signupLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        signupLink.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { showSignupPanel(); }
            public void mouseEntered(MouseEvent e) { signupLink.setForeground(new Color(88, 28, 135)); }
            public void mouseExited(MouseEvent e) { signupLink.setForeground(new Color(64, 93, 230)); }
        });
        
        togglePanel.add(noAccountLabel);
        togglePanel.add(signupLink);
        loginPanel.add(togglePanel, gbc);
    }
    
    private void setupSignupPanel() {
        signupContentPanel = new JPanel(new GridBagLayout());
        signupContentPanel.setOpaque(false);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 0, 5, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        
        // Full Name
        gbc.gridy = 0;
        JLabel nameLabel = new JLabel("FULL NAME");
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        nameLabel.setForeground(new Color(100, 100, 100));
        signupContentPanel.add(nameLabel, gbc);
        
        gbc.gridy = 1;
        signupFullNameField = createCompactTextField();
        signupContentPanel.add(signupFullNameField, gbc);
        
        // Username
        gbc.gridy = 2;
        JLabel userLabel = new JLabel("USERNAME");
        userLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        userLabel.setForeground(new Color(100, 100, 100));
        signupContentPanel.add(userLabel, gbc);
        
        gbc.gridy = 3;
        signupUsernameField = createCompactTextField();
        signupContentPanel.add(signupUsernameField, gbc);
        
        // Email
        gbc.gridy = 4;
        JLabel emailLabel = new JLabel("EMAIL (optional)");
        emailLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        emailLabel.setForeground(new Color(100, 100, 100));
        signupContentPanel.add(emailLabel, gbc);
        
        gbc.gridy = 5;
        signupEmailField = createCompactTextField();
        signupContentPanel.add(signupEmailField, gbc);
        
        // Password
        gbc.gridy = 6;
        JLabel passLabel = new JLabel("PASSWORD");
        passLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        passLabel.setForeground(new Color(100, 100, 100));
        signupContentPanel.add(passLabel, gbc);
        
        gbc.gridy = 7;
        signupPasswordField = createCompactPasswordField();
        signupContentPanel.add(signupPasswordField, gbc);
        
        // Password strength
        gbc.gridy = 8;
        passwordStrengthLabel = new JLabel("");
        passwordStrengthLabel.setFont(new Font("Segoe UI", Font.ITALIC, 10));
        signupContentPanel.add(passwordStrengthLabel, gbc);
        
        // Confirm Password
        gbc.gridy = 9;
        JLabel confirmLabel = new JLabel("CONFIRM PASSWORD");
        confirmLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        confirmLabel.setForeground(new Color(100, 100, 100));
        signupContentPanel.add(confirmLabel, gbc);
        
        gbc.gridy = 10;
        signupConfirmPasswordField = createCompactPasswordField();
        signupContentPanel.add(signupConfirmPasswordField, gbc);
        
        // Sign Up Button
        gbc.gridy = 11;
        gbc.insets = new Insets(15, 0, 5, 0);
        signupBtn = createGradientButton("SIGN UP");
        signupContentPanel.add(signupBtn, gbc);
        
        // Toggle text
        gbc.gridy = 12;
        gbc.insets = new Insets(10, 0, 15, 0);
        JPanel togglePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        togglePanel.setOpaque(false);
        
        JLabel haveAccountLabel = new JLabel("Already have an account?");
        haveAccountLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        haveAccountLabel.setForeground(new Color(120, 120, 120));
        
        JLabel loginLink = new JLabel("Log in");
        loginLink.setFont(new Font("Segoe UI", Font.BOLD, 11));
        loginLink.setForeground(new Color(64, 93, 230));
        loginLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginLink.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { showLoginPanel(); }
            public void mouseEntered(MouseEvent e) { loginLink.setForeground(new Color(88, 28, 135)); }
            public void mouseExited(MouseEvent e) { loginLink.setForeground(new Color(64, 93, 230)); }
        });
        
        togglePanel.add(haveAccountLabel);
        togglePanel.add(loginLink);
        signupContentPanel.add(togglePanel, gbc);
        
        signupScrollPane = new JScrollPane(signupContentPanel);
        signupScrollPane.setOpaque(false);
        signupScrollPane.getViewport().setOpaque(false);
        signupScrollPane.setBorder(null);
        signupScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        
        signupPasswordField.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                String password = new String(signupPasswordField.getPassword());
                updatePasswordStrength(password);
            }
        });
        
        signupBtn.addActionListener(e -> performSignUp());
    }
    
    private void updatePasswordStrength(String password) {
        if (password.isEmpty()) {
            passwordStrengthLabel.setText("");
            return;
        }
        if (password.length() < 4) {
            passwordStrengthLabel.setText("Too short (min 4 chars)");
            passwordStrengthLabel.setForeground(new Color(220, 53, 69));
        } else if (password.length() < 6) {
            passwordStrengthLabel.setText("Weak");
            passwordStrengthLabel.setForeground(new Color(220, 53, 69));
        } else if (password.length() < 8) {
            passwordStrengthLabel.setText("Medium");
            passwordStrengthLabel.setForeground(new Color(255, 193, 7));
        } else if (password.matches(".*[A-Z].*") && password.matches(".*[0-9].*") && password.matches(".*[!@#$%^&*].*")) {
            passwordStrengthLabel.setText("Strong");
            passwordStrengthLabel.setForeground(new Color(46, 125, 50));
        } else {
            passwordStrengthLabel.setText("Good");
            passwordStrengthLabel.setForeground(new Color(46, 125, 50));
        }
    }
    
    private void showLoginPanel() {
        isLoginMode = true;
        if (titleLabel != null) titleLabel.setText("WELCOME BACK");
        cardPanel.removeAll();
        cardPanel.add(loginPanel, BorderLayout.CENTER);
        cardPanel.revalidate();
        cardPanel.repaint();
        getRootPane().setDefaultButton(loginBtn);
        clearFields();
    }
    
    private void showSignupPanel() {
        isLoginMode = false;
        if (titleLabel != null) titleLabel.setText("CREATE ACCOUNT");
        cardPanel.removeAll();
        cardPanel.add(signupScrollPane, BorderLayout.CENTER);
        cardPanel.revalidate();
        cardPanel.repaint();
        getRootPane().setDefaultButton(signupBtn);
        clearSignupFields();
    }
    
    private void performSignUp() {
        String fullName = signupFullNameField.getText().trim();
        String username = signupUsernameField.getText().trim();
        String email = signupEmailField.getText().trim();
        String password = new String(signupPasswordField.getPassword());
        String confirmPassword = new String(signupConfirmPasswordField.getPassword());
        
        if (fullName.isEmpty() || username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all required fields", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("INSERT INTO users (username, password, full_name, email, role) VALUES (?, ?, ?, ?, 'admin')")) {
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, fullName);
            ps.setString(4, email);
            ps.executeUpdate();
            
            JOptionPane.showMessageDialog(this, "Account created successfully!\nPlease login.", "Success", JOptionPane.INFORMATION_MESSAGE);
            showLoginPanel();
            usernameField.setText(username);
            
        } catch (SQLException ex) {
            if (ex.getMessage().contains("Duplicate")) {
                JOptionPane.showMessageDialog(this, "Username already exists!", "Error", JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Error creating account", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private JPanel createGlassCardPanel() {
        JPanel card = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                ThemeManager.ThemeColors colors = ThemeManager.getCurrentColors();
                g2d.setColor(colors.cardBackground);
                g2d.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 20, 20));
                g2d.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));
        card.setPreferredSize(new Dimension(320, 480));
        
        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        
        appTitleLabel = new JLabel("Student MS");
        appTitleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        ThemeManager.ThemeColors colors = ThemeManager.getCurrentColors();
        appTitleLabel.setForeground(colors.primaryColor);
        appTitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        titleLabel = new JLabel("WELCOME BACK");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        titleLabel.setForeground(new Color(80, 80, 80));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        titlePanel.add(appTitleLabel);
        titlePanel.add(Box.createVerticalStrut(5));
        titlePanel.add(titleLabel);
        
        card.add(titlePanel, BorderLayout.NORTH);
        
        return card;
    }
    
    private JTextField createCompactTextField() {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBackground(new Color(248, 249, 250));
        field.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(10),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        field.setPreferredSize(new Dimension(0, 38));
        return field;
    }
    
    private JPasswordField createCompactPasswordField() {
        JPasswordField field = new JPasswordField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBackground(new Color(248, 249, 250));
        field.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(10),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        field.setPreferredSize(new Dimension(0, 38));
        return field;
    }
    
    private JToggleButton createCompactEyeButton() {
        JToggleButton eyeBtn = new JToggleButton("👁");
        eyeBtn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        eyeBtn.setFocusPainted(false);
        eyeBtn.setBorderPainted(false);
        eyeBtn.setContentAreaFilled(false);
        eyeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        eyeBtn.setForeground(new Color(120, 120, 120));
        eyeBtn.setPreferredSize(new Dimension(35, 38));
        
        eyeBtn.addActionListener(e -> {
            if (eyeBtn.isSelected()) {
                passwordField.setEchoChar((char) 0);
                eyeBtn.setText("🙈");
            } else {
                passwordField.setEchoChar('•');
                eyeBtn.setText("👁");
            }
        });
        
        return eyeBtn;
    }
    
    private JButton createGradientButton(String text) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                ThemeManager.ThemeColors colors = ThemeManager.getCurrentColors();
                GradientPaint gp = new GradientPaint(0, 0, colors.primaryColor, getWidth(), 0, colors.secondaryColor);
                g2d.setPaint(gp);
                g2d.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 25, 25));
                g2d.setColor(Color.WHITE);
                g2d.setFont(getFont());
                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2d.drawString(getText(), x, y);
                g2d.dispose();
            }
        };
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(0, 40));
        return button;
    }
    
    class RoundedBorder extends AbstractBorder {
        private int radius;
        RoundedBorder(int radius) { this.radius = radius; }
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(new Color(220, 220, 220));
            g2d.draw(new RoundRectangle2D.Float(x, y, width - 1, height - 1, radius, radius));
            g2d.dispose();
        }
        public Insets getBorderInsets(Component c) { return new Insets(radius/2, radius/2, radius/2, radius/2); }
    }
    
    class BackgroundPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            int width = getWidth();
            int height = getHeight();
            ThemeManager.ThemeColors colors = ThemeManager.getCurrentColors();
            GradientPaint gp1 = new GradientPaint(0, 0, colors.primaryColor, width, height, colors.secondaryColor);
            g2d.setPaint(gp1);
            g2d.fillRect(0, 0, width, height);
            GradientPaint gp2 = new GradientPaint(0, height/2, colors.accentColor, width, 0, 
                new Color(colors.accentColor.getRed(), colors.accentColor.getGreen(), colors.accentColor.getBlue(), 180));
            g2d.setPaint(gp2);
            g2d.fillRect(0, 0, width, height);
            g2d.dispose();
        }
    }
    
    private void setupEventListeners() {
        loginBtn.addActionListener(e -> login());
        KeyboardFocusManager.getCurrentKeyboardFocusManager()
            .addKeyEventDispatcher(event -> {
                if (event.getID() == KeyEvent.KEY_PRESSED) {
                    checkCapsLock();
                }
                return false;
            });
        passwordField.addActionListener(e -> login());
        usernameField.addActionListener(e -> passwordField.requestFocus());
    }
    
    private void checkCapsLock() {
        capsLockLabel.setVisible(Toolkit.getDefaultToolkit().getLockingKeyState(KeyEvent.VK_CAPS_LOCK));
    }
    
    private void loadSavedCredentials() {
        String savedUsername = prefs.get("saved_username", "");
        String savedPassword = prefs.get("saved_password", "");
        if (!savedUsername.isEmpty() && !savedPassword.isEmpty()) {
            usernameField.setText(savedUsername);
            passwordField.setText(savedPassword);
            rememberMeCheckbox.setSelected(true);
        }
    }
    
    private void saveCredentials(String username, String password) {
        if (rememberMeCheckbox.isSelected()) {
            prefs.put("saved_username", username);
            prefs.put("saved_password", password);
        } else {
            prefs.remove("saved_username");
            prefs.remove("saved_password");
        }
    }
    
    private void clearFields() {
        usernameField.setText("");
        passwordField.setText("");
        usernameField.requestFocus();
    }
    
    private void clearSignupFields() {
        signupFullNameField.setText("");
        signupUsernameField.setText("");
        signupEmailField.setText("");
        signupPasswordField.setText("");
        signupConfirmPasswordField.setText("");
        passwordStrengthLabel.setText("");
    }
    
    private boolean isLocked() {
        if (System.currentTimeMillis() < lockUntil) {
            long remainingSeconds = (lockUntil - System.currentTimeMillis()) / 1000;
            JOptionPane.showMessageDialog(this,
                "Too many failed attempts!\nAccount locked for " + remainingSeconds + " seconds.",
                "Account Locked", JOptionPane.WARNING_MESSAGE);
            return true;
        }
        return false;
    }
    
    private void login() {
        if (isLocked()) return;
        
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        
        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter username", "Error", JOptionPane.ERROR_MESSAGE);
            usernameField.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter password", "Error", JOptionPane.ERROR_MESSAGE);
            passwordField.requestFocus();
            return;
        }
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM users WHERE username=? AND password=?");
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                loginAttempts = 0;
                saveCredentials(username, password);
                
                Dashboard dashboard = new Dashboard();
                dashboard.setVisible(true);
                dispose();
            } else {
                loginAttempts++;
                int remainingAttempts = MAX_ATTEMPTS - loginAttempts;
                
                if (remainingAttempts <= 0) {
                    lockUntil = System.currentTimeMillis() + LOCK_DURATION;
                    JOptionPane.showMessageDialog(this, "Too many failed attempts!\nAccount locked for 5 minutes.", "Locked", JOptionPane.WARNING_MESSAGE);
                    loginAttempts = 0;
                    clearFields();
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid username or password!\n" + remainingAttempts + " attempt(s) remaining.", "Error", JOptionPane.ERROR_MESSAGE);
                    passwordField.setText("");
                    passwordField.requestFocus();
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database connection error!\nPlease check if MySQL is running.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void applyTheme(ThemeManager.ThemeColors colors) {
        backgroundPanel.repaint();
        if (cardPanel != null) cardPanel.repaint();
        if (loginBtn != null) loginBtn.repaint();
        if (signupBtn != null) signupBtn.repaint();
        if (appTitleLabel != null) appTitleLabel.setForeground(colors.primaryColor);
        revalidate();
        repaint();
    }
    
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}