package com.school;

import java.awt.Color;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.plaf.ColorUIResource;

public class ThemeManager {
    
    public static final String THEME_DEFAULT = "default";
    public static final String THEME_DARK = "dark";
    public static final String THEME_INES = "ines";
    
    private static String currentTheme = THEME_DEFAULT;
    private static List<ThemeChangeListener> listeners = new ArrayList<>();
    
    private static Map<String, ThemeColors> themes = new HashMap<>();
    
    static {
        // ========== DEFAULT THEME (Blue/Purple) ==========
        ThemeColors defaultColors = new ThemeColors();
        defaultColors.primaryColor = new Color(64, 93, 230);
        defaultColors.secondaryColor = new Color(88, 28, 135);
        defaultColors.accentColor = new Color(255, 93, 105);
        defaultColors.backgroundColor = new Color(64, 93, 230);
        defaultColors.textColor = Color.WHITE;
        defaultColors.cardBackground = new Color(255, 255, 255, 245);
        defaultColors.cardTextColor = new Color(50, 50, 50);
        defaultColors.buttonColor = new Color(64, 93, 230);
        defaultColors.borderColor = new Color(64, 93, 230);
        defaultColors.inputBackground = Color.WHITE;
        defaultColors.inputTextColor = new Color(50, 50, 50);
        defaultColors.labelColor = new Color(50, 50, 50);
        defaultColors.titleColor = new Color(64, 93, 230);
        defaultColors.linkColor = new Color(64, 93, 230);
        defaultColors.successColor = new Color(46, 125, 50);
        defaultColors.warningColor = new Color(255, 152, 0);
        defaultColors.errorColor = new Color(220, 53, 69);
        themes.put(THEME_DEFAULT, defaultColors);
        
        // ========== DARK MODE THEME ==========
        ThemeColors darkColors = new ThemeColors();
        darkColors.primaryColor = new Color(45, 45, 60);
        darkColors.secondaryColor = new Color(35, 35, 50);
        darkColors.accentColor = new Color(100, 100, 150);
        darkColors.backgroundColor = new Color(30, 30, 40);
        darkColors.textColor = new Color(220, 220, 220);
        darkColors.cardBackground = new Color(50, 50, 65, 250);
        darkColors.cardTextColor = new Color(220, 220, 220);
        darkColors.buttonColor = new Color(64, 93, 230);
        darkColors.borderColor = new Color(80, 80, 100);
        darkColors.inputBackground = new Color(60, 60, 75);
        darkColors.inputTextColor = new Color(220, 220, 220);
        darkColors.labelColor = new Color(200, 200, 220);
        darkColors.titleColor = new Color(100, 100, 150);
        darkColors.linkColor = new Color(100, 100, 150);
        darkColors.successColor = new Color(76, 175, 80);
        darkColors.warningColor = new Color(255, 193, 7);
        darkColors.errorColor = new Color(244, 67, 54);
        themes.put(THEME_DARK, darkColors);
        
        // ========== INES RUhengeri THEME (Green/Yellow) ==========
        ThemeColors inesColors = new ThemeColors();
        inesColors.primaryColor = new Color(46, 125, 50);
        inesColors.secondaryColor = new Color(251, 192, 45);
        inesColors.accentColor = new Color(139, 195, 74);
        inesColors.backgroundColor = new Color(46, 125, 50);
        inesColors.textColor = Color.WHITE;
        inesColors.cardBackground = new Color(255, 255, 255, 245);
        inesColors.cardTextColor = new Color(46, 125, 50);
        inesColors.buttonColor = new Color(251, 192, 45);
        inesColors.borderColor = new Color(251, 192, 45);
        inesColors.inputBackground = Color.WHITE;
        inesColors.inputTextColor = new Color(46, 125, 50);
        inesColors.labelColor = new Color(46, 125, 50);
        inesColors.titleColor = new Color(251, 192, 45);
        inesColors.linkColor = new Color(251, 192, 45);
        inesColors.successColor = new Color(46, 125, 50);
        inesColors.warningColor = new Color(255, 152, 0);
        inesColors.errorColor = new Color(220, 53, 69);
        themes.put(THEME_INES, inesColors);
    }
    
    public static ThemeColors getCurrentColors() {
        return themes.get(currentTheme);
    }
    
    public static String getCurrentTheme() {
        return currentTheme;
    }
    
