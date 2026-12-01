package com.vocalbank.dao;

import com.vocalbank.db.DatabaseConnection;
import com.vocalbank.model.Concert;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Uses the stored procedures defined in entry.sql:
 * AddConcert, UpdateConcert, DeleteConcert, ViewConcert, ListConcertsByDate.
 */
public class ConcertDAO {

    public List<Concert> findAll(String search) throws SQLException {
        List<Concert> list = new ArrayList<>();
        if (search != null && !search.trim().isEmpty()) {
            String trimmed = search.trim();
            String sql = "{CALL ViewConcert(?, ?)}";
            try (Connection conn = DatabaseConnection.getConnection();
                 CallableStatement cs = conn.prepareCall(sql)) {
                if (trimmed.matches("\\d+")) {
                    cs.setInt(1, Integer.parseInt(trimmed));
                    cs.setString(2, trimmed);
                } else {
                    cs.setNull(1, Types.INTEGER);
                    cs.setString(2, trimmed);
                }
                try (ResultSet rs = cs.executeQuery()) {
                    while (rs.next()) {
                        list.add(mapRow(rs));
                    }
                }
            }
            return list;
        }

        String sql = "SELECT concertid, name, date, description, leg, city, venue FROM concert ORDER BY concertid ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Concert> listByDate(Integer year, Integer month, Integer day) throws SQLException {
        List<Concert> list = new ArrayList<>();
        String sql = "{CALL ListConcertsByDate(?, ?, ?)}";
        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {
            if (year != null) cs.setInt(1, year); else cs.setNull(1, Types.INTEGER);
            if (month != null) cs.setInt(2, month); else cs.setNull(2, Types.INTEGER);
            if (day != null) cs.setInt(3, day); else cs.setNull(3, Types.INTEGER);

            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public void insert(Concert c) throws SQLException {
        String sql = "{CALL AddConcert(?, ?, ?, ?, ?, ?)}";
        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setString(1, c.getName());
            cs.setDate(2, c.getDate());
            cs.setString(3, emptyToNull(c.getDescription()));
            cs.setString(4, emptyToNull(c.getLeg()));
            cs.setString(5, c.getCity());
            cs.setString(6, c.getVenue());
            cs.execute();
        }
    }

    public void update(Concert c) throws SQLException {
        String sql = "{CALL UpdateConcert(?, ?, ?, ?, ?, ?, ?)}";
        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, c.getConcertid());
            cs.setString(2, c.getName());
            cs.setDate(3, c.getDate());
            cs.setString(4, emptyToNull(c.getDescription()));
            cs.setString(5, emptyToNull(c.getLeg()));
            cs.setString(6, c.getCity());
            cs.setString(7, c.getVenue());
            cs.execute();
        }
    }

    public void delete(int concertid) throws SQLException {
        String sql = "{CALL DeleteConcert(?)}";
        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, concertid);
            cs.execute();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new SQLException("Cannot delete: this concert has songs in a setlist.", e);
        }
    }

    private Concert mapRow(ResultSet rs) throws SQLException {
        return new Concert(
                rs.getInt("concertid"),
                rs.getString("name"),
                rs.getDate("date"),
                rs.getString("description"),
                rs.getString("leg"),
                rs.getString("city"),
                rs.getString("venue")
        );
    }

    private String emptyToNull(String val) {
        return (val == null || val.trim().isEmpty()) ? null : val.trim();
    }
}
