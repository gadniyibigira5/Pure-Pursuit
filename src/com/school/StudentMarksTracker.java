package com.school;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.*;
import java.io.*;
import java.util.List;
import java.util.ArrayList;

public class StudentMarksTracker extends JFrame {
    private JTable trackerTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> classCombo, termCombo;
    private JButton refreshBtn, exportBtn, viewDetailsBtn;
    private JLabel summaryLabel;
    private JTextField searchField;
    
    private String[] classOptions = {
        "All Classes", "Senior 1", "Senior 2", "Senior 3",
        "Junior 1", "Junior 2", "Junior 3",
        "Primary 1", "Primary 2", "Primary 3",
        "Primary 4", "Primary 5", "Primary 6"
    };
    
    private String[] terms = {"All Terms", "Term 1", "Term 2", "Term 3", "Final Exam"};
    
    public StudentMarksTracker() {
        setTitle("Student Marks Tracker - Class Performance");
        setSize(1300, 750);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        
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
        
        // Summary Label
        summaryLabel = new JLabel("📊 Loading performance data...");
        summaryLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        summaryLabel.setForeground(Color.WHITE);
        summaryLabel.setBorder(BorderFactory.createEmptyBorder(10, 20, 5, 20));
        mainPanel.add(summaryLabel, BorderLayout.NORTH);
        
        // Table
        JPanel tablePanel = createTablePanel();
        mainPanel.add(tablePanel, BorderLayout.CENTER);
        
        // Footer
        JPanel footerPanel = createFooterPanel();
        mainPanel.add(footerPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        
        loadTrackerData();
    }
    
    private JPanel createHeaderPanel() {
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        
        JLabel titleLabel = new JLabel("📊 Student Marks Tracker - Class Performance Report");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setForeground(Color.WHITE);
        header.add(titleLabel);
        
        return header;
    }
    
    private JPanel createFilterPanel() {
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        filterPanel.setOpaque(false);
        filterPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 15, 0));
        
        filterPanel.add(new JLabel("Class:"));
        classCombo = new JComboBox<>(classOptions);
        classCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        classCombo.setPreferredSize(new Dimension(150, 35));
        
        filterPanel.add(new JLabel("Term:"));
        termCombo = new JComboBox<>(terms);
        termCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        termCombo.setPreferredSize(new Dimension(120, 35));
        
        filterPanel.add(new JLabel("Search:"));
        searchField = new JTextField(15);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        searchField.setPreferredSize(new Dimension(150, 35));
        
        JButton searchBtn = createButton("🔍 Search", new Color(64, 93, 230));
        searchBtn.addActionListener(e -> loadTrackerData());
        
        refreshBtn = createButton("🔄 Refresh", new Color(46, 125, 50));
        refreshBtn.addActionListener(e -> loadTrackerData());
        
        exportBtn = createButton("📄 Export CSV", new Color(255, 152, 0));
        exportBtn.addActionListener(e -> exportToCSV());
        
        viewDetailsBtn = createButton("👁 View Details", new Color(156, 39, 176));
        viewDetailsBtn.addActionListener(e -> viewStudentDetails());
        
        filterPanel.add(classCombo);
        filterPanel.add(termCombo);
        filterPanel.add(searchField);
        filterPanel.add(searchBtn);
        filterPanel.add(refreshBtn);
        filterPanel.add(exportBtn);
        filterPanel.add(viewDetailsBtn);
        
