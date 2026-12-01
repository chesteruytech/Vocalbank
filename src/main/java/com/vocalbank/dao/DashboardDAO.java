package com.vocalbank.dao;

import com.vocalbank.db.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

public class DashboardDAO {
    public Map<String, Integer> getCounts() throws SQLException {
        Map<String, Integer> counts = new LinkedHashMap<>();
        counts.put("Producers", countTable("producer"));
        counts.put("Vocaloids", countTable("vocaloid"));
        counts.put("Songs", countTable("song"));
        counts.put("Concerts", countTable("concert"));
        counts.put("Setlist Entries", countTable("setlist"));
        return counts;
    }

    private int countTable(String table) throws SQLException {
        String sql = "SELECT COUNT(*) FROM " + table;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}
