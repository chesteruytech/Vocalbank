package com.vocalbank.dao;

import com.vocalbank.db.DatabaseConnection;
import com.vocalbank.model.Song;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SongDAO {

    public List<Song> findAll(String search, Integer producerFilter) throws SQLException {
        List<Song> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT s.songid, s.vocaloid, v.name AS vocaloid_name, " +
                "s.producerid, p.name AS producer_name, " +
                "s.title, s.releasedate, s.album, s.length, s.url " +
                "FROM song s " +
                "JOIN vocaloid v ON s.vocaloid = v.vocaloid " +
                "JOIN producer p ON s.producerid = p.producerid " +
                "WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (search != null && !search.trim().isEmpty()) {
            String trimmed = search.trim();
            if (trimmed.matches("\\d+")) {
                sql.append(" AND (s.songid = ? OR s.title LIKE ?)");
                params.add(Integer.parseInt(trimmed));
                params.add("%" + trimmed + "%");
            } else {
                sql.append(" AND s.title LIKE ?");
                params.add("%" + trimmed + "%");
            }
        }

        if (producerFilter != null && producerFilter > 0) {
            sql.append(" AND s.producerid = ?");
            params.add(producerFilter);
        }

        sql.append(" ORDER BY s.songid ASC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Song s = new Song();
                    s.setSongid(rs.getInt("songid"));
                    s.setVocaloid(rs.getInt("vocaloid"));
                    s.setVocaloidName(rs.getString("vocaloid_name"));
                    s.setProducerid(rs.getInt("producerid"));
                    s.setProducerName(rs.getString("producer_name"));
                    s.setTitle(rs.getString("title"));
                    s.setReleasedate(rs.getDate("releasedate"));
                    s.setAlbum(rs.getString("album"));
                    s.setLength(rs.getTime("length"));
                    s.setUrl(rs.getString("url"));
                    list.add(s);
                }
            }
        }
        return list;
    }

    public void insert(Song s) throws SQLException {
        String sql = "INSERT INTO song (vocaloid, producerid, title, releasedate, album, length, url) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, s.getVocaloid());
            ps.setInt(2, s.getProducerid());
            ps.setString(3, s.getTitle());
            ps.setDate(4, s.getReleasedate());
            ps.setString(5, emptyToNull(s.getAlbum()));
            ps.setTime(6, s.getLength());
            ps.setString(7, emptyToNull(s.getUrl()));
            ps.executeUpdate();
        }
    }

    public void update(Song s) throws SQLException {
        String sql = "UPDATE song SET vocaloid = ?, producerid = ?, title = ?, releasedate = ?, album = ?, length = ?, url = ? WHERE songid = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, s.getVocaloid());
            ps.setInt(2, s.getProducerid());
            ps.setString(3, s.getTitle());
            ps.setDate(4, s.getReleasedate());
            ps.setString(5, emptyToNull(s.getAlbum()));
            ps.setTime(6, s.getLength());
            ps.setString(7, emptyToNull(s.getUrl()));
            ps.setInt(8, s.getSongid());
            ps.executeUpdate();
        }
    }

    public void delete(int songid) throws SQLException {
        String sql = "DELETE FROM song WHERE songid = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, songid);
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new SQLException("Cannot delete: this song is used in a setlist.", e);
        }
    }

    private String emptyToNull(String val) {
        return (val == null || val.trim().isEmpty()) ? null : val.trim();
    }
}
