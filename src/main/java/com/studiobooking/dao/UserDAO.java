package com.studiobooking.dao;

import com.studiobooking.auth.GoogleProfile;
import com.studiobooking.exception.DataAccessException;
import com.studiobooking.model.User;
import com.studiobooking.util.DatabaseConnection;

import java.sql.*;

public class UserDAO {

    /**
     * INSERT OR UPDATE by google_id.
     * On duplicate google_id: refreshes email, full_name, picture_url from the latest profile.
     * Returns the persisted User with its DB-assigned id.
     */
    public User upsertByGoogleId(GoogleProfile profile) {
        String sql =
            "INSERT INTO user (google_id, email, full_name, picture_url) VALUES (?, ?, ?, ?) " +
            "ON DUPLICATE KEY UPDATE " +
            "  email = VALUES(email), " +
            "  full_name = VALUES(full_name), " +
            "  picture_url = VALUES(picture_url)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, profile.sub());
            stmt.setString(2, profile.email());
            stmt.setString(3, profile.name());
            stmt.setString(4, profile.picture());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Gagal menyimpan user Google: " + e.getMessage(), e);
        }

        return getByGoogleId(profile.sub());
    }

    public User getById(int id) {
        String sql = "SELECT * FROM user WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return mapResultSet(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mengambil user id=" + id, e);
        }
        return null;
    }

    private User getByGoogleId(String googleId) {
        String sql = "SELECT * FROM user WHERE google_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, googleId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return mapResultSet(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mengambil user: " + e.getMessage(), e);
        }
        return null;
    }

    private User mapResultSet(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setGoogleId(rs.getString("google_id"));
        user.setEmail(rs.getString("email"));
        user.setFullName(rs.getString("full_name"));
        user.setPictureUrl(rs.getString("picture_url"));
        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) user.setCreatedAt(created.toLocalDateTime());
        Timestamp updated = rs.getTimestamp("updated_at");
        if (updated != null) user.setUpdatedAt(updated.toLocalDateTime());
        return user;
    }
}
