package com.vocalbank.dao;

import com.vocalbank.db.DatabaseConnection;
import com.vocalbank.model.Vocaloid;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VocaloidDAO {

    public List<Vocaloid> findAll(String search, String companyFilter) throws SQLException {
        List<Vocaloid> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT vocaloid, name, company, language, releasedate, gender FROM vocaloid WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (search != null && !search.trim().isEmpty()) {
            String trimmed = search.trim();
            if (trimmed.matches("\\d+")) {
                sql.append(" AND (vocaloid = ? OR name LIKE ?)");
                params.add(Integer.parseInt(trimmed));
                params.add("%" + trimmed + "%");
            } else {
                sql.append(" AND name LIKE ?");
                params.add("%" + trimmed + "%");
            }
        }

        if (companyFilter != null && !companyFilter.trim().isEmpty() && !"All Companies".equals(companyFilter)) {
            sql.append(" AND company = ?");
            params.add(companyFilter);
        }

        sql.append(" ORDER BY vocaloid ASC");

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

    public List<String> getDistinctCompanies() throws SQLException {
        List<String> companies = new ArrayList<>();
        String sql = "SELECT DISTINCT company FROM vocaloid WHERE company IS NOT NULL ORDER BY company ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                companies.add(rs.getString("company"));
            }
        }
        return companies;
    }

    public void insert(Vocaloid v) throws SQLException {
        String sql = "INSERT INTO vocaloid (name, company, language, releasedate, gender) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, v.getName());
            ps.setString(2, emptyToNull(v.getCompany()));
            ps.setString(3, v.getLanguage());
            ps.setDate(4, v.getReleasedate());
            ps.setString(5, v.getGender());
            ps.executeUpdate();
        }
    }

    public void update(Vocaloid v) throws SQLException {
        String sql = "UPDATE vocaloid SET name = ?, company = ?, language = ?, releasedate = ?, gender = ? WHERE vocaloid = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, v.getName());
            ps.setString(2, emptyToNull(v.getCompany()));
            ps.setString(3, v.getLanguage());
            ps.setDate(4, v.getReleasedate());
            ps.setString(5, v.getGender());
            ps.setInt(6, v.getVocaloid());
            ps.executeUpdate();
        }
    }

    public void delete(int vocaloidId) throws SQLException {
        String sql = "DELETE FROM vocaloid WHERE vocaloid = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, vocaloidId);
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new SQLException("Cannot delete: this vocaloid still has songs.", e);
        }
    }

    public List<Object[]> getUsageReport(int year) throws SQLException {
        String sql = "SELECT v.vocaloid, v.name, COUNT(s.songid) AS songs_released " +
                     "FROM vocaloid v " +
                     "JOIN song s ON v.vocaloid = s.vocaloid " +
                     "WHERE YEAR(s.releasedate) = ? " +
                     "GROUP BY v.vocaloid, v.name " +
                     "ORDER BY v.vocaloid ASC";
        List<Object[]> rows = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, year);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[]{
                            rs.getInt("vocaloid"),
                            rs.getString("name"),
                            rs.getInt("songs_released")
                    });
                }
            }
        }
        return rows;
    }

    private Vocaloid mapRow(ResultSet rs) throws SQLException {
        return new Vocaloid(
                rs.getInt("vocaloid"),
                rs.getString("name"),
                rs.getString("company"),
                rs.getString("language"),
                rs.getDate("releasedate"),
                rs.getString("gender")
        );
    }

    private String emptyToNull(String val) {
        return (val == null || val.trim().isEmpty()) ? null : val.trim();
    }
}
