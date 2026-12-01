package com.vocalbank.ui;

import com.vocalbank.dao.AuthDAO;
import com.vocalbank.model.AppUser;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;

public class LoginFrame extends JFrame {
    private final JTextField userField = new JTextField(18);
    private final JPasswordField passField = new JPasswordField(18);
    private final AuthDAO authDAO = new AuthDAO();

    public LoginFrame() {
        setTitle("VocalBank DB — System Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(420, 320);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(UITheme.BG_DARK);
        root.setBorder(new EmptyBorder(24, 28, 24, 28));

        JLabel title = new JLabel("VOCALBANK DATABASE", SwingConstants.CENTER);
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.ACCENT_TEAL);

        JLabel subtitle = new JLabel("CCINFOM Information Management System", SwingConstants.CENTER);
        subtitle.setFont(UITheme.FONT_REGULAR);
        subtitle.setForeground(UITheme.TEXT_MUTED);

        JPanel header = new JPanel(new GridLayout(2, 1, 4, 4));
        header.setOpaque(false);
        header.add(title);
        header.add(subtitle);
        root.add(header, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.BG_PANEL);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_COLOR),
                new EmptyBorder(18, 18, 18, 18)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel userLbl = new JLabel("User ID or Username:");
        userLbl.setForeground(UITheme.TEXT_PRIMARY);
        userLbl.setFont(UITheme.FONT_BOLD);
        gbc.gridx = 0; gbc.gridy = 0;
        form.add(userLbl, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        form.add(userField, gbc);

        JLabel passLbl = new JLabel("Password:");
        passLbl.setForeground(UITheme.TEXT_PRIMARY);
        passLbl.setFont(UITheme.FONT_BOLD);
        gbc.gridx = 0; gbc.gridy = 2;
        form.add(passLbl, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        form.add(passField, gbc);

        root.add(form, BorderLayout.CENTER);

        JButton loginBtn = UITheme.primaryButton("ACCESS DATABASE");
        loginBtn.addActionListener(e -> handleLogin());
        getRootPane().setDefaultButton(loginBtn);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footer.setOpaque(false);
        footer.add(loginBtn);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private void handleLogin() {
        String idOrName = userField.getText().trim();
        String pass = new String(passField.getPassword());

        if (idOrName.isEmpty() || pass.isEmpty()) {
            UITheme.showError(this, "Please enter both User ID/Username and Password.");
            return;
        }

        try {
            AppUser user = authDAO.authenticate(idOrName, pass);
            if (user != null) {
                dispose();
                new MainFrame(user).setVisible(true);
            } else {
                UITheme.showError(this, "ACCESS DENIED: Invalid credentials.");
            }
        } catch (SQLException ex) {
            UITheme.showError(this, "Database connection failed:\n" + ex.getMessage());
        }
    }
}
