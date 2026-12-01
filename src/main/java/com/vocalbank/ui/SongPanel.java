package com.vocalbank.ui;

import com.vocalbank.dao.ProducerDAO;
import com.vocalbank.dao.SongDAO;
import com.vocalbank.dao.VocaloidDAO;
import com.vocalbank.model.Producer;
import com.vocalbank.model.Song;
import com.vocalbank.model.Vocaloid;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;
import java.sql.SQLException;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;

public class SongPanel extends JPanel {
    private final SongDAO songDAO = new SongDAO();
    private final ProducerDAO producerDAO = new ProducerDAO();
    private final VocaloidDAO vocaloidDAO = new VocaloidDAO();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Title", "Vocaloid", "Producer", "Release Date", "Album", "Length", "URL"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JTextField searchField = new JTextField(16);
    private final JComboBox<ProducerItem> producerFilterCombo = new JComboBox<>();
    private List<Song> currentSongs = new ArrayList<>();

    private static class ProducerItem {
        final int id;
        final String label;
        ProducerItem(int id, String label) { this.id = id; this.label = label; }
        @Override public String toString() { return label; }
    }

    public SongPanel() {
        setLayout(new BorderLayout(12, 12));
        setBackground(UITheme.BG_DARK);
        setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        toolbar.setBackground(UITheme.BG_PANEL);
        toolbar.setBorder(new EmptyBorder(8, 10, 8, 10));

        JLabel sLbl = new JLabel("Search (ID/Title):");
        sLbl.setForeground(UITheme.TEXT_PRIMARY);
        toolbar.add(sLbl);
        toolbar.add(searchField);
        toolbar.add(producerFilterCombo);

        JButton filterBtn = UITheme.secondaryButton("Search / Filter");
        filterBtn.addActionListener(e -> reload());
        toolbar.add(filterBtn);

        JButton addBtn = UITheme.primaryButton("+ Add Song");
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
        producerFilterCombo.removeAllItems();
        producerFilterCombo.addItem(new ProducerItem(0, "All Producers"));
        try {
            for (Producer p : producerDAO.findAll(null, null)) {
                producerFilterCombo.addItem(new ProducerItem(p.getProducerid(), p.getName()));
            }
        } catch (SQLException ignored) {}
    }

    public void reload() {
        model.setRowCount(0);
        try {
            ProducerItem selected = (ProducerItem) producerFilterCombo.getSelectedItem();
            Integer prodId = (selected != null && selected.id > 0) ? selected.id : null;
            currentSongs = songDAO.findAll(searchField.getText(), prodId);
            for (Song s : currentSongs) {
                model.addRow(new Object[]{
                        s.getSongid(),
                        s.getTitle(),
                        s.getVocaloidName(),
                        s.getProducerName(),
                        s.getReleasedate(),
                        s.getAlbum() == null ? "-" : s.getAlbum(),
                        s.getLength(),
                        s.getUrl() == null ? "-" : s.getUrl()
                });
            }
        } catch (SQLException ex) {
            UITheme.showError(this, "Error loading songs: " + ex.getMessage());
        }
    }

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UITheme.showInfo(this, "Select a song row first.");
            return;
        }
        openForm(currentSongs.get(row));
    }

    private void openForm(Song existing) {
        List<Vocaloid> vocaloids;
        List<Producer> producers;
        try {
            vocaloids = vocaloidDAO.findAll(null, null);
            producers = producerDAO.findAll(null, null);
        } catch (SQLException ex) {
            UITheme.showError(this, "Could not load Vocaloids/Producers: " + ex.getMessage());
            return;
        }

        JComboBox<Vocaloid> vocCombo = new JComboBox<>(vocaloids.toArray(new Vocaloid[0]));
        JComboBox<Producer> prodCombo = new JComboBox<>(producers.toArray(new Producer[0]));

        if (existing != null) {
            for (int i = 0; i < vocCombo.getItemCount(); i++) {
                if (vocCombo.getItemAt(i).getVocaloid() == existing.getVocaloid()) {
                    vocCombo.setSelectedIndex(i);
                    break;
                }
            }
            for (int i = 0; i < prodCombo.getItemCount(); i++) {
                if (prodCombo.getItemAt(i).getProducerid() == existing.getProducerid()) {
                    prodCombo.setSelectedIndex(i);
                    break;
                }
            }
        }

        JTextField titleF = new JTextField(existing != null ? existing.getTitle() : "", 22);
        JTextField dateF = new JTextField(existing != null ? existing.getReleasedate().toString() : "2024-08-31", 12);
        JTextField albumF = new JTextField(existing != null && existing.getAlbum() != null ? existing.getAlbum() : "", 22);
        JTextField lengthF = new JTextField(existing != null ? existing.getLength().toString() : "00:03:30", 10);
        JTextField urlF = new JTextField(existing != null && existing.getUrl() != null ? existing.getUrl() : "", 22);

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("Title *:")); panel.add(titleF);
        panel.add(new JLabel("Vocaloid *:")); panel.add(vocCombo);
        panel.add(new JLabel("Producer *:")); panel.add(prodCombo);
        panel.add(new JLabel("Release Date (YYYY-MM-DD) *:")); panel.add(dateF);
        panel.add(new JLabel("Album:")); panel.add(albumF);
        panel.add(new JLabel("Length (HH:mm:ss or mm:ss) *:")); panel.add(lengthF);
        panel.add(new JLabel("URL:")); panel.add(urlF);

        int res = JOptionPane.showConfirmDialog(this, panel,
                existing == null ? "Add Song" : "Edit Song #" + existing.getSongid(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (res == JOptionPane.OK_OPTION) {
            try {
                String title = titleF.getText().trim();
                Vocaloid selVoc = (Vocaloid) vocCombo.getSelectedItem();
                Producer selProd = (Producer) prodCombo.getSelectedItem();
                if (title.isEmpty() || selVoc == null || selProd == null) {
                    UITheme.showError(this, "Title, Vocaloid, and Producer are required.");
                    return;
                }
                Date relDate = Date.valueOf(dateF.getText().trim());
                String rawLen = lengthF.getText().trim();
                if (rawLen.matches("\\d{1,2}:\\d{2}")) {
                    rawLen = "00:" + rawLen;
                }
                Time lenTime = Time.valueOf(rawLen);

                Song s = new Song();
                if (existing != null) s.setSongid(existing.getSongid());
                s.setTitle(title);
                s.setVocaloid(selVoc.getVocaloid());
                s.setProducerid(selProd.getProducerid());
                s.setReleasedate(relDate);
                s.setAlbum(albumF.getText());
                s.setLength(lenTime);
                s.setUrl(urlF.getText());

                if (existing == null) songDAO.insert(s);
                else songDAO.update(s);
                reload();
            } catch (IllegalArgumentException iae) {
                UITheme.showError(this, "Invalid Date (YYYY-MM-DD) or Length (HH:mm:ss) format.");
            } catch (SQLException ex) {
                UITheme.showError(this, "Database error: " + ex.getMessage());
            }
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UITheme.showInfo(this, "Select a song row first.");
            return;
        }
        int id = (int) model.getValueAt(row, 0);
        String title = (String) model.getValueAt(row, 1);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete song '" + title + "' (ID: " + id + ")?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                songDAO.delete(id);
                reload();
            } catch (SQLException ex) {
                UITheme.showError(this, ex.getMessage());
            }
        }
    }
}
