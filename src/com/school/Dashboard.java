package com.school;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

public class Dashboard extends JFrame implements LanguageManager.LanguageChangeListener {
    private JLabel timeLabel;
    private JLabel welcomeLabel;
    private JLabel statsLabel;
    private JLabel subtitleLabel;
    private Timer timer;
    private JPanel cardsContainer;
    private int currentIndex = 2;
    private List<ImageCardPanel> allCards = new ArrayList<>();
    private boolean isAnimating = false;
    private JPanel mainPanel;
    private JPanel sidebar;
    private JPanel mainContent;
    private boolean isSidebarVisible = false;
    private Timer slideTimer;
    private int sidebarWidth = 260;
    private int currentSidebarX = -sidebarWidth;
    private int currentContentX = 0;
    private Timer edgeScrollTimer;
    private boolean isHoveringLeftEdge = false;
    private boolean isHoveringRightEdge = false;
    private static final int EDGE_THRESHOLD = 120;
    private static final int SCROLL_DELAY_MS = 500;
    private static final int SCROLL_INTERVAL_MS = 1000;
    private ThemeManager.ThemeChangeListener themeListener;
    private JPanel activitiesListPanel;
    private JComboBox<String> activityFilter;
    private Timer refreshTimer;
    private int currentStudentCount = 0;
    private int currentMarksCount = 0;
    private JScrollPane sidebarScrollPane;
    private JButton menuBtn;
    private boolean isFullScreen = false;
    private Dimension normalSize = new Dimension(1400, 700);
    private Point normalLocation = null;
    
    private String[][] cardData = {
        {"📚 Register Student", "Add new student", "RegisterStudent", "register.jpg"},
        {"✏️ Update Student", "Modify student info", "UpdateStudent", "update.jpg"},
        {"🔍 Search Student", "Find students", "SearchStudent", "search.jpg"},
        {"📝 Marks Entry", "Record marks", "MarksEntry", "marks.jpg"},
        {"📊 Reports", "Generate reports", "Reports", "reports.jpg"},
        {"📥 Incoming Transfer", "Student transfers TO us", "IncomingTransfer", "incoming.jpg"},
        {"📬 Transfer Inbox", "Review requests", "TransferInbox", "inbox.jpg"},
        {"📊 Transfer History", "View all transfers", "TransferHistory", "history.jpg"},
        {"📤 Export Data", "Export to CSV", "Export", "export.jpg"},
        {"⚙️ Settings", "App settings", "Settings", "settings.jpg"},
        {"🚪 Logout", "Exit application", "Logout", "logout.jpg"}
    };

