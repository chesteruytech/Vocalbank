package com.vocalbank.dao;

import com.vocalbank.db.DatabaseConnection;
import com.vocalbank.model.Producer;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProducerDAO {

    public List<Producer> findAll(String search, String statusFilter) throws SQLException {
        List<Producer> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT producerid, name, alias, country, debutyear, isactive FROM producer WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (search != null && !search.trim().isEmpty()) {
            String trimmed = search.trim();
            if (trimmed.matches("\\d+")) {
                sql.append(" AND (producerid = ? OR name LIKE ?)");
                params.add(Integer.parseInt(trimmed));
                params.add("%" + trimmed + "%");
            } else {
                sql.append(" AND name LIKE ?");
                params.add("%" + trimmed + "%");
            }
        }

        if ("Active".equalsIgnoreCase(statusFilter)) {
            sql.append(" AND isactive = 1");
        } else if ("Inactive".equalsIgnoreCase(statusFilter)) {
            sql.append(" AND isactive = 0");
        }

        sql.append(" ORDER BY producerid ASC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public void insert(Producer p) throws SQLException {
        String sql = "INSERT INTO producer (name, alias, country, debutyear, isactive) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getName());
            ps.setString(2, emptyToNull(p.getAlias()));
            ps.setString(3, p.getCountry());
            ps.setInt(4, p.getDebutyear());
            ps.setBoolean(5, p.isIsactive());
            ps.executeUpdate();
        }
    }

    public void update(Producer p) throws SQLException {
        String sql = "UPDATE producer SET name = ?, alias = ?, country = ?, debutyear = ?, isactive = ? WHERE producerid = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getName());
            ps.setString(2, emptyToNull(p.getAlias()));
            ps.setString(3, p.getCountry());
            ps.setInt(4, p.getDebutyear());
            ps.setBoolean(5, p.isIsactive());
            ps.setInt(6, p.getProducerid());
            ps.executeUpdate();
        }
    }

    public void delete(int producerid) throws SQLException {
        String sql = "DELETE FROM producer WHERE producerid = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, producerid);
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new SQLException("Cannot delete: this producer still has songs.", e);
        }
    }

    public List<Object[]> getActivityReport(int year, int month) throws SQLException {
        String sql = "SELECT p.producerid, p.name, p.isactive, COUNT(s.songid) AS songs_released " +
                     "FROM producer p " +
                     "LEFT JOIN song s ON s.producerid = p.producerid " +
                     "  AND YEAR(s.releasedate) = ? AND MONTH(s.releasedate) = ? " +
                     "GROUP BY p.producerid, p.name, p.isactive " +
                     "ORDER BY p.name ASC, p.producerid ASC";
        List<Object[]> rows = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, year);
            ps.setInt(2, month);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[]{
                            rs.getInt("producerid"),
                            rs.getString("name"),
                            rs.getBoolean("isactive") ? "Active" : "Inactive",
                            rs.getInt("songs_released")
                    });
                }
            }
        }
        return rows;
    }

    private Producer mapRow(ResultSet rs) throws SQLException {
        return new Producer(
                rs.getInt("producerid"),
                rs.getString("name"),
                rs.getString("alias"),
                rs.getString("country"),
                rs.getInt("debutyear"),
                rs.getBoolean("isactive")
        );
    }

    private String emptyToNull(String val) {
        return (val == null || val.trim().isEmpty()) ? null : val.trim();
    }
}
