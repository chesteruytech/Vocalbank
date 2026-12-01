package com.vocalbank.ui;

import com.vocalbank.dao.ConcertDAO;
import com.vocalbank.model.Concert;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ConcertPanel extends JPanel {
    private final ConcertDAO dao = new ConcertDAO();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Name", "Date", "Leg", "City", "Venue", "Description"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JTextField searchField = new JTextField(14);
    private final JTextField yearField = new JTextField(4);
    private final JTextField monthField = new JTextField(2);
    private final JTextField dayField = new JTextField(2);
    private List<Concert> currentConcerts = new ArrayList<>();

    public ConcertPanel() {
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

        JButton searchBtn = UITheme.secondaryButton("Search");
        searchBtn.addActionListener(e -> reload());
        toolbar.add(searchBtn);

        JLabel dLbl = new JLabel(" | Date (Y/M/D):");
        dLbl.setForeground(UITheme.TEXT_PRIMARY);
        toolbar.add(dLbl);
        toolbar.add(yearField);
        toolbar.add(monthField);
        toolbar.add(dayField);

        JButton dateBtn = UITheme.secondaryButton("Filter Date");
        dateBtn.addActionListener(e -> filterByDate());
        toolbar.add(dateBtn);

        JButton addBtn = UITheme.primaryButton("+ Add Concert");
        addBtn.addActionListener(e -> openForm(null));
        toolbar.add(addBtn);

        JButton editBtn = UITheme.secondaryButton("Edit");
        editBtn.addActionListener(e -> editSelected());
        toolbar.add(editBtn);

        JButton delBtn = UITheme.dangerButton("Delete");
        delBtn.addActionListener(e -> deleteSelected());
        toolbar.add(delBtn);

        add(toolbar, BorderLayout.NORTH);

        UITheme.styleTable(table);
        add(new JScrollPane(table), BorderLayout.CENTER);

        reload();
    }

    public void reload() {
        populateTable(() -> dao.findAll(searchField.getText()));
    }

    private void filterByDate() {
        try {
            Integer y = yearField.getText().trim().isEmpty() ? null : Integer.parseInt(yearField.getText().trim());
            Integer m = monthField.getText().trim().isEmpty() ? null : Integer.parseInt(monthField.getText().trim());
            Integer d = dayField.getText().trim().isEmpty() ? null : Integer.parseInt(dayField.getText().trim());
            populateTable(() -> dao.listByDate(y, m, d));
        } catch (NumberFormatException nfe) {
            UITheme.showError(this, "Year, Month, and Day must be numeric (or left blank).");
        }
    }

    @FunctionalInterface
    private interface ConcertSupplier {
        List<Concert> get() throws SQLException;
    }

    private void populateTable(ConcertSupplier supplier) {
        model.setRowCount(0);
        try {
            currentConcerts = supplier.get();
            for (Concert c : currentConcerts) {
                model.addRow(new Object[]{
                        c.getConcertid(),
                        c.getName(),
                        c.getDate(),
                        c.getLeg() == null ? "-" : c.getLeg(),
                        c.getCity(),
                        c.getVenue(),
                        c.getDescription() == null ? "-" : c.getDescription()
                });
            }
        } catch (SQLException ex) {
            UITheme.showError(this, "Error loading concerts: " + ex.getMessage());
        }
    }

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UITheme.showInfo(this, "Select a concert row first.");
            return;
        }
        openForm(currentConcerts.get(row));
    }

    private void openForm(Concert existing) {
        JTextField nameF = new JTextField(existing != null ? existing.getName() : "", 22);
        JTextField dateF = new JTextField(existing != null ? existing.getDate().toString() : "2026-08-31", 12);
        JTextField legF = new JTextField(existing != null && existing.getLeg() != null ? existing.getLeg() : "", 18);
        JTextField cityF = new JTextField(existing != null ? existing.getCity() : "", 18);
        JTextField venueF = new JTextField(existing != null ? existing.getVenue() : "", 22);
        JTextArea descArea = new JTextArea(existing != null && existing.getDescription() != null ? existing.getDescription() : "", 3, 22);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);

        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JPanel fields = new JPanel(new GridLayout(0, 2, 8, 8));
        fields.add(new JLabel("Concert Name *:")); fields.add(nameF);
        fields.add(new JLabel("Date (YYYY-MM-DD) *:")); fields.add(dateF);
        fields.add(new JLabel("Tour Leg:")); fields.add(legF);
        fields.add(new JLabel("City *:")); fields.add(cityF);
        fields.add(new JLabel("Venue *:")); fields.add(venueF);

        JPanel descPanel = new JPanel(new BorderLayout(4, 4));
        descPanel.add(new JLabel("Description:"), BorderLayout.NORTH);
        descPanel.add(new JScrollPane(descArea), BorderLayout.CENTER);

        panel.add(fields, BorderLayout.NORTH);
        panel.add(descPanel, BorderLayout.CENTER);

        int res = JOptionPane.showConfirmDialog(this, panel,
                existing == null ? "Add Concert (via Stored Procedure)" : "Edit Concert #" + existing.getConcertid(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (res == JOptionPane.OK_OPTION) {
            try {
                String name = nameF.getText().trim();
                String city = cityF.getText().trim();
                String venue = venueF.getText().trim();
                Date cDate = Date.valueOf(dateF.getText().trim());
                if (name.isEmpty() || city.isEmpty() || venue.isEmpty()) {
                    UITheme.showError(this, "Name, City, and Venue are required.");
                    return;
                }
                Concert c = new Concert(
                        existing != null ? existing.getConcertid() : 0,
                        name, cDate, descArea.getText(), legF.getText(), city, venue
                );
                if (existing == null) dao.insert(c);
                else dao.update(c);
                reload();
            } catch (IllegalArgumentException iae) {
                UITheme.showError(this, "Date must follow YYYY-MM-DD format.");
            } catch (SQLException ex) {
                UITheme.showError(this, "Database error: " + ex.getMessage());
            }
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UITheme.showInfo(this, "Select a concert row first.");
            return;
        }
        int id = (int) model.getValueAt(row, 0);
        String name = (String) model.getValueAt(row, 1);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete concert '" + name + "' (ID: " + id + ")?",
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
}
