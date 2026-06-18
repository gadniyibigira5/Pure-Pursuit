package com.school;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.sql.*;

public class Settings extends JFrame implements LanguageManager.LanguageChangeListener {
    private JPanel mainPanel;
    private JPanel contentPanel;
    private JComboBox<String> languageCombo;
    private JPasswordField currentPasswordField;
    private JPasswordField newPasswordField;
    private JPasswordField confirmPasswordField;
    private JTextField usernameField;
    private JTextField fullNameField;
    private JTextField emailField;
    private JCheckBox emailNotificationsCheck;
    private JCheckBox activityNotificationsCheck;
    private String currentUsername;
    private JLabel avatarLabel;
    private JLabel titleLabel;
    private JPanel profileCard;
    private JPanel appearanceCard;
    private JPanel securityCard;
    private JPanel preferencesCard;
    private JPanel sidebarPanel;
    
    public Settings() {
        setTitle("Settings");
        setSize(900, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        
        currentUsername = "admin";
        
        // Main panel with gradient background
        mainPanel = new JPanel(new BorderLayout()) {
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
        
        // Header
        JPanel headerPanel = createHeaderPanel();
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        // Sidebar navigation
        sidebarPanel = createSidebarPanel();
        
        // Content area
        contentPanel = new JPanel(new CardLayout());
        contentPanel.setOpaque(false);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Create all settings pages
        createProfilePage();
        createAppearancePage();
        createSecurityPage();
        createPreferencesPage();
        
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, sidebarPanel, contentPanel);
        splitPane.setOpaque(false);
        splitPane.setBorder(null);
        splitPane.setDividerSize(0);
        splitPane.setResizeWeight(0.25);
        
        mainPanel.add(splitPane, BorderLayout.CENTER);
        
        add(mainPanel);
        
        // Load user data
        loadUserData();
        
        // Apply theme
        applyThemeToWindow(ThemeManager.getCurrentColors());
        
        // Listen for theme changes
        ThemeManager.addThemeChangeListener(colors -> applyThemeToWindow(colors));
        
        // Listen for language changes
        LanguageManager.addLanguageChangeListener(this);
        updateUILanguage();
        
        // Load saved language preference
        LanguageManager.loadLanguageFromDatabase();
    }
    
    @Override
    public void onLanguageChanged() {
        updateUILanguage();
        SwingUtilities.updateComponentTreeUI(this);
        revalidate();
        repaint();
    }
    
    private void updateUILanguage() {
        if (titleLabel != null) titleLabel.setText(LanguageManager.get("settings_title"));
        updateSidebarMenu();
        updateProfilePage();
        updateAppearancePage();
        updateSecurityPage();
        updatePreferencesPage();
        SwingUtilities.updateComponentTreeUI(this);
    }
    
    private void updateSidebarMenu() {
        if (sidebarPanel != null) {
            sidebarPanel.removeAll();
            String[][] menuItems = {
                {"👤", LanguageManager.get("profile"), "profile"},
                {"🎨", LanguageManager.get("appearance"), "appearance"},
                {"🔒", LanguageManager.get("security"), "security"},
                {"⚙️", LanguageManager.get("preferences"), "preferences"}
            };
            for (String[] item : menuItems) {
                JPanel menuItem = createSidebarMenuItem(item[0], item[1], item[2]);
                sidebarPanel.add(menuItem);
                sidebarPanel.add(Box.createVerticalStrut(5));
                menuItem.addMouseListener(new MouseAdapter() {
                    public void mouseClicked(MouseEvent e) {
                        CardLayout cl = (CardLayout) contentPanel.getLayout();
                        cl.show(contentPanel, item[2]);
                    }
                });
            }
            sidebarPanel.revalidate();
            sidebarPanel.repaint();
        }
    }
    
    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(20, 25, 10, 25));
        
        titleLabel = new JLabel(LanguageManager.get("settings_title"));
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setForeground(Color.WHITE);
        
        header.add(titleLabel, BorderLayout.WEST);
        
