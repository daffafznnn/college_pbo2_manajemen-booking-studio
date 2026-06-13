package com.studiobooking.dao;

import com.studiobooking.model.Booking;
import com.studiobooking.model.Studio;
import com.studiobooking.model.User;
import com.studiobooking.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class BookingDAO {

    public void insert(Booking booking) {
        String sql = "INSERT INTO booking (user_id, nama_customer, studio_id, tanggal, jam_mulai, jam_selesai, durasi, total_biaya, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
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
                if (rs.next()) {
                    booking.setId(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menyimpan booking: " + e.getMessage(), e);
        }
    }

    public List<Booking> getByUserId(int userId) {
        String sql = "SELECT b.*, s.nama_studio, s.tarif_per_jam, s.deskripsi as studio_deskripsi, s.user_id as studio_user_id " +
                "FROM booking b JOIN studio s ON b.studio_id = s.id WHERE b.user_id = ? ORDER BY b.tanggal DESC, b.jam_mulai DESC";
        List<Booking> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSet(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil booking: " + e.getMessage(), e);
        }
        return list;
    }

    public List<Booking> getByUserIdAndStudioId(int userId, int studioId) {
        String sql = "SELECT b.*, s.nama_studio, s.tarif_per_jam, s.deskripsi as studio_deskripsi, s.user_id as studio_user_id " +
                "FROM booking b JOIN studio s ON b.studio_id = s.id WHERE b.user_id = ? AND b.studio_id = ? ORDER BY b.tanggal DESC, b.jam_mulai DESC";
        List<Booking> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, studioId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSet(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil booking: " + e.getMessage(), e);
        }
        return list;
    }

    public List<Booking> getByUserIdAndTanggal(int userId, LocalDate tanggal) {
        String sql = "SELECT b.*, s.nama_studio, s.tarif_per_jam, s.deskripsi as studio_deskripsi, s.user_id as studio_user_id " +
                "FROM booking b JOIN studio s ON b.studio_id = s.id WHERE b.user_id = ? AND b.tanggal = ? ORDER BY b.jam_mulai";
        List<Booking> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setDate(2, Date.valueOf(tanggal));
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSet(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil booking: " + e.getMessage(), e);
        }
        return list;
    }

    public List<Booking> getByUserIdStudioIdAndTanggal(int userId, int studioId, LocalDate tanggal) {
        String sql = "SELECT b.*, s.nama_studio, s.tarif_per_jam, s.deskripsi as studio_deskripsi, s.user_id as studio_user_id " +
                "FROM booking b JOIN studio s ON b.studio_id = s.id WHERE b.user_id = ? AND b.studio_id = ? AND b.tanggal = ? ORDER BY b.jam_mulai";
        List<Booking> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, studioId);
            stmt.setDate(3, Date.valueOf(tanggal));
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSet(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil booking: " + e.getMessage(), e);
        }
        return list;
    }

    public void updateStatus(int id, String status) {
        String sql = "UPDATE booking SET status = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setInt(2, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengupdate status: " + e.getMessage(), e);
        }
    }

    public int countByUserId(int userId) {
        String sql = "SELECT COUNT(*) FROM booking WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghitung booking: " + e.getMessage(), e);
        }
        return 0;
    }

    public int countByUserIdAndTanggal(int userId, LocalDate tanggal) {
        String sql = "SELECT COUNT(*) FROM booking WHERE user_id = ? AND tanggal = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setDate(2, Date.valueOf(tanggal));
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghitung booking: " + e.getMessage(), e);
        }
        return 0;
    }

    public int countByUserIdAndStatus(int userId, String status) {
        String sql = "SELECT COUNT(*) FROM booking WHERE user_id = ? AND status = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setString(2, status);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghitung booking: " + e.getMessage(), e);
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
            throw new RuntimeException("Gagal menghitung pendapatan: " + e.getMessage(), e);
        }
        return 0;
    }

    public List<Booking> getLatestByUserId(int userId, int limit) {
        String sql = "SELECT b.*, s.nama_studio, s.tarif_per_jam, s.deskripsi as studio_deskripsi, s.user_id as studio_user_id " +
                "FROM booking b JOIN studio s ON b.studio_id = s.id WHERE b.user_id = ? ORDER BY b.created_at DESC LIMIT ?";
        List<Booking> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, limit);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSet(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil booking: " + e.getMessage(), e);
        }
        return list;
    }

    public boolean hasActiveBooking(int studioId) {
        String sql = "SELECT COUNT(*) FROM booking WHERE studio_id = ? AND status = 'On Booking'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studioId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengecek booking aktif: " + e.getMessage(), e);
        }
        return false;
    }

    /**
     * Cek apakah ada booking lain yang overlap dengan slot waktu yang diminta.
     * Overlap terjadi jika: jamMulai < existing.jamSelesai AND jamSelesai > existing.jamMulai
     * Hanya booking berstatus 'On Booking' yang dianggap aktif/mengblokir slot.
     *
     * @param studioId   ID studio yang ingin dibooking
     * @param tanggal    Tanggal booking
     * @param jamMulai   Jam mulai booking baru
     * @param jamSelesai Jam selesai booking baru
     * @return true jika ada overlap, false jika slot aman
     */
    public boolean hasOverlappingBooking(int studioId, LocalDate tanggal, LocalTime jamMulai, LocalTime jamSelesai) {
        String sql = "SELECT COUNT(*) FROM booking " +
                "WHERE studio_id = ? AND tanggal = ? AND status = 'On Booking' " +
                "AND jam_mulai < ? AND jam_selesai > ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studioId);
            stmt.setDate(2, Date.valueOf(tanggal));
            stmt.setTime(3, Time.valueOf(jamSelesai));
            stmt.setTime(4, Time.valueOf(jamMulai));
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengecek overlap jadwal: " + e.getMessage(), e);
        }
        return false;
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
