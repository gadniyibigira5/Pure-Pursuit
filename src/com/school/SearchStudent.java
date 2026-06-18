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
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;

public class SearchStudent extends JFrame implements LanguageManager.LanguageChangeListener {
    private JTextField searchField;
    private JComboBox<String> searchType;
    private JButton searchBtn, clearBtn, closeBtn, transferBtn, printCardBtn, sendEmailBtn, viewDetailsBtn;
    private JPanel resultPanel;
    private JScrollPane resultScrollPane;
    private JTable resultsTable;
    private DefaultTableModel tableModel;
    private JPanel detailPanel;
    private ThemeManager.ThemeChangeListener themeListener;
    private String currentStudentId = null;
    private String currentStudentName = null;
    private String currentStudentClass = null;
    private String currentStudentEmail = null;
    private String currentStudentStatus = null;
    private byte[] currentStudentPhoto = null;
    private String currentStudentPhone = null;
    private String currentStudentGender = null;
    private String currentStudentParent = null;
    private String currentStudentDob = null;
    private JSplitPane splitPane;
    
    public SearchStudent() {
        setTitle("Search Student - Student Profile Viewer");
        setSize(1400, 750);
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
        titlePanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));
        JLabel titleLabel = new JLabel("🔍 Search Student");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        titlePanel.add(titleLabel);
        mainPanel.add(titlePanel, BorderLayout.NORTH);
        
        // Search Panel
        JPanel searchPanel = createSearchPanel();
        mainPanel.add(searchPanel, BorderLayout.CENTER);
        
        add(mainPanel);
        
        applyTheme(ThemeManager.getCurrentColors());
        themeListener = colors -> applyTheme(colors);
        ThemeManager.addThemeChangeListener(themeListener);
        
        LanguageManager.addLanguageChangeListener(this);
    }
    
    private JPanel createSearchPanel() {
        JPanel searchPanel = new JPanel(new BorderLayout());
        searchPanel.setOpaque(false);
        searchPanel.setBorder(BorderFactory.createEmptyBorder(5, 20, 15, 20));
        
        // Top search bar
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        searchBar.setOpaque(false);
        searchBar.setBorder(BorderFactory.createEmptyBorder(5, 0, 15, 0));
        
        JLabel searchLabel = new JLabel("Search by:");
        searchLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        searchLabel.setForeground(Color.WHITE);
        
        searchType = new JComboBox<>(new String[]{"ID", "Name", "Class"});
        searchType.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        searchType.setPreferredSize(new Dimension(90, 32));
        
        searchField = new JTextField(18);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        searchField.setPreferredSize(new Dimension(180, 32));
        
        searchBtn = createStyledButton("🔍 Search", new Color(64, 93, 230));
        clearBtn = createStyledButton("Clear", new Color(108, 117, 125));
        
        searchBtn.addActionListener(e -> performSearch());
        clearBtn.addActionListener(e -> clearAll());
        searchField.addActionListener(e -> performSearch());
        
        searchBar.add(searchLabel);
        searchBar.add(searchType);
        searchBar.add(searchField);
        searchBar.add(searchBtn);
        searchBar.add(clearBtn);
        
        searchPanel.add(searchBar, BorderLayout.NORTH);
        
        // Create split pane for results list and details
        splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setOpaque(false);
        splitPane.setBorder(null);
        splitPane.setDividerSize(8);
        splitPane.setResizeWeight(0.35);
        
        // Left side - Results Table
        JPanel leftPanel = createResultsPanel();
        splitPane.setLeftComponent(leftPanel);
        
        // Right side - Student Details
        detailPanel = createDetailPanel();
        splitPane.setRightComponent(detailPanel);
        
        searchPanel.add(splitPane, BorderLayout.CENTER);
        
        return searchPanel;
    }
    
    private JPanel createResultsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 5));
        
        JLabel resultsLabel = new JLabel("📋 Search Results");
        resultsLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        resultsLabel.setForeground(Color.WHITE);
        resultsLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 8, 5));
        panel.add(resultsLabel, BorderLayout.NORTH);
        
        String[] columns = {"ID", "Name", "Class", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        resultsTable = new JTable(tableModel);
        resultsTable.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        resultsTable.setRowHeight(30);
        resultsTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 11));
        resultsTable.getTableHeader().setBackground(new Color(64, 93, 230));
        resultsTable.getTableHeader().setForeground(Color.WHITE);
        resultsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedStudentDetails();
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(resultsTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createDetailPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 0));
        
        JLabel detailsLabel = new JLabel("👤 Student Details");
        detailsLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        detailsLabel.setForeground(Color.WHITE);
        detailsLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 8, 5));
        panel.add(detailsLabel, BorderLayout.NORTH);
        
        // Card container for student details
        JPanel cardContainer = new JPanel(new BorderLayout());
        cardContainer.setOpaque(false);
        cardContainer.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        
        // Initial message panel
        JPanel initialPanel = new JPanel();
        initialPanel.setOpaque(false);
        initialPanel.setLayout(new BoxLayout(initialPanel, BoxLayout.Y_AXIS));
        JLabel infoLabel = new JLabel("🔍 Select a student from the list");
        infoLabel.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        infoLabel.setForeground(Color.WHITE);
        infoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        initialPanel.add(Box.createVerticalGlue());
        initialPanel.add(infoLabel);
        initialPanel.add(Box.createVerticalGlue());
        cardContainer.add(initialPanel, BorderLayout.CENTER);
        
        panel.add(cardContainer, BorderLayout.CENTER);
        
        // Button panel at bottom
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(8, 0, 5, 0));
        
        transferBtn = createStyledButton("🔄 Transfer", new Color(255, 152, 0));
        printCardBtn = createStyledButton("🖨️ Print Card", new Color(156, 39, 176));
        sendEmailBtn = createStyledButton("📧 Send Email", new Color(46, 125, 50));
        
        transferBtn.setEnabled(false);
        printCardBtn.setEnabled(false);
        sendEmailBtn.setEnabled(false);
        
        transferBtn.addActionListener(e -> openTransferDialog());
        printCardBtn.addActionListener(e -> printSchoolCard());
        sendEmailBtn.addActionListener(e -> openEmailDialog());
        
        buttonPanel.add(transferBtn);
        buttonPanel.add(printCardBtn);
        buttonPanel.add(sendEmailBtn);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private void performSearch() {
        String type = (String) searchType.getSelectedItem();
        String value = searchField.getText().trim();
        
        if (value.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter search value", "Search", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        tableModel.setRowCount(0);
        
        String sql;
        if (type.equals("ID")) {
            sql = "SELECT student_id, first_name, last_name, class, status, email, phone, gender, parent_name, dob, photo FROM students WHERE student_id = ?";
        } else if (type.equals("Name")) {
            sql = "SELECT student_id, first_name, last_name, class, status, email, phone, gender, parent_name, dob, photo FROM students WHERE first_name LIKE ? OR last_name LIKE ?";
        } else {
            sql = "SELECT student_id, first_name, last_name, class, status, email, phone, gender, parent_name, dob, photo FROM students WHERE class LIKE ?";
        }
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            if (type.equals("ID")) {
                ps.setString(1, value);
            } else if (type.equals("Name")) {
                ps.setString(1, "%" + value + "%");
                ps.setString(2, "%" + value + "%");
            } else {
                ps.setString(1, "%" + value + "%");
            }
            
            ResultSet rs = ps.executeQuery();
            
            boolean found = false;
            while (rs.next()) {
                found = true;
                String id = rs.getString("student_id");
                String firstName = rs.getString("first_name");
                String lastName = rs.getString("last_name");
                String className = rs.getString("class");
                String status = rs.getString("status");
                
                tableModel.addRow(new Object[]{
                    id,
                    firstName + " " + lastName,
                    className,
                    status
                });
            }
            
            if (!found) {
                JOptionPane.showMessageDialog(this, "No students found matching: " + value, "No Results", JOptionPane.INFORMATION_MESSAGE);
                clearStudentDetails();
            } else if (type.equals("ID") && tableModel.getRowCount() == 1) {
                resultsTable.setRowSelectionInterval(0, 0);
                loadSelectedStudentDetails();
            }
            
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error searching: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadSelectedStudentDetails() {
        int row = resultsTable.getSelectedRow();
        if (row < 0) return;
        
        currentStudentId = (String) tableModel.getValueAt(row, 0);
        
        String sql = "SELECT * FROM students WHERE student_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, currentStudentId);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                currentStudentName = rs.getString("first_name") + " " + rs.getString("last_name");
                currentStudentClass = rs.getString("class");
                currentStudentEmail = rs.getString("email");
                currentStudentStatus = rs.getString("status");
                currentStudentPhoto = rs.getBytes("photo");
                currentStudentPhone = rs.getString("phone");
                currentStudentGender = rs.getString("gender");
                currentStudentParent = rs.getString("parent_name");
                currentStudentDob = rs.getString("dob");
                
                boolean isActive = "Active".equals(currentStudentStatus);
                transferBtn.setEnabled(isActive);
                printCardBtn.setEnabled(true);
                sendEmailBtn.setEnabled(currentStudentEmail != null && !currentStudentEmail.isEmpty());
                
                updateDetailPanel();
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
    
    private void updateDetailPanel() {
        JPanel cardContainer = new JPanel(new BorderLayout());
        cardContainer.setOpaque(false);
        cardContainer.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
        
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout());
        card.setBackground(new Color(255, 255, 255, 245));
        card.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(12),
            BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));
        
        // === HEADER with photo and name ===
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        // Photo - smaller size
        JPanel photoPanel = new JPanel();
        photoPanel.setOpaque(false);
        photoPanel.setPreferredSize(new Dimension(70, 70));
        
        JLabel photoLabel = new JLabel();
        photoLabel.setPreferredSize(new Dimension(65, 65));
        photoLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        if (currentStudentPhoto != null && currentStudentPhoto.length > 0) {
            ImageIcon photoIcon = new ImageIcon(currentStudentPhoto);
            Image scaledPhoto = photoIcon.getImage().getScaledInstance(65, 65, Image.SCALE_SMOOTH);
            photoLabel.setIcon(new ImageIcon(scaledPhoto));
        } else {
            photoLabel.setText("📷");
            photoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 30));
            photoLabel.setForeground(new Color(150, 150, 150));
        }
        photoPanel.add(photoLabel);
        
        // Student basic info
        JPanel infoPanel = new JPanel();
        infoPanel.setOpaque(false);
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        
        JLabel nameLabel = new JLabel(currentStudentName);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        nameLabel.setForeground(new Color(20, 30, 60));
        
        JLabel idLabel = new JLabel("ID: " + currentStudentId);
        idLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        
        JLabel classLabel = new JLabel("Class: " + currentStudentClass);
        classLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        
        JLabel statusLabel = new JLabel("Status: " + currentStudentStatus);
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        Color statusColor = "Active".equals(currentStudentStatus) ? new Color(46, 125, 50) : 
                           ("Transferred".equals(currentStudentStatus) ? new Color(255, 152, 0) : new Color(220, 53, 69));
        statusLabel.setForeground(statusColor);
        
        infoPanel.add(nameLabel);
        infoPanel.add(Box.createVerticalStrut(3));
        infoPanel.add(idLabel);
        infoPanel.add(Box.createVerticalStrut(2));
        infoPanel.add(classLabel);
        infoPanel.add(Box.createVerticalStrut(2));
        infoPanel.add(statusLabel);
        
        headerPanel.add(photoPanel, BorderLayout.WEST);
        headerPanel.add(infoPanel, BorderLayout.CENTER);
        
        // === DETAILS GRID (2 columns, smaller font) ===
        JPanel detailsPanel = new JPanel(new GridLayout(3, 2, 10, 5));
        detailsPanel.setOpaque(false);
        detailsPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            "Personal Information",
            TitledBorder.LEFT, TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 11),
            new Color(64, 93, 230)
        ));
        
        // Calculate age
        int age = calculateAge(currentStudentDob);
        
        detailsPanel.add(createDetailLabel("Gender:"));
        detailsPanel.add(createDetailValue(currentStudentGender != null ? currentStudentGender : "N/A"));
        detailsPanel.add(createDetailLabel("Date of Birth:"));
        detailsPanel.add(createDetailValue(currentStudentDob != null ? currentStudentDob : "N/A"));
        detailsPanel.add(createDetailLabel("Age:"));
        detailsPanel.add(createDetailValue(age > 0 ? age + " years" : "N/A"));
        detailsPanel.add(createDetailLabel("Phone:"));
        detailsPanel.add(createDetailValue(currentStudentPhone != null ? currentStudentPhone : "N/A"));
        detailsPanel.add(createDetailLabel("Email:"));
        detailsPanel.add(createDetailValue(currentStudentEmail != null && !currentStudentEmail.isEmpty() ? currentStudentEmail : "N/A"));
        detailsPanel.add(createDetailLabel("Parent/Guardian:"));
        detailsPanel.add(createDetailValue(currentStudentParent != null ? currentStudentParent : "N/A"));
        
        // === MARKS SECTION (compact) ===
        JPanel marksPanel = createCompactMarksPanel(currentStudentId);
        
        // === PERFORMANCE SECTION (compact) ===
        JPanel performancePanel = createCompactPerformancePanel(currentStudentId);
        
        // Combine marks and performance
        JPanel statsPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        statsPanel.setOpaque(false);
        statsPanel.add(marksPanel);
        statsPanel.add(performancePanel);
        
        card.add(headerPanel, BorderLayout.NORTH);
        card.add(detailsPanel, BorderLayout.CENTER);
        card.add(statsPanel, BorderLayout.SOUTH);
        
        cardContainer.add(card, BorderLayout.CENTER);
        
        // Update the detail panel
        Component oldComp = ((BorderLayout) detailPanel.getLayout()).getLayoutComponent(BorderLayout.CENTER);
        if (oldComp != null) detailPanel.remove(oldComp);
        detailPanel.add(cardContainer, BorderLayout.CENTER);
        detailPanel.revalidate();
        detailPanel.repaint();
    }
    
    private JPanel createCompactMarksPanel(String studentId) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        
        JPanel innerCard = new JPanel(new BorderLayout());
        innerCard.setOpaque(false);
        innerCard.setBackground(new Color(255, 255, 255, 240));
        innerCard.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(8),
            BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));
        
        JLabel titleLabel = new JLabel("📚 Marks");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        titleLabel.setForeground(new Color(64, 93, 230));
        
        String[] columns = {"Subject", "Marks", "Grade"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        
        String sql = "SELECT subject, marks_obtained FROM marks WHERE student_id = ? LIMIT 4";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String subject = rs.getString("subject");
                int marks = rs.getInt("marks_obtained");
                String grade = calculateGrade(marks);
                model.addRow(new Object[]{subject, marks, grade});
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        
        if (model.getRowCount() == 0) {
            model.addRow(new Object[]{"No marks", "-", "-"});
        }
        
        JTable marksTable = new JTable(model);
        marksTable.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        marksTable.setRowHeight(22);
        marksTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 10));
        marksTable.getTableHeader().setBackground(new Color(64, 93, 230));
        marksTable.getTableHeader().setForeground(Color.WHITE);
        
        JScrollPane tableScroll = new JScrollPane(marksTable);
        tableScroll.setPreferredSize(new Dimension(0, 100));
        
        innerCard.add(titleLabel, BorderLayout.NORTH);
        innerCard.add(tableScroll, BorderLayout.CENTER);
        
        panel.add(innerCard, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createCompactPerformancePanel(String studentId) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        
        JPanel innerCard = new JPanel();
        innerCard.setLayout(new BoxLayout(innerCard, BoxLayout.Y_AXIS));
        innerCard.setOpaque(false);
        innerCard.setBackground(new Color(255, 255, 255, 240));
        innerCard.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(8),
            BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));
        
        JLabel titleLabel = new JLabel("📊 Performance");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        titleLabel.setForeground(new Color(64, 93, 230));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        String sql = "SELECT marks_obtained FROM marks WHERE student_id = ?";
        int total = 0, count = 0;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                total += rs.getInt("marks_obtained");
                count++;
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        
        JPanel statsPanel = new JPanel(new GridLayout(3, 1, 0, 5));
        statsPanel.setOpaque(false);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        
        if (count > 0) {
            double average = (double) total / count;
            String grade = calculateGrade((int)average);
            
            statsPanel.add(createSmallStat("Subjects", String.valueOf(count)));
            statsPanel.add(createSmallStat("Average", String.format("%.1f", average) + "%"));
            statsPanel.add(createSmallStat("Grade", grade));
            
            JLabel performanceLabel = new JLabel(getPerformanceMessage(grade));
            performanceLabel.setFont(new Font("Segoe UI", Font.ITALIC, 9));
            performanceLabel.setForeground(getGradeColor(grade));
            performanceLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            
            innerCard.add(titleLabel);
            innerCard.add(statsPanel);
            innerCard.add(Box.createVerticalStrut(3));
            innerCard.add(performanceLabel);
        } else {
            JLabel noMarksLabel = new JLabel("No marks recorded");
            noMarksLabel.setFont(new Font("Segoe UI", Font.ITALIC, 10));
            noMarksLabel.setForeground(Color.GRAY);
            noMarksLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            innerCard.add(titleLabel);
            innerCard.add(Box.createVerticalStrut(10));
            innerCard.add(noMarksLabel);
        }
        
        panel.add(innerCard, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JLabel createDetailLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 10));
        label.setForeground(new Color(100, 100, 120));
        return label;
    }
    
    private JLabel createDetailValue(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        label.setForeground(new Color(50, 50, 50));
        return label;
    }
    
    private JPanel createSmallStat(String title, String value) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(new Color(255, 255, 255, 200));
        card.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 9));
        titleLabel.setForeground(Color.GRAY);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        valueLabel.setForeground(new Color(64, 93, 230));
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        card.add(titleLabel);
        card.add(valueLabel);
        
        return card;
    }
    
    private void clearStudentDetails() {
        currentStudentId = null;
        currentStudentName = null;
        currentStudentClass = null;
        currentStudentEmail = null;
        currentStudentStatus = null;
        currentStudentPhoto = null;
        transferBtn.setEnabled(false);
        printCardBtn.setEnabled(false);
        sendEmailBtn.setEnabled(false);
        
        JPanel initialPanel = new JPanel();
        initialPanel.setOpaque(false);
        initialPanel.setLayout(new BoxLayout(initialPanel, BoxLayout.Y_AXIS));
        JLabel infoLabel = new JLabel("🔍 Select a student from the list");
        infoLabel.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        infoLabel.setForeground(Color.WHITE);
        infoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        initialPanel.add(Box.createVerticalGlue());
        initialPanel.add(infoLabel);
        initialPanel.add(Box.createVerticalGlue());
        
        Component oldComp = ((BorderLayout) detailPanel.getLayout()).getLayoutComponent(BorderLayout.CENTER);
        if (oldComp != null) detailPanel.remove(oldComp);
        detailPanel.add(initialPanel, BorderLayout.CENTER);
        detailPanel.revalidate();
        detailPanel.repaint();
    }
    
    private void clearAll() {
        searchField.setText("");
        tableModel.setRowCount(0);
        clearStudentDetails();
    }
    
    private void openTransferDialog() {
        if (currentStudentId == null) {
            JOptionPane.showMessageDialog(this, "Please select a student first", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if ("Transferred".equals(currentStudentStatus)) {
            JOptionPane.showMessageDialog(this, 
                "This student has already been transferred.\n" +
                "You can update their status back to 'Active' in the Update Student form.", 
                "Already Transferred", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        TransferStudentDialog transferDialog = new TransferStudentDialog(
            this, 
            currentStudentId, 
            currentStudentName, 
            currentStudentClass,
            currentStudentEmail
        );
        transferDialog.setVisible(true);
        
        performSearch();
    }
    
    private void openEmailDialog() {
        if (currentStudentId == null) {
            JOptionPane.showMessageDialog(this, "Please select a student first", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (currentStudentEmail == null || currentStudentEmail.isEmpty()) {
            int addEmail = JOptionPane.showConfirmDialog(this, 
                "This student has no email address on record.\n" +
                "Would you like to add one in Update Student first?", 
                "No Email Found", JOptionPane.YES_NO_OPTION);
            if (addEmail == JOptionPane.YES_OPTION) {
                new UpdateStudent().setVisible(true);
            }
            return;
        }
        
        showCustomEmailDialog();
    }
    
    private void showCustomEmailDialog() {
        JDialog emailDialog = new JDialog(this, "Send Email to " + currentStudentName, true);
        emailDialog.setSize(500, 450);
        emailDialog.setLocationRelativeTo(this);
        emailDialog.setLayout(new BorderLayout());
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        JLabel headerLabel = new JLabel("📧 Compose Email");
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        headerPanel.add(headerLabel, BorderLayout.WEST);
        
        JLabel toLabel = new JLabel("To: " + currentStudentEmail);
        toLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        toLabel.setForeground(new Color(100, 100, 100));
        headerPanel.add(toLabel, BorderLayout.EAST);
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel subjectLabel = new JLabel("Subject:");
        subjectLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        formPanel.add(subjectLabel, gbc);
        
        gbc.gridy = 1;
        JTextField subjectField = new JTextField();
        subjectField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subjectField.setText("Communication from GREENWOOD SCHOOL");
        formPanel.add(subjectField, gbc);
        
        gbc.gridy = 2;
        JLabel messageLabel = new JLabel("Message:");
        messageLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        formPanel.add(messageLabel, gbc);
        
        gbc.gridy = 3;
        JTextArea messageArea = new JTextArea(6, 40);
        messageArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);
        
        String template = "Dear " + currentStudentName + ",\n\n" +
                          "I hope this message finds you well.\n\n" +
                          "This is a communication regarding your academic progress.\n\n" +
                          "Please feel free to reach out if you have any questions.\n\n" +
                          "Best regards,\n" +
                          "Administration Office\n" +
                          "GREENWOOD SCHOOL";
        messageArea.setText(template);
        
        JScrollPane messageScroll = new JScrollPane(messageArea);
        messageScroll.setPreferredSize(new Dimension(450, 130));
        formPanel.add(messageScroll, gbc);
        
        mainPanel.add(formPanel, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        
        JButton sendBtn = new JButton("📤 Send Email");
        sendBtn.setBackground(new Color(46, 125, 50));
        sendBtn.setForeground(Color.WHITE);
        sendBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        sendBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        sendBtn.setPreferredSize(new Dimension(120, 35));
        sendBtn.addActionListener(e -> {
            String subject = subjectField.getText().trim();
            String message = messageArea.getText().trim();
            
            if (subject.isEmpty()) {
                JOptionPane.showMessageDialog(emailDialog, "Please enter a subject", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (message.isEmpty()) {
                JOptionPane.showMessageDialog(emailDialog, "Please enter a message", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            sendCustomEmail(currentStudentEmail, currentStudentName, subject, message);
            emailDialog.dispose();
        });
        
        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setBackground(new Color(108, 117, 125));
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        cancelBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cancelBtn.setPreferredSize(new Dimension(90, 35));
        cancelBtn.addActionListener(e -> emailDialog.dispose());
        
        buttonPanel.add(sendBtn);
        buttonPanel.add(cancelBtn);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        emailDialog.add(mainPanel);
        emailDialog.setVisible(true);
    }
    
    private void sendCustomEmail(String toEmail, String studentName, String subject, String message) {
        new Thread(() -> {
            try {
                String htmlContent = createCustomEmailContent(studentName, subject, message);
                EmailSender.sendCustomEmail(toEmail, subject, htmlContent);
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(SearchStudent.this, 
                        "Email sent successfully to " + toEmail, 
                        "Email Sent", JOptionPane.INFORMATION_MESSAGE);
                    Dashboard.addActivitySimple("email", "Email sent to: " + studentName);
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(SearchStudent.this, 
                        "Failed to send email: " + ex.getMessage(), 
                        "Error", JOptionPane.ERROR_MESSAGE);
                });
            }
        }).start();
    }
    
    private String createCustomEmailContent(String studentName, String subject, String message) {
        return "<!DOCTYPE html>" +
               "<html>" +
               "<head><style>" +
               "body { font-family: 'Segoe UI', Arial, sans-serif; background-color: #f4f4f4; margin: 0; padding: 20px; }" +
               ".container { max-width: 600px; margin: 0 auto; background: white; border-radius: 15px; overflow: hidden; box-shadow: 0 5px 20px rgba(0,0,0,0.1); }" +
               ".header { background: linear-gradient(135deg, #405de6, #5b51d8, #833ab4); color: white; padding: 15px; text-align: center; }" +
               ".header h1 { margin: 0; font-size: 18px; }" +
               ".content { padding: 20px; }" +
               ".message-box { background: #f8f9fa; border-radius: 8px; padding: 12px; margin: 12px 0; border-left: 3px solid #405de6; }" +
               ".footer { background: #f1f1f1; padding: 12px; text-align: center; color: #666; font-size: 10px; }" +
               "</style></head>" +
               "<body>" +
               "<div class='container'>" +
               "<div class='header'>" +
               "<h1>📧 Communication from GREENWOOD SCHOOL</h1>" +
               "</div>" +
               "<div class='content'>" +
               "<p>Dear <strong>" + studentName + "</strong>,</p>" +
               "<div class='message-box'>" +
               "<p><strong>Subject:</strong> " + subject + "</p>" +
               "<hr>" +
               "<p>" + message.replace("\n", "<br>") + "</p>" +
               "</div>" +
               "<p>This is an automated message from the Student Management System.</p>" +
               "</div>" +
               "<div class='footer'>" +
               "<p>© 2026 GREENWOOD SCHOOL | Student Management System</p>" +
               "</div>" +
               "</div>" +
               "</body>" +
               "</html>";
    }
    
    private void printSchoolCard() {
        if (currentStudentId == null) {
            showError("Please select a student first");
            return;
        }
        
        JDialog cardDialog = new JDialog(this, "Student ID Card", true);
        cardDialog.setSize(480, 650);
        cardDialog.setLocationRelativeTo(this);
        cardDialog.setResizable(false);
        
        JPanel cardPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                g2d.setColor(Color.WHITE);
                g2d.fillRoundRect(12, 12, getWidth() - 24, getHeight() - 24, 20, 20);
                g2d.setColor(new Color(220, 220, 220));
                g2d.setStroke(new BasicStroke(2));
                g2d.drawRoundRect(12, 12, getWidth() - 24, getHeight() - 24, 20, 20);
                g2d.setColor(new Color(20, 30, 60));
                g2d.fillRoundRect(12, 12, getWidth() - 24, 75, 20, 20);
                g2d.fillRect(12, 62, getWidth() - 24, 25);
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Segoe UI", Font.BOLD, 24));
                String schoolName = "GREENWOOD";
                int sw = g2d.getFontMetrics().stringWidth(schoolName);
                g2d.drawString(schoolName, (getWidth() - sw) / 2, 48);
                g2d.setFont(new Font("Segoe UI", Font.BOLD, 14));
                String schoolSub = "SCHOOL";
                int ssw = g2d.getFontMetrics().stringWidth(schoolSub);
                g2d.drawString(schoolSub, (getWidth() - ssw) / 2, 72);
            }
        };
        cardPanel.setLayout(null);
        cardPanel.setPreferredSize(new Dimension(450, 620));
        cardPanel.setBackground(new Color(245, 245, 250));
        
        // Photo frame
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
        photoWrapper.setBounds(45, 105, 110, 110);
        photoWrapper.setLayout(new BorderLayout());
        photoWrapper.setOpaque(false);
        
        JLabel photoDisplay = new JLabel();
        photoDisplay.setHorizontalAlignment(SwingConstants.CENTER);
        
        if (currentStudentPhoto != null && currentStudentPhoto.length > 0) {
            try {
                BufferedImage originalImage = ImageIO.read(new ByteArrayInputStream(currentStudentPhoto));
                if (originalImage != null) {
                    Image scaledPhoto = originalImage.getScaledInstance(106, 106, Image.SCALE_SMOOTH);
                    BufferedImage circularImage = new BufferedImage(106, 106, BufferedImage.TYPE_INT_ARGB);
                    Graphics2D g2d = circularImage.createGraphics();
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2d.setClip(new java.awt.geom.Ellipse2D.Float(0, 0, 106, 106));
                    g2d.drawImage(scaledPhoto, 0, 0, null);
                    g2d.dispose();
                    photoDisplay.setIcon(new ImageIcon(circularImage));
                } else {
                    photoDisplay.setText("📷");
                    photoDisplay.setFont(new Font("Segoe UI", Font.PLAIN, 40));
                }
            } catch (Exception e) {
                photoDisplay.setText("📷");
                photoDisplay.setFont(new Font("Segoe UI", Font.PLAIN, 40));
            }
        } else {
            photoDisplay.setText("📷");
            photoDisplay.setFont(new Font("Segoe UI", Font.PLAIN, 40));
        }
        photoWrapper.add(photoDisplay, BorderLayout.CENTER);
        cardPanel.add(photoWrapper);
        
        // Name
        JLabel nameLabel = new JLabel((currentStudentName != null ? currentStudentName.toUpperCase() : "STUDENT"));
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 17));
        nameLabel.setForeground(new Color(20, 30, 60));
        nameLabel.setBounds(45, 235, 360, 30);
        nameLabel.setHorizontalAlignment(SwingConstants.CENTER);
        cardPanel.add(nameLabel);
        
        JLabel studentLabel = new JLabel("STUDENT");
        studentLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        studentLabel.setForeground(new Color(100, 100, 120));
        studentLabel.setBounds(45, 265, 360, 20);
        studentLabel.setHorizontalAlignment(SwingConstants.CENTER);
        cardPanel.add(studentLabel);
        
        JSeparator separator = new JSeparator();
        separator.setForeground(new Color(200, 200, 210));
        separator.setBounds(45, 295, 360, 2);
        cardPanel.add(separator);
        
        // Info rows
        int yStart = 315;
        int lineHeight = 32;
        int labelX = 65;
        int valueX = 170;
        
        addDetailOnCard(cardPanel, "ID NUMBER", currentStudentId != null ? currentStudentId : "N/A", labelX, yStart, valueX);
        addDetailOnCard(cardPanel, "GRADE", currentStudentClass != null ? currentStudentClass : "N/A", labelX, yStart + lineHeight, valueX);
        addDetailOnCard(cardPanel, "GENDER", currentStudentGender != null ? currentStudentGender : "N/A", labelX, yStart + lineHeight * 2, valueX);
        addDetailOnCard(cardPanel, "PHONE", currentStudentPhone != null ? currentStudentPhone : "N/A", labelX, yStart + lineHeight * 3, valueX);
        addDetailOnCard(cardPanel, "PARENT", currentStudentParent != null ? currentStudentParent : "N/A", labelX, yStart + lineHeight * 4, valueX);
        
        // QR Code
        String qrData = "ID: " + (currentStudentId != null ? currentStudentId : "N/A") + "\n" +
                        "Name: " + (currentStudentName != null ? currentStudentName : "N/A") + "\n" +
                        "Class: " + (currentStudentClass != null ? currentStudentClass : "N/A");
        
        BufferedImage qrImage = generateQRCode(qrData, 100);
        if (qrImage != null) {
            Image scaledQr = qrImage.getScaledInstance(85, 85, Image.SCALE_SMOOTH);
            JLabel qrLabel = new JLabel(new ImageIcon(scaledQr));
            qrLabel.setBounds(310, 420, 85, 85);
            qrLabel.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));
            cardPanel.add(qrLabel);
        }
        
        JLabel issueLabel = new JLabel("Issued: " + LocalDate.now().format(DateTimeFormatter.ofPattern("MM/dd/yyyy")));
        issueLabel.setFont(new Font("Segoe UI", Font.ITALIC, 9));
        issueLabel.setForeground(Color.GRAY);
        issueLabel.setBounds(45, 540, 180, 15);
        cardPanel.add(issueLabel);
        
        JLabel expiryLabel = new JLabel("Expires: " + LocalDate.now().plusYears(1).format(DateTimeFormatter.ofPattern("MM/dd/yyyy")));
        expiryLabel.setFont(new Font("Segoe UI", Font.ITALIC, 9));
        expiryLabel.setForeground(Color.GRAY);
        expiryLabel.setBounds(45, 558, 180, 15);
        cardPanel.add(expiryLabel);
        
        JButton printButton = new JButton("🖨️ PRINT CARD");
        printButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        printButton.setBackground(new Color(20, 30, 60));
        printButton.setForeground(Color.WHITE);
        printButton.setFocusPainted(false);
        printButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        printButton.setBounds(150, 590, 150, 35);
        printButton.addActionListener(e -> {
            try {
                PrinterJob job = PrinterJob.getPrinterJob();
                job.setPrintable((graphics, pageFormat, pageIndex) -> {
                    if (pageIndex > 0) return Printable.NO_SUCH_PAGE;
                    Graphics2D g2d = (Graphics2D) graphics;
                    g2d.translate(pageFormat.getImageableX(), pageFormat.getImageableY());
                    double scale = Math.min(pageFormat.getImageableWidth() / 450, pageFormat.getImageableHeight() / 620);
                    g2d.scale(scale, scale);
                    cardPanel.print(g2d);
                    return Printable.PAGE_EXISTS;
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
        labelComp.setFont(new Font("Segoe UI", Font.BOLD, 10));
        labelComp.setForeground(new Color(100, 100, 120));
        labelComp.setBounds(labelX, y, 85, 22);
        panel.add(labelComp);
        
        JLabel valueComp = new JLabel(value);
        valueComp.setFont(new Font("Segoe UI", Font.BOLD, 13));
        valueComp.setForeground(new Color(20, 30, 60));
        valueComp.setBounds(valueX, y, 180, 22);
        panel.add(valueComp);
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
            return null;
        }
    }
    
    private String calculateGrade(int marks) {
        if (marks >= 90) return "A+";
        if (marks >= 80) return "A";
        if (marks >= 75) return "B+";
        if (marks >= 70) return "B";
        if (marks >= 65) return "C+";
        if (marks >= 60) return "C";
        if (marks >= 55) return "D+";
        if (marks >= 50) return "D";
        if (marks >= 40) return "E";
        return "F";
    }
    
    private Color getGradeColor(String grade) {
        if (grade.contains("A")) return new Color(46, 125, 50);
        if (grade.contains("B")) return new Color(64, 93, 230);
        if (grade.contains("C")) return new Color(255, 152, 0);
        return new Color(220, 53, 69);
    }
    
    private String getPerformanceMessage(String grade) {
        if (grade.contains("A")) return "🎉 Excellent!";
        if (grade.contains("B")) return "👍 Very good!";
        if (grade.contains("C")) return "📚 Good effort!";
        return "🔴 Needs improvement";
    }
    
    private int calculateAge(String dob) {
        if (dob == null || dob.isEmpty()) return -1;
        try {
            LocalDate birthDate = LocalDate.parse(dob);
            return Period.between(birthDate, LocalDate.now()).getYears();
        } catch (Exception e) {
            return -1;
        }
    }
    
    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 11));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(110, 32));
        return button;
    }
    
    private void applyTheme(ThemeManager.ThemeColors colors) {
        repaint();
    }
    
    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
    
    @Override
    public void onLanguageChanged() {
        repaint();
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