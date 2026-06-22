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

    public void update(Booking booking) {
        String sql = "UPDATE booking SET nama_customer = ?, studio_id = ?, tanggal = ?, jam_mulai = ?, jam_selesai = ?, durasi = ?, total_biaya = ?, status = ? WHERE id = ?";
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
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengupdate booking: " + e.getMessage(), e);
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM booking WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghapus booking: " + e.getMessage(), e);
        }
    }

    public List<Booking> getAll() {
        String sql = "SELECT b.*, s.nama_studio, s.tarif_per_jam, s.deskripsi as studio_deskripsi, s.user_id as studio_user_id " +
                "FROM booking b JOIN studio s ON b.studio_id = s.id ORDER BY b.tanggal DESC, b.jam_mulai DESC";
        List<Booking> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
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

    public List<Booking> getByStudioId(int studioId) {
        String sql = "SELECT b.*, s.nama_studio, s.tarif_per_jam, s.deskripsi as studio_deskripsi, s.user_id as studio_user_id " +
                "FROM booking b JOIN studio s ON b.studio_id = s.id WHERE b.studio_id = ? ORDER BY b.tanggal DESC, b.jam_mulai DESC";
        List<Booking> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studioId);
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

    public List<Booking> getByTanggal(LocalDate tanggal) {
        String sql = "SELECT b.*, s.nama_studio, s.tarif_per_jam, s.deskripsi as studio_deskripsi, s.user_id as studio_user_id " +
                "FROM booking b JOIN studio s ON b.studio_id = s.id WHERE b.tanggal = ? ORDER BY b.jam_mulai";
        List<Booking> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDate(1, Date.valueOf(tanggal));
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

    public List<Booking> getByStudioIdAndTanggal(int studioId, LocalDate tanggal) {
        String sql = "SELECT b.*, s.nama_studio, s.tarif_per_jam, s.deskripsi as studio_deskripsi, s.user_id as studio_user_id " +
                "FROM booking b JOIN studio s ON b.studio_id = s.id WHERE b.studio_id = ? AND b.tanggal = ? ORDER BY b.jam_mulai";
        List<Booking> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studioId);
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

    public int countAll() {
        String sql = "SELECT COUNT(*) FROM booking";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghitung booking: " + e.getMessage(), e);
        }
        return 0;
    }

    public int countByTanggal(LocalDate tanggal) {
        String sql = "SELECT COUNT(*) FROM booking WHERE tanggal = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDate(1, Date.valueOf(tanggal));
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghitung booking: " + e.getMessage(), e);
        }
        return 0;
    }

    public int countByStatus(String status) {
        String sql = "SELECT COUNT(*) FROM booking WHERE status = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghitung booking: " + e.getMessage(), e);
        }
        return 0;
    }

    public double sumPendapatan() {
        String sql = "SELECT COALESCE(SUM(total_biaya), 0) FROM booking WHERE status = 'Selesai'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getDouble(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghitung pendapatan: " + e.getMessage(), e);
        }
        return 0;
    }

    public double sumPendapatanHariIni(LocalDate tanggal) {
        String sql = "SELECT COALESCE(SUM(total_biaya), 0) FROM booking WHERE status = 'Selesai' AND tanggal = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDate(1, Date.valueOf(tanggal));
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getDouble(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghitung pendapatan hari ini: " + e.getMessage(), e);
        }
        return 0;
    }

    public List<Booking> getLatest(int limit) {
        String sql = "SELECT b.*, s.nama_studio, s.tarif_per_jam, s.deskripsi as studio_deskripsi, s.user_id as studio_user_id " +
                "FROM booking b JOIN studio s ON b.studio_id = s.id ORDER BY b.created_at DESC LIMIT ?";
        List<Booking> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, limit);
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

    public boolean hasOverlappingBookingExclude(int studioId, LocalDate tanggal, LocalTime jamMulai, LocalTime jamSelesai, int excludeBookingId) {
        String sql = "SELECT COUNT(*) FROM booking " +
                "WHERE studio_id = ? AND tanggal = ? AND status = 'On Booking' " +
                "AND jam_mulai < ? AND jam_selesai > ? AND id != ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studioId);
            stmt.setDate(2, Date.valueOf(tanggal));
            stmt.setTime(3, Time.valueOf(jamSelesai));
            stmt.setTime(4, Time.valueOf(jamMulai));
            stmt.setInt(5, excludeBookingId);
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
