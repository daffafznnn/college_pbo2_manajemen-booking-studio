package com.studiobooking.controller;

import com.studiobooking.Main;
import com.studiobooking.dao.BookingDAO;
import com.studiobooking.dao.StudioDAO;
import com.studiobooking.model.Studio;
import com.studiobooking.util.DialogHelper;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

import java.text.DecimalFormat;
import java.util.Optional;

public class StudioController {
    @FXML private TextField txtSearch;
    @FXML private TableView<Studio> tblStudio;
    @FXML private TableColumn<Studio, Integer> colNo;
    @FXML private TableColumn<Studio, String> colNama;
    @FXML private TableColumn<Studio, String> colDeskripsi;
    @FXML private TableColumn<Studio, String> colTarif;
    @FXML private TableColumn<Studio, Void> colAksi;

    private final StudioDAO studioDAO = new StudioDAO();
    private final BookingDAO bookingDAO = new BookingDAO();
    private final DecimalFormat rupiahFormat = new DecimalFormat("Rp #,###");
    private ObservableList<Studio> studioList;
    private FilteredList<Studio> filteredList;

    @FXML
    public void initialize() {
        tblStudio.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        loadData();
        setupTable();
    }

    private void loadData() {
        java.util.List<Studio> list = studioDAO.getByUserId(Main.getCurrentUser().getId());
        studioList = FXCollections.observableArrayList(list);
        filteredList = new FilteredList<>(studioList, p -> true);
        tblStudio.setItems(filteredList);
    }

