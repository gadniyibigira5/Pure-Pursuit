package com.school;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.io.*;
import java.sql.*;
import java.util.*;
import java.util.List;
import javax.swing.Timer;

public class Reports extends JFrame implements LanguageManager.LanguageChangeListener {
    private JComboBox<String> reportTypeCombo, classCombo, termCombo;
    private JButton loadBtn, exportExcelBtn, printBtn, refreshBtn;
    private JTable reportTable;
    private DefaultTableModel tableModel;
    private JLabel summaryLabel;
    private JPanel chartPanel;
    private JProgressBar progressBar;
    private ThemeManager.ThemeChangeListener themeListener;
    
    private String[] classOptions = {"All Classes", "Senior 1", "Senior 2", "Senior 3", "Junior 1", "Junior 2", "Junior 3", 
                                      "Primary 1", "Primary 2", "Primary 3", "Primary 4", "Primary 5", "Primary 6"};
    private String[] terms = {"All Terms", "Term 1", "Term 2", "Term 3", "Final Exam"};
    private String[] reportTypes = {"Class Performance Report", "Subject Performance Report", "Top Performers", 
                                     "Grade Distribution", "Student Progress Report", "Complete Student List"};
    
    public Reports() {
        setTitle("Reports Dashboard");
        setSize(1300, 800);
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
                GradientPaint gp = new GradientPaint(0, 0, colors.primaryColor, getWidth(), getHeight(), colors.secondaryColor);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                g2d.dispose();
            }
        };
        mainPanel.setLayout(new BorderLayout());
        
        // Header
        JPanel headerPanel = createHeaderPanel();
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        // Filter Panel
        JPanel filterPanel = createFilterPanel();
        mainPanel.add(filterPanel, BorderLayout.NORTH);
        
        // Center Panel (Table + Chart)
        JSplitPane centerSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        centerSplit.setOpaque(false);
        centerSplit.setBorder(null);
        centerSplit.setDividerSize(8);
        centerSplit.setResizeWeight(0.65);
        
        JPanel tablePanel = createTablePanel();
        chartPanel = createChartPanel();
        
        centerSplit.setTopComponent(tablePanel);
        centerSplit.setBottomComponent(chartPanel);
        
        mainPanel.add(centerSplit, BorderLayout.CENTER);
        
        add(mainPanel);
        
        // Apply theme
        applyTheme(ThemeManager.getCurrentColors());
        themeListener = colors -> applyTheme(colors);
        ThemeManager.addThemeChangeListener(themeListener);
        
        LanguageManager.addLanguageChangeListener(this);
    }
    
    private JPanel createHeaderPanel() {
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        
        JLabel titleLabel = new JLabel("📊 Academic Reports Dashboard");
        titleLabel.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 26));
        titleLabel.setForeground(java.awt.Color.WHITE);
        header.add(titleLabel);
        
        return header;
    }
    
    private JPanel createFilterPanel() {
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 12));
        filterPanel.setOpaque(false);
        filterPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 15, 0));
        
        filterPanel.add(new JLabel("Report Type:"));
        reportTypeCombo = new JComboBox<>(reportTypes);
        reportTypeCombo.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 12));
        reportTypeCombo.setPreferredSize(new Dimension(180, 32));
        
        filterPanel.add(new JLabel("Class:"));
        classCombo = new JComboBox<>(classOptions);
        classCombo.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 12));
        classCombo.setPreferredSize(new Dimension(140, 32));
        
        filterPanel.add(new JLabel("Term:"));
        termCombo = new JComboBox<>(terms);
        termCombo.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 12));
        termCombo.setPreferredSize(new Dimension(120, 32));
        
        loadBtn = createStyledButton("📊 Load Report", new java.awt.Color(64, 93, 230));
        exportExcelBtn = createStyledButton("📎 Export to Excel", new java.awt.Color(46, 125, 50));
        printBtn = createStyledButton("🖨️ Print", new java.awt.Color(255, 152, 0));
        refreshBtn = createStyledButton("🔄 Refresh", new java.awt.Color(108, 117, 125));
        
        loadBtn.addActionListener(e -> loadReport());
        exportExcelBtn.addActionListener(e -> exportToExcel());
        printBtn.addActionListener(e -> printReport());
        refreshBtn.addActionListener(e -> refreshData());
        
        filterPanel.add(reportTypeCombo);
        filterPanel.add(classCombo);
        filterPanel.add(termCombo);
        filterPanel.add(loadBtn);
        filterPanel.add(exportExcelBtn);
        filterPanel.add(printBtn);
        filterPanel.add(refreshBtn);
        
        return filterPanel;
    }
    
    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        JPanel card = createGlassCard();
        card.setLayout(new BorderLayout());
        
        tableModel = new DefaultTableModel() {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        reportTable = new JTable(tableModel);
        reportTable.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 12));
        reportTable.setRowHeight(30);
        reportTable.getTableHeader().setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 12));
        reportTable.getTableHeader().setBackground(new java.awt.Color(64, 93, 230));
        reportTable.getTableHeader().setForeground(java.awt.Color.WHITE);
        
        JScrollPane scrollPane = new JScrollPane(reportTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new java.awt.Color(200, 200, 200)));
        card.add(scrollPane, BorderLayout.CENTER);
        
        summaryLabel = new JLabel("Ready to load report");
        summaryLabel.setFont(new java.awt.Font("Segoe UI", java.awt.Font.ITALIC, 11));
        summaryLabel.setForeground(java.awt.Color.GRAY);
        summaryLabel.setBorder(BorderFactory.createEmptyBorder(8, 10, 5, 10));
        card.add(summaryLabel, BorderLayout.SOUTH);
        
        panel.add(card, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createChartPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(5, 20, 20, 20));
        
        JPanel card = createGlassCard();
        card.setLayout(new BorderLayout());
        
        JLabel chartTitle = new JLabel("📈 Grade Distribution Chart");
        chartTitle.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        chartTitle.setForeground(new java.awt.Color(64, 93, 230));
        chartTitle.setBorder(BorderFactory.createEmptyBorder(10, 15, 5, 15));
        card.add(chartTitle, BorderLayout.NORTH);
        
        JTextArea chartArea = new JTextArea(6, 50);
        chartArea.setEditable(false);
        chartArea.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 11));
        chartArea.setBackground(new java.awt.Color(248, 249, 250));
        chartArea.setBorder(BorderFactory.createLineBorder(new java.awt.Color(200, 200, 200)));
        card.add(new JScrollPane(chartArea), BorderLayout.CENTER);
        
        panel.add(card, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void loadReport() {
        String reportType = (String) reportTypeCombo.getSelectedItem();
        String className = (String) classCombo.getSelectedItem();
        String term = (String) termCombo.getSelectedItem();
        
        if (reportType.equals("Class Performance Report")) {
            loadClassPerformanceReport(className, term);
        } else if (reportType.equals("Subject Performance Report")) {
            loadSubjectPerformanceReport(className, term);
        } else if (reportType.equals("Top Performers")) {
            loadTopPerformersReport(className, term);
        } else if (reportType.equals("Grade Distribution")) {
            loadGradeDistributionReport(className, term);
        } else if (reportType.equals("Student Progress Report")) {
            loadStudentProgressReport(className, term);
        } else {
            loadCompleteStudentList(className);
        }
        
        updateChart();
    }
    
    private void loadClassPerformanceReport(String className, String term) {
        tableModel.setRowCount(0);
        tableModel.setColumnIdentifiers(new String[]{"Rank", "Student ID", "Student Name", "Subjects", "Total Marks", "Average", "Grade", "Performance"});
        
        String classFilter = className.equals("All Classes") ? "" : " AND s.class = '" + className + "'";
        String termFilter = term.equals("All Terms") ? "" : " AND m.term = '" + term + "'";
        
        String sql = "SELECT s.student_id, s.first_name, s.last_name, " +
                     "COUNT(m.marks_obtained) as subject_count, " +
                     "SUM(m.marks_obtained) as total_marks " +
                     "FROM students s " +
                     "LEFT JOIN marks m ON s.student_id = m.student_id" +
                     termFilter +
                     " WHERE 1=1" + classFilter +
                     " GROUP BY s.student_id";
        
        List<StudentPerf> students = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                int count = rs.getInt("subject_count");
                if (count > 0) {
                    int total = rs.getInt("total_marks");
                    double avg = (double) total / count;
                    String grade = calculateGrade((int)avg);
                    students.add(new StudentPerf(
                        rs.getString("student_id"),
                        rs.getString("first_name") + " " + rs.getString("last_name"),
                        count, total, avg, grade
                    ));
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        
        students.sort((a, b) -> Double.compare(b.avg, a.avg));
        
        int rank = 1;
        for (StudentPerf s : students) {
            tableModel.addRow(new Object[]{
                rank++, s.id, s.name, s.subjectCount, s.totalMarks,
                String.format("%.1f", s.avg) + "%", s.grade, getPerformanceMessage(s.grade)
            });
        }
        
        summaryLabel.setText(String.format("Loaded %d students | Class: %s | Term: %s", students.size(), className, term));
    }
    
    private void loadSubjectPerformanceReport(String className, String term) {
        tableModel.setRowCount(0);
        tableModel.setColumnIdentifiers(new String[]{"Subject", "Students", "Average Marks", "Highest", "Lowest", "Pass Rate"});
        
        String classFilter = className.equals("All Classes") ? "" : " AND s.class = '" + className + "'";
        String termFilter = term.equals("All Terms") ? "" : " AND m.term = '" + term + "'";
        
        String sql = "SELECT m.subject, COUNT(DISTINCT m.student_id) as student_count, " +
                     "AVG(m.marks_obtained) as avg_marks, MAX(m.marks_obtained) as highest, " +
                     "MIN(m.marks_obtained) as lowest, " +
                     "SUM(CASE WHEN m.marks_obtained >= 40 THEN 1 ELSE 0 END) * 100.0 / COUNT(*) as pass_rate " +
                     "FROM marks m JOIN students s ON m.student_id = s.student_id " +
                     "WHERE 1=1" + classFilter + termFilter +
                     " GROUP BY m.subject ORDER BY avg_marks DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getString("subject"),
                    rs.getInt("student_count"),
                    String.format("%.1f", rs.getDouble("avg_marks")) + "%",
                    rs.getInt("highest") + "%",
                    rs.getInt("lowest") + "%",
                    String.format("%.1f", rs.getDouble("pass_rate")) + "%"
                });
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        
        summaryLabel.setText("Subject performance analysis loaded");
    }
    
    private void loadTopPerformersReport(String className, String term) {
        tableModel.setRowCount(0);
        tableModel.setColumnIdentifiers(new String[]{"Rank", "Student ID", "Student Name", "Average", "Grade", "Class"});
        
        String classFilter = className.equals("All Classes") ? "" : " AND s.class = '" + className + "'";
        String termFilter = term.equals("All Terms") ? "" : " AND m.term = '" + term + "'";
        
        String sql = "SELECT s.student_id, s.first_name, s.last_name, s.class, " +
                     "AVG(m.marks_obtained) as avg_marks " +
                     "FROM students s " +
                     "JOIN marks m ON s.student_id = m.student_id" +
                     termFilter +
                     " WHERE 1=1" + classFilter +
                     " GROUP BY s.student_id HAVING avg_marks >= 80 " +
                     "ORDER BY avg_marks DESC LIMIT 10";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            int rank = 1;
            while (rs.next()) {
                double avg = rs.getDouble("avg_marks");
                tableModel.addRow(new Object[]{
                    rank++, rs.getString("student_id"),
                    rs.getString("first_name") + " " + rs.getString("last_name"),
                    String.format("%.1f", avg) + "%",
                    calculateGrade((int)avg),
                    rs.getString("class")
                });
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        
        summaryLabel.setText("Top 10 performing students");
    }
    
    private void loadGradeDistributionReport(String className, String term) {
        tableModel.setRowCount(0);
        tableModel.setColumnIdentifiers(new String[]{"Grade Range", "Student Count", "Percentage", "Performance Level"});
        
        String classFilter = className.equals("All Classes") ? "" : " AND s.class = '" + className + "'";
        String termFilter = term.equals("All Terms") ? "" : " AND m.term = '" + term + "'";
        
        String sql = "SELECT AVG(m.marks_obtained) as avg_marks, s.student_id " +
                     "FROM students s " +
                     "JOIN marks m ON s.student_id = m.student_id" +
                     termFilter +
                     " WHERE 1=1" + classFilter +
                     " GROUP BY s.student_id";
        
        Map<String, Integer> gradeCounts = new LinkedHashMap<>();
        gradeCounts.put("A (80-100)", 0);
        gradeCounts.put("B (70-79)", 0);
        gradeCounts.put("C (60-69)", 0);
        gradeCounts.put("D (50-59)", 0);
        gradeCounts.put("E (40-49)", 0);
        gradeCounts.put("F (Below 40)", 0);
        
        int total = 0;
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                double avg = rs.getDouble("avg_marks");
                total++;
                if (avg >= 80) gradeCounts.put("A (80-100)", gradeCounts.get("A (80-100)") + 1);
                else if (avg >= 70) gradeCounts.put("B (70-79)", gradeCounts.get("B (70-79)") + 1);
                else if (avg >= 60) gradeCounts.put("C (60-69)", gradeCounts.get("C (60-69)") + 1);
                else if (avg >= 50) gradeCounts.put("D (50-59)", gradeCounts.get("D (50-59)") + 1);
                else if (avg >= 40) gradeCounts.put("E (40-49)", gradeCounts.get("E (40-49)") + 1);
                else gradeCounts.put("F (Below 40)", gradeCounts.get("F (Below 40)") + 1);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        
        for (Map.Entry<String, Integer> entry : gradeCounts.entrySet()) {
            double percentage = total > 0 ? (entry.getValue() * 100.0 / total) : 0;
            String level = getPerformanceLevel(entry.getKey());
            tableModel.addRow(new Object[]{entry.getKey(), entry.getValue(), String.format("%.1f", percentage) + "%", level});
        }
        
        summaryLabel.setText(String.format("Grade distribution for %d students", total));
    }
    
    private void loadStudentProgressReport(String className, String term) {
        tableModel.setRowCount(0);
        tableModel.setColumnIdentifiers(new String[]{"Student Name", "Term 1", "Term 2", "Term 3", "Final", "Trend"});
        
        String classFilter = className.equals("All Classes") ? "" : " AND s.class = '" + className + "'";
        
        String sql = "SELECT s.first_name, s.last_name, m.term, AVG(m.marks_obtained) as avg_marks " +
                     "FROM students s " +
                     "JOIN marks m ON s.student_id = m.student_id " +
                     "WHERE 1=1" + classFilter +
                     " GROUP BY s.student_id, m.term";
        
        Map<String, Map<String, Double>> studentTerms = new LinkedHashMap<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                String name = rs.getString("first_name") + " " + rs.getString("last_name");
                String termName = rs.getString("term");
                double avg = rs.getDouble("avg_marks");
                
                studentTerms.putIfAbsent(name, new HashMap<>());
                studentTerms.get(name).put(termName, avg);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        
        for (Map.Entry<String, Map<String, Double>> entry : studentTerms.entrySet()) {
            Map<String, Double> termsData = entry.getValue();
            double term1 = termsData.getOrDefault("Term 1", 0.0);
            double term2 = termsData.getOrDefault("Term 2", 0.0);
            double term3 = termsData.getOrDefault("Term 3", 0.0);
            double finalExam = termsData.getOrDefault("Final Exam", 0.0);
            
            String trend = getTrend(term1, term2, term3, finalExam);
            
            tableModel.addRow(new Object[]{
                entry.getKey(),
                term1 > 0 ? String.format("%.1f", term1) + "%" : "-",
                term2 > 0 ? String.format("%.1f", term2) + "%" : "-",
                term3 > 0 ? String.format("%.1f", term3) + "%" : "-",
                finalExam > 0 ? String.format("%.1f", finalExam) + "%" : "-",
                trend
            });
        }
        
        summaryLabel.setText("Student progress across terms");
    }
    
    private void loadCompleteStudentList(String className) {
        tableModel.setRowCount(0);
        tableModel.setColumnIdentifiers(new String[]{"Student ID", "Name", "Class", "Gender", "Phone", "Status"});
        
        String classFilter = className.equals("All Classes") ? "" : " WHERE class = '" + className + "'";
        
        String sql = "SELECT student_id, first_name, last_name, class, gender, phone, status FROM students" + classFilter;
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getString("student_id"),
                    rs.getString("first_name") + " " + rs.getString("last_name"),
                    rs.getString("class"),
                    rs.getString("gender"),
                    rs.getString("phone"),
                    rs.getString("status")
                });
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        
        summaryLabel.setText(String.format("Loaded %d students | Class: %s", tableModel.getRowCount(), className));
    }
    
    private void updateChart() {
        String sql = "SELECT AVG(m.marks_obtained) as avg_marks " +
                     "FROM students s JOIN marks m ON s.student_id = m.student_id GROUP BY s.student_id";
        
        int[] ranges = new int[6];
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                double avg = rs.getDouble("avg_marks");
                if (avg >= 80) ranges[0]++;
                else if (avg >= 70) ranges[1]++;
                else if (avg >= 60) ranges[2]++;
                else if (avg >= 50) ranges[3]++;
                else if (avg >= 40) ranges[4]++;
                else ranges[5]++;
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        
        StringBuilder chart = new StringBuilder();
        int maxBar = 40;
        int maxValue = 1;
        for (int i = 0; i < ranges.length; i++) {
            if (ranges[i] > maxValue) maxValue = ranges[i];
        }
        if (maxValue == 0) maxValue = 1;
        
        chart.append("\n");
        chart.append("╔════════════════════════════════════════════════════════════════════╗\n");
        chart.append("║                         GRADE DISTRIBUTION                         ║\n");
        chart.append("╠════════════════════════════════════════════════════════════════════╣\n");
        chart.append("║ A (80-100): ").append(createBar(ranges[0], maxValue, maxBar)).append(" ").append(ranges[0]).append("\n");
        chart.append("║ B (70-79):  ").append(createBar(ranges[1], maxValue, maxBar)).append(" ").append(ranges[1]).append("\n");
        chart.append("║ C (60-69):  ").append(createBar(ranges[2], maxValue, maxBar)).append(" ").append(ranges[2]).append("\n");
        chart.append("║ D (50-59):  ").append(createBar(ranges[3], maxValue, maxBar)).append(" ").append(ranges[3]).append("\n");
        chart.append("║ E (40-49):  ").append(createBar(ranges[4], maxValue, maxBar)).append(" ").append(ranges[4]).append("\n");
        chart.append("║ F (0-39):   ").append(createBar(ranges[5], maxValue, maxBar)).append(" ").append(ranges[5]).append("\n");
        chart.append("╚════════════════════════════════════════════════════════════════════╝\n");
        
        JTextArea chartArea = (JTextArea) ((JScrollPane) ((JPanel) chartPanel.getComponent(0)).getComponent(1)).getViewport().getView();
        chartArea.setText(chart.toString());
    }
    
    private String createBar(int value, int maxValue, int maxBar) {
        int barLength = maxBar * value / maxValue;
        StringBuilder bar = new StringBuilder();
        for (int i = 0; i < barLength; i++) bar.append("█");
        return bar.toString();
    }
    
    private void exportToExcel() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No data to export. Load a report first.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        JFileChooser fileChooser = new JFileChooser();
        String fileName = "Report_" + reportTypeCombo.getSelectedItem() + "_" + System.currentTimeMillis() + ".xlsx";
        fileChooser.setSelectedFile(new File(fileName));
        
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try (Workbook workbook = new XSSFWorkbook()) {
                Sheet sheet = workbook.createSheet("Report");
                
                // Create header style
                CellStyle headerStyle = workbook.createCellStyle();
                org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont();
                headerFont.setBold(true);
                headerFont.setColor(IndexedColors.WHITE.getIndex());
                headerStyle.setFont(headerFont);
                headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
                headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
                headerStyle.setBorderBottom(BorderStyle.THIN);
                headerStyle.setBorderTop(BorderStyle.THIN);
                headerStyle.setBorderLeft(BorderStyle.THIN);
                headerStyle.setBorderRight(BorderStyle.THIN);
                
                // Create data style
                CellStyle dataStyle = workbook.createCellStyle();
                dataStyle.setBorderBottom(BorderStyle.THIN);
                dataStyle.setBorderTop(BorderStyle.THIN);
                dataStyle.setBorderLeft(BorderStyle.THIN);
                dataStyle.setBorderRight(BorderStyle.THIN);
                
                // Create title row
                Row titleRow = sheet.createRow(0);
                Cell titleCell = titleRow.createCell(0);
                titleCell.setCellValue("Student Management System - " + reportTypeCombo.getSelectedItem());
                titleCell.setCellStyle(headerStyle);
                sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(0, 0, 0, tableModel.getColumnCount() - 1));
                
                // Create header row
                Row headerRow = sheet.createRow(2);
                for (int i = 0; i < tableModel.getColumnCount(); i++) {
                    Cell cell = headerRow.createCell(i);
                    cell.setCellValue(tableModel.getColumnName(i));
                    cell.setCellStyle(headerStyle);
                }
                
                // Create data rows
                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    Row row = sheet.createRow(i + 3);
                    for (int j = 0; j < tableModel.getColumnCount(); j++) {
                        Cell cell = row.createCell(j);
                        Object value = tableModel.getValueAt(i, j);
                        if (value != null) {
                            if (value instanceof Number) {
                                cell.setCellValue(((Number) value).doubleValue());
                            } else {
                                cell.setCellValue(value.toString());
                            }
                        } else {
                            cell.setCellValue("");
                        }
                        cell.setCellStyle(dataStyle);
                    }
                }
                
                // Auto-size columns
                for (int i = 0; i < tableModel.getColumnCount(); i++) {
                    sheet.autoSizeColumn(i);
                }
                
                // Write to file
                try (FileOutputStream fileOut = new FileOutputStream(fileChooser.getSelectedFile())) {
                    workbook.write(fileOut);
                }
                
                JOptionPane.showMessageDialog(this, "Report exported successfully!\n" + fileChooser.getSelectedFile().getPath(), "Export Complete", JOptionPane.INFORMATION_MESSAGE);
                Dashboard.addActivitySimple("export", "Report exported: " + reportTypeCombo.getSelectedItem());
                
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error exporting: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        }
    }
    
    private void printReport() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No data to print. Load a report first.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            JTextArea printArea = new JTextArea();
            printArea.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 10));
            
            StringBuilder sb = new StringBuilder();
            sb.append("═══════════════════════════════════════════════════════════════════════════════\n");
            sb.append("                         STUDENT MANAGEMENT SYSTEM - REPORT\n");
            sb.append("═══════════════════════════════════════════════════════════════════════════════\n");
            sb.append("Report Type: ").append(reportTypeCombo.getSelectedItem()).append("\n");
            sb.append("Generated: ").append(new java.util.Date()).append("\n");
            sb.append("───────────────────────────────────────────────────────────────────────────────\n\n");
            
            // Add headers
            for (int i = 0; i < tableModel.getColumnCount(); i++) {
                sb.append(String.format("%-20s", tableModel.getColumnName(i)));
            }
            sb.append("\n");
            sb.append("───────────────────────────────────────────────────────────────────────────────\n");
            
            // Add data
            for (int i = 0; i < Math.min(tableModel.getRowCount(), 50); i++) {
                for (int j = 0; j < tableModel.getColumnCount(); j++) {
                    Object value = tableModel.getValueAt(i, j);
                    sb.append(String.format("%-20s", value != null ? value.toString() : ""));
                }
                sb.append("\n");
            }
            
            sb.append("\n═══════════════════════════════════════════════════════════════════════════════\n");
            sb.append("Total Records: ").append(tableModel.getRowCount()).append("\n");
            sb.append("Report printed on: ").append(new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new java.util.Date()));
            
            printArea.setText(sb.toString());
            printArea.print();
            JOptionPane.showMessageDialog(this, "Print job sent to printer!", "Print", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Print error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void refreshData() {
        loadReport();
    }
    
    private String getTrend(double t1, double t2, double t3, double t4) {
        List<Double> trends = new ArrayList<>();
        if (t1 > 0) trends.add(t1);
        if (t2 > 0) trends.add(t2);
        if (t3 > 0) trends.add(t3);
        if (t4 > 0) trends.add(t4);
        
        if (trends.size() < 2) return "📊 Insufficient data";
        
        boolean improving = true;
        for (int i = 1; i < trends.size(); i++) {
            if (trends.get(i) < trends.get(i - 1)) {
                improving = false;
                break;
            }
        }
        
        if (improving) return "📈 Improving";
        
        boolean declining = true;
        for (int i = 1; i < trends.size(); i++) {
            if (trends.get(i) > trends.get(i - 1)) {
                declining = false;
                break;
            }
        }
        
        if (declining) return "📉 Declining";
        return "📊 Fluctuating";
    }
    
    private String getPerformanceLevel(String gradeRange) {
        if (gradeRange.contains("A")) return "🎉 Excellent";
        if (gradeRange.contains("B")) return "👍 Good";
        if (gradeRange.contains("C")) return "📚 Average";
        if (gradeRange.contains("D")) return "📖 Below Average";
        if (gradeRange.contains("E")) return "⚠️ Needs Improvement";
        return "🔴 Failing";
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
        if (grade.contains("A")) return "🎉 Excellent";
        if (grade.contains("B")) return "👍 Very Good";
        if (grade.contains("C")) return "📚 Good";
        if (grade.contains("D")) return "📖 Satisfactory";
        if (grade.contains("E")) return "⚠️ Needs Improvement";
        return "🔴 Failing";
    }
    
    private JButton createStyledButton(String text, java.awt.Color bgColor) {
        JButton btn = new JButton(text);
        btn.setBackground(bgColor);
        btn.setForeground(java.awt.Color.WHITE);
        btn.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(130, 35));
        return btn;
    }
    
    private JPanel createGlassCard() {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(new java.awt.Color(255, 255, 255, 245));
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                g2d.dispose();
            }
        };
        card.setOpaque(false);
        return card;
    }
    
    private void applyTheme(ThemeManager.ThemeColors colors) {
        repaint();
    }
    
    @Override
    public void onLanguageChanged() {
        repaint();
    }
    
    class StudentPerf {
        String id, name, grade;
        int subjectCount, totalMarks;
        double avg;
        
        StudentPerf(String id, String name, int subjectCount, int totalMarks, double avg, String grade) {
            this.id = id;
            this.name = name;
            this.subjectCount = subjectCount;
            this.totalMarks = totalMarks;
            this.avg = avg;
            this.grade = grade;
        }
    }
}