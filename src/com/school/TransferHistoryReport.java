package com.school;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class TransferHistoryReport extends JFrame implements LanguageManager.LanguageChangeListener {
    private JTable reportTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> filterCombo;
    private JButton refreshBtn, exportBtn;
    private JLabel titleLabel;
    
    public TransferHistoryReport() {
        setTitle(LanguageManager.get("transfer_history_title"));
        setSize(1000, 600);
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
        titleLabel = new JLabel("📊 " + LanguageManager.get("transfer_history_title"));
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titlePanel.add(titleLabel);
        mainPanel.add(titlePanel, BorderLayout.NORTH);
        
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        filterPanel.setOpaque(false);
        filterPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        
        filterPanel.add(new JLabel(LanguageManager.get("filter") + ":"));
        String[] filters = {
            LanguageManager.get("all_transfers"),
            LanguageManager.get("outgoing_transfers"),
            LanguageManager.get("incoming_transfers"),
            LanguageManager.get("pending"),
            LanguageManager.get("approved")
        };
        filterCombo = new JComboBox<>(filters);
        filterCombo.addActionListener(e -> loadReport());
        filterPanel.add(filterCombo);
        
        refreshBtn = new JButton("🔄 " + LanguageManager.get("refresh"));
        refreshBtn.addActionListener(e -> loadReport());
        filterPanel.add(refreshBtn);
        
        exportBtn = new JButton("📤 " + LanguageManager.get("export_to_csv"));
        exportBtn.addActionListener(e -> exportToCSV());
        filterPanel.add(exportBtn);
        
        mainPanel.add(filterPanel, BorderLayout.NORTH);
        
        String[] columns = {
            LanguageManager.get("student_id"),
            LanguageManager.get("student_name"),
            LanguageManager.get("transfer_type"),
            LanguageManager.get("school_name"),
            LanguageManager.get("transfer_date"),
            LanguageManager.get("status")
        };
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        reportTable = new JTable(tableModel);
        reportTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        reportTable.setRowHeight(30);
        reportTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        JScrollPane scrollPane = new JScrollPane(reportTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        add(mainPanel);
        
        // Register for language changes
        LanguageManager.addLanguageChangeListener(this);
        updateUILanguage();
        
        loadReport();
    }
    
    @Override
    public void onLanguageChanged() {
        updateUILanguage();
        updateTableHeaders();
        loadReport();
    }
    
    private void updateUILanguage() {
        if (titleLabel != null) titleLabel.setText("📊 " + LanguageManager.get("transfer_history_title"));
        if (refreshBtn != null) refreshBtn.setText("🔄 " + LanguageManager.get("refresh"));
        if (exportBtn != null) exportBtn.setText("📤 " + LanguageManager.get("export_to_csv"));
        
        // Update filter combo
        if (filterCombo != null) {
            int selected = filterCombo.getSelectedIndex();
            filterCombo.removeAllItems();
            filterCombo.addItem(LanguageManager.get("all_transfers"));
            filterCombo.addItem(LanguageManager.get("outgoing_transfers"));
            filterCombo.addItem(LanguageManager.get("incoming_transfers"));
            filterCombo.addItem(LanguageManager.get("pending"));
            filterCombo.addItem(LanguageManager.get("approved"));
            if (selected >= 0) filterCombo.setSelectedIndex(selected);
        }
    }
    
    private void updateTableHeaders() {
        if (tableModel != null) {
            tableModel.setColumnIdentifiers(new String[]{
                LanguageManager.get("student_id"),
                LanguageManager.get("student_name"),
                LanguageManager.get("transfer_type"),
                LanguageManager.get("school_name"),
                LanguageManager.get("transfer_date"),
                LanguageManager.get("status")
            });
        }
    }
    
    private void loadReport() {
        tableModel.setRowCount(0);
        String filter = (String) filterCombo.getSelectedItem();
        
        String sql = "SELECT student_id, first_name, last_name, transfer_type, previous_school, transfer_date, transfer_status, status FROM students WHERE transfer_type != 'none'";
        
        if (filter.equals(LanguageManager.get("outgoing_transfers"))) {
            sql += " AND transfer_type = 'outgoing'";
        } else if (filter.equals(LanguageManager.get("incoming_transfers"))) {
            sql += " AND transfer_type = 'incoming'";
        } else if (filter.equals(LanguageManager.get("pending"))) {
            sql += " AND transfer_status = 'pending'";
        } else if (filter.equals(LanguageManager.get("approved"))) {
            sql += " AND transfer_status = 'approved'";
        }
        
        sql += " ORDER BY transfer_date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                String transferType = rs.getString("transfer_type");
                String displayType = transferType.equals("outgoing") ? "📤 " + LanguageManager.get("outgoing") : "📥 " + LanguageManager.get("incoming");
                String schoolInfo = rs.getString("previous_school");
                
                tableModel.addRow(new Object[]{
                    rs.getString("student_id"),
                    rs.getString("first_name") + " " + rs.getString("last_name"),
                    displayType,
                    schoolInfo,
                    rs.getDate("transfer_date"),
                    rs.getString("transfer_status") != null ? rs.getString("transfer_status") : LanguageManager.get("completed")
                });
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
    
    private void exportToCSV() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, LanguageManager.get("no_data_export"), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setSelectedFile(new java.io.File("transfer_history_" + System.currentTimeMillis() + ".csv"));
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try (java.io.PrintWriter writer = new java.io.PrintWriter(fileChooser.getSelectedFile())) {
                for (int i = 0; i < tableModel.getColumnCount(); i++) {
                    writer.print(tableModel.getColumnName(i));
                    if (i < tableModel.getColumnCount() - 1) writer.print(",");
                }
                writer.println();
                
                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    for (int j = 0; j < tableModel.getColumnCount(); j++) {
                        Object value = tableModel.getValueAt(i, j);
                        writer.print(value != null ? value.toString() : "");
                        if (j < tableModel.getColumnCount() - 1) writer.print(",");
                    }
                    writer.println();
                }
                JOptionPane.showMessageDialog(this, LanguageManager.get("export_completed"));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}