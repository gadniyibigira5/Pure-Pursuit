package com.school;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.sql.*;
import java.util.*;
import java.util.List;

public class MarksEntry extends JFrame implements LanguageManager.LanguageChangeListener {
    // Main panels
    private JPanel mainPanel;
    private JPanel contentCard;
    private JTable marksTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> subjectCombo;
    private JComboBox<String> termCombo;
    private JTextField studentIdField, marksField, teacherCommentField;
    private JLabel studentNameLabel, studentClassLabel;
    private JButton searchBtn, saveBtn, updateBtn, deleteBtn, clearBtn, reportCardBtn, exportExcelBtn, viewTrackerBtn;
    private JTextArea resultArea;
    private String currentStudentId = null;
    private int currentMarkId = -1;
    private ThemeManager.ThemeChangeListener themeListener;
    
    // Subject options
    private String[] subjects = {
        "Mathematics", "English", "Kinyarwanda", "French", 
        "Physics", "Chemistry", "Biology", "History", 
        "Geography", "ICT", "Physical Education", "Religion", 
        "Economics", "Accounting", "Literature", "Other"
    };
    
    private String[] terms = {"Term 1", "Term 2", "Term 3", "Final Exam"};
    
    public MarksEntry() {
        setTitle(LanguageManager.get("marks_entry_title"));
        setSize(1300, 800);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        
        // Main panel with gradient background
        mainPanel = new JPanel(new BorderLayout()) {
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
        
        // Title Panel
        JPanel titlePanel = createTitlePanel();
        mainPanel.add(titlePanel, BorderLayout.NORTH);
        
        // Content Panel with Card
        JPanel contentWrapper = new JPanel(new BorderLayout());
        contentWrapper.setOpaque(false);
        contentWrapper.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        
        contentCard = createContentCard();
        contentWrapper.add(contentCard, BorderLayout.CENTER);
        
        mainPanel.add(contentWrapper, BorderLayout.CENTER);
        
        add(mainPanel);
        
        // Register for language changes
        LanguageManager.addLanguageChangeListener(this);
        updateUILanguage();
        
        // Apply theme
        applyTheme(ThemeManager.getCurrentColors());
        themeListener = colors -> applyTheme(colors);
        ThemeManager.addThemeChangeListener(themeListener);
    }
    
    private JPanel createTitlePanel() {
        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        
        JLabel titleLabel = new JLabel("📝 " + LanguageManager.get("marks_entry_title"));
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);
        titlePanel.add(titleLabel);
        
        return titlePanel;
    }
    
    private JPanel createContentCard() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(new Color(255, 255, 255, 245));
        card.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(20),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        // Top Section - Student Search
        JPanel topSection = createTopSection();
        card.add(topSection, BorderLayout.NORTH);
        
        // Center Section - Marks Entry Form + Table
        JSplitPane centerSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        centerSplit.setOpaque(false);
        centerSplit.setBorder(null);
        centerSplit.setDividerSize(10);
        centerSplit.setResizeWeight(0.35);
        
        JPanel formPanel = createFormPanel();
        JPanel tablePanel = createTablePanel();
        
        centerSplit.setTopComponent(formPanel);
        centerSplit.setBottomComponent(tablePanel);
        
        card.add(centerSplit, BorderLayout.CENTER);
        
        // Bottom Section - Buttons
        JPanel bottomSection = createBottomSection();
        card.add(bottomSection, BorderLayout.SOUTH);
        
