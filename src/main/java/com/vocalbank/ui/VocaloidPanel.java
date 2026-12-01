package com.vocalbank.ui;

import com.vocalbank.dao.VocaloidDAO;
import com.vocalbank.model.Vocaloid;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

public class VocaloidPanel extends JPanel {
    private final VocaloidDAO dao = new VocaloidDAO();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Name", "Company", "Languages", "Release Date", "Gender"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JTextField searchField = new JTextField(16);
    private final JComboBox<String> companyCombo = new JComboBox<>();

    public VocaloidPanel() {
        setLayout(new BorderLayout(12, 12));
        setBackground(UITheme.BG_DARK);
        setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        toolbar.setBackground(UITheme.BG_PANEL);
        toolbar.setBorder(new EmptyBorder(8, 10, 8, 10));

        JLabel sLbl = new JLabel("Search (ID/Name):");
        sLbl.setForeground(UITheme.TEXT_PRIMARY);
        toolbar.add(sLbl);
        toolbar.add(searchField);
        toolbar.add(companyCombo);

        JButton filterBtn = UITheme.secondaryButton("Search / Filter");
        filterBtn.addActionListener(e -> reload());
        toolbar.add(filterBtn);

        JButton addBtn = UITheme.primaryButton("+ Add Vocaloid");
        addBtn.addActionListener(e -> openForm(null));
        toolbar.add(addBtn);

        JButton editBtn = UITheme.secondaryButton("Edit Selected");
        editBtn.addActionListener(e -> editSelected());
        toolbar.add(editBtn);

        JButton delBtn = UITheme.dangerButton("Delete");
        delBtn.addActionListener(e -> deleteSelected());
        toolbar.add(delBtn);

        JButton reportBtn = UITheme.secondaryButton("Usage Report");
        reportBtn.addActionListener(e -> openUsageReport());
        toolbar.add(reportBtn);

        add(toolbar, BorderLayout.NORTH);

        UITheme.styleTable(table);
        add(new JScrollPane(table), BorderLayout.CENTER);

        refreshCompanyFilter();
        reload();
    }

    private void refreshCompanyFilter() {
        Object selected = companyCombo.getSelectedItem();
        companyCombo.removeAllItems();
        companyCombo.addItem("All Companies");
        try {
            for (String c : dao.getDistinctCompanies()) {
                companyCombo.addItem(c);
            }
            if (selected != null) companyCombo.setSelectedItem(selected);
        } catch (SQLException ignored) {}
    }

    public void reload() {
        model.setRowCount(0);
        try {
            List<Vocaloid> list = dao.findAll(searchField.getText(), (String) companyCombo.getSelectedItem());
            for (Vocaloid v : list) {
                model.addRow(new Object[]{
                        v.getVocaloid(),
                        v.getName(),
                        v.getCompany() == null ? "-" : v.getCompany(),
                        v.getLanguage(),
                        v.getReleasedate(),
                        v.getGender()
                });
            }
        } catch (SQLException ex) {
            UITheme.showError(this, "Error loading vocaloids: " + ex.getMessage());
        }
    }

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UITheme.showInfo(this, "Select a vocaloid row first.");
            return;
        }
        Vocaloid v = new Vocaloid(
                (int) model.getValueAt(row, 0),
                (String) model.getValueAt(row, 1),
                "-".equals(model.getValueAt(row, 2)) ? "" : (String) model.getValueAt(row, 2),
                (String) model.getValueAt(row, 3),
                (Date) model.getValueAt(row, 4),
                (String) model.getValueAt(row, 5)
        );
        openForm(v);
    }

    private void openForm(Vocaloid existing) {
        JTextField nameF = new JTextField(existing != null ? existing.getName() : "", 20);
        JTextField companyF = new JTextField(existing != null && existing.getCompany() != null ? existing.getCompany() : "", 20);
        JTextField langF = new JTextField(existing != null ? existing.getLanguage() : "Japanese", 20);
        JTextField dateF = new JTextField(existing != null ? existing.getReleasedate().toString() : "2024-08-31", 12);
        JComboBox<String> genderCombo = new JComboBox<>(new String[]{"Female", "Male", "Chimera"});
        if (existing != null) genderCombo.setSelectedItem(existing.getGender());

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("Name *:")); panel.add(nameF);
        panel.add(new JLabel("Company:")); panel.add(companyF);
        panel.add(new JLabel("Languages *:")); panel.add(langF);
        panel.add(new JLabel("Release Date (YYYY-MM-DD) *:")); panel.add(dateF);
        panel.add(new JLabel("Gender *:")); panel.add(genderCombo);

        int res = JOptionPane.showConfirmDialog(this, panel,
                existing == null ? "Add Vocaloid" : "Edit Vocaloid #" + existing.getVocaloid(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (res == JOptionPane.OK_OPTION) {
            try {
                String name = nameF.getText().trim();
                String lang = langF.getText().trim();
                Date relDate = Date.valueOf(dateF.getText().trim());
                if (name.isEmpty() || lang.isEmpty()) {
                    UITheme.showError(this, "Name and Languages are required.");
                    return;
                }
                Vocaloid v = new Vocaloid(
                        existing != null ? existing.getVocaloid() : 0,
                        name, companyF.getText(), lang, relDate, (String) genderCombo.getSelectedItem()
                );
                if (existing == null) dao.insert(v);
                else dao.update(v);
                refreshCompanyFilter();
                reload();
            } catch (IllegalArgumentException iae) {
                UITheme.showError(this, "Release Date must follow YYYY-MM-DD format.");
            } catch (SQLException ex) {
                UITheme.showError(this, "Database error: " + ex.getMessage());
            }
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UITheme.showInfo(this, "Select a vocaloid row first.");
            return;
        }
        int id = (int) model.getValueAt(row, 0);
        String name = (String) model.getValueAt(row, 1);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete vocaloid '" + name + "' (ID: " + id + ")?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                dao.delete(id);
                refreshCompanyFilter();
                reload();
            } catch (SQLException ex) {
                UITheme.showError(this, ex.getMessage());
            }
        }
    }

    private void openUsageReport() {
        String yearStr = JOptionPane.showInputDialog(this, "Enter Song Release Year (e.g., 2008):", "2008");
        if (yearStr == null || yearStr.trim().isEmpty()) return;

        try {
            int year = Integer.parseInt(yearStr.trim());
            List<Object[]> rows = dao.getUsageReport(year);
            DefaultTableModel rModel = new DefaultTableModel(
                    new String[]{"Vocaloid ID", "Vocaloid Name", "Songs Released in " + year}, 0);
            for (Object[] r : rows) rModel.addRow(r);

            JTable rTable = new JTable(rModel);
            UITheme.styleTable(rTable);
            JScrollPane sp = new JScrollPane(rTable);
            sp.setPreferredSize(new Dimension(480, 280));
            JOptionPane.showMessageDialog(this, sp, "Vocaloid Usage Report (" + year + ")", JOptionPane.PLAIN_MESSAGE);
        } catch (NumberFormatException nfe) {
            UITheme.showError(this, "Please enter a valid year.");
        } catch (SQLException ex) {
            UITheme.showError(this, "Report error: " + ex.getMessage());
        }
    }
}
