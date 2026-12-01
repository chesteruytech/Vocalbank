package com.vocalbank.dao;

import com.vocalbank.db.DatabaseConnection;
import com.vocalbank.model.SetlistItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SetlistDAO {

    public List<SetlistItem> findAll(String search, Integer concertFilter) throws SQLException {
        List<SetlistItem> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT sl.concertid, c.name AS concert_name, " +
                "sl.songid, s.title AS song_title, sl.`set`, sl.track " +
                "FROM setlist sl " +
                "JOIN concert c ON sl.concertid = c.concertid " +
                "JOIN song s ON sl.songid = s.songid " +
                "WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (search != null && !search.trim().isEmpty()) {
            String trimmed = search.trim();
            if (trimmed.matches("\\d+")) {
                sql.append(" AND (sl.songid = ? OR s.title LIKE ?)");
                params.add(Integer.parseInt(trimmed));
                params.add("%" + trimmed + "%");
            } else {
                sql.append(" AND s.title LIKE ?");
                params.add("%" + trimmed + "%");
            }
        }

        if (concertFilter != null && concertFilter > 0) {
            sql.append(" AND sl.concertid = ?");
            params.add(concertFilter);
        }

        sql.append(" ORDER BY sl.concertid ASC, sl.`set` ASC, sl.track ASC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    SetlistItem item = new SetlistItem();
                    item.setConcertid(rs.getInt("concertid"));
                    item.setConcertName(rs.getString("concert_name"));
                    item.setSongid(rs.getInt("songid"));
                    item.setSongTitle(rs.getString("song_title"));
                    item.setSet(rs.getString("set"));
                    item.setTrack(rs.getInt("track"));
                    list.add(item);
                }
            }
        }
        return list;
    }

    public void insert(SetlistItem item) throws SQLException {
        String sql = "INSERT INTO setlist (concertid, songid, `set`, track) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, item.getConcertid());
            ps.setInt(2, item.getSongid());
            ps.setString(3, item.getSet().trim().toUpperCase());
            ps.setInt(4, item.getTrack());
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new SQLException("This song is already assigned to the selected concert.", e);
        }
    }

    public void update(int origConcertId, int origSongId, SetlistItem updated) throws SQLException {
        String sql = "UPDATE setlist SET concertid = ?, songid = ?, `set` = ?, track = ? WHERE concertid = ? AND songid = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, updated.getConcertid());
            ps.setInt(2, updated.getSongid());
            ps.setString(3, updated.getSet().trim().toUpperCase());
            ps.setInt(4, updated.getTrack());
            ps.setInt(5, origConcertId);
            ps.setInt(6, origSongId);
            ps.executeUpdate();
        }
    }

    public void delete(int concertid, int songid) throws SQLException {
        String sql = "DELETE FROM setlist WHERE concertid = ? AND songid = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, concertid);
            ps.setInt(2, songid);
            ps.executeUpdate();
        }
    }
}