        return card;
    }
    
    private JPanel createTopSection() {
        JPanel topSection = new JPanel(new GridBagLayout());
        topSection.setOpaque(false);
        topSection.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Student ID Search
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel idLabel = new JLabel(LanguageManager.get("student_id") + ":");
        idLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        topSection.add(idLabel, gbc);
        
        gbc.gridx = 1;
        studentIdField = new JTextField(15);
        studentIdField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        studentIdField.setPreferredSize(new Dimension(150, 35));
        topSection.add(studentIdField, gbc);
        
        gbc.gridx = 2;
        searchBtn = createStyledButton("🔍 " + LanguageManager.get("search"), new Color(64, 93, 230));
        searchBtn.addActionListener(e -> searchStudent());
        topSection.add(searchBtn, gbc);
        
        // Student Info Display
        gbc.gridx = 3; gbc.gridy = 0;
        gbc.gridwidth = 2;
        JPanel infoPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        infoPanel.setOpaque(false);
        studentNameLabel = new JLabel(LanguageManager.get("student_name") + ": --");
        studentNameLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        studentClassLabel = new JLabel(LanguageManager.get("class") + ": --");
        studentClassLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        infoPanel.add(studentNameLabel);
        infoPanel.add(studentClassLabel);
        topSection.add(infoPanel, gbc);
        
        return topSection;
    }
    
    private JPanel createFormPanel() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        formPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(64, 93, 230), 1),
            "📋 " + LanguageManager.get("marks_entry"),
            TitledBorder.LEFT, TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 14),
            new Color(64, 93, 230)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 12, 8, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        
        // Row 0: Subject
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel subjectLabel = new JLabel(LanguageManager.get("subject") + ":");
        subjectLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        formPanel.add(subjectLabel, gbc);
        
        gbc.gridx = 1;
        subjectCombo = new JComboBox<>(subjects);
        subjectCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subjectCombo.setEditable(true);
        formPanel.add(subjectCombo, gbc);
        
        // Row 1: Term
        gbc.gridx = 0; gbc.gridy = 1;
        JLabel termLabel = new JLabel(LanguageManager.get("term") + ":");
        termLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        formPanel.add(termLabel, gbc);
        
        gbc.gridx = 1;
        termCombo = new JComboBox<>(terms);
        termCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        formPanel.add(termCombo, gbc);
        
        // Row 2: Marks
        gbc.gridx = 0; gbc.gridy = 2;
        JLabel marksLabel = new JLabel(LanguageManager.get("marks") + " (0-100):");
        marksLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        formPanel.add(marksLabel, gbc);
        
        gbc.gridx = 1;
        marksField = new JTextField();
        marksField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        formPanel.add(marksField, gbc);
        
        // Row 3: Teacher Comment
        gbc.gridx = 0; gbc.gridy = 3;
        JLabel commentLabel = new JLabel(LanguageManager.get("teacher_comment") + ":");
        commentLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        formPanel.add(commentLabel, gbc);
        
        gbc.gridx = 1;
        teacherCommentField = new JTextField();
        teacherCommentField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        formPanel.add(teacherCommentField, gbc);
        
        // Row 4: Action Buttons
        gbc.gridx = 0; gbc.gridy = 4;
        gbc.gridwidth = 2;
        JPanel actionBtnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        actionBtnPanel.setOpaque(false);
        
        saveBtn = createStyledButton("💾 " + LanguageManager.get("save"), new Color(46, 125, 50));
        updateBtn = createStyledButton("✏️ " + LanguageManager.get("update"), new Color(255, 152, 0));
        deleteBtn = createStyledButton("🗑️ " + LanguageManager.get("delete"), new Color(220, 53, 69));
        clearBtn = createStyledButton("🧹 " + LanguageManager.get("clear"), new Color(108, 117, 125));
        
        saveBtn.addActionListener(e -> saveMarks());
        updateBtn.addActionListener(e -> updateMarks());
        deleteBtn.addActionListener(e -> deleteMarks());
        clearBtn.addActionListener(e -> clearForm());
        
        updateBtn.setEnabled(false);
        deleteBtn.setEnabled(false);
        
        actionBtnPanel.add(saveBtn);
        actionBtnPanel.add(updateBtn);
        actionBtnPanel.add(deleteBtn);
        actionBtnPanel.add(clearBtn);
        formPanel.add(actionBtnPanel, gbc);
        
        return formPanel;
    }
    
    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setOpaque(false);
        tablePanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(64, 93, 230), 1),
            "📊 " + LanguageManager.get("marks_record"),
            TitledBorder.LEFT, TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 14),
            new Color(64, 93, 230)
        ));
        
        String[] columns = {"ID", "Subject", "Marks", "Grade", "Status", "Term", "Comment"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        marksTable = new JTable(tableModel);
        marksTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        marksTable.setRowHeight(30);
        marksTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        marksTable.getTableHeader().setBackground(new Color(64, 93, 230));
        marksTable.getTableHeader().setForeground(Color.WHITE);
        marksTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedMark();
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(marksTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        
        // Performance summary area
        resultArea = new JTextArea(4, 50);
        resultArea.setEditable(false);
        resultArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        resultArea.setBackground(new Color(248, 249, 250));
        resultArea.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        tablePanel.add(new JScrollPane(resultArea), BorderLayout.SOUTH);
        
        return tablePanel;
    }
    
    private JPanel createBottomSection() {
        JPanel bottomSection = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        bottomSection.setOpaque(false);
        bottomSection.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));
        
        reportCardBtn = createStyledButton("📄 " + LanguageManager.get("generate_report_card"), new Color(156, 39, 176));
        exportExcelBtn = createStyledButton("📊 " + LanguageManager.get("export_to_excel"), new Color(0, 120, 215));
        viewTrackerBtn = createStyledButton("📈 " + LanguageManager.get("view_tracker"), new Color(255, 152, 0));
        
        reportCardBtn.addActionListener(e -> generateReportCard());
        exportExcelBtn.addActionListener(e -> exportToExcel());
        viewTrackerBtn.addActionListener(e -> openMarksTracker());
        
        bottomSection.add(reportCardBtn);
        bottomSection.add(exportExcelBtn);
        bottomSection.add(viewTrackerBtn);
        
        return bottomSection;
    }
    
    private void searchStudent() {
        String id = studentIdField.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter Student ID", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String sql = "SELECT first_name, last_name, class FROM students WHERE student_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                currentStudentId = id;
                String fullName = rs.getString("first_name") + " " + rs.getString("last_name");
                studentNameLabel.setText(LanguageManager.get("student_name") + ": " + fullName);
                studentClassLabel.setText(LanguageManager.get("class") + ": " + rs.getString("class"));
                loadMarksTable();
                loadPerformanceSummary();
                updateBtn.setEnabled(true);
                deleteBtn.setEnabled(true);
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "Student not found!", "Error", JOptionPane.ERROR_MESSAGE);
                studentNameLabel.setText(LanguageManager.get("student_name") + ": --");
                studentClassLabel.setText(LanguageManager.get("class") + ": --");
                tableModel.setRowCount(0);
                resultArea.setText("");
                updateBtn.setEnabled(false);
                deleteBtn.setEnabled(false);
                currentStudentId = null;
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadMarksTable() {
        tableModel.setRowCount(0);
        if (currentStudentId == null) return;
        
        String sql = "SELECT id, subject, marks_obtained, term, teacher_comment FROM marks WHERE student_id = ? ORDER BY term, subject";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, currentStudentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                int id = rs.getInt("id");
                String subject = rs.getString("subject");
                int marks = rs.getInt("marks_obtained");
                String grade = calculateGrade(marks);
                String status = marks >= 40 ? "✅ Pass" : "❌ Fail";
                String term = rs.getString("term");
                String comment = rs.getString("teacher_comment");
                tableModel.addRow(new Object[]{id, subject, marks, grade, status, term, comment != null ? comment : ""});
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
    
    private void loadPerformanceSummary() {
        if (currentStudentId == null) return;
        
        String sql = "SELECT marks_obtained, term FROM marks WHERE student_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, currentStudentId);
            ResultSet rs = ps.executeQuery();
            
            int total = 0, count = 0;
            Map<String, Integer> termTotals = new HashMap<>();
            Map<String, Integer> termCounts = new HashMap<>();
            
            while (rs.next()) {
                int marks = rs.getInt("marks_obtained");
                String term = rs.getString("term");
                total += marks;
                count++;
                termTotals.put(term, termTotals.getOrDefault(term, 0) + marks);
                termCounts.put(term, termCounts.getOrDefault(term, 0) + 1);
            }
            
            if (count > 0) {
                double average = (double) total / count;
                String grade = calculateGrade((int)average);
                String performance = getPerformanceMessage(grade);
                
                StringBuilder sb = new StringBuilder();
                sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
                sb.append("📊 ").append(LanguageManager.get("performance_summary")).append("\n");
                sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
                sb.append(LanguageManager.get("total_subjects")).append(": ").append(count).append("\n");
                sb.append(LanguageManager.get("total_marks")).append(": ").append(total).append(" / ").append(count * 100).append("\n");
                sb.append(LanguageManager.get("average")).append(": ").append(String.format("%.2f", average)).append("%\n");
                sb.append(LanguageManager.get("grade")).append(": ").append(grade).append("\n");
                sb.append(LanguageManager.get("performance")).append(": ").append(performance).append("\n");
                
                if (!termTotals.isEmpty()) {
                    sb.append("\n📅 ").append(LanguageManager.get("term_breakdown")).append(":\n");
                    for (String term : termTotals.keySet()) {
                        int tTotal = termTotals.get(term);
                        int tCount = termCounts.get(term);
                        double tAvg = (double) tTotal / tCount;
                        sb.append("   • ").append(term).append(": ").append(String.format("%.2f", tAvg)).append("%");
                        if (tAvg >= 80) sb.append(" ⭐ Excellent");
                        else if (tAvg >= 60) sb.append(" 👍 Good");
                        else if (tAvg >= 40) sb.append(" 📚 Average");
                        else sb.append(" ⚠️ Needs Improvement");
                        sb.append("\n");
                    }
                }
                
                resultArea.setText(sb.toString());
            } else {
                resultArea.setText(LanguageManager.get("no_marks_recorded"));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
    
    private void loadSelectedMark() {
        int row = marksTable.getSelectedRow();
        if (row >= 0) {
            currentMarkId = (int) tableModel.getValueAt(row, 0);
            String subject = (String) tableModel.getValueAt(row, 1);
            int marks = (int) tableModel.getValueAt(row, 2);
            String term = (String) tableModel.getValueAt(row, 5);
            String comment = (String) tableModel.getValueAt(row, 6);
            
            subjectCombo.setSelectedItem(subject);
            termCombo.setSelectedItem(term);
            marksField.setText(String.valueOf(marks));
            teacherCommentField.setText(comment);
            
            saveBtn.setEnabled(false);
            updateBtn.setEnabled(true);
            deleteBtn.setEnabled(true);
        }
    }
    
    private void saveMarks() {
        if (currentStudentId == null) {
            JOptionPane.showMessageDialog(this, "Please search for a student first", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String subject = (String) subjectCombo.getSelectedItem();
        String term = (String) termCombo.getSelectedItem();
        String comment = teacherCommentField.getText().trim();
        int marks;
        
        try {
            marks = Integer.parseInt(marksField.getText().trim());
            if (marks < 0 || marks > 100) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter valid marks (0-100)", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String sql = "INSERT INTO marks (student_id, subject, marks_obtained, term, teacher_comment) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, currentStudentId);
            ps.setString(2, subject);
            ps.setInt(3, marks);
            ps.setString(4, term);
            ps.setString(5, comment);
            ps.executeUpdate();
            
            Dashboard.addActivitySimple("marks", "Marks saved for student: " + currentStudentId + " - " + subject + ": " + marks);
            JOptionPane.showMessageDialog(this, LanguageManager.get("marks_saved"));
            loadMarksTable();
            loadPerformanceSummary();
            clearForm();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updateMarks() {
        if (currentMarkId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a mark to update", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String subject = (String) subjectCombo.getSelectedItem();
        String term = (String) termCombo.getSelectedItem();
        String comment = teacherCommentField.getText().trim();
        int marks;
        
        try {
            marks = Integer.parseInt(marksField.getText().trim());
            if (marks < 0 || marks > 100) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter valid marks (0-100)", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String sql = "UPDATE marks SET subject=?, marks_obtained=?, term=?, teacher_comment=? WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, subject);
            ps.setInt(2, marks);
            ps.setString(3, term);
            ps.setString(4, comment);
            ps.setInt(5, currentMarkId);
            ps.executeUpdate();
            
            Dashboard.addActivitySimple("marks", "Marks updated for student: " + currentStudentId);
            JOptionPane.showMessageDialog(this, LanguageManager.get("marks_updated"));
            loadMarksTable();
            loadPerformanceSummary();
            clearForm();
            saveBtn.setEnabled(true);
            updateBtn.setEnabled(false);
            deleteBtn.setEnabled(false);
            currentMarkId = -1;
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void deleteMarks() {
        if (currentMarkId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a mark to delete", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this mark?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        
        String sql = "DELETE FROM marks WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, currentMarkId);
            ps.executeUpdate();
            
            Dashboard.addActivitySimple("marks", "Marks deleted for student: " + currentStudentId);
            JOptionPane.showMessageDialog(this, LanguageManager.get("marks_deleted"));
            loadMarksTable();
            loadPerformanceSummary();
            clearForm();
            saveBtn.setEnabled(true);
            updateBtn.setEnabled(false);
            deleteBtn.setEnabled(false);
            currentMarkId = -1;
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void clearForm() {
        subjectCombo.setSelectedIndex(0);
        termCombo.setSelectedIndex(0);
        marksField.setText("");
        teacherCommentField.setText("");
        marksTable.clearSelection();
        saveBtn.setEnabled(true);
        updateBtn.setEnabled(false);
        deleteBtn.setEnabled(false);
        currentMarkId = -1;
    }
    
    private void generateReportCard() {
        if (currentStudentId == null) {
            JOptionPane.showMessageDialog(this, "Please search for a student first", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Get student name and class for the dialog
        String studentName = studentNameLabel.getText().replace("Student Name: ", "");
        String studentClass = studentClassLabel.getText().replace("Class: ", "");
        
        try {
            // Try to open ReportCardDialog if available
            Class<?> dialogClass = Class.forName("com.school.ReportCardDialog");
            java.lang.reflect.Constructor<?> constructor = dialogClass.getConstructor(JFrame.class, String.class, String.class, String.class);
            JDialog dialog = (JDialog) constructor.newInstance(this, currentStudentId, studentName, studentClass);
            dialog.setVisible(true);
        } catch (Exception ex) {
            // Fallback: Show simple report card in message dialog
            showSimpleReportCard();
        }
    }
    
    private void showSimpleReportCard() {
        StringBuilder sb = new StringBuilder();
        sb.append("═══════════════════════════════════════════════════\n");
        sb.append("              STUDENT REPORT CARD\n");
        sb.append("═══════════════════════════════════════════════════\n");
        sb.append("Student: ").append(studentNameLabel.getText().replace("Student Name: ", "")).append("\n");
        sb.append("Class: ").append(studentClassLabel.getText().replace("Class: ", "")).append("\n");
        sb.append("ID: ").append(currentStudentId).append("\n");
        sb.append("───────────────────────────────────────────────────\n");
        
        // Get marks from database
        String sql = "SELECT subject, marks_obtained, term FROM marks WHERE student_id = ? ORDER BY term, subject";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, currentStudentId);
            ResultSet rs = ps.executeQuery();
            
            sb.append(String.format("%-20s %10s %10s\n", "SUBJECT", "MARKS", "GRADE"));
            sb.append("───────────────────────────────────────────────────\n");
            
            int total = 0, count = 0;
            while (rs.next()) {
                String subject = rs.getString("subject");
                int marks = rs.getInt("marks_obtained");
                String grade = calculateGrade(marks);
                sb.append(String.format("%-20s %10d %10s\n", subject, marks, grade));
                total += marks;
                count++;
            }
            
            if (count > 0) {
                double avg = (double) total / count;
                sb.append("───────────────────────────────────────────────────\n");
                sb.append(String.format("TOTAL: %d/%d\n", total, count * 100));
                sb.append(String.format("AVERAGE: %.2f%%\n", avg));
                sb.append("GRADE: ").append(calculateGrade((int)avg)).append("\n");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        
        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        textArea.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(textArea), "Report Card", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void exportToExcel() {
        if (currentStudentId == null) {
            JOptionPane.showMessageDialog(this, "Please search for a student first", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setSelectedFile(new java.io.File("Marks_" + currentStudentId + "_" + System.currentTimeMillis() + ".csv"));
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try (java.io.PrintWriter writer = new java.io.PrintWriter(fileChooser.getSelectedFile())) {
                writer.println("Student ID," + currentStudentId);
                writer.println("Student Name," + studentNameLabel.getText().replace("Student Name: ", ""));
                writer.println("Class," + studentClassLabel.getText().replace("Class: ", ""));
                writer.println();
                writer.println("Subject,Marks,Grade,Status,Term,Comment");
                
                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    writer.println(
                        tableModel.getValueAt(i, 1) + "," +
                        tableModel.getValueAt(i, 2) + "," +
                        tableModel.getValueAt(i, 3) + "," +
                        tableModel.getValueAt(i, 4) + "," +
                        tableModel.getValueAt(i, 5) + "," +
                        tableModel.getValueAt(i, 6)
                    );
                }
                
                JOptionPane.showMessageDialog(this, "Export completed!\n" + fileChooser.getSelectedFile().getPath(), "Success", JOptionPane.INFORMATION_MESSAGE);
                Dashboard.addActivitySimple("export", "Marks exported for student: " + currentStudentId);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void openMarksTracker() {
        try {
            Class<?> trackerClass = Class.forName("com.school.StudentMarksTracker");
            JFrame tracker = (JFrame) trackerClass.getDeclaredConstructor().newInstance();
            tracker.setVisible(true);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Student Marks Tracker will be available soon.", "Info", JOptionPane.INFORMATION_MESSAGE);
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
    
    private String getPerformanceMessage(String grade) {
        if (grade.equals("A+") || grade.equals("A")) return "🎉 Excellent! Outstanding performance!";
        if (grade.equals("B+") || grade.equals("B")) return "👍 Very good! Keep it up!";
        if (grade.equals("C+") || grade.equals("C")) return "📚 Good! Can improve with more effort.";
        if (grade.equals("D+") || grade.equals("D")) return "📖 Satisfactory. Keep studying.";
        if (grade.equals("E")) return "⚠️ Passed but needs improvement.";
        return "🔴 Needs significant improvement. Please work harder!";
    }
    
    private JButton createStyledButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(140, 38));
        return btn;
    }
    
    @Override
    public void onLanguageChanged() {
        updateUILanguage();
    }
    
    private void updateUILanguage() {
        setTitle(LanguageManager.get("marks_entry_title"));
        revalidate();
        repaint();
    }
    
    private void applyTheme(ThemeManager.ThemeColors colors) {
        if (contentCard != null) {
            contentCard.setBackground(colors.cardBackground);
        }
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