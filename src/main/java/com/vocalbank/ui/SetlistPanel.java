package com.vocalbank.ui;

import com.vocalbank.dao.ConcertDAO;
import com.vocalbank.dao.SetlistDAO;
import com.vocalbank.dao.SongDAO;
import com.vocalbank.model.Concert;
import com.vocalbank.model.SetlistItem;
import com.vocalbank.model.Song;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SetlistPanel extends JPanel {
    private final SetlistDAO setlistDAO = new SetlistDAO();
    private final ConcertDAO concertDAO = new ConcertDAO();
    private final SongDAO songDAO = new SongDAO();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Concert ID", "Concert Name", "Set", "Track #", "Song ID", "Song Title"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JTextField searchField = new JTextField(16);
    private final JComboBox<ConcertFilterItem> concertFilterCombo = new JComboBox<>();
    private List<SetlistItem> currentItems = new ArrayList<>();

    private static class ConcertFilterItem {
        final int id;
        final String label;
        ConcertFilterItem(int id, String label) { this.id = id; this.label = label; }
        @Override public String toString() { return label; }
    }

    public SetlistPanel() {
        setLayout(new BorderLayout(12, 12));
        setBackground(UITheme.BG_DARK);
        setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        toolbar.setBackground(UITheme.BG_PANEL);
        toolbar.setBorder(new EmptyBorder(8, 10, 8, 10));

        JLabel sLbl = new JLabel("Search Song:");
        sLbl.setForeground(UITheme.TEXT_PRIMARY);
        toolbar.add(sLbl);
        toolbar.add(searchField);
        toolbar.add(concertFilterCombo);

        JButton filterBtn = UITheme.secondaryButton("Search / Filter");
        filterBtn.addActionListener(e -> reload());
        toolbar.add(filterBtn);

        JButton addBtn = UITheme.primaryButton("+ Add Setlist Track");
        addBtn.addActionListener(e -> openForm(null));
        toolbar.add(addBtn);

        JButton editBtn = UITheme.secondaryButton("Edit Selected");
        editBtn.addActionListener(e -> editSelected());
        toolbar.add(editBtn);

        JButton delBtn = UITheme.dangerButton("Delete");
        delBtn.addActionListener(e -> deleteSelected());
        toolbar.add(delBtn);

        add(toolbar, BorderLayout.NORTH);

        UITheme.styleTable(table);
        add(new JScrollPane(table), BorderLayout.CENTER);

        refreshFilters();
        reload();
    }

    public void refreshFilters() {
        concertFilterCombo.removeAllItems();
        concertFilterCombo.addItem(new ConcertFilterItem(0, "All Concerts"));
        try {
            for (Concert c : concertDAO.findAll(null)) {
                concertFilterCombo.addItem(new ConcertFilterItem(c.getConcertid(), c.getName() + " (" + c.getCity() + ")"));
            }
        } catch (SQLException ignored) {}
    }

    public void reload() {
        model.setRowCount(0);
        try {
            ConcertFilterItem sel = (ConcertFilterItem) concertFilterCombo.getSelectedItem();
            Integer concertId = (sel != null && sel.id > 0) ? sel.id : null;
            currentItems = setlistDAO.findAll(searchField.getText(), concertId);
            for (SetlistItem item : currentItems) {
                model.addRow(new Object[]{
                        item.getConcertid(),
                        item.getConcertName(),
                        item.getSet(),
                        item.getTrack(),
                        item.getSongid(),
                        item.getSongTitle()
                });
            }
        } catch (SQLException ex) {
            UITheme.showError(this, "Error loading setlists: " + ex.getMessage());
        }
    }

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UITheme.showInfo(this, "Select a setlist entry first.");
            return;
        }
        openForm(currentItems.get(row));
    }

    private void openForm(SetlistItem existing) {
        List<Concert> concerts;
        List<Song> songs;
        try {
            concerts = concertDAO.findAll(null);
            songs = songDAO.findAll(null, null);
        } catch (SQLException ex) {
            UITheme.showError(this, "Could not load Concerts/Songs: " + ex.getMessage());
            return;
        }

        JComboBox<Concert> concertCombo = new JComboBox<>(concerts.toArray(new Concert[0]));
        JComboBox<Song> songCombo = new JComboBox<>(songs.toArray(new Song[0]));

        if (existing != null) {
            for (int i = 0; i < concertCombo.getItemCount(); i++) {
                if (concertCombo.getItemAt(i).getConcertid() == existing.getConcertid()) {
                    concertCombo.setSelectedIndex(i);
                    break;
                }
            }
            for (int i = 0; i < songCombo.getItemCount(); i++) {
                if (songCombo.getItemAt(i).getSongid() == existing.getSongid()) {
                    songCombo.setSelectedIndex(i);
                    break;
                }
            }
        }

        JTextField setF = new JTextField(existing != null ? existing.getSet() : "1", 4);
        JTextField trackF = new JTextField(existing != null ? String.valueOf(existing.getTrack()) : "1", 6);

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("Concert *:")); panel.add(concertCombo);
        panel.add(new JLabel("Song *:")); panel.add(songCombo);
        panel.add(new JLabel("Set (1 char, e.g. 1, 2, E) *:")); panel.add(setF);
        panel.add(new JLabel("Track # *:")); panel.add(trackF);

        int res = JOptionPane.showConfirmDialog(this, panel,
                existing == null ? "Add Setlist Entry" : "Edit Setlist Entry",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (res == JOptionPane.OK_OPTION) {
            try {
                Concert selConcert = (Concert) concertCombo.getSelectedItem();
                Song selSong = (Song) songCombo.getSelectedItem();
                String setVal = setF.getText().trim();
                int trackVal = Integer.parseInt(trackF.getText().trim());

                if (selConcert == null || selSong == null || setVal.length() != 1) {
                    UITheme.showError(this, "Concert, Song, and a 1-character Set code (e.g., 1 or E) are required.");
                    return;
                }

                SetlistItem item = new SetlistItem();
                item.setConcertid(selConcert.getConcertid());
                item.setSongid(selSong.getSongid());
                item.setSet(setVal);
                item.setTrack(trackVal);

                if (existing == null) setlistDAO.insert(item);
                else setlistDAO.update(existing.getConcertid(), existing.getSongid(), item);
                reload();
            } catch (NumberFormatException nfe) {
                UITheme.showError(this, "Track # must be a valid integer.");
            } catch (SQLException ex) {
                UITheme.showError(this, ex.getMessage());
            }
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UITheme.showInfo(this, "Select a setlist entry first.");
            return;
        }
        SetlistItem item = currentItems.get(row);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Remove '" + item.getSongTitle() + "' from '" + item.getConcertName() + "'?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                setlistDAO.delete(item.getConcertid(), item.getSongid());
                reload();
            } catch (SQLException ex) {
                UITheme.showError(this, ex.getMessage());
            }
        }
    }
}