    private void setupTable() {
        colNo.setCellValueFactory(cellData -> {
            int index = tblStudio.getItems().indexOf(cellData.getValue()) + 1;
            return new SimpleIntegerProperty(index).asObject();
        });

        colNama.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getNamaStudio()));

        colDeskripsi.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getDeskripsi() != null ?
                        cellData.getValue().getDeskripsi() : ""));

        colTarif.setCellValueFactory(cellData ->
                new SimpleStringProperty(rupiahFormat.format(cellData.getValue().getTarifPerJam())));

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
                    Studio studio = getTableView().getItems().get(getIndex());
                    handleEdit(studio);
                });

                btnHapus.setOnAction(event -> {
                    Studio studio = getTableView().getItems().get(getIndex());
                    handleHapus(studio);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : pane);
            }
        });
    }

    @FXML
    private void handleSearch() {
        String keyword = txtSearch.getText().toLowerCase().trim();
        filteredList.setPredicate(studio -> {
            if (keyword.isEmpty()) return true;
            return studio.getNamaStudio().toLowerCase().contains(keyword);
        });
    }

    @FXML
    private void handleTambah() {
        Dialog<Studio> dialog = createStudioDialog("Tambah Studio", null);
        showDialogWithBackdrop(dialog);
        Object result = dialog.getResult();
        if (result instanceof Studio studio) {
            studio.setUser(Main.getCurrentUser());
            studioDAO.insert(studio);
            loadData();
            DialogHelper.showSuccess("Studio Ditambahkan", "Studio \"" + studio.getNamaStudio() + "\" berhasil ditambahkan.");
        }
    }

    private void handleEdit(Studio studio) {
        Dialog<Studio> dialog = createStudioDialog("Edit Studio", studio);
        showDialogWithBackdrop(dialog);
        Object result = dialog.getResult();
        if (result instanceof Studio updated) {
            updated.setId(studio.getId());
            updated.setUser(studio.getUser());
            studioDAO.update(updated);
            loadData();
            DialogHelper.showSuccess("Studio Diperbarui", "Studio \"" + updated.getNamaStudio() + "\" berhasil diperbarui.");
        }
    }

    private void handleHapus(Studio studio) {
        int userId = Main.getCurrentUser().getId();
        boolean hasActive = bookingDAO.hasActiveBooking(studio.getId(), userId);
        String msg = hasActive
                ? "Studio ini masih memiliki booking aktif. Apakah Anda yakin ingin menghapusnya?\n\nTindakan ini tidak dapat dibatalkan."
                : "Apakah Anda yakin ingin menghapus studio \"" + studio.getNamaStudio() + "\"?\n\nTindakan ini tidak dapat dibatalkan.";

        boolean confirmed = DialogHelper.showConfirmDanger("Konfirmasi Hapus", msg, true);
        if (confirmed) {
            String namaStudio = studio.getNamaStudio();
            studioDAO.delete(studio.getId(), userId);
            loadData();
            DialogHelper.showSuccess("Studio Dihapus", "Studio \"" + namaStudio + "\" berhasil dihapus.");
        }
    }

    private Dialog<Studio> createStudioDialog(String title, Studio existing) {
        Dialog<Studio> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText(null);

        // Add hidden button type so dialog has close mechanism
        ButtonType closeType = new ButtonType("Close", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().add(closeType);
        // Hide the button visually
        dialog.getDialogPane().lookupButton(closeType).setVisible(false);
        dialog.getDialogPane().lookupButton(closeType).setManaged(false);

        // Form fields
        TextField txtNama = new TextField();
        txtNama.setPromptText("Nama studio");
        if (existing != null) txtNama.setText(existing.getNamaStudio());

        TextArea txtDeskripsi = new TextArea();
        txtDeskripsi.setPromptText("Deskripsi studio (opsional)");
        txtDeskripsi.setPrefRowCount(4);
        txtDeskripsi.setPrefWidth(380);
        txtDeskripsi.setWrapText(true);
        if (existing != null && existing.getDeskripsi() != null) txtDeskripsi.setText(existing.getDeskripsi());

        TextField txtTarif = new TextField();
        txtTarif.setPromptText("Contoh: 50000");
        if (existing != null) txtTarif.setText(String.valueOf((long) existing.getTarifPerJam()));

        Label lblNamaError = new Label();
        lblNamaError.getStyleClass().add("label-error");
        lblNamaError.setVisible(false);
        lblNamaError.setManaged(false);

        Label lblDeskripsiError = new Label();
        lblDeskripsiError.getStyleClass().add("label-error");
        lblDeskripsiError.setVisible(false);
        lblDeskripsiError.setManaged(false);

        Label lblTarifError = new Label();
        lblTarifError.getStyleClass().add("label-error");
        lblTarifError.setVisible(false);
        lblTarifError.setManaged(false);

        VBox fieldNama = new VBox(6);
        Label lblNama = new Label("Nama Studio");
        lblNama.getStyleClass().add("label-secondary");
        fieldNama.getChildren().addAll(lblNama, txtNama, lblNamaError);

        VBox fieldDesk = new VBox(6);
        Label lblDesk = new Label("Deskripsi");
        lblDesk.getStyleClass().add("label-secondary");
        fieldDesk.getChildren().addAll(lblDesk, txtDeskripsi, lblDeskripsiError);

        VBox fieldTarif = new VBox(6);
        Label lblTarif = new Label("Tarif per Jam");
        lblTarif.getStyleClass().add("label-secondary");
        fieldTarif.getChildren().addAll(lblTarif, txtTarif, lblTarifError);

        Label lblTitle = new Label(title);
        lblTitle.setStyle("-fx-font-size:18px; -fx-font-weight:700; -fx-text-fill:#0F172A;");

        Button btnSave = new Button("Simpan");
        btnSave.getStyleClass().add("btn-primary");
        btnSave.setDefaultButton(true);

        Button btnCancel = new Button("Batal");
        btnCancel.getStyleClass().add("btn-secondary");
        btnCancel.setCancelButton(true);
        btnCancel.setOnAction(e -> {
            ((Stage) dialog.getDialogPane().getScene().getWindow()).close();
        });

        HBox buttons = new HBox(12, btnCancel, btnSave);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        VBox card = new VBox(20);
        card.setPadding(new Insets(28));
        card.setPrefWidth(460);
        card.getChildren().addAll(lblTitle, fieldNama, fieldDesk, fieldTarif, buttons);

        StackPane wrapper = new StackPane(card);
        wrapper.setPadding(new Insets(20));

        dialog.getDialogPane().setContent(wrapper);
        dialog.getDialogPane().setPrefSize(520, 500);
        dialog.getDialogPane().setStyle("-fx-background-color: transparent;");

        btnSave.setOnAction(e -> {
            lblNamaError.setVisible(false);
            lblNamaError.setManaged(false);
            lblDeskripsiError.setVisible(false);
            lblDeskripsiError.setManaged(false);
            lblTarifError.setVisible(false);
            lblTarifError.setManaged(false);
            txtNama.setStyle("");
            txtTarif.setStyle("");

            String nama = txtNama.getText().trim();
            String deskripsi = txtDeskripsi.getText().trim();
            String tarifStr = txtTarif.getText().trim();
            boolean valid = true;

            if (nama.isEmpty()) {
                showDialogFieldError(txtNama, lblNamaError, "Nama studio wajib diisi");
                valid = false;
            } else if (nama.length() < 3) {
                showDialogFieldError(txtNama, lblNamaError, "Nama studio minimal 3 karakter");
                valid = false;
            } else if (nama.length() > 100) {
                showDialogFieldError(txtNama, lblNamaError, "Nama studio maksimal 100 karakter");
                valid = false;
            }

            if (!deskripsi.isEmpty() && deskripsi.length() > 1000) {
                showDialogFieldError(txtDeskripsi, lblDeskripsiError, "Deskripsi maksimal 1000 karakter");
                valid = false;
            }

            if (tarifStr.isEmpty()) {
                showDialogFieldError(txtTarif, lblTarifError, "Tarif per jam wajib diisi");
                valid = false;
            } else {
                try {
                    double tarif = Double.parseDouble(tarifStr);
                    if (tarif <= 0) {
                        showDialogFieldError(txtTarif, lblTarifError, "Tarif per jam harus berupa angka positif");
                        valid = false;
                    } else if (tarifStr.contains(".") && tarifStr.substring(tarifStr.indexOf('.') + 1).length() > 2) {
                        showDialogFieldError(txtTarif, lblTarifError, "Tarif maksimal 2 angka desimal (contoh: 50000.50)");
                        valid = false;
                    }
                } catch (NumberFormatException ex) {
                    showDialogFieldError(txtTarif, lblTarifError, "Format tarif tidak valid");
                    valid = false;
                }
            }

            if (!valid) return;

            // Cek duplikasi nama studio (case-insensitive) untuk user yang sama
            // Saat Edit, kecualikan studio yang sedang diedit (existing.getId())
            Integer excludeId = (existing != null) ? existing.getId() : null;
            int userId = Main.getCurrentUser().getId();
            if (studioDAO.existsByNamaForUser(userId, nama, excludeId)) {
                showDialogFieldError(txtNama, lblNamaError, "Nama studio sudah digunakan. Gunakan nama lain.");
                return;
            }

            Studio studio = new Studio();
            studio.setNamaStudio(nama);
            studio.setDeskripsi(deskripsi.isEmpty() ? null : deskripsi);
            studio.setTarifPerJam(Double.parseDouble(tarifStr));
            dialog.setResult(studio);
            dialog.close();
        });

        return dialog;
    }

    private void showDialogWithBackdrop(Dialog<?> dialog) {
        DialogHelper.applyStyle(dialog.getDialogPane());
        DialogHelper.showWithBackdrop(dialog);
    }

    private void showDialogFieldError(Control field, Label label, String message) {
        if (field != null) {
            field.setStyle("-fx-border-color: #EF4444;");
        }
        label.setText(message);
        label.setVisible(true);
        label.setManaged(true);
    }
}
