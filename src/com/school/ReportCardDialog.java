package com.school;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.print.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class ReportCardDialog extends JDialog {
    private String studentId;
    private String studentName;
    private String studentClass;
    private JTextArea reportArea;
    private JComboBox<String> termCombo;
    
    public ReportCardDialog(JFrame parent, String studentId, String studentName, String studentClass) {
        super(parent, "Report Card - " + studentName, true);
        this.studentId = studentId;
        this.studentName = studentName;
        this.studentClass = studentClass;
        
        setSize(700, 600);
        setLocationRelativeTo(parent);
        setResizable(false);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(240, 248, 255));
        
        // Header
        JPanel headerPanel = createHeaderPanel();
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        // Report Area
        reportArea = new JTextArea();
        reportArea.setEditable(false);
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        reportArea.setBackground(Color.WHITE);
        reportArea.setMargin(new Insets(15, 15, 15, 15));
        JScrollPane scrollPane = new JScrollPane(reportArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(64, 93, 230), 2));
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Footer Buttons
        JPanel footerPanel = createFooterPanel();
        mainPanel.add(footerPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        
        // Load default report
        loadReportCard("All");
    }
    
    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(64, 93, 230));
        header.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        JLabel titleLabel = new JLabel("🎓 STUDENT REPORT CARD");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        
        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        infoPanel.setOpaque(false);
        
        JLabel termLabel = new JLabel("Filter by Term: ");
        termLabel.setForeground(Color.WHITE);
        termLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        String[] terms = {"All", "Term 1", "Term 2", "Term 3", "Final Exam"};
        termCombo = new JComboBox<>(terms);
        termCombo.addActionListener(e -> loadReportCard((String) termCombo.getSelectedItem()));
        
        infoPanel.add(termLabel);
        infoPanel.add(termCombo);
        
        header.add(titleLabel, BorderLayout.WEST);
        header.add(infoPanel, BorderLayout.EAST);
        
        return header;
    }
    
    private JPanel createFooterPanel() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        footer.setBackground(new Color(240, 248, 255));
        footer.setBorder(BorderFactory.createEmptyBorder(10, 0, 15, 0));
        
        JButton printBtn = new JButton("🖨️ Print Report Card");
        printBtn.setBackground(new Color(64, 93, 230));
        printBtn.setForeground(Color.WHITE);
        printBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        printBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        printBtn.addActionListener(e -> printReport());
        
        JButton closeBtn = new JButton("Close");
        closeBtn.setBackground(new Color(108, 117, 125));
        closeBtn.setForeground(Color.WHITE);
        closeBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        closeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeBtn.addActionListener(e -> dispose());
        
        footer.add(printBtn);
        footer.add(closeBtn);
        
        return footer;
    }
    
    private void loadReportCard(String filterTerm) {
        StringBuilder sb = new StringBuilder();
        
        // School Header
        sb.append("╔══════════════════════════════════════════════════════════════════════════════╗\n");
        sb.append("║                              GREENWOOD SCHOOL                                 ║\n");
        sb.append("║                           Excellence in Education                             ║\n");
        sb.append("╠══════════════════════════════════════════════════════════════════════════════╣\n");
        sb.append(String.format("║ Student Name: %-40s Student ID: %-20s║\n", 
            truncate(studentName, 40), truncate(studentId, 20)));
        sb.append(String.format("║ Class: %-50s Date: %-20s║\n", 
            truncate(studentClass, 50), LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))));
        sb.append("╠══════════════════════════════════════════════════════════════════════════════╣\n\n");
        
        // Marks Table
        String sql = "SELECT subject, marks_obtained, term, teacher_comment FROM marks WHERE student_id = ?";
        if (!filterTerm.equals("All")) {
            sql += " AND term = ?";
        }
        sql += " ORDER BY term, subject";
        
        int totalMarks = 0;
        int subjectCount = 0;
        Map<String, Integer> termTotals = new HashMap<>();
        Map<String, Integer> termCounts = new HashMap<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId);
            if (!filterTerm.equals("All")) {
                ps.setString(2, filterTerm);
            }
            ResultSet rs = ps.executeQuery();
            
            String currentTerm = "";
            sb.append("┌──────────────────────────┬──────────┬────────┬────────────────────────────┐\n");
            sb.append("│        SUBJECT           │  MARKS   │ GRADE  │        REMARKS              │\n");
            sb.append("├──────────────────────────┼──────────┼────────┼────────────────────────────┤\n");
            
            while (rs.next()) {
                String subject = rs.getString("subject");
                int marks = rs.getInt("marks_obtained");
                String term = rs.getString("term");
                String comment = rs.getString("teacher_comment");
                
                if (!term.equals(currentTerm) && !currentTerm.isEmpty()) {
                    sb.append("├──────────────────────────┼──────────┼────────┼────────────────────────────┤\n");
                }
                currentTerm = term;
                
                String grade = calculateGrade(marks);
                String remark = (comment != null && !comment.isEmpty()) ? comment : (marks >= 40 ? "Satisfactory" : "Needs Improvement");
                
                sb.append(String.format("│ %-24s │    %2d    │   %s   │ %-26s │\n", 
                    truncate(subject, 24), marks, grade, truncate(remark, 26)));
                
                totalMarks += marks;
                subjectCount++;
                termTotals.put(term, termTotals.getOrDefault(term, 0) + marks);
                termCounts.put(term, termCounts.getOrDefault(term, 0) + 1);
            }
            
            sb.append("└──────────────────────────┴──────────┴────────┴────────────────────────────┘\n\n");
            
        } catch (SQLException ex) {
            ex.printStackTrace();
            sb.append("Error loading marks: " + ex.getMessage() + "\n");
        }
        
        // Performance Summary
        if (subjectCount > 0) {
            double overallAverage = (double) totalMarks / subjectCount;
            String overallGrade = calculateGrade((int)overallAverage);
            
            sb.append("╔══════════════════════════════════════════════════════════════════════════════╗\n");
            sb.append("║                           PERFORMANCE SUMMARY                                 ║\n");
            sb.append("╠══════════════════════════════════════════════════════════════════════════════╣\n");
            sb.append(String.format("║ Total Subjects: %-50d║\n", subjectCount));
            sb.append(String.format("║ Total Marks Obtained: %-43d / %-5d║\n", totalMarks, subjectCount * 100));
            sb.append(String.format("║ Overall Percentage: %-47.2f%%║\n", overallAverage));
            sb.append(String.format("║ Overall Grade: %-50s║\n", overallGrade));
            
            String performanceMsg = getPerformanceMessage(overallGrade);
            sb.append(String.format("║ Performance: %-50s║\n", truncate(performanceMsg, 50)));
            sb.append("╠══════════════════════════════════════════════════════════════════════════════╣\n");
            
            // Term-wise breakdown
            sb.append("║                         TERM-WISE BREAKDOWN                                   ║\n");
            sb.append("╠══════════════════════════════════════════════════════════════════════════════╣\n");
            for (String term : termTotals.keySet()) {
                int tTotal = termTotals.get(term);
                int tCount = termCounts.get(term);
                double tAvg = (double) tTotal / tCount;
                sb.append(String.format("║ %-10s: %-44.2f%%║\n", term, tAvg));
            }
            
            sb.append("╚══════════════════════════════════════════════════════════════════════════════╝\n\n");
            
            // Teacher's Comments
            sb.append("╔══════════════════════════════════════════════════════════════════════════════╗\n");
            sb.append("║                           TEACHER'S COMMENTS                                 ║\n");
            sb.append("╠══════════════════════════════════════════════════════════════════════════════╣\n");
            sb.append("║                                                                              ║\n");
            if (overallAverage >= 80) {
                sb.append("║  Excellent performance! Keep up the great work! You are a star student!   ║\n");
            } else if (overallAverage >= 60) {
                sb.append("║  Good performance! With more effort, you can achieve even better results.  ║\n");
            } else if (overallAverage >= 40) {
                sb.append("║  Satisfactory performance. More dedication and practice needed.            ║\n");
            } else {
                sb.append("║  Needs significant improvement. Please focus more on your studies.         ║\n");
            }
            sb.append("║                                                                              ║\n");
            sb.append("╚══════════════════════════════════════════════════════════════════════════════╝\n\n");
            
            sb.append("Signature: _______________________\n");
            sb.append("Date: " + LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + "\n");
            sb.append("School Stamp: [GREENWOOD SCHOOL]");
        } else {
            sb.append("\n⚠️ No marks recorded for this student yet.\n");
            sb.append("Please add marks using the Marks Entry form.\n");
        }
        
        reportArea.setText(sb.toString());
        reportArea.setCaretPosition(0);
    }
    
    private void printReport() {
        try {
            PrinterJob job = PrinterJob.getPrinterJob();
            job.setPrintable(new Printable() {
                @Override
                public int print(Graphics graphics, PageFormat pageFormat, int pageIndex) {
                    if (pageIndex > 0) return Printable.NO_SUCH_PAGE;
                    Graphics2D g2d = (Graphics2D) graphics;
                    g2d.translate(pageFormat.getImageableX(), pageFormat.getImageableY());
                    reportArea.print(g2d);
                    return Printable.PAGE_EXISTS;
                }
            });
            if (job.printDialog()) {
                job.print();
                JOptionPane.showMessageDialog(this, "Report card sent to printer!", "Print", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Print error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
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
        return "📖 Keep working hard to improve your results.";
    }
    
    private String truncate(String str, int maxLength) {
        if (str == null) return "";
        if (str.length() <= maxLength) return str;
        return str.substring(0, maxLength - 3) + "...";
    }
}