    public static void setTheme(String themeName) {
        if (themes.containsKey(themeName)) {
            currentTheme = themeName;
            ThemeColors colors = themes.get(themeName);
            
            // Update UI defaults
            UIManager.put("Panel.background", new ColorUIResource(colors.backgroundColor));
            UIManager.put("Button.background", new ColorUIResource(colors.buttonColor));
            UIManager.put("Button.foreground", new ColorUIResource(colors.textColor));
            UIManager.put("Label.foreground", new ColorUIResource(colors.labelColor));
            UIManager.put("TextField.background", new ColorUIResource(colors.inputBackground));
            UIManager.put("TextField.foreground", new ColorUIResource(colors.inputTextColor));
            UIManager.put("PasswordField.background", new ColorUIResource(colors.inputBackground));
            UIManager.put("PasswordField.foreground", new ColorUIResource(colors.inputTextColor));
            UIManager.put("TextArea.background", new ColorUIResource(colors.inputBackground));
            UIManager.put("TextArea.foreground", new ColorUIResource(colors.inputTextColor));
            UIManager.put("ComboBox.background", new ColorUIResource(colors.inputBackground));
            UIManager.put("ComboBox.foreground", new ColorUIResource(colors.inputTextColor));
            UIManager.put("Table.background", new ColorUIResource(colors.inputBackground));
            UIManager.put("Table.foreground", new ColorUIResource(colors.inputTextColor));
            UIManager.put("TableHeader.background", new ColorUIResource(colors.primaryColor));
            UIManager.put("TableHeader.foreground", new ColorUIResource(colors.textColor));
            UIManager.put("TitledBorder.titleColor", new ColorUIResource(colors.titleColor));
            UIManager.put("OptionPane.background", new ColorUIResource(colors.cardBackground));
            UIManager.put("OptionPane.messageForeground", new ColorUIResource(colors.labelColor));
            UIManager.put("ScrollPane.background", new ColorUIResource(colors.backgroundColor));
            
            // Notify all listeners
            for (ThemeChangeListener listener : listeners) {
                listener.onThemeChanged(colors);
            }
            
            saveThemeToDatabase(themeName);
            
            // Refresh all open windows
            for (java.awt.Window window : java.awt.Window.getWindows()) {
                SwingUtilities.updateComponentTreeUI(window);
                window.repaint();
            }
        }
    }
    
    public static void addThemeChangeListener(ThemeChangeListener listener) {
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }
    
    public static void removeThemeChangeListener(ThemeChangeListener listener) {
        listeners.remove(listener);
    }
    
    private static void saveThemeToDatabase(String theme) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO settings (setting_key, setting_value) VALUES (?, ?) ON DUPLICATE KEY UPDATE setting_value = ?");
            ps.setString(1, "app_theme");
            ps.setString(2, theme);
            ps.setString(3, theme);
            ps.executeUpdate();
            conn.close();
        } catch (Exception e) {
            createSettingsTable();
        }
    }
    
    public static void loadThemeFromDatabase() {
        try {
            Connection conn = DatabaseConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT setting_value FROM settings WHERE setting_key = 'app_theme'");
            if (rs.next()) {
                String savedTheme = rs.getString("setting_value");
                if (themes.containsKey(savedTheme)) {
                    currentTheme = savedTheme;
                }
            }
            conn.close();
        } catch (Exception e) {
            // Table doesn't exist, use default
        }
    }
    
    private static void createSettingsTable() {
        try {
            Connection conn = DatabaseConnection.getConnection();
            Statement stmt = conn.createStatement();
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS settings (id INT PRIMARY KEY AUTO_INCREMENT, setting_key VARCHAR(50) UNIQUE, setting_value VARCHAR(100))");
            conn.close();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
    
    public static class ThemeColors {
        public Color primaryColor;
        public Color secondaryColor;
        public Color accentColor;
        public Color backgroundColor;
        public Color textColor;
        public Color cardBackground;
        public Color cardTextColor;
        public Color buttonColor;
        public Color borderColor;
        public Color inputBackground;
        public Color inputTextColor;
        public Color labelColor;
        public Color titleColor;
        public Color linkColor;
        public Color successColor;
        public Color warningColor;
        public Color errorColor;
    }
    
    public interface ThemeChangeListener {
        void onThemeChanged(ThemeColors colors);
    }
}