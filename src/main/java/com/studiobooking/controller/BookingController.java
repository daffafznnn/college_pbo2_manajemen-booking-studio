package com.studiobooking.controller;

import com.studiobooking.Main;
import com.studiobooking.dao.BookingDAO;
import com.studiobooking.dao.StudioDAO;
import com.studiobooking.model.Booking;
import com.studiobooking.model.Studio;
import com.studiobooking.util.DialogHelper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class BookingController {
    @FXML private TextField txtCustomer;
    @FXML private ComboBox<Studio> cmbStudio;
    @FXML private Label lblTarif;
    @FXML private DatePicker dpTanggal;
    @FXML private ComboBox<String> cmbJamMulai;
    @FXML private ComboBox<Integer> cmbDurasi;
    @FXML private TextField txtJamSelesai;
    @FXML private TextField txtTotalBiaya;

    @FXML private Label lblCustomerError;
    @FXML private Label lblStudioError;
    @FXML private Label lblTanggalError;
    @FXML private Label lblJamMulaiError;
    @FXML private Label lblDurasiError;

    // Jam operasional studio: 08:00 - 24:00
    private static final int JAM_BUKA = 8;
    private static final int JAM_TUTUP = 24;

    private final StudioDAO studioDAO = new StudioDAO();
    private final BookingDAO bookingDAO = new BookingDAO();
    private final DecimalFormat rupiahFormat = new DecimalFormat("Rp #,###");
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

    @FXML
    public void initialize() {
        loadStudioOptions();
        loadJamOptions();
        loadDurasiOptions();

        dpTanggal.setValue(LocalDate.now());

        cmbStudio.setOnAction(e -> updateTarif());
        cmbJamMulai.setOnAction(e -> calculate());
        cmbDurasi.setOnAction(e -> calculate());
    }

    private void loadStudioOptions() {
        List<Studio> studios = studioDAO.getByUserId(Main.getCurrentUser().getId());
        cmbStudio.setItems(FXCollections.observableArrayList(studios));
    }

    private void loadJamOptions() {
        // Jam mulai: 08:00 - 23:00 (jam selesai max 24:00 dengan durasi minimal 1 jam)
        for (int jam = JAM_BUKA; jam <= JAM_TUTUP - 1; jam++) {
            cmbJamMulai.getItems().add(String.format("%02d:00", jam));
        }
    }

    private void loadDurasiOptions() {
        for (int i = 1; i <= 12; i++) {
            cmbDurasi.getItems().add(i);
        }
    }

    private void updateTarif() {
        Studio selected = cmbStudio.getValue();
        if (selected != null) {
            lblTarif.setText("Tarif: " + rupiahFormat.format(selected.getTarifPerJam()) + " / jam");
        } else {
            lblTarif.setText("Tarif: -");
        }
        calculate();
    }

    private void calculate() {
        Studio studio = cmbStudio.getValue();
        String jamMulaiStr = cmbJamMulai.getValue();
        Integer durasi = cmbDurasi.getValue();

        if (studio != null && jamMulaiStr != null && durasi != null) {
            LocalTime jamMulai = LocalTime.parse(jamMulaiStr, timeFormatter);
            LocalTime jamSelesai = jamMulai.plusHours(durasi);
            double totalBiaya = studio.getTarifPerJam() * durasi;

            txtJamSelesai.setText(jamSelesai.format(timeFormatter));
            txtTotalBiaya.setText(rupiahFormat.format(totalBiaya));
        } else {
            txtJamSelesai.setText("");
            txtTotalBiaya.setText("");
        }
    }

    @FXML
    private void handleSimpan() {
        clearErrors();
        boolean valid = true;

        String customer = txtCustomer.getText().trim();
        Studio studio = cmbStudio.getValue();
        LocalDate tanggal = dpTanggal.getValue();
        String jamMulaiStr = cmbJamMulai.getValue();
        Integer durasi = cmbDurasi.getValue();

        // Validasi nama customer
        if (customer.isEmpty()) {
            showError(txtCustomer, lblCustomerError, "Nama customer wajib diisi");
            valid = false;
        } else if (customer.length() < 3) {
            showError(txtCustomer, lblCustomerError, "Nama customer minimal 3 karakter");
            valid = false;
        } else if (customer.length() > 100) {
            showError(txtCustomer, lblCustomerError, "Nama customer maksimal 100 karakter");
            valid = false;
        } else if (!customer.matches("[a-zA-Z\\s]+")) {
            showError(txtCustomer, lblCustomerError, "Nama hanya boleh berisi huruf dan spasi");
            valid = false;
        }

        // Validasi studio
        if (studio == null) {
            showError(cmbStudio, lblStudioError, "Pilih studio terlebih dahulu");
            valid = false;
        }

        // Validasi tanggal
        if (tanggal == null) {
            showError(dpTanggal, lblTanggalError, "Tanggal booking wajib diisi");
            valid = false;
        } else if (tanggal.isBefore(LocalDate.now())) {
            showError(dpTanggal, lblTanggalError, "Tanggal booking tidak boleh sebelum hari ini");
            valid = false;
        }

        // Validasi jam mulai
        if (jamMulaiStr == null) {
            showError(cmbJamMulai, lblJamMulaiError, "Jam mulai wajib dipilih");
            valid = false;
        }

        // Validasi durasi
        if (durasi == null) {
            showError(cmbDurasi, lblDurasiError, "Durasi wajib dipilih");
            valid = false;
        }

        if (!valid) return;

        LocalTime jamMulai = LocalTime.parse(jamMulaiStr, timeFormatter);
        LocalTime jamSelesai = jamMulai.plusHours(durasi);

        // B2: Validasi jam selesai tidak boleh melewati jam operasional (24:00)
        // LocalTime.MIDNIGHT (00:00) = tepat 24:00 → diizinkan
        // Jika jamSelesai < jamMulai → berarti melewati tengah malam → tolak
        boolean melewatiTengahMalam = jamSelesai.isBefore(jamMulai);
        if (melewatiTengahMalam) {
            showError(cmbDurasi, lblDurasiError,
                    "Durasi terlalu panjang. Jam selesai melewati tengah malam (max jam " + JAM_TUTUP + ":00).");
            return;
        }

        // B3: Jika tanggal = hari ini, jam mulai tidak boleh <= jam sekarang
        if (tanggal.equals(LocalDate.now())) {
            LocalTime sekarang = LocalTime.now();
            if (!jamMulai.isAfter(sekarang)) {
                showError(cmbJamMulai, lblJamMulaiError, "Jam mulai sudah lewat. Pilih jam yang belum berlalu.");
                return;
            }
        }

        // B1: Cek overlap jadwal booking
        if (bookingDAO.hasOverlappingBooking(studio.getId(), tanggal, jamMulai, jamSelesai, Main.getCurrentUser().getId())) {
            showError(cmbJamMulai, lblJamMulaiError, "Studio sudah dibooking pada waktu tersebut. Pilih jam lain.");
            return;
        }

        double totalBiaya = studio.getTarifPerJam() * durasi;

        String jamSelesaiStr = jamSelesai.equals(LocalTime.MIDNIGHT) ? "24:00" : jamSelesai.format(timeFormatter);
        String konfirmasiMsg = String.format(
            "Customer : %s\nStudio   : %s\nTanggal  : %s\nWaktu    : %s - %s (%d jam)\nTotal    : %s",
            customer, studio.getNamaStudio(), tanggal,
            jamMulaiStr, jamSelesaiStr, durasi,
            rupiahFormat.format(totalBiaya)
        );

        boolean confirmed = DialogHelper.showConfirm("Konfirmasi Booking", konfirmasiMsg);
        if (confirmed) {
            Booking booking = new Booking();
            booking.setUser(Main.getCurrentUser());
            booking.setNamaCustomer(customer);
            booking.setStudio(studio);
            booking.setTanggal(tanggal);
            booking.setJamMulai(jamMulai);
            booking.setJamSelesai(jamSelesai);
            booking.setDurasi(durasi);
            booking.setTotalBiaya(totalBiaya);
            booking.setStatus("On Booking");

            bookingDAO.insert(booking);
            handleBatal();
            DialogHelper.showSuccess("Booking Berhasil", "Booking telah berhasil disimpan!");
        }
    }

    @FXML
    private void handleBatal() {
        txtCustomer.clear();
        cmbStudio.setValue(null);
        dpTanggal.setValue(LocalDate.now());
        cmbJamMulai.setValue(null);
        cmbDurasi.setValue(null);
        txtJamSelesai.clear();
        txtTotalBiaya.clear();
        lblTarif.setText("Tarif: -");
        clearErrors();
    }

    private void showError(Control field, Label label, String message) {
        if (field != null) {
            field.setStyle("-fx-border-color: #EF4444;");
        }
        label.setText(message);
        label.setVisible(true);
        label.setManaged(true);
    }

    private void clearErrors() {
        Label[] errors = {lblCustomerError, lblStudioError, lblTanggalError, lblJamMulaiError, lblDurasiError};
        for (Label lbl : errors) {
            lbl.setVisible(false);
            lbl.setManaged(false);
        }
        Control[] fields = {txtCustomer, cmbStudio, dpTanggal, cmbJamMulai, cmbDurasi};
        for (Control field : fields) {
            field.setStyle("");
        }
    }
}
