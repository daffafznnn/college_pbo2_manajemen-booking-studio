package com.studiobooking.dao;

import com.studiobooking.exception.DataAccessException;
import com.studiobooking.model.Studio;
import com.studiobooking.model.User;
import com.studiobooking.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudioDAO {

    public void insert(Studio studio) {
        String sql = "INSERT INTO studio (user_id, nama_studio, deskripsi, tarif_per_jam) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, studio.getUser().getId());
            stmt.setString(2, studio.getNamaStudio());
            stmt.setString(3, studio.getDeskripsi());
            stmt.setDouble(4, studio.getTarifPerJam());
            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) studio.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal menyimpan studio: " + e.getMessage(), e);
        }
    }

    /** Owner-scoped update: only modifies studio when user_id matches. */
    public void update(Studio studio) {
        String sql = "UPDATE studio SET nama_studio = ?, deskripsi = ?, tarif_per_jam = ? " +
                     "WHERE id = ? AND user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, studio.getNamaStudio());
            stmt.setString(2, studio.getDeskripsi());
            stmt.setDouble(3, studio.getTarifPerJam());
            stmt.setInt(4, studio.getId());
            stmt.setInt(5, studio.getUser().getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mengupdate studio: " + e.getMessage(), e);
        }
    }

    /** Owner-scoped delete: only removes studio when user_id matches. */
    public void delete(int id, int userId) {
        String sql = "DELETE FROM studio WHERE id = ? AND user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.setInt(2, userId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Gagal menghapus studio: " + e.getMessage(), e);
        }
    }

    public List<Studio> getByUserId(int userId) {
        String sql = "SELECT * FROM studio WHERE user_id = ? ORDER BY nama_studio";
        List<Studio> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) list.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mengambil studio: " + e.getMessage(), e);
        }
        return list;
    }

    /** Owner-scoped lookup: returns null if studio doesn't belong to userId. */
    public Studio getByIdForUser(int id, int userId) {
        String sql = "SELECT * FROM studio WHERE id = ? AND user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.setInt(2, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return mapResultSet(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mengambil studio: " + e.getMessage(), e);
        }
        return null;
    }

    public int countByUserId(int userId) {
        String sql = "SELECT COUNT(*) FROM studio WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal menghitung studio: " + e.getMessage(), e);
        }
        return 0;
    }

    public boolean existsByNamaForUser(int userId, String nama, Integer excludeId) {
        String sql = excludeId != null
                ? "SELECT COUNT(*) FROM studio WHERE user_id = ? AND LOWER(nama_studio) = LOWER(?) AND id != ?"
                : "SELECT COUNT(*) FROM studio WHERE user_id = ? AND LOWER(nama_studio) = LOWER(?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setString(2, nama);
            if (excludeId != null) stmt.setInt(3, excludeId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mengecek nama studio: " + e.getMessage(), e);
        }
        return false;
    }

    private Studio mapResultSet(ResultSet rs) throws SQLException {
        Studio studio = new Studio();
        studio.setId(rs.getInt("id"));
        studio.setNamaStudio(rs.getString("nama_studio"));
        studio.setDeskripsi(rs.getString("deskripsi"));
        studio.setTarifPerJam(rs.getDouble("tarif_per_jam"));
        // Populate partial User so owner-scoped update/delete can read user_id without extra query.
        User owner = new User();
        owner.setId(rs.getInt("user_id"));
        studio.setUser(owner);
        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) studio.setCreatedAt(created.toLocalDateTime());
        Timestamp updated = rs.getTimestamp("updated_at");
        if (updated != null) studio.setUpdatedAt(updated.toLocalDateTime());
        return studio;
    }
}