        return filterPanel;
    }
    
    private JButton createButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(110, 35));
        return btn;
    }
    
    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        String[] columns = {"Rank", "Student ID", "Student Name", "Class", "Subjects", "Total Marks", "Average", "Grade", "Performance"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        trackerTable = new JTable(tableModel);
        trackerTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        trackerTable.setRowHeight(32);
        trackerTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        trackerTable.getTableHeader().setBackground(new Color(64, 93, 230));
        trackerTable.getTableHeader().setForeground(Color.WHITE);
        
        // Add double-click listener
        trackerTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    viewStudentDetails();
                }
            }
        });
        
        // Set column widths
        trackerTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        trackerTable.getColumnModel().getColumn(1).setPreferredWidth(100);
        trackerTable.getColumnModel().getColumn(2).setPreferredWidth(150);
        trackerTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        trackerTable.getColumnModel().getColumn(4).setPreferredWidth(70);
        trackerTable.getColumnModel().getColumn(5).setPreferredWidth(100);
        trackerTable.getColumnModel().getColumn(6).setPreferredWidth(80);
        trackerTable.getColumnModel().getColumn(7).setPreferredWidth(60);
        trackerTable.getColumnModel().getColumn(8).setPreferredWidth(150);
        
        JScrollPane scrollPane = new JScrollPane(trackerTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createFooterPanel() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(5, 0, 15, 0));
        
        JLabel infoLabel = new JLabel("💡 Tip: Double-click any row to view student details | Rows are color-coded by performance");
        infoLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        infoLabel.setForeground(new Color(255, 255, 255, 200));
        footer.add(infoLabel);
        
        return footer;
    }
    
    private void loadTrackerData() {
        tableModel.setRowCount(0);
        
        String className = (String) classCombo.getSelectedItem();
        String term = (String) termCombo.getSelectedItem();
        String searchText = searchField.getText().trim().toLowerCase();
        
        // Build SQL query
        String sql = "SELECT s.student_id, s.first_name, s.last_name, s.class, " +
                     "COUNT(m.marks_obtained) as subject_count, " +
                     "SUM(m.marks_obtained) as total_marks " +
                     "FROM students s " +
                     "LEFT JOIN marks m ON s.student_id = m.student_id";
        
        if (!term.equals("All Terms")) {
            sql += " AND m.term = '" + term + "'";
        }
        
        if (!className.equals("All Classes")) {
            sql += " AND s.class = '" + className + "'";
        }
        
        sql += " GROUP BY s.student_id ORDER BY total_marks DESC";
        
        List<StudentPerformance> students = new ArrayList<>();
        int totalStudents = 0;
        int totalMarksAll = 0;
        int studentsWithMarks = 0;
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                String id = rs.getString("student_id");
                String firstName = rs.getString("first_name");
                String lastName = rs.getString("last_name");
                String studentClass = rs.getString("class");
                int subjectCount = rs.getInt("subject_count");
                int totalMarks = rs.getInt("total_marks");
                
                // Apply search filter
                String fullName = (firstName + " " + lastName).toLowerCase();
                if (!searchText.isEmpty() && !id.toLowerCase().contains(searchText) && !fullName.contains(searchText)) {
                    continue;
                }
                
                totalStudents++;
                
                if (subjectCount > 0) {
                    double average = (double) totalMarks / subjectCount;
                    String grade = calculateGrade((int)average);
                    String performance = getPerformanceMessage(grade);
                    studentsWithMarks++;
                    totalMarksAll += totalMarks;
                    students.add(new StudentPerformance(id, firstName + " " + lastName, studentClass, 
                                        subjectCount, totalMarks, average, grade, performance));
                } else {
                    students.add(new StudentPerformance(id, firstName + " " + lastName, studentClass, 
                                        0, 0, 0, "N/A", "No marks recorded"));
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading data: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        
        // Sort by average (highest first) and assign ranks
        students.sort((a, b) -> Double.compare(b.average, a.average));
        
        int rank = 1;
        for (StudentPerformance student : students) {
            Color rowColor = getColorForGrade(student.grade);
            tableModel.addRow(new Object[]{
                rank++,
                student.id,
                student.name,
                student.studentClass,
                student.subjectCount,
                student.subjectCount > 0 ? student.totalMarks + " / " + (student.subjectCount * 100) : "0",
                student.subjectCount > 0 ? String.format("%.1f", student.average) + "%" : "0%",
                student.grade,
                student.performance
            });
        }
        
        // Update summary
        double overallAvg = studentsWithMarks > 0 ? (double) totalMarksAll / studentsWithMarks : 0;
        summaryLabel.setText(String.format("📊 Summary: %d Students | %d Have Marks | Overall Class Average: %.1f%% | Ranked by Performance", 
                            totalStudents, studentsWithMarks, overallAvg));
        
        // Apply row coloring
        applyRowColoring();
    }
    
    private void applyRowColoring() {
        trackerTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    String grade = (String) tableModel.getValueAt(row, 7);
                    c.setBackground(getColorForGrade(grade));
                    c.setForeground(Color.BLACK);
                }
                return c;
            }
        });
    }
    
    private Color getColorForGrade(String grade) {
        if (grade.equals("A+") || grade.equals("A")) return new Color(200, 230, 200);
        if (grade.equals("B+") || grade.equals("B")) return new Color(210, 230, 255);
        if (grade.equals("C+") || grade.equals("C")) return new Color(255, 255, 200);
        if (grade.equals("D+") || grade.equals("D") || grade.equals("E")) return new Color(255, 220, 200);
        if (grade.equals("N/A")) return new Color(240, 240, 240);
        return Color.WHITE;
    }
    
    private void viewStudentDetails() {
        int row = trackerTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a student first", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        String studentId = (String) tableModel.getValueAt(row, 1);
        String studentName = (String) tableModel.getValueAt(row, 2);
        
        // Open MarksEntry with this student pre-loaded
        MarksEntry marksEntry = new MarksEntry();
        marksEntry.setVisible(true);
        
        // Auto-fill the student ID after a short delay
        SwingUtilities.invokeLater(() -> {
            try {
                // Find the studentIdField in MarksEntry using reflection or add a public method
                java.lang.reflect.Field field = MarksEntry.class.getDeclaredField("studentIdField");
                field.setAccessible(true);
                JTextField idField = (JTextField) field.get(marksEntry);
                idField.setText(studentId);
                
                java.lang.reflect.Method method = MarksEntry.class.getDeclaredMethod("searchStudent");
                method.setAccessible(true);
                method.invoke(marksEntry);
            } catch (Exception ex) {
                // If reflection fails, just show a message
                JOptionPane.showMessageDialog(this, "Opening marks entry for: " + studentName + " (" + studentId + ")", 
                            "Student Details", JOptionPane.INFORMATION_MESSAGE);
            }
        });
    }
    
    private void exportToCSV() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No data to export", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        JFileChooser fileChooser = new JFileChooser();
        String fileName = "Class_Performance_" + classCombo.getSelectedItem() + "_" + System.currentTimeMillis() + ".csv";
        fileChooser.setSelectedFile(new File(fileName));
        
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try (PrintWriter writer = new PrintWriter(fileChooser.getSelectedFile())) {
                // Write headers
                for (int i = 0; i < tableModel.getColumnCount(); i++) {
                    writer.print(tableModel.getColumnName(i));
                    if (i < tableModel.getColumnCount() - 1) writer.print(",");
                }
                writer.println();
                
                // Write data
                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    for (int j = 0; j < tableModel.getColumnCount(); j++) {
                        Object value = tableModel.getValueAt(i, j);
                        String strValue = value != null ? value.toString() : "";
                        if (strValue.contains(",")) {
                            strValue = "\"" + strValue + "\"";
                        }
                        writer.print(strValue);
                        if (j < tableModel.getColumnCount() - 1) writer.print(",");
                    }
                    writer.println();
                }
                
                JOptionPane.showMessageDialog(this, "Export completed!\n" + fileChooser.getSelectedFile().getPath(), 
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                Dashboard.addActivitySimple("export", "Marks tracker exported for " + classCombo.getSelectedItem());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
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
        if (grade.equals("A+") || grade.equals("A")) return "🎉 Excellent! Top performer!";
        if (grade.equals("B+") || grade.equals("B")) return "👍 Very good! Keep it up!";
        if (grade.equals("C+") || grade.equals("C")) return "📚 Good! Can improve more!";
        if (grade.equals("D+") || grade.equals("D")) return "📖 Satisfactory. Needs effort!";
        if (grade.equals("E")) return "⚠️ Passed. Needs improvement!";
        if (grade.equals("N/A")) return "📝 No marks recorded yet";
        return "🔴 Needs significant improvement!";
    }
    
    class StudentPerformance {
        String id, name, studentClass, grade, performance;
        int subjectCount, totalMarks;
        double average;
        
        StudentPerformance(String id, String name, String studentClass, int subjectCount, int totalMarks, double average, String grade, String performance) {
            this.id = id;
            this.name = name;
            this.studentClass = studentClass;
            this.subjectCount = subjectCount;
            this.totalMarks = totalMarks;
            this.average = average;
            this.grade = grade;
            this.performance = performance;
        }
    }
}