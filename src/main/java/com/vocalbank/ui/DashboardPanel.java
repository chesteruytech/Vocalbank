package com.vocalbank.ui;

import com.vocalbank.dao.DashboardDAO;
import com.vocalbank.model.AppUser;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;
import java.util.Map;

public class DashboardPanel extends JPanel {
    private final DashboardDAO dashboardDAO = new DashboardDAO();
    private final JPanel cardsPanel = new JPanel(new GridLayout(1, 5, 14, 14));

    public DashboardPanel(AppUser user) {
        setLayout(new BorderLayout(16, 16));
        setBackground(UITheme.BG_DARK);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel welcome = new JLabel("Welcome, " + user.getUsername() + " (ID: " + user.getUserid() + ")");
        welcome.setFont(UITheme.FONT_TITLE);
        welcome.setForeground(UITheme.TEXT_PRIMARY);

        JButton refreshBtn = UITheme.secondaryButton("Refresh Counts");
        refreshBtn.addActionListener(e -> reload());

        top.add(welcome, BorderLayout.WEST);
        top.add(refreshBtn, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        cardsPanel.setOpaque(false);
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(cardsPanel, BorderLayout.NORTH);
        add(wrapper, BorderLayout.CENTER);

        reload();
    }

    public void reload() {
        cardsPanel.removeAll();
        try {
            Map<String, Integer> counts = dashboardDAO.getCounts();
            for (Map.Entry<String, Integer> entry : counts.entrySet()) {
                cardsPanel.add(createStatCard(entry.getKey(), entry.getValue()));
            }
        } catch (SQLException ex) {
            UITheme.showError(this, "Failed to load dashboard counts: " + ex.getMessage());
        }
        cardsPanel.revalidate();
        cardsPanel.repaint();
    }

    private JPanel createStatCard(String label, int value) {
        JPanel card = new JPanel(new BorderLayout(8, 8));
        card.setBackground(UITheme.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_COLOR),
                new EmptyBorder(18, 16, 18, 16)
        ));

        JLabel valLbl = new JLabel(String.valueOf(value), SwingConstants.CENTER);
        valLbl.setFont(new Font("SansSerif", Font.BOLD, 32));
        valLbl.setForeground(UITheme.ACCENT_TEAL);

        JLabel nameLbl = new JLabel(label.toUpperCase(), SwingConstants.CENTER);
        nameLbl.setFont(UITheme.FONT_BOLD);
        nameLbl.setForeground(UITheme.TEXT_MUTED);

        card.add(valLbl, BorderLayout.CENTER);
        card.add(nameLbl, BorderLayout.SOUTH);
        return card;
    }
}
