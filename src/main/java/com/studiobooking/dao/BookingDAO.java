package com.studiobooking.dao;

import com.studiobooking.exception.DataAccessException;
import com.studiobooking.model.Booking;
import com.studiobooking.model.Studio;
import com.studiobooking.model.User;
import com.studiobooking.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class BookingDAO {

    public void insert(Booking booking) {
        String sql = "INSERT INTO booking " +
                     "(user_id, nama_customer, studio_id, tanggal, jam_mulai, jam_selesai, durasi, total_biaya, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, booking.getUser().getId());
            stmt.setString(2, booking.getNamaCustomer());
            stmt.setInt(3, booking.getStudio().getId());
            stmt.setDate(4, Date.valueOf(booking.getTanggal()));
            stmt.setTime(5, Time.valueOf(booking.getJamMulai()));
            stmt.setTime(6, Time.valueOf(booking.getJamSelesai()));
            stmt.setInt(7, booking.getDurasi());
            stmt.setDouble(8, booking.getTotalBiaya());
            stmt.setString(9, booking.getStatus());
            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) booking.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal menyimpan booking: " + e.getMessage(), e);
        }
    }

    /** Owner-scoped update: replaces all mutable fields, user_id must match. */
    public void update(Booking booking) {
        String sql = "UPDATE booking SET nama_customer=?, studio_id=?, tanggal=?, jam_mulai=?, " +
                     "jam_selesai=?, durasi=?, total_biaya=?, status=? WHERE id=? AND user_id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, booking.getNamaCustomer());
            stmt.setInt(2, booking.getStudio().getId());
            stmt.setDate(3, Date.valueOf(booking.getTanggal()));
            stmt.setTime(4, Time.valueOf(booking.getJamMulai()));
            stmt.setTime(5, Time.valueOf(booking.getJamSelesai()));
            stmt.setInt(6, booking.getDurasi());
            stmt.setDouble(7, booking.getTotalBiaya());
            stmt.setString(8, booking.getStatus());
            stmt.setInt(9, booking.getId());
            stmt.setInt(10, booking.getUser().getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mengupdate booking: " + e.getMessage(), e);
        }
    }

    /** Owner-scoped delete: only removes booking when user_id matches. */
    public void delete(int id, int userId) {
        String sql = "DELETE FROM booking WHERE id = ? AND user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.setInt(2, userId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Gagal menghapus booking: " + e.getMessage(), e);
        }
    }

    /** Owner-scoped status update: only modifies booking when user_id matches. */
    public void updateStatus(int id, String status, int userId) {
        String sql = "UPDATE booking SET status = ? WHERE id = ? AND user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setInt(2, id);
            stmt.setInt(3, userId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mengupdate status: " + e.getMessage(), e);
        }
    }

    public List<Booking> getByUserId(int userId) {
        String sql = "SELECT b.*, s.nama_studio, s.tarif_per_jam, s.deskripsi as studio_deskripsi, s.user_id as studio_user_id " +
                "FROM booking b JOIN studio s ON b.studio_id = s.id " +
                "WHERE b.user_id = ? ORDER BY b.tanggal DESC, b.jam_mulai DESC";
        return queryList(sql, stmt -> stmt.setInt(1, userId));
    }

    public List<Booking> getByUserIdAndStudioId(int userId, int studioId) {
        String sql = "SELECT b.*, s.nama_studio, s.tarif_per_jam, s.deskripsi as studio_deskripsi, s.user_id as studio_user_id " +
                "FROM booking b JOIN studio s ON b.studio_id = s.id " +
                "WHERE b.user_id = ? AND b.studio_id = ? ORDER BY b.tanggal DESC, b.jam_mulai DESC";
        return queryList(sql, stmt -> { stmt.setInt(1, userId); stmt.setInt(2, studioId); });
    }

    public List<Booking> getByUserIdAndTanggal(int userId, LocalDate tanggal) {
        String sql = "SELECT b.*, s.nama_studio, s.tarif_per_jam, s.deskripsi as studio_deskripsi, s.user_id as studio_user_id " +
                "FROM booking b JOIN studio s ON b.studio_id = s.id " +
                "WHERE b.user_id = ? AND b.tanggal = ? ORDER BY b.jam_mulai";
        return queryList(sql, stmt -> { stmt.setInt(1, userId); stmt.setDate(2, Date.valueOf(tanggal)); });
    }

    public List<Booking> getByUserIdStudioIdAndTanggal(int userId, int studioId, LocalDate tanggal) {
        String sql = "SELECT b.*, s.nama_studio, s.tarif_per_jam, s.deskripsi as studio_deskripsi, s.user_id as studio_user_id " +
                "FROM booking b JOIN studio s ON b.studio_id = s.id " +
                "WHERE b.user_id = ? AND b.studio_id = ? AND b.tanggal = ? ORDER BY b.jam_mulai";
        return queryList(sql, stmt -> {
            stmt.setInt(1, userId); stmt.setInt(2, studioId); stmt.setDate(3, Date.valueOf(tanggal));
        });
    }

    public int countByUserId(int userId) {
        return queryCount("SELECT COUNT(*) FROM booking WHERE user_id = ?",
                stmt -> stmt.setInt(1, userId));
    }

    public int countByUserIdAndTanggal(int userId, LocalDate tanggal) {
        return queryCount("SELECT COUNT(*) FROM booking WHERE user_id = ? AND tanggal = ?",
                stmt -> { stmt.setInt(1, userId); stmt.setDate(2, Date.valueOf(tanggal)); });
    }

    public int countByUserIdAndStatus(int userId, String status) {
        return queryCount("SELECT COUNT(*) FROM booking WHERE user_id = ? AND status = ?",
                stmt -> { stmt.setInt(1, userId); stmt.setString(2, status); });
    }

    public double sumPendapatanByUserIdAndTanggal(int userId, LocalDate tanggal) {
        String sql = "SELECT COALESCE(SUM(total_biaya), 0) FROM booking WHERE user_id = ? AND tanggal = ? AND status = 'Selesai'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setDate(2, Date.valueOf(tanggal));
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getDouble(1);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal menghitung pendapatan hari ini: " + e.getMessage(), e);
        }
        return 0;
    }

    public double sumPendapatanByUserId(int userId) {
        String sql = "SELECT COALESCE(SUM(total_biaya), 0) FROM booking WHERE user_id = ? AND status = 'Selesai'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getDouble(1);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal menghitung pendapatan: " + e.getMessage(), e);
        }
        return 0;
    }

    public List<Booking> getLatestByUserId(int userId, int limit) {
        String sql = "SELECT b.*, s.nama_studio, s.tarif_per_jam, s.deskripsi as studio_deskripsi, s.user_id as studio_user_id " +
                "FROM booking b JOIN studio s ON b.studio_id = s.id " +
                "WHERE b.user_id = ? ORDER BY b.created_at DESC LIMIT ?";
        return queryList(sql, stmt -> { stmt.setInt(1, userId); stmt.setInt(2, limit); });
    }

    /**
     * Checks for active bookings on a studio, scoped to the owning user.
     * Using userId prevents checking studios that don't belong to the caller.
     */
    public boolean hasActiveBooking(int studioId, int userId) {
        String sql = "SELECT COUNT(*) FROM booking " +
                     "WHERE studio_id = ? AND user_id = ? AND status = 'On Booking'";
        return queryCount(sql, stmt -> { stmt.setInt(1, studioId); stmt.setInt(2, userId); }) > 0;
    }

    /**
     * Overlap check scoped to userId so bookings from other tenants don't interfere.
     *
     * Overlap condition: new.jamMulai < existing.jamSelesai AND new.jamSelesai > existing.jamMulai
     * Only 'On Booking' status is considered an active blocker.
     */
    public boolean hasOverlappingBooking(int studioId, LocalDate tanggal,
                                          LocalTime jamMulai, LocalTime jamSelesai, int userId) {
        String sql = "SELECT COUNT(*) FROM booking " +
                     "WHERE studio_id = ? AND tanggal = ? AND status = 'On Booking' " +
                     "AND user_id = ? AND jam_mulai < ? AND jam_selesai > ?";
        return queryCount(sql, stmt -> {
            stmt.setInt(1, studioId);
            stmt.setDate(2, Date.valueOf(tanggal));
            stmt.setInt(3, userId);
            stmt.setTime(4, Time.valueOf(jamSelesai));
            stmt.setTime(5, Time.valueOf(jamMulai));
        }) > 0;
    }

    /** Same as hasOverlappingBooking but excludes a specific booking id (for edit). */
    public boolean hasOverlappingBookingExclude(int studioId, LocalDate tanggal,
                                                 LocalTime jamMulai, LocalTime jamSelesai,
                                                 int userId, int excludeBookingId) {
        String sql = "SELECT COUNT(*) FROM booking " +
                     "WHERE studio_id = ? AND tanggal = ? AND status = 'On Booking' " +
                     "AND user_id = ? AND jam_mulai < ? AND jam_selesai > ? AND id != ?";
        return queryCount(sql, stmt -> {
            stmt.setInt(1, studioId);
            stmt.setDate(2, Date.valueOf(tanggal));
            stmt.setInt(3, userId);
            stmt.setTime(4, Time.valueOf(jamSelesai));
            stmt.setTime(5, Time.valueOf(jamMulai));
            stmt.setInt(6, excludeBookingId);
        }) > 0;
    }

    // -------------------------------------------------------------------------

    @FunctionalInterface
    private interface ParamSetter {
        void set(PreparedStatement stmt) throws SQLException;
    }

    private List<Booking> queryList(String sql, ParamSetter setter) {
        List<Booking> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            setter.set(stmt);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) list.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mengambil booking: " + e.getMessage(), e);
        }
        return list;
    }

    private int queryCount(String sql, ParamSetter setter) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            setter.set(stmt);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal menghitung data: " + e.getMessage(), e);
        }
        return 0;
    }

    private Booking mapResultSet(ResultSet rs) throws SQLException {
        Booking booking = new Booking();
        booking.setId(rs.getInt("id"));

        User user = new User();
        user.setId(rs.getInt("user_id"));
        booking.setUser(user);

        booking.setNamaCustomer(rs.getString("nama_customer"));

        Studio studio = new Studio();
        studio.setId(rs.getInt("studio_id"));
        studio.setNamaStudio(rs.getString("nama_studio"));
        studio.setTarifPerJam(rs.getDouble("tarif_per_jam"));
        studio.setDeskripsi(rs.getString("studio_deskripsi"));
        booking.setStudio(studio);

        Date tanggal = rs.getDate("tanggal");
        if (tanggal != null) booking.setTanggal(tanggal.toLocalDate());
        Time jamMulai = rs.getTime("jam_mulai");
        if (jamMulai != null) booking.setJamMulai(jamMulai.toLocalTime());
        Time jamSelesai = rs.getTime("jam_selesai");
        if (jamSelesai != null) booking.setJamSelesai(jamSelesai.toLocalTime());

        booking.setDurasi(rs.getInt("durasi"));
        booking.setTotalBiaya(rs.getDouble("total_biaya"));
        booking.setStatus(rs.getString("status"));

        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) booking.setCreatedAt(created.toLocalDateTime());
        Timestamp updated = rs.getTimestamp("updated_at");
        if (updated != null) booking.setUpdatedAt(updated.toLocalDateTime());

        return booking;
    }
}
