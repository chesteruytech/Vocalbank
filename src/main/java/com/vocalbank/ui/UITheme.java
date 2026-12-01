package com.vocalbank.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.JTableHeader;
import java.awt.*;

public class UITheme {
    public static final Color BG_DARK = new Color(18, 22, 29);
    public static final Color BG_PANEL = new Color(26, 32, 42);
    public static final Color BG_CARD = new Color(34, 42, 56);
    public static final Color ACCENT_TEAL = new Color(57, 197, 187);   // Hatsune Miku #39C5BB
    public static final Color ACCENT_PINK = new Color(233, 69, 132);
    public static final Color TEXT_PRIMARY = new Color(238, 242, 247);
    public static final Color TEXT_MUTED = new Color(154, 166, 184);
    public static final Color BORDER_COLOR = new Color(52, 63, 82);

    public static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 20);
    public static final Font FONT_SUBTITLE = new Font("SansSerif", Font.BOLD, 14);
    public static final Font FONT_REGULAR = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font("SansSerif", Font.BOLD, 13);

    public static JButton primaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(ACCENT_TEAL);
        btn.setForeground(new Color(12, 18, 24));
        btn.setFont(FONT_BOLD);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JButton secondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(BG_CARD);
        btn.setForeground(TEXT_PRIMARY);
        btn.setFont(FONT_BOLD);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                new EmptyBorder(7, 14, 7, 14)
        ));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JButton dangerButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(ACCENT_PINK);
        btn.setForeground(Color.WHITE);
        btn.setFont(FONT_BOLD);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static void styleTable(JTable table) {
        table.setBackground(BG_PANEL);
        table.setForeground(TEXT_PRIMARY);
        table.setGridColor(BORDER_COLOR);
        table.setSelectionBackground(new Color(45, 110, 115));
        table.setSelectionForeground(Color.WHITE);
        table.setRowHeight(28);
        table.setFont(FONT_REGULAR);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setBackground(BG_CARD);
        header.setForeground(ACCENT_TEAL);
        header.setFont(FONT_BOLD);
        header.setReorderingAllowed(false);
    }

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "VocalBank Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "VocalBank", JOptionPane.INFORMATION_MESSAGE);
    }
}
