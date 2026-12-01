package com.vocalbank.dao;

import com.vocalbank.db.DatabaseConnection;
import com.vocalbank.model.AppUser;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AuthDAO {
    public AppUser authenticate(String useridOrUsername, String password) throws SQLException {
        String sql = "SELECT userid, username, password FROM app_user " +
                     "WHERE (userid = ? OR LOWER(username) = LOWER(?)) AND password = ? LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, useridOrUsername.trim());
            ps.setString(2, useridOrUsername.trim());
            ps.setString(3, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new AppUser(
                            rs.getString("userid"),
                            rs.getString("username"),
                            rs.getString("password")
                    );
                }
            }
        }
        return null;
    }
}
