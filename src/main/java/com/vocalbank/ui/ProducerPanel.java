package com.vocalbank.ui;

import com.vocalbank.dao.ProducerDAO;
import com.vocalbank.model.Producer;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class ProducerPanel extends JPanel {
    private final ProducerDAO dao = new ProducerDAO();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Name", "Alias", "Country", "Debut Year", "Status"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JTextField searchField = new JTextField(16);
    private final JComboBox<String> statusCombo = new JComboBox<>(new String[]{"All", "Active", "Inactive"});

    public ProducerPanel() {
        setLayout(new BorderLayout(12, 12));
        setBackground(UITheme.BG_DARK);
        setBorder(new EmptyBorder(16, 16, 16, 16));

        // Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        toolbar.setBackground(UITheme.BG_PANEL);
        toolbar.setBorder(new EmptyBorder(8, 10, 8, 10));

        JLabel sLbl = new JLabel("Search (ID/Name):");
        sLbl.setForeground(UITheme.TEXT_PRIMARY);
        toolbar.add(sLbl);
        toolbar.add(searchField);
        toolbar.add(statusCombo);

        JButton filterBtn = UITheme.secondaryButton("Search / Filter");
        filterBtn.addActionListener(e -> reload());
        toolbar.add(filterBtn);

        JButton addBtn = UITheme.primaryButton("+ Add Producer");
        addBtn.addActionListener(e -> openForm(null));
        toolbar.add(addBtn);

        JButton editBtn = UITheme.secondaryButton("Edit Selected");
        editBtn.addActionListener(e -> editSelected());
        toolbar.add(editBtn);

        JButton delBtn = UITheme.dangerButton("Delete");
        delBtn.addActionListener(e -> deleteSelected());
        toolbar.add(delBtn);

        JButton reportBtn = UITheme.secondaryButton("Activity Report");
        reportBtn.addActionListener(e -> openActivityReport());
        toolbar.add(reportBtn);

        add(toolbar, BorderLayout.NORTH);

        UITheme.styleTable(table);
        add(new JScrollPane(table), BorderLayout.CENTER);

        reload();
    }

    public void reload() {
        model.setRowCount(0);
        try {
            List<Producer> list = dao.findAll(searchField.getText(), (String) statusCombo.getSelectedItem());
            for (Producer p : list) {
                model.addRow(new Object[]{
                        p.getProducerid(),
                        p.getName(),
                        p.getAlias() == null ? "-" : p.getAlias(),
                        p.getCountry(),
                        p.getDebutyear(),
                        p.isIsactive() ? "Active" : "Inactive"
                });
            }
        } catch (SQLException ex) {
            UITheme.showError(this, "Error loading producers: " + ex.getMessage());
        }
    }

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UITheme.showInfo(this, "Select a producer row first.");
            return;
        }
        Producer p = new Producer(
                (int) model.getValueAt(row, 0),
                (String) model.getValueAt(row, 1),
                "-".equals(model.getValueAt(row, 2)) ? "" : (String) model.getValueAt(row, 2),
                (String) model.getValueAt(row, 3),
                (int) model.getValueAt(row, 4),
                "Active".equals(model.getValueAt(row, 5))
        );
        openForm(p);
    }

    private void openForm(Producer existing) {
        JTextField nameF = new JTextField(existing != null ? existing.getName() : "", 20);
        JTextField aliasF = new JTextField(existing != null && existing.getAlias() != null ? existing.getAlias() : "", 20);
        JTextField countryF = new JTextField(existing != null ? existing.getCountry() : "Japan", 20);
        JTextField yearF = new JTextField(existing != null ? String.valueOf(existing.getDebutyear()) : "2024", 10);
        JCheckBox activeChk = new JCheckBox("Is Active", existing == null || existing.isIsactive());

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("Name *:")); panel.add(nameF);
        panel.add(new JLabel("Alias:")); panel.add(aliasF);
        panel.add(new JLabel("Country *:")); panel.add(countryF);
        panel.add(new JLabel("Debut Year (YYYY) *:")); panel.add(yearF);
        panel.add(new JLabel("Status:")); panel.add(activeChk);

        int res = JOptionPane.showConfirmDialog(this, panel,
                existing == null ? "Add Producer" : "Edit Producer #" + existing.getProducerid(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (res == JOptionPane.OK_OPTION) {
            try {
                String name = nameF.getText().trim();
                String country = countryF.getText().trim();
                int year = Integer.parseInt(yearF.getText().trim());
                if (name.isEmpty() || country.isEmpty()) {
                    UITheme.showError(this, "Name and Country are required.");
                    return;
                }
                Producer p = new Producer(
                        existing != null ? existing.getProducerid() : 0,
                        name, aliasF.getText(), country, year, activeChk.isSelected()
                );
                if (existing == null) dao.insert(p);
                else dao.update(p);
                reload();
            } catch (NumberFormatException nfe) {
                UITheme.showError(this, "Debut Year must be a valid integer.");
            } catch (SQLException ex) {
                UITheme.showError(this, "Database error: " + ex.getMessage());
            }
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UITheme.showInfo(this, "Select a producer row first.");
            return;
        }
        int id = (int) model.getValueAt(row, 0);
        String name = (String) model.getValueAt(row, 1);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete producer '" + name + "' (ID: " + id + ")?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                dao.delete(id);
                reload();
            } catch (SQLException ex) {
                UITheme.showError(this, ex.getMessage());
            }
        }
    }

    private void openActivityReport() {
        JTextField yearF = new JTextField("2024", 6);
        JTextField monthF = new JTextField("11", 4);
        JPanel input = new JPanel(new FlowLayout(FlowLayout.LEFT));
        input.add(new JLabel("Year (1000-9999):")); input.add(yearF);
        input.add(new JLabel("Month (1-12):")); input.add(monthF);

        int res = JOptionPane.showConfirmDialog(this, input, "Producer Activity Report", JOptionPane.OK_CANCEL_OPTION);
        if (res != JOptionPane.OK_OPTION) return;

        try {
            int year = Integer.parseInt(yearF.getText().trim());
            int month = Integer.parseInt(monthF.getText().trim());
            if (year < 1000 || year > 9999 || month < 1 || month > 12) {
                UITheme.showError(this, "Year must be 1000-9999 and Month 1-12.");
                return;
            }
            List<Object[]> rows = dao.getActivityReport(year, month);
            DefaultTableModel rModel = new DefaultTableModel(
                    new String[]{"Producer ID", "Name", "Status", "Songs Released (" + year + "-" + String.format("%02d", month) + ")"}, 0);
            for (Object[] r : rows) rModel.addRow(r);

            JTable rTable = new JTable(rModel);
            UITheme.styleTable(rTable);
            JScrollPane sp = new JScrollPane(rTable);
            sp.setPreferredSize(new Dimension(560, 320));
            JOptionPane.showMessageDialog(this, sp, "Producer Activity Report", JOptionPane.PLAIN_MESSAGE);
        } catch (NumberFormatException nfe) {
            UITheme.showError(this, "Provide valid year and month integers.");
        } catch (SQLException ex) {
            UITheme.showError(this, "Report error: " + ex.getMessage());
        }
    }
}
