package com.school;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class TransferInbox extends JFrame implements LanguageManager.LanguageChangeListener {
    private JTable requestsTable;
    private DefaultTableModel tableModel;
    private JButton approveBtn, rejectBtn, viewBtn, refreshBtn;
    private JLabel titleLabel;
    
    public TransferInbox() {
        setTitle(LanguageManager.get("transfer_inbox_title"));
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        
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
        
        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        titleLabel = new JLabel(LanguageManager.get("transfer_inbox_title"));
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titlePanel.add(titleLabel);
        mainPanel.add(titlePanel, BorderLayout.NORTH);
        
        String[] columns = {LanguageManager.get("id"), LanguageManager.get("student_name"), LanguageManager.get("student_id"), LanguageManager.get("previous_school"), LanguageManager.get("transfer_date"), LanguageManager.get("status")};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        requestsTable = new JTable(tableModel);
        requestsTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        requestsTable.setRowHeight(30);
        requestsTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        requestsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                boolean enabled = requestsTable.getSelectedRow() >= 0;
                approveBtn.setEnabled(enabled);
                rejectBtn.setEnabled(enabled);
                viewBtn.setEnabled(enabled);
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(requestsTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        buttonPanel.setOpaque(false);
        
        approveBtn = new JButton("✅ " + LanguageManager.get("approve_register"));
        approveBtn.setBackground(new Color(46, 125, 50));
        approveBtn.setForeground(Color.WHITE);
        approveBtn.setEnabled(false);
        approveBtn.addActionListener(e -> approveRequest());
        
        rejectBtn = new JButton("❌ " + LanguageManager.get("reject"));
        rejectBtn.setBackground(new Color(220, 53, 69));
        rejectBtn.setForeground(Color.WHITE);
        rejectBtn.setEnabled(false);
        rejectBtn.addActionListener(e -> rejectRequest());
        
        viewBtn = new JButton("👁 " + LanguageManager.get("view_details"));
        viewBtn.setBackground(new Color(64, 93, 230));
        viewBtn.setForeground(Color.WHITE);
        viewBtn.setEnabled(false);
        viewBtn.addActionListener(e -> viewRequest());
        
        refreshBtn = new JButton("🔄 " + LanguageManager.get("refresh"));
        refreshBtn.setBackground(new Color(108, 117, 125));
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.addActionListener(e -> loadRequests());
        
        buttonPanel.add(approveBtn);
        buttonPanel.add(rejectBtn);
        buttonPanel.add(viewBtn);
        buttonPanel.add(refreshBtn);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        
        // Register for language changes
        LanguageManager.addLanguageChangeListener(this);
        updateUILanguage();
        
        loadRequests();
    }
    
    @Override
    public void onLanguageChanged() {
        updateUILanguage();
        // Reload table with new column headers
        updateTableHeaders();
        loadRequests();
    }
    
    private void updateUILanguage() {
        if (titleLabel != null) titleLabel.setText(LanguageManager.get("transfer_inbox_title"));
        if (approveBtn != null) approveBtn.setText("✅ " + LanguageManager.get("approve_register"));
        if (rejectBtn != null) rejectBtn.setText("❌ " + LanguageManager.get("reject"));
        if (viewBtn != null) viewBtn.setText("👁 " + LanguageManager.get("view_details"));
        if (refreshBtn != null) refreshBtn.setText("🔄 " + LanguageManager.get("refresh"));
    }
    
    private void updateTableHeaders() {
        if (tableModel != null) {
            tableModel.setColumnIdentifiers(new String[]{
                LanguageManager.get("id"),
                LanguageManager.get("student_name"),
                LanguageManager.get("student_id"),
                LanguageManager.get("previous_school"),
                LanguageManager.get("transfer_date"),
                LanguageManager.get("status")
            });
        }
    }
    
    private void loadRequests() {
        tableModel.setRowCount(0);
        String sql = "SELECT * FROM transfer_requests WHERE status = 'pending' ORDER BY request_date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("student_name"),
                    rs.getString("student_id"),
                    rs.getString("previous_school"),
                    rs.getDate("transfer_date"),
                    rs.getString("status")
                });
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
    
    private void approveRequest() {
        int row = requestsTable.getSelectedRow();
        if (row < 0) return;
        
        int requestId = (int) tableModel.getValueAt(row, 0);
        String studentName = (String) tableModel.getValueAt(row, 1);
        String studentId = (String) tableModel.getValueAt(row, 2);
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            LanguageManager.get("approve_confirm") + " " + studentName + "?",
            LanguageManager.get("approve_transfer"), JOptionPane.YES_NO_OPTION);
        
        if (confirm != JOptionPane.YES_OPTION) return;
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement getPs = conn.prepareStatement("SELECT * FROM transfer_requests WHERE id = ?");
            getPs.setInt(1, requestId);
            ResultSet rs = getPs.executeQuery();
            
            if (rs.next()) {
                String insertSql = "INSERT INTO students (student_id, first_name, last_name, status, transfer_type, previous_school, previous_school_contact, previous_school_email, transfer_date, transfer_reason, previous_student_id) VALUES (?, ?, ?, 'Active', 'incoming', ?, ?, ?, ?, ?, ?)";
                PreparedStatement insertPs = conn.prepareStatement(insertSql);
                insertPs.setString(1, studentId);
                
                String[] nameParts = studentName.split(" ", 2);
                insertPs.setString(2, nameParts[0]);
                insertPs.setString(3, nameParts.length > 1 ? nameParts[1] : "");
                insertPs.setString(4, rs.getString("previous_school"));
                insertPs.setString(5, rs.getString("previous_school_contact"));
                insertPs.setString(6, rs.getString("previous_school_email"));
                insertPs.setDate(7, rs.getDate("transfer_date"));
                insertPs.setString(8, rs.getString("transfer_reason"));
                insertPs.setString(9, rs.getString("student_id"));
                insertPs.executeUpdate();
                
                PreparedStatement updatePs = conn.prepareStatement("UPDATE transfer_requests SET status = 'approved' WHERE id = ?");
                updatePs.setInt(1, requestId);
                updatePs.executeUpdate();
                
                Dashboard.addActivitySimple("transfer_in", LanguageManager.get("transfer_approved") + ": " + studentName);
                
                JOptionPane.showMessageDialog(this, LanguageManager.get("transfer_approved_message"));
                loadRequests();
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void rejectRequest() {
        int row = requestsTable.getSelectedRow();
        if (row < 0) return;
        
        int requestId = (int) tableModel.getValueAt(row, 0);
        String studentName = (String) tableModel.getValueAt(row, 1);
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            LanguageManager.get("reject_confirm") + " " + studentName + "?",
            LanguageManager.get("reject_transfer"), JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        
        if (confirm != JOptionPane.YES_OPTION) return;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE transfer_requests SET status = 'rejected' WHERE id = ?")) {
            ps.setInt(1, requestId);
            ps.executeUpdate();
            
            JOptionPane.showMessageDialog(this, LanguageManager.get("transfer_rejected"));
            loadRequests();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
    
    private void viewRequest() {
        int row = requestsTable.getSelectedRow();
        if (row < 0) return;
        
        int requestId = (int) tableModel.getValueAt(row, 0);
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM transfer_requests WHERE id = ?")) {
            ps.setInt(1, requestId);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                String details = "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n";
                details += "           " + LanguageManager.get("transfer_details") + "\n";
                details += "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n\n";
                details += LanguageManager.get("student_name") + ": " + rs.getString("student_name") + "\n";
                details += LanguageManager.get("student_id") + ": " + rs.getString("student_id") + "\n";
                details += LanguageManager.get("previous_school") + ": " + rs.getString("previous_school") + "\n";
                details += LanguageManager.get("school_contact") + ": " + rs.getString("previous_school_contact") + "\n";
                details += LanguageManager.get("school_email") + ": " + rs.getString("previous_school_email") + "\n";
                details += LanguageManager.get("transfer_date") + ": " + rs.getDate("transfer_date") + "\n";
                details += LanguageManager.get("request_date") + ": " + rs.getTimestamp("request_date") + "\n";
                details += LanguageManager.get("transfer_reason") + ": " + (rs.getString("transfer_reason") == null ? LanguageManager.get("not_specified") : rs.getString("transfer_reason")) + "\n";
                details += LanguageManager.get("status") + ": " + rs.getString("status") + "\n";
                
                JTextArea textArea = new JTextArea(details);
                textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
                textArea.setEditable(false);
                JScrollPane scrollPane = new JScrollPane(textArea);
                scrollPane.setPreferredSize(new Dimension(500, 400));
                
                JOptionPane.showMessageDialog(this, scrollPane, LanguageManager.get("transfer_details"), JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
}