    public Dashboard() {
        setTitle("Dashboard - Student Management System");
        setSize(1400, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(null);

        createSidebar();
        createMainContent();
        
        startClock();
        updateStats();
        startStatsUpdater();
        setupEdgeScrolling();
        createMenuButton();
        
        ThemeManager.loadThemeFromDatabase();
        applyTheme(ThemeManager.getCurrentColors());
        
        themeListener = colors -> applyTheme(colors);
        ThemeManager.addThemeChangeListener(themeListener);
        
        LanguageManager.loadLanguageFromDatabase();
        LanguageManager.addLanguageChangeListener(this);
        updateUILanguage();
        
        SwingUtilities.invokeLater(() -> {
            createActivitiesTable();
            addSampleActivities();
            startActivityRefresh();
            loadActivities();
        });
    }
    
    @Override
    public void onLanguageChanged() {
        updateUILanguage();
    }
    
    private void updateUILanguage() {
        if (welcomeLabel != null) welcomeLabel.setText(LanguageManager.get("welcome"));
        if (subtitleLabel != null) subtitleLabel.setText(LanguageManager.get("subtitle"));
        subtitleLabel.setForeground(Color.CYAN);
        updateStats();
        updateSidebarMenu();
        loadActivities();
        revalidate();
        repaint();
    }
    
    private void updateSidebarMenu() { }
    
    public static void addActivity(String type, String message, String studentId, String studentName, byte[] studentPhoto) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "INSERT INTO activities (activity_type, activity_message, student_id, student_name, student_photo) VALUES (?, ?, ?, ?, ?)")) {
            ps.setString(1, type);
            ps.setString(2, message);
            ps.setString(3, studentId);
            ps.setString(4, studentName);
            ps.setBytes(5, studentPhoto);
            ps.executeUpdate();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
    
    public static void addActivitySimple(String type, String message) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "INSERT INTO activities (activity_type, activity_message) VALUES (?, ?)")) {
            ps.setString(1, type);
            ps.setString(2, message);
            ps.executeUpdate();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
    
    private void createActivitiesTable() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            String sql = "CREATE TABLE IF NOT EXISTS activities (" +
                         "id INT PRIMARY KEY AUTO_INCREMENT, " +
                         "activity_type VARCHAR(50), " +
                         "activity_message VARCHAR(255), " +
                         "student_id VARCHAR(20), " +
                         "student_name VARCHAR(100), " +
                         "student_photo LONGBLOB, " +
                         "activity_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                         ")";
            stmt.executeUpdate(sql);
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
    
    private void addSampleActivities() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM activities")) {
            rs.next();
            if (rs.getInt(1) == 0) {
                String[] samples = {
                    "INSERT INTO activities (activity_type, activity_message, student_name) VALUES ('login', 'System started - Welcome to Student Management System', 'Admin')",
                    "INSERT INTO activities (activity_type, activity_message) VALUES ('info', 'Dashboard loaded successfully')",
                    "INSERT INTO activities (activity_type, activity_message) VALUES ('tip', 'TIP: Hover over cards to see options')",
                    "INSERT INTO activities (activity_type, activity_message) VALUES ('info', 'Use the MENU button to access all features')"
                };
                for (String sql : samples) {
                    stmt.executeUpdate(sql);
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
    
    private void startActivityRefresh() {
        refreshTimer = new Timer(30000, e -> loadActivities());
        refreshTimer.start();
    }
    
    private void loadActivities() {
        if (activitiesListPanel == null) return;
        
        activitiesListPanel.removeAll();
        
        String sql = "SELECT * FROM activities ORDER BY activity_time DESC LIMIT 20";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            boolean hasActivities = false;
            while (rs.next()) {
                hasActivities = true;
                String type = rs.getString("activity_type");
                String message = rs.getString("activity_message");
                String studentName = rs.getString("student_name");
                String studentId = rs.getString("student_id");
                byte[] photo = rs.getBytes("student_photo");
                Timestamp time = rs.getTimestamp("activity_time");
                
                JPanel activityItem = createInstagramStyleItem(type, message, studentName, studentId, photo, time);
                activitiesListPanel.add(activityItem);
                activitiesListPanel.add(Box.createVerticalStrut(8));
            }
            
            if (!hasActivities) {
                JLabel emptyLabel = new JLabel("  " + LanguageManager.get("no_activities"));
                emptyLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
                emptyLabel.setForeground(Color.GRAY);
                emptyLabel.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
                activitiesListPanel.add(emptyLabel);
            }
            
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        
        activitiesListPanel.revalidate();
        activitiesListPanel.repaint();
    }
    
    private JPanel createInstagramStyleItem(String type, String message, String studentName, String studentId, byte[] photo, Timestamp time) {
        JPanel post = new JPanel();
        post.setLayout(new BorderLayout(12, 0));
        post.setOpaque(false);
        post.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220, 220, 220)),
            BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));
        
        JPanel avatarPanel = new JPanel(new BorderLayout());
        avatarPanel.setOpaque(false);
        avatarPanel.setPreferredSize(new Dimension(55, 55));
        
        JLabel avatarLabel = new JLabel();
        avatarLabel.setPreferredSize(new Dimension(50, 50));
        avatarLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        if (type.equals("registration") && photo != null && photo.length > 0) {
            ImageIcon photoIcon = new ImageIcon(photo);
            Image scaledPhoto = photoIcon.getImage().getScaledInstance(50, 50, Image.SCALE_SMOOTH);
            avatarLabel.setIcon(new ImageIcon(scaledPhoto));
            avatarLabel.setText("");
        } else {
            avatarLabel.setIcon(null);
            avatarLabel.setText(getIconForType(type));
            avatarLabel.setFont(new Font("Segoe UI", Font.PLAIN, 28));
            avatarLabel.setForeground(getColorForType(type));
        }
        
        avatarLabel.setBorder(BorderFactory.createLineBorder(getColorForType(type), 2));
        avatarPanel.add(avatarLabel, BorderLayout.CENTER);
        
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setOpaque(false);
        
        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        
        String displayName = (studentName != null && !studentName.isEmpty()) ? studentName : "System";
        JLabel nameLabel = new JLabel(displayName);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        nameLabel.setForeground(new Color(50, 50, 50));
        
        String timeAgo = getTimeAgo(time);
        JLabel timeLabel = new JLabel(timeAgo);
        timeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        timeLabel.setForeground(Color.GRAY);
        
        topRow.add(nameLabel, BorderLayout.WEST);
        topRow.add(timeLabel, BorderLayout.EAST);
        
        JLabel messageLabel = new JLabel(message);
        messageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        messageLabel.setForeground(new Color(80, 80, 80));
        messageLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        actionPanel.setOpaque(false);
        
        JLabel likeLabel = new JLabel("❤️ " + LanguageManager.get("like"));
        likeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        likeLabel.setForeground(Color.GRAY);
        likeLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        JLabel commentLabel = new JLabel("💬 " + LanguageManager.get("comment"));
        commentLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        commentLabel.setForeground(Color.GRAY);
        commentLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        JLabel shareLabel = new JLabel("📤 " + LanguageManager.get("share"));
        shareLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        shareLabel.setForeground(Color.GRAY);
        shareLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        actionPanel.add(likeLabel);
        actionPanel.add(commentLabel);
        actionPanel.add(shareLabel);
        
        contentPanel.add(topRow, BorderLayout.NORTH);
        contentPanel.add(messageLabel, BorderLayout.CENTER);
        contentPanel.add(actionPanel, BorderLayout.SOUTH);
        
        post.add(avatarPanel, BorderLayout.WEST);
        post.add(contentPanel, BorderLayout.CENTER);
        
        post.setCursor(new Cursor(Cursor.HAND_CURSOR));
        post.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (studentId != null && !studentId.isEmpty()) {
                    JOptionPane.showMessageDialog(Dashboard.this, 
                        "👤 Student: " + studentName + "\n🆔 ID: " + studentId + "\n📅 Time: " + time.toString(),
                        "Student Details", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(Dashboard.this, message, "Activity Info", JOptionPane.INFORMATION_MESSAGE);
                }
            }
            public void mouseEntered(MouseEvent e) {
                post.setBackground(new Color(0, 0, 0, 20));
                post.setOpaque(true);
                post.repaint();
            }
            public void mouseExited(MouseEvent e) {
                post.setBackground(null);
                post.setOpaque(false);
                post.repaint();
            }
        });
        
        return post;
    }
    
    private String getIconForType(String type) {
        switch(type) {
            case "registration": return "👤";
            case "update": return "✏️";
            case "delete": return "🗑️";
            case "export": return "📤";
            case "login": return "🔐";
            case "marks": return "📝";
            case "transfer": return "🔄";
            case "transfer_in": return "📥";
            case "transfer_out": return "📤";
            case "info": return "ℹ️";
            case "tip": return "💡";
            default: return "📌";
        }
    }
    
    private Color getColorForType(String type) {
        switch(type) {
            case "registration": return new Color(46, 125, 50);
            case "update": return new Color(25, 118, 210);
            case "delete": return new Color(220, 53, 69);
            case "export": return new Color(255, 152, 0);
            case "login": return new Color(64, 93, 230);
            case "marks": return new Color(156, 39, 176);
            case "transfer": return new Color(255, 152, 0);
            case "transfer_in": return new Color(46, 125, 50);
            case "transfer_out": return new Color(220, 53, 69);
            case "info": return new Color(0, 120, 215);
            case "tip": return new Color(255, 193, 7);
            default: return new Color(100, 100, 100);
        }
    }
    
    private String getTimeAgo(Timestamp time) {
        LocalDateTime then = time.toLocalDateTime();
        LocalDateTime now = LocalDateTime.now();
        
        long seconds = ChronoUnit.SECONDS.between(then, now);
        long minutes = ChronoUnit.MINUTES.between(then, now);
        long hours = ChronoUnit.HOURS.between(then, now);
        long days = ChronoUnit.DAYS.between(then, now);
        
        if (seconds < 60) return "just now";
        if (minutes < 60) return minutes + "m ago";
        if (hours < 24) return hours + "h ago";
        return days + "d ago";
    }
    
    private void updateStats() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            Statement stmt = conn.createStatement();
            ResultSet rs1 = stmt.executeQuery("SELECT COUNT(*) FROM students");
            rs1.next();
            currentStudentCount = rs1.getInt(1);
            ResultSet rs2 = stmt.executeQuery("SELECT COUNT(*) FROM marks");
            rs2.next();
            currentMarksCount = rs2.getInt(1);
            statsLabel.setText("👨‍🎓 " + LanguageManager.get("students") + ": " + currentStudentCount + "  |  📊 " + LanguageManager.get("marks") + ": " + currentMarksCount);
        } catch (SQLException ex) { 
            statsLabel.setText("👨‍🎓 " + LanguageManager.get("students") + ": 0  |  📊 " + LanguageManager.get("marks") + ": 0"); 
        }
    }
    
    private void applyTheme(ThemeManager.ThemeColors colors) {
        if (mainPanel != null) mainPanel.repaint();
        if (sidebar != null) sidebar.repaint();
        if (cardsContainer != null) cardsContainer.repaint();
        if (activitiesListPanel != null) activitiesListPanel.repaint();
        if (menuBtn != null) menuBtn.repaint();
    }
    
    private void createMenuButton() {
        menuBtn = new JButton("☰ MENU");
        menuBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        menuBtn.setForeground(Color.WHITE);
        menuBtn.setBackground(new Color(106, 13, 173));
        menuBtn.setFocusPainted(false);
        menuBtn.setBorder(BorderFactory.createLineBorder(new Color(255, 255, 255, 100), 1));
        menuBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        menuBtn.setBounds(15, 20, 85, 35);
        
        menuBtn.addActionListener(e -> toggleSidebar());
        
        add(menuBtn);
    }
    
    private void createSidebar() {
        sidebar = new JPanel();
        sidebar.setBackground(new Color(30, 30, 50, 240));
        sidebar.setLayout(new BorderLayout());
        sidebar.setBounds(currentSidebarX, 0, sidebarWidth, getHeight());
        
        JPanel headerPanel = new JPanel();
        headerPanel.setOpaque(false);
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 15, 10, 15));
        
        JLabel headerLabel = new JLabel(LanguageManager.get("menu"));
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        headerLabel.setForeground(Color.WHITE);
        headerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JSeparator separator = new JSeparator();
        separator.setForeground(new Color(100, 100, 120));
        
        headerPanel.add(headerLabel);
        headerPanel.add(Box.createVerticalStrut(10));
        headerPanel.add(separator);
        
        sidebar.add(headerPanel, BorderLayout.NORTH);
        
        JPanel menuContainer = new JPanel();
        menuContainer.setLayout(new BoxLayout(menuContainer, BoxLayout.Y_AXIS));
        menuContainer.setOpaque(false);
        menuContainer.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        String[][] menuItems = {
            {"🏠", "Dashboard", "dashboard"},
            {"👨‍🎓", "Register Student", "RegisterStudent"},
            {"✏️", "Update Student", "UpdateStudent"},
            {"🔍", "Search Student", "SearchStudent"},
            {"📝", "Marks Entry", "MarksEntry"},
            {"📊", "Reports", "Reports"},
            {"📤", "Export Data", "Export"},
            {"⚙️", "Settings", "Settings"},
            {"🚪", "Logout", "Logout"}
        };
        
        for (String[] item : menuItems) {
            JPanel menuItem = createMenuItem(item[0], item[1], item[2]);
            menuItem.setMaximumSize(new Dimension(sidebarWidth - 30, 50));
            menuItem.setPreferredSize(new Dimension(sidebarWidth - 30, 50));
            menuContainer.add(menuItem);
            menuContainer.add(Box.createVerticalStrut(5));
        }
        
        menuContainer.add(Box.createVerticalGlue());
        
        sidebarScrollPane = new JScrollPane(menuContainer);
        sidebarScrollPane.setOpaque(false);
        sidebarScrollPane.getViewport().setOpaque(false);
        sidebarScrollPane.setBorder(null);
        sidebarScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        sidebarScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sidebarScrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        sidebar.add(sidebarScrollPane, BorderLayout.CENTER);
        
        JPanel footerPanel = new JPanel();
        footerPanel.setOpaque(false);
        footerPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 20, 15));
        footerPanel.setLayout(new BoxLayout(footerPanel, BoxLayout.Y_AXIS));
        
        JSeparator footerSeparator = new JSeparator();
        footerSeparator.setForeground(new Color(100, 100, 120));
        
        JLabel footerLabel = new JLabel("v2.0 | SMS");
        footerLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        footerLabel.setForeground(new Color(180, 180, 200));
        footerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        footerPanel.add(footerSeparator);
        footerPanel.add(Box.createVerticalStrut(10));
        footerPanel.add(footerLabel);
        
        sidebar.add(footerPanel, BorderLayout.SOUTH);
        
        add(sidebar);
    }
    
    private JPanel createMenuItem(String icon, String text, String action) {
        JPanel item = new JPanel(new BorderLayout());
        item.setBackground(new Color(50, 50, 70));
        item.setOpaque(true);
        item.setCursor(new Cursor(Cursor.HAND_CURSOR));
        item.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        iconLabel.setForeground(Color.WHITE);
        iconLabel.setPreferredSize(new Dimension(35, 25));
        
        String displayText = getTranslatedText(text);
        JLabel textLabel = new JLabel(displayText);
        textLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        textLabel.setForeground(Color.WHITE);
        
        item.add(iconLabel, BorderLayout.WEST);
        item.add(textLabel, BorderLayout.CENTER);
        
        item.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { item.setBackground(new Color(64, 93, 230)); }
            public void mouseExited(MouseEvent e) { item.setBackground(new Color(50, 50, 70)); }
            public void mouseClicked(MouseEvent e) {
                handleMenuAction(action);
                if (isSidebarVisible) toggleSidebar();
            }
        });
        return item;
    }
    
    private String getTranslatedText(String englishText) {
        switch(englishText) {
            case "Dashboard": return LanguageManager.get("dashboard");
            case "Register Student": return LanguageManager.get("register_student");
            case "Update Student": return LanguageManager.get("update_student");
            case "Search Student": return LanguageManager.get("search_student");
            case "Marks Entry": return LanguageManager.get("marks_entry");
            case "Reports": return LanguageManager.get("reports");
            case "Export Data": return LanguageManager.get("export_data");
            case "Settings": return LanguageManager.get("settings");
            case "Logout": return LanguageManager.get("logout");
            default: return englishText;
        }
    }
    
    private void handleMenuAction(String action) {
        switch(action) {
            case "RegisterStudent": new RegisterStudent().setVisible(true); break;
            case "UpdateStudent": new UpdateStudent().setVisible(true); break;
            case "SearchStudent": new SearchStudent().setVisible(true); break;
            case "MarksEntry": new MarksEntry().setVisible(true); break;
            case "Reports": new Reports().setVisible(true); break;
            case "Export": exportData(); break;
            case "Settings": new Settings().setVisible(true); break;
            case "Logout":
                int confirm = JOptionPane.showConfirmDialog(this, LanguageManager.get("logout") + "?", LanguageManager.get("confirm"), JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) { dispose(); new LoginForm().setVisible(true); }
                break;
            default: break;
        }
    }
    
    private void toggleSidebar() {
        if (slideTimer != null && slideTimer.isRunning()) return;
        isSidebarVisible = !isSidebarVisible;
        int targetSidebarX = isSidebarVisible ? 0 : -sidebarWidth;
        int targetContentX = isSidebarVisible ? sidebarWidth : 0;
        int startSidebarX = currentSidebarX;
        int startContentX = currentContentX;
        int steps = 15;
        
        slideTimer = new Timer(10, new ActionListener() {
            int step = 0;
            public void actionPerformed(ActionEvent e) {
                step++;
                float progress = (float) step / steps;
                if (progress >= 1.0f) {
                    currentSidebarX = targetSidebarX;
                    currentContentX = targetContentX;
                    sidebar.setBounds(currentSidebarX, 0, sidebarWidth, getHeight());
                    mainContent.setBounds(currentContentX, 0, getWidth() - currentContentX, getHeight());
                    slideTimer.stop();
                    slideTimer = null;
                } else {
                    currentSidebarX = startSidebarX + (int)((targetSidebarX - startSidebarX) * progress);
                    currentContentX = startContentX + (int)((targetContentX - startContentX) * progress);
                    sidebar.setBounds(currentSidebarX, 0, sidebarWidth, getHeight());
                    mainContent.setBounds(currentContentX, 0, getWidth() - currentContentX, getHeight());
                }
                sidebar.repaint();
                mainContent.repaint();
                repaint();
            }
        });
        slideTimer.start();
    }
    
    private void createMainContent() {
        mainContent = new JPanel(new BorderLayout());
        mainContent.setOpaque(true);
        mainContent.setBounds(0, 0, getWidth(), getHeight());
        
        mainPanel = new JPanel(new BorderLayout()) {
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
        };
        mainPanel.setOpaque(true);
        
        JPanel headerPanel = createHeaderPanel();
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setOpaque(false);
        JPanel carouselSection = createImageCarousel();
        centerPanel.add(carouselSection, BorderLayout.NORTH);
        JPanel activitiesPanel = createInstagramFeedPanel();
        centerPanel.add(activitiesPanel, BorderLayout.CENTER);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        JPanel footerPanel = createFooterPanel();
        mainPanel.add(footerPanel, BorderLayout.SOUTH);
        
        mainContent.add(mainPanel, BorderLayout.CENTER);
        add(mainContent);
    }
    
    private JPanel createInstagramFeedPanel() {
        JPanel feedPanel = new JPanel(new BorderLayout());
        feedPanel.setOpaque(false);
        feedPanel.setBorder(BorderFactory.createEmptyBorder(10, 40, 20, 40));
        
        JPanel glassCard = new JPanel(new BorderLayout()) {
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
        glassCard.setOpaque(false);
        glassCard.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        JLabel titleLabel = new JLabel("📱 " + LanguageManager.get("recent_activities"));
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        String[] filters = {LanguageManager.get("all"), LanguageManager.get("registrations"), LanguageManager.get("updates"), LanguageManager.get("exports")};
        activityFilter = new JComboBox<>(filters);
        activityFilter.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        activityFilter.setPreferredSize(new Dimension(120, 28));
        activityFilter.addActionListener(e -> loadActivities());
        
        JButton refreshBtn = new JButton("🔄 " + LanguageManager.get("refresh"));
        refreshBtn.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        refreshBtn.setPreferredSize(new Dimension(85, 28));
        refreshBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        refreshBtn.addActionListener(e -> loadActivities());
        
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightPanel.setOpaque(false);
        rightPanel.add(activityFilter);
        rightPanel.add(refreshBtn);
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(rightPanel, BorderLayout.EAST);
        glassCard.add(headerPanel, BorderLayout.NORTH);
        
        activitiesListPanel = new JPanel();
        activitiesListPanel.setLayout(new BoxLayout(activitiesListPanel, BoxLayout.Y_AXIS));
        activitiesListPanel.setOpaque(false);
        
        JScrollPane scrollPane = new JScrollPane(activitiesListPanel);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null);
        scrollPane.setPreferredSize(new Dimension(0, 220));
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(20);
        
        glassCard.add(scrollPane, BorderLayout.CENTER);
        feedPanel.add(glassCard, BorderLayout.CENTER);
        
        return feedPanel;
    }
    
    @Override
    public void setBounds(int x, int y, int width, int height) {
        super.setBounds(x, y, width, height);
        if (mainContent != null) mainContent.setBounds(currentContentX, 0, width - currentContentX, height);
        if (sidebar != null) sidebar.setBounds(currentSidebarX, 0, sidebarWidth, height);
        if (sidebarScrollPane != null) {
            sidebarScrollPane.revalidate();
        }
    }
    
    class ImageCardPanel extends JPanel {
        private String title;
        private String description;
        private String action;
        private Image backgroundImage;
        private float scale = 1.0f;
        private float opacity = 1.0f;
        private boolean isHovered = false;
        private float hoverScale = 1.0f;
        private Timer hoverTimer;
        private int cornerRadius = 20;
        
        public ImageCardPanel(String title, String description, String action, String imageName) {
            this.title = title;
            this.description = description;
            this.action = action;
            
            try {
                String imagePath = "C:\\Users\\USER\\Desktop\\StudentProject\\images\\cards\\" + imageName;
                File imageFile = new File(imagePath);
                if (imageFile.exists()) {
                    ImageIcon originalIcon = new ImageIcon(imagePath);
                    backgroundImage = originalIcon.getImage();
                }
            } catch (Exception e) { 
                backgroundImage = null; 
            }
            
            setOpaque(false);
            setLayout(new BorderLayout());
            setPreferredSize(new Dimension(200, 150));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(5, 5, 10, 5));
            
            addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) { if (!isAnimating) handleCardAction(action); }
                public void mouseEntered(MouseEvent e) { isHovered = true; startHoverAnimation(true); }
                public void mouseExited(MouseEvent e) { isHovered = false; startHoverAnimation(false); }
            });
        }
        
        private void startHoverAnimation(boolean entering) {
            if (hoverTimer != null && hoverTimer.isRunning()) hoverTimer.stop();
            hoverTimer = new Timer(10, new ActionListener() {
                float step = 0;
                float startScale = hoverScale;
                float targetScale = entering ? 1.05f : 1.0f;
                public void actionPerformed(ActionEvent e) {
                    step += 0.1f;
                    if (step >= 1.0f) { hoverScale = targetScale; hoverTimer.stop(); }
                    else { hoverScale = startScale + (targetScale - startScale) * step; }
                    repaint();
                }
            });
            hoverTimer.start();
        }
        
        public void setScaleAndOpacity(float newScale, float newOpacity) {
            this.scale = newScale;
            this.opacity = newOpacity;
            int width = (int)(210 * newScale);
            int height = (int)(155 * newScale);
            setPreferredSize(new Dimension(width, height));
            repaint();
            revalidate();
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            
            float totalScale = scale * hoverScale;
            g2d.scale(totalScale, totalScale);
            int w = (int)(getWidth() / totalScale);
            int h = (int)(getHeight() / totalScale);
            
            RoundRectangle2D roundedRect = new RoundRectangle2D.Float(0, 0, w - 5, h - 5, cornerRadius, cornerRadius);
            
            if (isHovered) {
                g2d.setColor(new Color(0, 0, 0, 80));
                g2d.fill(new RoundRectangle2D.Float(5, 7, w - 5, h - 5, cornerRadius, cornerRadius));
            }
            
            g2d.setClip(roundedRect);
            
            if (backgroundImage != null) {
                int imgW = backgroundImage.getWidth(null);
                int imgH = backgroundImage.getHeight(null);
                
                if (imgW > 0 && imgH > 0) {
                    double imgAspect = (double) imgW / imgH;
                    double panelAspect = (double) w / h;
                    
                    int drawW, drawH;
                    int xOffset = 0, yOffset = 0;
                    
                    if (imgAspect > panelAspect) {
                        drawH = h;
                        drawW = (int)(h * imgAspect);
                        xOffset = (w - drawW) / 2;
                    } else {
                        drawW = w;
                        drawH = (int)(w / imgAspect);
                        yOffset = (h - drawH) / 2;
                    }
                    
                    g2d.drawImage(backgroundImage, xOffset, yOffset, drawW, drawH, this);
                } else {
                    ThemeManager.ThemeColors colors = ThemeManager.getCurrentColors();
                    GradientPaint gp = new GradientPaint(0, 0, colors.primaryColor, w, h, colors.secondaryColor);
                    g2d.setPaint(gp);
                    g2d.fillRect(0, 0, w, h);
                }
            } else {
                ThemeManager.ThemeColors colors = ThemeManager.getCurrentColors();
                GradientPaint gp = new GradientPaint(0, 0, colors.primaryColor, w, h, colors.secondaryColor);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
            }
            
            g2d.setClip(null);
            
            g2d.setColor(new Color(255, 255, 255, 180));
            g2d.setStroke(new BasicStroke(2));
            g2d.draw(roundedRect);
            
            if (isHovered) {
                ThemeManager.ThemeColors colors = ThemeManager.getCurrentColors();
                g2d.setColor(new Color(colors.primaryColor.getRed(), colors.primaryColor.getGreen(), colors.primaryColor.getBlue(), 220));
                g2d.setStroke(new BasicStroke(4));
                g2d.draw(roundedRect);
                
                g2d.setColor(new Color(0, 0, 0, 160));
                g2d.fill(roundedRect);
                
                g2d.setFont(new Font("Segoe UI", Font.BOLD, (int)(16 / totalScale)));
                g2d.setColor(Color.WHITE);
                FontMetrics fm = g2d.getFontMetrics();
                int titleX = (w - fm.stringWidth(title)) / 2;
                int titleY = (h / 2) - 10;
                g2d.drawString(title, titleX, titleY);
                
                g2d.setFont(new Font("Segoe UI", Font.PLAIN, (int)(11 / totalScale)));
                fm = g2d.getFontMetrics();
                int descX = (w - fm.stringWidth(description)) / 2;
                int descY = (h / 2) + 15;
                g2d.drawString(description, descX, descY);
            }
            
            g2d.dispose();
        }
    }
    
    private void handleCardAction(String action) {
        switch(action) {
            case "RegisterStudent": new RegisterStudent().setVisible(true); break;
            case "UpdateStudent": new UpdateStudent().setVisible(true); break;
            case "SearchStudent": new SearchStudent().setVisible(true); break;
            case "MarksEntry": new MarksEntry().setVisible(true); break;
            case "Reports": new Reports().setVisible(true); break;
            case "Export": exportData(); break;
            case "Settings": new Settings().setVisible(true); break;
            case "IncomingTransfer": 
                try {
                    new IncomingTransferDialog(this).setVisible(true);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "IncomingTransferDialog not found.", "Error", JOptionPane.ERROR_MESSAGE);
                }
                break;
            case "TransferInbox": 
                try {
                    new TransferInbox().setVisible(true);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "TransferInbox not found.", "Error", JOptionPane.ERROR_MESSAGE);
                }
                break;
            case "TransferHistory": 
                try {
                    new TransferHistoryReport().setVisible(true);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "TransferHistoryReport not found.", "Error", JOptionPane.ERROR_MESSAGE);
                }
                break;
            case "Logout":
                int confirm = JOptionPane.showConfirmDialog(this, LanguageManager.get("logout") + "?", LanguageManager.get("confirm"), JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) { dispose(); new LoginForm().setVisible(true); }
                break;
        }
    }
    
    private JPanel createImageCarousel() {
        JPanel carouselPanel = new JPanel(new BorderLayout());
        carouselPanel.setOpaque(false);
        carouselPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        allCards.clear();
        for (String[] cardInfo : cardData) {
            ImageCardPanel card = new ImageCardPanel(cardInfo[0], cardInfo[1], cardInfo[2], cardInfo[3]);
            allCards.add(card);
        }
        
        cardsContainer = new JPanel(null);
        cardsContainer.setOpaque(false);
        cardsContainer.setPreferredSize(new Dimension(1300, 200));
        for (ImageCardPanel card : allCards) { cardsContainer.add(card); }
        
        JPanel leftEdgePanel = createEdgePanel(true);
        JPanel rightEdgePanel = createEdgePanel(false);
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(leftEdgePanel, BorderLayout.WEST);
        wrapper.add(cardsContainer, BorderLayout.CENTER);
        wrapper.add(rightEdgePanel, BorderLayout.EAST);
        carouselPanel.add(wrapper, BorderLayout.CENTER);
        updatePyramidLayout();
        return carouselPanel;
    }
    
    private void updatePyramidLayout() {
        if (isAnimating) return;
        int containerWidth = cardsContainer.getWidth();
        if (containerWidth <= 0) containerWidth = 1250;
        int centerX = containerWidth / 2;
        int baseCardWidth = 210;
        int baseCardHeight = 155;
        int centerSpacing = 240;
        int outerSpacing = 200;
        int sameY = 20;
        
        for (int i = 0; i < allCards.size(); i++) {
            ImageCardPanel card = allCards.get(i);
            int offset = i - currentIndex;
            int absOffset = Math.abs(offset);
            float scale, opacity;
            int x;
            if (offset == 0) { scale = 1.25f; opacity = 1.0f; x = centerX - (int)(baseCardWidth * scale / 2); }
            else if (absOffset == 1) { scale = 0.95f; opacity = 0.85f; int direction = offset < 0 ? -1 : 1; x = centerX + (direction * centerSpacing) - (int)(baseCardWidth * scale / 2); }
            else if (absOffset == 2) { scale = 0.75f; opacity = 0.70f; int direction = offset < 0 ? -1 : 1; x = centerX + (direction * (centerSpacing + outerSpacing)) - (int)(baseCardWidth * scale / 2); }
            else if (absOffset == 3) { scale = 0.60f; opacity = 0.55f; int direction = offset < 0 ? -1 : 1; x = centerX + (direction * (centerSpacing + outerSpacing * 2)) - (int)(baseCardWidth * scale / 2); }
            else { scale = 0.45f; opacity = 0.40f; int direction = offset < 0 ? -1 : 1; x = centerX + (direction * (centerSpacing + outerSpacing * 3)) - (int)(baseCardWidth * scale / 2); }
            card.setBounds(x, sameY, (int)(baseCardWidth * scale), (int)(baseCardHeight * scale));
            card.setScaleAndOpacity(scale, opacity);
        }
        cardsContainer.repaint();
    }
    
    private void shiftLeft() { if (isAnimating || currentIndex <= 0) return; isAnimating = true; currentIndex--; smoothTransition(); }
    private void shiftRight() { if (isAnimating || currentIndex >= allCards.size() - 1) return; isAnimating = true; currentIndex++; smoothTransition(); }
    
    private void smoothTransition() {
        new Thread(() -> {
            try { for (int step = 0; step <= 20; step++) { Thread.sleep(20); SwingUtilities.invokeLater(this::updatePyramidLayout); } isAnimating = false; updatePyramidLayout(); } 
            catch (InterruptedException e) { isAnimating = false; }
        }).start();
    }
    
    private JPanel createEdgePanel(boolean isLeftEdge) {
        JPanel edgePanel = new JPanel();
        edgePanel.setOpaque(false);
        edgePanel.setPreferredSize(new Dimension(EDGE_THRESHOLD, 180));
        edgePanel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        edgePanel.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                if (isAnimating) return;
                if (isLeftEdge) { isHoveringLeftEdge = true; isHoveringRightEdge = false; }
                else { isHoveringRightEdge = true; isHoveringLeftEdge = false; }
                edgeScrollTimer.start();
                edgePanel.setBackground(new Color(255, 255, 255, 40));
            }
            public void mouseExited(MouseEvent e) {
                isHoveringLeftEdge = false; isHoveringRightEdge = false;
                edgeScrollTimer.stop();
                edgePanel.setBackground(null); edgePanel.setOpaque(false);
            }
        });
        edgePanel.setLayout(new GridBagLayout());
        JLabel arrowLabel = new JLabel(isLeftEdge ? "<" : ">");
        arrowLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        arrowLabel.setForeground(new Color(255, 255, 255, 220));
        edgePanel.add(arrowLabel);
        return edgePanel;
    }
    
    private void setupEdgeScrolling() {
        edgeScrollTimer = new Timer(SCROLL_INTERVAL_MS, e -> {
            if (!isAnimating) {
                if (isHoveringLeftEdge && currentIndex > 0) shiftLeft();
                else if (isHoveringRightEdge && currentIndex < allCards.size() - 1) shiftRight();
            }
        });
        edgeScrollTimer.setRepeats(true);
        edgeScrollTimer.setInitialDelay(SCROLL_DELAY_MS);
    }
    
    private void exportData() {
        String[] options = {LanguageManager.get("students"), LanguageManager.get("marks"), "Both"};
        int choice = JOptionPane.showOptionDialog(this, LanguageManager.get("export") + "?", LanguageManager.get("export"), JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
        if (choice == 0) exportToCSV("students");
        else if (choice == 1) exportToCSV("marks");
        else if (choice == 2) { exportToCSV("students"); exportToCSV("marks"); }
        
        addActivitySimple("export", LanguageManager.get("export") + " completed");
    }
    
    private void exportToCSV(String table) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setSelectedFile(new java.io.File(table + "_" + System.currentTimeMillis() + ".csv"));
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try (Connection conn = DatabaseConnection.getConnection();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT * FROM " + table);
                 java.io.PrintWriter writer = new java.io.PrintWriter(fileChooser.getSelectedFile())) {
                ResultSetMetaData meta = rs.getMetaData();
                for (int i = 1; i <= meta.getColumnCount(); i++) { writer.print(meta.getColumnName(i)); if (i < meta.getColumnCount()) writer.print(","); }
                writer.println();
                while (rs.next()) {
                    for (int i = 1; i <= meta.getColumnCount(); i++) { writer.print(rs.getString(i)); if (i < meta.getColumnCount()) writer.print(","); }
                    writer.println();
                }
                JOptionPane.showMessageDialog(this, LanguageManager.get("export") + " completed!");
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); }
        }
    }
    
    private void startClock() {
        timer = new Timer(1000, e -> timeLabel.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("hh:mm:ss a"))));
        timer.start();
    }
    
    private void startStatsUpdater() { Timer statsTimer = new Timer(30000, e -> updateStats()); statsTimer.start(); }
    
    // ========== FULL SCREEN TOGGLE METHOD ==========
    private void toggleFullScreen() {
        GraphicsDevice gd = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
        
        if (isFullScreen) {
            // Exit full screen
            gd.setFullScreenWindow(null);
            setVisible(true);
            setExtendedState(JFrame.NORMAL);
            setUndecorated(false);
            setSize(normalSize);
            if (normalLocation != null) {
                setLocation(normalLocation);
            }
            setResizable(false);
            isFullScreen = false;
        } else {
            // Save normal state
            normalSize = getSize();
            normalLocation = getLocation();
            
            // Enter full screen
            setUndecorated(true);
            gd.setFullScreenWindow(this);
            setVisible(true);
            isFullScreen = true;
        }
        
        // Refresh layout
        revalidate();
        repaint();
    }
    // ===============================================
    
    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(15, 80, 10, 35));
        JPanel welcomePanel = new JPanel();
        welcomePanel.setOpaque(false);
        welcomePanel.setLayout(new BoxLayout(welcomePanel, BoxLayout.Y_AXIS));
        
        try {
            File imageFile = new File("C:\\Users\\USER\\Desktop\\StudentProject\\images\\logo.jpg");
            if (imageFile.exists()) {
                ImageIcon originalIcon = new ImageIcon(imageFile.getPath());
                BufferedImage transparentImg = new BufferedImage(originalIcon.getIconWidth(), originalIcon.getIconHeight(), BufferedImage.TYPE_INT_ARGB);
                Graphics2D g2d = transparentImg.createGraphics();
                g2d.drawImage(originalIcon.getImage(), 0, 0, null);
                g2d.dispose();
                for (int y = 0; y < transparentImg.getHeight(); y++) {
                    for (int x = 0; x < transparentImg.getWidth(); x++) {
                        int pixel = transparentImg.getRGB(x, y);
                        int red = (pixel >> 16) & 0xff, green = (pixel >> 8) & 0xff, blue = pixel & 0xff;
                        if (red > 240 && green > 240 && blue > 240) transparentImg.setRGB(x, y, 0x00FFFFFF);
                    }
                }
                Image scaledImage = transparentImg.getScaledInstance(40, 40, Image.SCALE_SMOOTH);
                JLabel logoLabel = new JLabel(new ImageIcon(scaledImage));
                logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
                welcomePanel.add(logoLabel);
                welcomePanel.add(Box.createVerticalStrut(5));
            }
        } catch (Exception e) {}
        
        ThemeManager.ThemeColors colors = ThemeManager.getCurrentColors();
        welcomeLabel = new JLabel(LanguageManager.get("welcome"));
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        welcomeLabel.setForeground(colors.textColor);
        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        subtitleLabel = new JLabel(LanguageManager.get("subtitle"));
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subtitleLabel.setForeground(colors.textColor);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        welcomePanel.add(welcomeLabel);
        welcomePanel.add(Box.createVerticalStrut(3));
        welcomePanel.add(subtitleLabel);
        
        JPanel statsPanel = new JPanel();
        statsPanel.setOpaque(false);
        statsPanel.setLayout(new BoxLayout(statsPanel, BoxLayout.Y_AXIS));
        statsPanel.setAlignmentX(Component.RIGHT_ALIGNMENT);
        statsLabel = new JLabel("Loading stats...");
        statsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statsLabel.setForeground(colors.textColor);
        timeLabel = new JLabel("");
        timeLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        timeLabel.setForeground(colors.textColor);
        statsPanel.add(timeLabel);
        statsPanel.add(Box.createVerticalStrut(3));
        statsPanel.add(statsLabel);
        
        // ========== FULL SCREEN BUTTON ==========
        JButton fullScreenBtn = new JButton("⛶");
        fullScreenBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        fullScreenBtn.setForeground(colors.textColor);
        fullScreenBtn.setBackground(new Color(0, 0, 0, 0));
        fullScreenBtn.setBorderPainted(false);
        fullScreenBtn.setFocusPainted(false);
        fullScreenBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        fullScreenBtn.setToolTipText("Toggle Full Screen (F11)");
        fullScreenBtn.addActionListener(e -> toggleFullScreen());
        
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightPanel.setOpaque(false);
        rightPanel.add(fullScreenBtn);
        rightPanel.add(statsPanel);
        
        header.add(welcomePanel, BorderLayout.WEST);
        header.add(rightPanel, BorderLayout.EAST);
        
        return header;
    }
    
    private JPanel createFooterPanel() {
        JPanel footer = new JPanel();
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(8, 30, 12, 30));
        ThemeManager.ThemeColors colors = ThemeManager.getCurrentColors();
        JLabel footerLabel = new JLabel("Student Management System v2.0 | Transfer System | Auto-refreshes every 30s | Press ⛶ or F11 for Full Screen");
        footerLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        footerLabel.setForeground(colors.textColor);
        footerLabel.setHorizontalAlignment(SwingConstants.CENTER);
        footer.add(footerLabel);
        return footer;
    }
}