package com.studiobooking.controller;

import com.studiobooking.Main;
import com.studiobooking.dao.BookingDAO;
import com.studiobooking.dao.StudioDAO;
import com.studiobooking.model.Booking;
import com.studiobooking.model.Studio;
import com.studiobooking.util.DialogHelper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class BookingController {
    @FXML private TextField txtSearch;
    @FXML private ComboBox<String> cmbFilterStudio;
    @FXML private DatePicker dpFilterTanggal;
    @FXML private ComboBox<String> cmbFilterStatus;
    @FXML private TableView<Booking> tblBooking;

    @FXML private TableColumn<Booking, String> colCustomer;
    @FXML private TableColumn<Booking, String> colStudio;
    @FXML private TableColumn<Booking, String> colTanggal;
    @FXML private TableColumn<Booking, String> colJamMulai;
    @FXML private TableColumn<Booking, String> colJamSelesai;
    @FXML private TableColumn<Booking, String> colDurasi;
    @FXML private TableColumn<Booking, String> colTotalBiaya;
    @FXML private TableColumn<Booking, Booking> colStatus;
    @FXML private TableColumn<Booking, Void> colAksi;

    private static final int JAM_BUKA = 8;
    private static final int JAM_TUTUP = 24;

    private final StudioDAO studioDAO = new StudioDAO();
    private final BookingDAO bookingDAO = new BookingDAO();
    private final DecimalFormat rupiahFormat = new DecimalFormat("Rp #,###");
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

    private ObservableList<Booking> bookingList;
    private FilteredList<Booking> filteredList;

    @FXML
    public void initialize() {
        tblBooking.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        loadFilterOptions();
        loadData();
        setupTable();

        txtSearch.textProperty().addListener((obs, oldVal, newVal) -> handleFilter());
        cmbFilterStudio.setOnAction(e -> handleFilter());
        dpFilterTanggal.setOnAction(e -> handleFilter());
        cmbFilterStatus.setOnAction(e -> handleFilter());
    }

    private void loadFilterOptions() {
        // Load studio filter options
        cmbFilterStudio.getItems().add("Semua Studio");
        List<Studio> studios = studioDAO.getByUserId(Main.getCurrentUser().getId());
        for (Studio s : studios) {
            cmbFilterStudio.getItems().add(s.getNamaStudio());
        }
        cmbFilterStudio.setValue("Semua Studio");

        // Load status filter options
        cmbFilterStatus.getItems().addAll("Semua Status", "On Booking", "Selesai", "Dibatalkan");
        cmbFilterStatus.setValue("Semua Status");
    }

    private void loadData() {
        List<Booking> list = bookingDAO.getByUserId(Main.getCurrentUser().getId());
        bookingList = FXCollections.observableArrayList(list);
        filteredList = new FilteredList<>(bookingList, p -> true);
        tblBooking.setItems(filteredList);
    }

    private void setupTable() {
        colCustomer.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getNamaCustomer()));

        colStudio.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getStudio().getNamaStudio()));

        colTanggal.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getTanggal() != null ?
                        cellData.getValue().getTanggal().format(dateFormatter) : ""));

        colJamMulai.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getJamMulai() != null ?
                        cellData.getValue().getJamMulai().format(timeFormatter) : ""));

        colJamSelesai.setCellValueFactory(cellData -> {
            LocalTime jamSelesai = cellData.getValue().getJamSelesai();
            String selesaiStr = jamSelesai.equals(LocalTime.MIDNIGHT) ? "24:00" : jamSelesai.format(timeFormatter);
            return new SimpleStringProperty(selesaiStr);
        });

        colDurasi.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getDurasi() + " jam"));

        colTotalBiaya.setCellValueFactory(cellData ->
                new SimpleStringProperty(rupiahFormat.format(cellData.getValue().getTotalBiaya())));

        colStatus.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleObjectProperty<>(cellData.getValue()));

        colStatus.setCellFactory(column -> new TableCell<>() {
            private final ComboBox<String> cmbStatus = new ComboBox<>();
            {
                cmbStatus.getItems().addAll("On Booking", "Selesai", "Dibatalkan");
                cmbStatus.setMaxWidth(Double.MAX_VALUE);

                cmbStatus.setOnAction(event -> {
                    Booking booking = getItem();
                    if (booking != null) {
                        String newStatus = cmbStatus.getValue();
                        handleUpdateStatusInline(booking, newStatus);
                    }
                });
            }

            @Override
            protected void updateItem(Booking item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    cmbStatus.setValue(item.getStatus());
                    // Disabled jika status saat ini Selesai atau Dibatalkan
                    boolean isFinishedOrCancelled = "Selesai".equals(item.getStatus()) || "Dibatalkan".equals(item.getStatus());
                    cmbStatus.setDisable(isFinishedOrCancelled);

                    if (isFinishedOrCancelled) {
                        // Apply specific look for disabled status indicator
                        cmbStatus.setStyle("-fx-opacity: 0.85;");
                    } else {
                        cmbStatus.setStyle("");
                    }
                    setGraphic(cmbStatus);
                }
            }
        });

        colAksi.setCellFactory(column -> new TableCell<>() {
            private final Button btnEdit = new Button("Edit");
            private final Button btnHapus = new Button("Hapus");
            private final HBox pane = new HBox(8);

            {
                btnEdit.getStyleClass().addAll("btn-secondary", "btn-small");
                btnHapus.getStyleClass().addAll("btn-danger", "btn-small");
                pane.setAlignment(Pos.CENTER);
                pane.getChildren().addAll(btnEdit, btnHapus);

                btnEdit.setOnAction(event -> {
                    Booking booking = getTableView().getItems().get(getIndex());
                    handleEdit(booking);
                });

                btnHapus.setOnAction(event -> {
                    Booking booking = getTableView().getItems().get(getIndex());
                    handleHapus(booking);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(pane);
                }
            }
        });
    }

    private void handleFilter() {
        String keyword = txtSearch.getText().toLowerCase().trim();
        String filterStudio = cmbFilterStudio.getValue();
        LocalDate filterTanggal = dpFilterTanggal.getValue();
        String filterStatus = cmbFilterStatus.getValue();

        filteredList.setPredicate(booking -> {
            // Filter Search (Customer Name)
            if (!keyword.isEmpty() && !booking.getNamaCustomer().toLowerCase().contains(keyword)) {
                return false;
            }

            // Filter Studio
            if (filterStudio != null && !"Semua Studio".equals(filterStudio)) {
                if (!booking.getStudio().getNamaStudio().equals(filterStudio)) {
                    return false;
                }
            }

            // Filter Tanggal
            if (filterTanggal != null) {
                if (!booking.getTanggal().equals(filterTanggal)) {
                    return false;
                }
            }

            // Filter Status
            if (filterStatus != null && !"Semua Status".equals(filterStatus)) {
                if (!booking.getStatus().equals(filterStatus)) {
                    return false;
                }
            }

            return true;
        });

        // Trigger refresh table display for numbering index column (colNo)
        tblBooking.refresh();
    }

    private void handleUpdateStatusInline(Booking booking, String newStatus) {
        if (newStatus == null || newStatus.equals(booking.getStatus())) {
            return;
        }

        boolean confirmed = DialogHelper.showConfirm(
                "Konfirmasi Ubah Status",
                "Apakah Anda yakin ingin mengubah status booking \"" +
                        booking.getNamaCustomer() + "\" menjadi \"" + newStatus + "\"?"
        );

        if (confirmed) {
            bookingDAO.updateStatus(booking.getId(), newStatus, Main.getCurrentUser().getId());
            loadData();
            DialogHelper.showSuccess("Berhasil", "Status booking berhasil diubah menjadi " + newStatus + ".");
        } else {
            // Restore visual selection in TableView
            loadData();
        }
    }

    @FXML
    private void handleTambah() {
        Dialog<Booking> dialog = createBookingDialog("Tambah Booking Baru", null);
        DialogHelper.applyStyle(dialog.getDialogPane());
        DialogHelper.showWithBackdrop(dialog);
        Object result = dialog.getResult();
        if (result instanceof Booking booking) {
            bookingDAO.insert(booking);
            loadData();
            DialogHelper.showSuccess("Booking Berhasil", "Booking atas nama \"" + booking.getNamaCustomer() + "\" berhasil disimpan.");
        }
    }

    private void handleEdit(Booking booking) {
        Dialog<Booking> dialog = createBookingDialog("Edit Booking", booking);
        DialogHelper.applyStyle(dialog.getDialogPane());
        DialogHelper.showWithBackdrop(dialog);
        Object result = dialog.getResult();
        if (result instanceof Booking updated) {
            updated.setId(booking.getId());
            updated.setUser(booking.getUser());
            bookingDAO.update(updated);
            loadData();
            DialogHelper.showSuccess("Booking Diperbarui", "Data booking berhasil diperbarui.");
        }
    }

    private void handleHapus(Booking booking) {
        String warningMsg = "On Booking".equals(booking.getStatus())
                ? "Booking ini masih aktif. Apakah Anda yakin ingin menghapusnya?\n\nTindakan ini tidak dapat dibatalkan."
                : "Apakah Anda yakin ingin menghapus booking atas nama \"" + booking.getNamaCustomer() + "\"?\n\nTindakan ini tidak dapat dibatalkan.";

        boolean confirmed = DialogHelper.showConfirmDanger("Konfirmasi Hapus", warningMsg, true);
        if (confirmed) {
            bookingDAO.delete(booking.getId(), Main.getCurrentUser().getId());
            loadData();
            DialogHelper.showSuccess("Booking Dihapus", "Booking berhasil dihapus.");
        }
    }

    private Dialog<Booking> createBookingDialog(String title, Booking existing) {
        Dialog<Booking> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText(null);

        // Hide cancel/close button visually
        ButtonType closeType = new ButtonType("Close", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().add(closeType);
        dialog.getDialogPane().lookupButton(closeType).setVisible(false);
        dialog.getDialogPane().lookupButton(closeType).setManaged(false);

        // Fields
        TextField txtCustomer = new TextField();
        txtCustomer.setPromptText("Masukkan nama pelanggan");

        ComboBox<Studio> cmbStudio = new ComboBox<>();
        cmbStudio.setPromptText("Pilih studio");
        cmbStudio.setMaxWidth(Double.MAX_VALUE);
        List<Studio> studios = studioDAO.getByUserId(Main.getCurrentUser().getId());
        cmbStudio.setItems(FXCollections.observableArrayList(studios));

        Label lblTarif = new Label("Tarif: -");
        lblTarif.getStyleClass().add("label-tarif");

        DatePicker dpTanggal = new DatePicker();
        dpTanggal.setMaxWidth(Double.MAX_VALUE);

        ComboBox<String> cmbJamMulai = new ComboBox<>();
        cmbJamMulai.setPromptText("Pilih jam");
        cmbJamMulai.setMaxWidth(Double.MAX_VALUE);
        for (int jam = JAM_BUKA; jam <= JAM_TUTUP - 1; jam++) {
            cmbJamMulai.getItems().add(String.format("%02d:00", jam));
        }

        ComboBox<Integer> cmbDurasi = new ComboBox<>();
        cmbDurasi.setPromptText("Pilih durasi");
        cmbDurasi.setMaxWidth(Double.MAX_VALUE);
        for (int i = 1; i <= 12; i++) {
            cmbDurasi.getItems().add(i);
        }

        TextField txtJamSelesai = new TextField();
        txtJamSelesai.setEditable(false);
        txtJamSelesai.getStyleClass().add("text-field");
        txtJamSelesai.setStyle("-fx-background-color: #F1F5F9; -fx-text-fill: #64748B;");

        TextField txtTotalBiaya = new TextField();
        txtTotalBiaya.setEditable(false);
        txtTotalBiaya.setStyle("-fx-background-color: #F1F5F9; -fx-text-fill: #0F172A; -fx-font-weight: 600;");

        ComboBox<String> cmbStatus = new ComboBox<>();
        cmbStatus.getItems().addAll("On Booking", "Selesai", "Dibatalkan");
        cmbStatus.setMaxWidth(Double.MAX_VALUE);
        cmbStatus.setValue("On Booking");

        // Event listeners inside Dialog form
        Runnable calculate = () -> {
            Studio selectedStudio = cmbStudio.getValue();
            String jamMulaiStr = cmbJamMulai.getValue();
            Integer durasi = cmbDurasi.getValue();

            if (selectedStudio != null && jamMulaiStr != null && durasi != null) {
                LocalTime jamMulai = LocalTime.parse(jamMulaiStr, timeFormatter);
                LocalTime jamSelesai = jamMulai.plusHours(durasi);
                double totalBiaya = selectedStudio.getTarifPerJam() * durasi;

                String selesaiStr = jamSelesai.equals(LocalTime.MIDNIGHT) ? "24:00" : jamSelesai.format(timeFormatter);
                txtJamSelesai.setText(selesaiStr);
                txtTotalBiaya.setText(rupiahFormat.format(totalBiaya));
            } else {
                txtJamSelesai.setText("");
                txtTotalBiaya.setText("");
            }
        };

        cmbStudio.setOnAction(e -> {
            Studio selected = cmbStudio.getValue();
            if (selected != null) {
                lblTarif.setText("Tarif: " + rupiahFormat.format(selected.getTarifPerJam()) + " / jam");
            } else {
                lblTarif.setText("Tarif: -");
            }
            calculate.run();
        });
        cmbJamMulai.setOnAction(e -> calculate.run());
        cmbDurasi.setOnAction(e -> calculate.run());

        // Error labels
        Label lblCustomerError = new Label();
        lblCustomerError.getStyleClass().add("label-error");
        lblCustomerError.setVisible(false);
        lblCustomerError.setManaged(false);

        Label lblStudioError = new Label();
        lblStudioError.getStyleClass().add("label-error");
        lblStudioError.setVisible(false);
        lblStudioError.setManaged(false);

        Label lblTanggalError = new Label();
        lblTanggalError.getStyleClass().add("label-error");
        lblTanggalError.setVisible(false);
        lblTanggalError.setManaged(false);

        Label lblJamMulaiError = new Label();
        lblJamMulaiError.getStyleClass().add("label-error");
        lblJamMulaiError.setVisible(false);
        lblJamMulaiError.setManaged(false);

        Label lblDurasiError = new Label();
        lblDurasiError.getStyleClass().add("label-error");
        lblDurasiError.setVisible(false);
        lblDurasiError.setManaged(false);

        Label lblStatusError = new Label();
        lblStatusError.getStyleClass().add("label-error");
        lblStatusError.setVisible(false);
        lblStatusError.setManaged(false);

        // Pre-fill data if editing
        boolean disableStatus = false;
        if (existing != null) {
            txtCustomer.setText(existing.getNamaCustomer());

            // Find matching studio in items
            for (Studio s : cmbStudio.getItems()) {
                if (s.getId() == existing.getStudio().getId()) {
                    cmbStudio.setValue(s);
                    break;
                }
            }

            dpTanggal.setValue(existing.getTanggal());
            cmbJamMulai.setValue(existing.getJamMulai().format(timeFormatter));
            cmbDurasi.setValue(existing.getDurasi());
            cmbStatus.setValue(existing.getStatus());

            lblTarif.setText("Tarif: " + rupiahFormat.format(existing.getStudio().getTarifPerJam()) + " / jam");

            disableStatus = "Selesai".equals(existing.getStatus()) || "Dibatalkan".equals(existing.getStatus());
            calculate.run();
        } else {
            dpTanggal.setValue(LocalDate.now());
        }

        // Form Layout
        VBox layout = new VBox(14);
        layout.setPadding(new Insets(24));
        layout.setPrefWidth(480);

        Label lblTitle = new Label(title);
        lblTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: 700; -fx-text-fill: #0F172A; -fx-padding: 0 0 10 0;");

        Label lblCustomer = new Label("Nama Customer");
        lblCustomer.getStyleClass().add("label-secondary");
        VBox fCustomer = new VBox(6, lblCustomer, txtCustomer, lblCustomerError);

        Label lblPilihStudio = new Label("Pilih Studio");
        lblPilihStudio.getStyleClass().add("label-secondary");
        VBox fStudio = new VBox(6, lblPilihStudio, cmbStudio, lblTarif, lblStudioError);

        HBox row1 = new HBox(12);
        Label lblTgl = new Label("Tanggal Booking");
        lblTgl.getStyleClass().add("label-secondary");
        VBox fTanggal = new VBox(6, lblTgl, dpTanggal, lblTanggalError);

        Label lblJamM = new Label("Jam Mulai");
        lblJamM.getStyleClass().add("label-secondary");
        VBox fJam = new VBox(6, lblJamM, cmbJamMulai, lblJamMulaiError);
        HBox.setHgrow(fTanggal, javafx.scene.layout.Priority.ALWAYS);
        HBox.setHgrow(fJam, javafx.scene.layout.Priority.ALWAYS);
        row1.getChildren().addAll(fTanggal, fJam);

        HBox row2 = new HBox(12);
        Label lblDur = new Label("Durasi");
        lblDur.getStyleClass().add("label-secondary");
        VBox fDurasi = new VBox(6, lblDur, cmbDurasi, lblDurasiError);

        Label lblJamS = new Label("Jam Selesai");
        lblJamS.getStyleClass().add("label-secondary");
        VBox fSelesai = new VBox(6, lblJamS, txtJamSelesai);
        HBox.setHgrow(fDurasi, javafx.scene.layout.Priority.ALWAYS);
        HBox.setHgrow(fSelesai, javafx.scene.layout.Priority.ALWAYS);
        row2.getChildren().addAll(fDurasi, fSelesai);

        Label lblBiaya = new Label("Total Biaya");
        lblBiaya.getStyleClass().add("label-secondary");
        VBox fBiaya = new VBox(6, lblBiaya, txtTotalBiaya);

        Label lblStat = new Label("Status");
        lblStat.getStyleClass().add("label-secondary");
        VBox fStatus = new VBox(6, lblStat, cmbStatus, lblStatusError);

        // Buttons
        Button btnSave = new Button("Simpan");
        btnSave.getStyleClass().add("btn-primary");
        btnSave.setDefaultButton(true);

        Button btnCancel = new Button("Batal");
        btnCancel.getStyleClass().add("btn-secondary");
        btnCancel.setCancelButton(true);
        btnCancel.setOnAction(e -> {
            ((Stage) dialog.getDialogPane().getScene().getWindow()).close();
        });

        HBox buttonsRow = new HBox(12, btnCancel, btnSave);
        buttonsRow.setAlignment(Pos.CENTER_RIGHT);
        buttonsRow.setPadding(new Insets(10, 0, 0, 0));

        // Add fields to card
        layout.getChildren().addAll(lblTitle, fCustomer, fStudio, row1, row2, fBiaya);
        if (existing != null) {
            layout.getChildren().add(fStatus);
        }
        layout.getChildren().add(buttonsRow);

        // Status disable handling (hanya status yang tidak bisa diedit, field lain tetap bisa)
        if (disableStatus) {
            cmbStatus.setDisable(true);
        }

        // Bungkus layout dengan ScrollPane agar tidak terpotong saat validasi muncul
        ScrollPane scrollPane = new ScrollPane(layout);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        scrollPane.setPrefViewportHeight(520);

        StackPane wrapper = new StackPane(scrollPane);
        wrapper.setPadding(new Insets(4));
        dialog.getDialogPane().setContent(wrapper);
        dialog.getDialogPane().setPrefWidth(540);
        dialog.getDialogPane().setMaxHeight(650);

        // Save logic
        btnSave.setOnAction(e -> {
            // Reset validation errors
            lblCustomerError.setVisible(false);
            lblCustomerError.setManaged(false);
            lblStudioError.setVisible(false);
            lblStudioError.setManaged(false);
            lblTanggalError.setVisible(false);
            lblTanggalError.setManaged(false);
            lblJamMulaiError.setVisible(false);
            lblJamMulaiError.setManaged(false);
            lblDurasiError.setVisible(false);
            lblDurasiError.setManaged(false);
            txtCustomer.setStyle("");
            cmbStudio.setStyle("");
            dpTanggal.setStyle("");
            cmbJamMulai.setStyle("");
            cmbDurasi.setStyle("");

            String customer = txtCustomer.getText().trim();
            Studio studio = cmbStudio.getValue();
            LocalDate tanggal = dpTanggal.getValue();
            String jamMulaiStr = cmbJamMulai.getValue();
            Integer durasi = cmbDurasi.getValue();
            String status = cmbStatus.getValue();

            boolean valid = true;

            // Validate Customer
            if (customer.isEmpty()) {
                showFieldError(txtCustomer, lblCustomerError, "Nama customer wajib diisi");
                valid = false;
            } else if (customer.length() < 3) {
                showFieldError(txtCustomer, lblCustomerError, "Nama customer minimal 3 karakter");
                valid = false;
            } else if (customer.length() > 100) {
                showFieldError(txtCustomer, lblCustomerError, "Nama customer maksimal 100 karakter");
                valid = false;
            } else if (!customer.matches("[a-zA-Z\\s]+")) {
                showFieldError(txtCustomer, lblCustomerError, "Nama hanya boleh berisi huruf dan spasi");
                valid = false;
            }

            // Validate Studio
            if (studio == null) {
                showFieldError(cmbStudio, lblStudioError, "Pilih studio terlebih dahulu");
                valid = false;
            }

            // Validate Tanggal
            if (tanggal == null) {
                showFieldError(dpTanggal, lblTanggalError, "Tanggal booking wajib diisi");
                valid = false;
            } else {
                // Kecuali status = Selesai atau Dibatalkan
                boolean bypassTanggalCheck = existing != null && ("Selesai".equals(status) || "Dibatalkan".equals(status));
                if (!bypassTanggalCheck && tanggal.isBefore(LocalDate.now())) {
                    showFieldError(dpTanggal, lblTanggalError, "Tanggal booking tidak boleh sebelum hari ini");
                    valid = false;
                }
            }

            // Validate Jam Mulai
            if (jamMulaiStr == null) {
                showFieldError(cmbJamMulai, lblJamMulaiError, "Jam mulai wajib dipilih");
                valid = false;
            }

            // Validate Durasi
            if (durasi == null) {
                showFieldError(cmbDurasi, lblDurasiError, "Durasi wajib dipilih");
                valid = false;
            }

            if (!valid) return;

            // Logic validations
            LocalTime jamMulai = LocalTime.parse(jamMulaiStr, timeFormatter);
            LocalTime jamSelesai = jamMulai.plusHours(durasi);

            boolean melewatiTengahMalam = jamSelesai.isBefore(jamMulai);
            if (melewatiTengahMalam) {
                showFieldError(cmbDurasi, lblDurasiError, "Durasi terlalu panjang. Jam selesai melewati tengah malam.");
                return;
            }

            boolean bypassJamCheck = existing != null && ("Selesai".equals(status) || "Dibatalkan".equals(status));
            if (!bypassJamCheck && tanggal.equals(LocalDate.now())) {
                LocalTime sekarang = LocalTime.now();
                if (!jamMulai.isAfter(sekarang)) {
                    showFieldError(cmbJamMulai, lblJamMulaiError, "Jam mulai sudah lewat. Pilih jam yang belum berlalu.");
                    return;
                }
            }

            // Overlap check (owner-scoped: user can only conflict with their own bookings)
            int userId = Main.getCurrentUser().getId();
            boolean hasOverlap;
            if (existing != null) {
                hasOverlap = bookingDAO.hasOverlappingBookingExclude(studio.getId(), tanggal, jamMulai, jamSelesai, userId, existing.getId());
            } else {
                hasOverlap = bookingDAO.hasOverlappingBooking(studio.getId(), tanggal, jamMulai, jamSelesai, userId);
            }

            // Only blocks if status is "On Booking"
            if ("On Booking".equals(status) && hasOverlap) {
                showFieldError(cmbJamMulai, lblJamMulaiError, "Studio sudah dibooking pada waktu tersebut. Pilih jam lain.");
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

            boolean confirmed = DialogHelper.showConfirm(existing != null ? "Konfirmasi Edit" : "Konfirmasi Booking", konfirmasiMsg);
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
                booking.setStatus(status);

                dialog.setResult(booking);
                dialog.close();
            }
        });

        return dialog;
    }

    private void showFieldError(Control field, Label label, String message) {
        if (field != null) {
            field.setStyle("-fx-border-color: #EF4444;");
        }
        label.setText(message);
        label.setVisible(true);
        label.setManaged(true);
    }
}