        return header;
    }
    
    private JPanel createSidebarPanel() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setOpaque(false);
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 10));
        sidebar.setPreferredSize(new Dimension(220, 0));
        
        String[][] menuItems = {
            {"👤", LanguageManager.get("profile"), "profile"},
            {"🎨", LanguageManager.get("appearance"), "appearance"},
            {"🔒", LanguageManager.get("security"), "security"},
            {"⚙️", LanguageManager.get("preferences"), "preferences"}
        };
        
        for (String[] item : menuItems) {
            JPanel menuItem = createSidebarMenuItem(item[0], item[1], item[2]);
            sidebar.add(menuItem);
            sidebar.add(Box.createVerticalStrut(5));
            menuItem.addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) {
                    CardLayout cl = (CardLayout) contentPanel.getLayout();
                    cl.show(contentPanel, item[2]);
                }
            });
        }
        
        return sidebar;
    }
    
    private JPanel createSidebarMenuItem(String icon, String text, String action) {
        JPanel item = new JPanel(new BorderLayout(10, 0));
        item.setOpaque(false);
        item.setCursor(new Cursor(Cursor.HAND_CURSOR));
        item.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));
        
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        iconLabel.setForeground(Color.WHITE);
        
        JLabel textLabel = new JLabel(text);
        textLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        textLabel.setForeground(Color.WHITE);
        
        item.add(iconLabel, BorderLayout.WEST);
        item.add(textLabel, BorderLayout.CENTER);
        
        item.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                item.setBackground(new Color(255, 255, 255, 40));
                item.setOpaque(true);
                item.repaint();
            }
            public void mouseExited(MouseEvent e) {
                item.setBackground(null);
                item.setOpaque(false);
                item.repaint();
            }
        });
        
        return item;
    }
    
    private void createProfilePage() {
        JPanel page = new JPanel(new BorderLayout());
        page.setOpaque(false);
        
        JPanel card = createGlassCard();
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(25, 30, 30, 30));
        
        // Avatar section
        JPanel avatarSection = new JPanel(new FlowLayout(FlowLayout.CENTER));
        avatarSection.setOpaque(false);
        avatarSection.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        
        avatarLabel = new JLabel();
        avatarLabel.setPreferredSize(new Dimension(80, 80));
        avatarLabel.setHorizontalAlignment(SwingConstants.CENTER);
        avatarLabel.setVerticalAlignment(SwingConstants.CENTER);
        avatarLabel.setFont(new Font("Segoe UI", Font.PLAIN, 40));
        avatarLabel.setText("👤");
        avatarLabel.setBorder(BorderFactory.createLineBorder(new Color(64, 93, 230), 3));
        
        JButton changeAvatarBtn = new JButton(LanguageManager.get("upload"));
        changeAvatarBtn.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        changeAvatarBtn.setFocusPainted(false);
        changeAvatarBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        JPanel avatarBtnPanel = new JPanel(new FlowLayout());
        avatarBtnPanel.setOpaque(false);
        avatarBtnPanel.add(changeAvatarBtn);
        
        JPanel avatarWrapper = new JPanel(new BorderLayout());
        avatarWrapper.setOpaque(false);
        avatarWrapper.add(avatarLabel, BorderLayout.NORTH);
        avatarWrapper.add(avatarBtnPanel, BorderLayout.CENTER);
        avatarSection.add(avatarWrapper);
        card.add(avatarSection, BorderLayout.NORTH);
        
        // Form fields
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        
        // Full Name
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel nameLabel = new JLabel(LanguageManager.get("full_name"));
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        formPanel.add(nameLabel, gbc);
        
        gbc.gridy = 1;
        fullNameField = new JTextField();
        fullNameField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        formPanel.add(fullNameField, gbc);
        
        // Username
        gbc.gridy = 2;
        JLabel userLabel = new JLabel(LanguageManager.get("username"));
        userLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        formPanel.add(userLabel, gbc);
        
        gbc.gridy = 3;
        usernameField = new JTextField();
        usernameField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        formPanel.add(usernameField, gbc);
        
        // Email
        gbc.gridy = 4;
        JLabel emailLabel = new JLabel(LanguageManager.get("email_address"));
        emailLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        formPanel.add(emailLabel, gbc);
        
        gbc.gridy = 5;
        emailField = new JTextField();
        emailField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        formPanel.add(emailField, gbc);
        
        // Save button
        gbc.gridy = 6;
        JButton saveProfileBtn = new JButton(LanguageManager.get("save_changes"));
        saveProfileBtn.setBackground(new Color(64, 93, 230));
        saveProfileBtn.setForeground(Color.WHITE);
        saveProfileBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        saveProfileBtn.setFocusPainted(false);
        saveProfileBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        saveProfileBtn.setPreferredSize(new Dimension(150, 40));
        saveProfileBtn.addActionListener(e -> updateProfile());
        formPanel.add(saveProfileBtn, gbc);
        
        card.add(formPanel, BorderLayout.CENTER);
        page.add(card, BorderLayout.CENTER);
        contentPanel.add(page, "profile");
        profileCard = card;
    }
    
    private void updateProfilePage() {
        if (profileCard != null) {
            updateLabelsInContainer(profileCard);
        }
    }
    
    private void updateLabelsInContainer(Container container) {
        ThemeManager.ThemeColors colors = ThemeManager.getCurrentColors();
        for (Component comp : container.getComponents()) {
            if (comp instanceof JLabel) {
                JLabel label = (JLabel) comp;
                String text = label.getText();
                if (text.equals("Full Name") || text.equals("Izina ryuzuye") || text.equals("Nom complet")) {
                    label.setText(LanguageManager.get("full_name"));
                } else if (text.equals("Username") || text.equals("Izina ryakoresha") || text.equals("Nom d'utilisateur")) {
                    label.setText(LanguageManager.get("username"));
                } else if (text.equals("Email Address") || text.equals("Imeri") || text.equals("Adresse email")) {
                    label.setText(LanguageManager.get("email_address"));
                }
                label.setForeground(colors.labelColor);
            } else if (comp instanceof JButton) {
                JButton btn = (JButton) comp;
                if (btn.getText().equals("Save Changes") || btn.getText().equals("Bika impinduka") || btn.getText().equals("Enregistrer")) {
                    btn.setText(LanguageManager.get("save_changes"));
                }
                btn.setBackground(colors.buttonColor);
                btn.setForeground(colors.textColor);
            } else if (comp instanceof JTextField) {
                ((JTextField) comp).setBackground(colors.inputBackground);
                ((JTextField) comp).setForeground(colors.inputTextColor);
            } else if (comp instanceof JPanel) {
                updateLabelsInContainer((JPanel) comp);
            }
        }
    }
    
    private void createAppearancePage() {
        JPanel page = new JPanel(new BorderLayout());
        page.setOpaque(false);
        
        JPanel card = createGlassCard();
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(25, 30, 30, 30));
        
        // Theme selector
        JPanel themeSection = new JPanel(new BorderLayout());
        themeSection.setOpaque(false);
        themeSection.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        
        JLabel themeLabel = new JLabel(LanguageManager.get("select_theme"));
        themeLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        themeSection.add(themeLabel, BorderLayout.NORTH);
        
        JPanel themeOptions = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 15));
        themeOptions.setOpaque(false);
        
        JPanel defaultThemeCard = createThemePreviewCard(LanguageManager.get("default_theme"), new Color(64, 93, 230), new Color(88, 28, 135), ThemeManager.THEME_DEFAULT);
        JPanel darkThemeCard = createThemePreviewCard(LanguageManager.get("dark_theme"), new Color(45, 45, 60), new Color(35, 35, 50), ThemeManager.THEME_DARK);
        JPanel inesThemeCard = createThemePreviewCard(LanguageManager.get("ines_theme"), new Color(46, 125, 50), new Color(251, 192, 45), ThemeManager.THEME_INES);
        
        themeOptions.add(defaultThemeCard);
        themeOptions.add(darkThemeCard);
        themeOptions.add(inesThemeCard);
        
        themeSection.add(themeOptions, BorderLayout.CENTER);
        card.add(themeSection, BorderLayout.CENTER);
        
        page.add(card, BorderLayout.CENTER);
        contentPanel.add(page, "appearance");
        appearanceCard = card;
    }
    
   private JPanel createThemePreviewCard(String name, Color color1, Color color2, String themeId) {
    ThemeManager.ThemeColors colors = ThemeManager.getCurrentColors();
    JPanel card = new JPanel(new BorderLayout());
    card.setPreferredSize(new Dimension(160, 100));
    card.setCursor(new Cursor(Cursor.HAND_CURSOR));
    card.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(colors.borderColor, 1),
        BorderFactory.createEmptyBorder(10, 10, 10, 10)
    ));
    
    JPanel preview = new JPanel() {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            GradientPaint gp = new GradientPaint(0, 0, color1, getWidth(), getHeight(), color2);
            g2d.setPaint(gp);
            g2d.fillRect(0, 0, getWidth(), getHeight());
            g2d.dispose();
        }
    };
    preview.setPreferredSize(new Dimension(140, 60));
    
    JLabel nameLabel = new JLabel(name);
    nameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
    nameLabel.setHorizontalAlignment(SwingConstants.CENTER);
    nameLabel.setForeground(colors.labelColor);
    
    card.add(preview, BorderLayout.CENTER);
    card.add(nameLabel, BorderLayout.SOUTH);
    
    // Highlight current theme
    if (themeId.equals(ThemeManager.getCurrentTheme())) {
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(colors.primaryColor, 3),
            BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));
    }
    
    card.addMouseListener(new MouseAdapter() {
        public void mouseClicked(MouseEvent e) {
            ThemeManager.setTheme(themeId);
        }
        public void mouseEntered(MouseEvent e) {
            card.setBackground(new Color(200, 200, 200, 50));
        }
        public void mouseExited(MouseEvent e) {
            card.setBackground(null);
        }
    });
    
    return card;
}
    
    private void updateAppearancePage() {
        if (appearanceCard != null) {
            Component[] components = appearanceCard.getComponents();
            ThemeManager.ThemeColors colors = ThemeManager.getCurrentColors();
            for (Component comp : components) {
                if (comp instanceof JPanel) {
                    JPanel panel = (JPanel) comp;
                    if (panel.getComponentCount() > 0 && panel.getComponent(0) instanceof JLabel) {
                        JLabel label = (JLabel) panel.getComponent(0);
                        label.setText(LanguageManager.get("select_theme"));
                        label.setForeground(colors.labelColor);
                    }
                }
            }
        }
    }
    
    private void createSecurityPage() {
        JPanel page = new JPanel(new BorderLayout());
        page.setOpaque(false);
        
        JPanel card = createGlassCard();
        card.setLayout(new GridBagLayout());
        card.setBorder(BorderFactory.createEmptyBorder(25, 30, 30, 30));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        
        // Current Password
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel currentLabel = new JLabel(LanguageManager.get("current_password"));
        currentLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        card.add(currentLabel, gbc);
        
        gbc.gridy = 1;
        currentPasswordField = new JPasswordField();
        currentPasswordField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        card.add(currentPasswordField, gbc);
        
        // New Password
        gbc.gridy = 2;
        JLabel newLabel = new JLabel(LanguageManager.get("new_password"));
        newLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        card.add(newLabel, gbc);
        
        gbc.gridy = 3;
        newPasswordField = new JPasswordField();
        newPasswordField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        card.add(newPasswordField, gbc);
        
        // Confirm Password
        gbc.gridy = 4;
        JLabel confirmLabel = new JLabel(LanguageManager.get("confirm_password"));
        confirmLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        card.add(confirmLabel, gbc);
        
        gbc.gridy = 5;
        confirmPasswordField = new JPasswordField();
        confirmPasswordField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        card.add(confirmPasswordField, gbc);
        
        // Update button
        gbc.gridy = 6;
        JButton updatePasswordBtn = new JButton(LanguageManager.get("update_password"));
        updatePasswordBtn.setBackground(new Color(64, 93, 230));
        updatePasswordBtn.setForeground(Color.WHITE);
        updatePasswordBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        updatePasswordBtn.setFocusPainted(false);
        updatePasswordBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        updatePasswordBtn.setPreferredSize(new Dimension(180, 40));
        updatePasswordBtn.addActionListener(e -> updatePassword());
        card.add(updatePasswordBtn, gbc);
        
        page.add(card, BorderLayout.CENTER);
        contentPanel.add(page, "security");
        securityCard = card;
    }
    
    private void updateSecurityPage() {
        if (securityCard != null) {
            Component[] components = securityCard.getComponents();
            ThemeManager.ThemeColors colors = ThemeManager.getCurrentColors();
            for (Component comp : components) {
                if (comp instanceof JLabel) {
                    JLabel label = (JLabel) comp;
                    String text = label.getText();
                    if (text.equals("Current Password") || text.equals("Ijambobanga ubu") || text.equals("Mot de passe actuel")) {
                        label.setText(LanguageManager.get("current_password"));
                    } else if (text.equals("New Password") || text.equals("Ijambobanga rishya") || text.equals("Nouveau mot de passe")) {
                        label.setText(LanguageManager.get("new_password"));
                    } else if (text.equals("Confirm New Password") || text.equals("Emeza ijambobanga") || text.equals("Confirmer mot de passe")) {
                        label.setText(LanguageManager.get("confirm_password"));
                    }
                    label.setForeground(colors.labelColor);
                } else if (comp instanceof JButton) {
                    JButton btn = (JButton) comp;
                    if (btn.getText().equals("Update Password") || btn.getText().equals("Hindura ijambobanga") || btn.getText().equals("Modifier mot de passe")) {
                        btn.setText(LanguageManager.get("update_password"));
                    }
                    btn.setBackground(colors.buttonColor);
                    btn.setForeground(colors.textColor);
                } else if (comp instanceof JPasswordField) {
                    ((JPasswordField) comp).setBackground(colors.inputBackground);
                    ((JPasswordField) comp).setForeground(colors.inputTextColor);
                }
            }
        }
    }
    
    private void createPreferencesPage() {
        JPanel page = new JPanel(new BorderLayout());
        page.setOpaque(false);
        
        JPanel card = createGlassCard();
        card.setLayout(new GridBagLayout());
        card.setBorder(BorderFactory.createEmptyBorder(25, 30, 30, 30));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        
        // Language
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel languageLabel = new JLabel(LanguageManager.get("language"));
        languageLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        card.add(languageLabel, gbc);
        
        gbc.gridy = 1;
        String[] languages = {"English", "Kinyarwanda", "Français"};
        languageCombo = new JComboBox<>(languages);
        languageCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        
        String currentLang = LanguageManager.getCurrentLanguage();
        if (currentLang.equals(LanguageManager.KINYARWANDA)) {
            languageCombo.setSelectedIndex(1);
        } else if (currentLang.equals(LanguageManager.FRENCH)) {
            languageCombo.setSelectedIndex(2);
        } else {
            languageCombo.setSelectedIndex(0);
        }
        
        languageCombo.addActionListener(e -> {
            int index = languageCombo.getSelectedIndex();
            String newLang;
            if (index == 1) {
                newLang = LanguageManager.KINYARWANDA;
            } else if (index == 2) {
                newLang = LanguageManager.FRENCH;
            } else {
                newLang = LanguageManager.ENGLISH;
            }
            LanguageManager.setLanguage(newLang);
            
            for (Window window : Window.getWindows()) {
                SwingUtilities.updateComponentTreeUI(window);
                window.repaint();
                if (window instanceof LanguageManager.LanguageChangeListener) {
                    ((LanguageManager.LanguageChangeListener) window).onLanguageChanged();
                }
            }
            
            JOptionPane.showMessageDialog(this, 
                LanguageManager.get("language_changed") + "\n" + LanguageManager.get("restart_notice"),
                LanguageManager.get("language"), JOptionPane.INFORMATION_MESSAGE);
        });
        card.add(languageCombo, gbc);
        
        // Notifications
        gbc.gridy = 2;
        JLabel notifLabel = new JLabel(LanguageManager.get("notifications"));
        notifLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        card.add(notifLabel, gbc);
        
        gbc.gridy = 3;
        emailNotificationsCheck = new JCheckBox(LanguageManager.get("email_notifications"));
        emailNotificationsCheck.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        emailNotificationsCheck.setOpaque(false);
        card.add(emailNotificationsCheck, gbc);
        
        gbc.gridy = 4;
        activityNotificationsCheck = new JCheckBox(LanguageManager.get("activity_notifications"));
        activityNotificationsCheck.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        activityNotificationsCheck.setOpaque(false);
        card.add(activityNotificationsCheck, gbc);
        
        // Save button
        gbc.gridy = 5;
        JButton savePrefsBtn = new JButton(LanguageManager.get("save_preferences"));
        savePrefsBtn.setBackground(new Color(64, 93, 230));
        savePrefsBtn.setForeground(Color.WHITE);
        savePrefsBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        savePrefsBtn.setFocusPainted(false);
        savePrefsBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        savePrefsBtn.setPreferredSize(new Dimension(180, 40));
        savePrefsBtn.addActionListener(e -> savePreferences());
        card.add(savePrefsBtn, gbc);
        
        page.add(card, BorderLayout.CENTER);
        contentPanel.add(page, "preferences");
        preferencesCard = card;
    }
    
    private void updatePreferencesPage() {
        if (preferencesCard != null) {
            Component[] components = preferencesCard.getComponents();
            ThemeManager.ThemeColors colors = ThemeManager.getCurrentColors();
            for (Component comp : components) {
                if (comp instanceof JLabel) {
                    JLabel label = (JLabel) comp;
                    String text = label.getText();
                    if (text.equals("Language") || text.equals("Ururimi") || text.equals("Langue")) {
                        label.setText(LanguageManager.get("language"));
                    } else if (text.equals("Notifications")) {
                        label.setText(LanguageManager.get("notifications"));
                    }
                    label.setForeground(colors.labelColor);
                } else if (comp instanceof JCheckBox) {
                    JCheckBox check = (JCheckBox) comp;
                    String text = check.getText();
                    if (text.equals("Email notifications") || text.equals("Imenyesha kuri imeri") || text.equals("Notifications par email")) {
                        check.setText(LanguageManager.get("email_notifications"));
                    } else if (text.equals("Activity feed notifications") || text.equals("Imenyesha ry'ibikorwa") || text.equals("Notifications d'activité")) {
                        check.setText(LanguageManager.get("activity_notifications"));
                    }
                    check.setForeground(colors.labelColor);
                } else if (comp instanceof JButton) {
                    JButton btn = (JButton) comp;
                    if (btn.getText().equals("Save Preferences") || btn.getText().equals("Bika amahitamo") || btn.getText().equals("Enregistrer préférences")) {
                        btn.setText(LanguageManager.get("save_preferences"));
                    }
                    btn.setBackground(colors.buttonColor);
                    btn.setForeground(colors.textColor);
                }
            }
        }
    }
    
    private JPanel createGlassCard() {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                ThemeManager.ThemeColors colors = ThemeManager.getCurrentColors();
                g2d.setColor(colors.cardBackground);
                g2d.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 15, 15));
                g2d.dispose();
            }
        };
        card.setOpaque(false);
        return card;
    }
    
    private void loadUserData() {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM users WHERE username = ?")) {
            ps.setString(1, currentUsername);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                usernameField.setText(rs.getString("username"));
                fullNameField.setText(rs.getString("username"));
                emailField.setText("admin@school.com");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
    
    private void updateProfile() {
        String newUsername = usernameField.getText().trim();
        if (newUsername.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username cannot be empty", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE users SET username = ? WHERE username = ?")) {
            ps.setString(1, newUsername);
            ps.setString(2, currentUsername);
            int result = ps.executeUpdate();
            if (result > 0) {
                currentUsername = newUsername;
                JOptionPane.showMessageDialog(this, "Profile updated successfully!\nPlease login again.", "Success", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
    
    private void updatePassword() {
        String currentPass = new String(currentPasswordField.getPassword());
        String newPass = new String(newPasswordField.getPassword());
        String confirmPass = new String(confirmPasswordField.getPassword());
        
        if (currentPass.isEmpty() || newPass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all password fields", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (!newPass.equals(confirmPass)) {
            JOptionPane.showMessageDialog(this, "New passwords do not match", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (newPass.length() < 4) {
            JOptionPane.showMessageDialog(this, "Password must be at least 4 characters", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement verifyPs = conn.prepareStatement("SELECT * FROM users WHERE username = ? AND password = ?")) {
            verifyPs.setString(1, currentUsername);
            verifyPs.setString(2, currentPass);
            ResultSet rs = verifyPs.executeQuery();
            
            if (rs.next()) {
                PreparedStatement updatePs = conn.prepareStatement("UPDATE users SET password = ? WHERE username = ?");
                updatePs.setString(1, newPass);
                updatePs.setString(2, currentUsername);
                updatePs.executeUpdate();
                
                JOptionPane.showMessageDialog(this, "Password updated successfully!\nPlease login again.", "Success", JOptionPane.INFORMATION_MESSAGE);
                currentPasswordField.setText("");
                newPasswordField.setText("");
                confirmPasswordField.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Current password is incorrect", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
    
    private void savePreferences() {
        JOptionPane.showMessageDialog(this, "Preferences saved!", "Success", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void applyThemeToWindow(ThemeManager.ThemeColors colors) {
        if (mainPanel != null) {
            mainPanel.repaint();
        }
        if (profileCard != null) {
            profileCard.setBackground(colors.cardBackground);
            updateLabelsInContainer(profileCard);
        }
        if (appearanceCard != null) {
            appearanceCard.setBackground(colors.cardBackground);
        }
        if (securityCard != null) {
            securityCard.setBackground(colors.cardBackground);
            updateSecurityPage();
        }
        if (preferencesCard != null) {
            preferencesCard.setBackground(colors.cardBackground);
            updatePreferencesPage();
        }
        repaint();
    }
    
    class RoundedBorder extends AbstractBorder {
        private int radius;
        RoundedBorder(int radius) { this.radius = radius; }
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            ThemeManager.ThemeColors colors = ThemeManager.getCurrentColors();
            g2d.setColor(colors.borderColor);
            g2d.draw(new RoundRectangle2D.Float(x, y, width - 1, height - 1, radius, radius));
            g2d.dispose();
        }
        public Insets getBorderInsets(Component c) { return new Insets(radius/2, radius/2, radius/2, radius/2); }
    }
}