package com.vocalbank.ui;

import com.vocalbank.model.AppUser;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class MainFrame extends JFrame {
    public MainFrame(AppUser user) {
        setTitle("VocalBank Database Management System — Logged in as " + user.getUsername());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 680);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_DARK);

        // Top Header Bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(UITheme.BG_PANEL);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER_COLOR),
                new EmptyBorder(12, 18, 12, 18)
        ));

        JLabel brand = new JLabel("VOCALBANK DB // INFORMATION MANAGEMENT");
        brand.setFont(UITheme.FONT_TITLE);
        brand.setForeground(UITheme.ACCENT_TEAL);

        JPanel userBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        userBox.setOpaque(false);
        JLabel userLbl = new JLabel("Operator: " + user.getUsername() + " [" + user.getUserid() + "]");
        userLbl.setFont(UITheme.FONT_BOLD);
        userLbl.setForeground(UITheme.TEXT_PRIMARY);

        JButton logoutBtn = UITheme.dangerButton("Logout");
        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        userBox.add(userLbl);
        userBox.add(logoutBtn);

        topBar.add(brand, BorderLayout.WEST);
        topBar.add(userBox, BorderLayout.EAST);
        root.add(topBar, BorderLayout.NORTH);

        // Main Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UITheme.FONT_SUBTITLE);

        DashboardPanel dashboardPanel = new DashboardPanel(user);
        ProducerPanel producerPanel = new ProducerPanel();
        VocaloidPanel vocaloidPanel = new VocaloidPanel();
        SongPanel songPanel = new SongPanel();
        ConcertPanel concertPanel = new ConcertPanel();
        SetlistPanel setlistPanel = new SetlistPanel();

        tabs.addTab("Dashboard", dashboardPanel);
        tabs.addTab("Producers", producerPanel);
        tabs.addTab("Vocaloids", vocaloidPanel);
        tabs.addTab("Songs", songPanel);
        tabs.addTab("Concerts", concertPanel);
        tabs.addTab("Setlists", setlistPanel);

        tabs.addChangeListener(e -> {
            int idx = tabs.getSelectedIndex();
            switch (idx) {
                case 0:
                    dashboardPanel.reload();
                    break;
                case 1:
                    producerPanel.reload();
                    break;
                case 2:
                    vocaloidPanel.reload();
                    break;
                case 3:
                    songPanel.refreshFilters();
                    songPanel.reload();
                    break;
                case 4:
                    concertPanel.reload();
                    break;
                case 5:
                    setlistPanel.refreshFilters();
                    setlistPanel.reload();
                    break;
            }
        });

        root.add(tabs, BorderLayout.CENTER);
        setContentPane(root);
    }
}
