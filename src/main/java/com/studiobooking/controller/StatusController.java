package com.studiobooking.controller;

import com.studiobooking.Main;
import com.studiobooking.dao.BookingDAO;
import com.studiobooking.model.Booking;
import com.studiobooking.util.DialogHelper;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

public class StatusController {
    @FXML private TableView<Booking> tblBooking;
    @FXML private TableColumn<Booking, Integer> colNo;
    @FXML private TableColumn<Booking, String> colCustomer;
    @FXML private TableColumn<Booking, String> colStudio;
    @FXML private TableColumn<Booking, String> colTanggal;
    @FXML private TableColumn<Booking, String> colJam;
    @FXML private TableColumn<Booking, String> colStatusSaatIni;
    @FXML private TableColumn<Booking, Void> colUbahStatus;

    private final BookingDAO bookingDAO = new BookingDAO();
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

    @FXML
    public void initialize() {
        tblBooking.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        setupTable();
        loadData();
    }

    private void setupTable() {
        colNo.setCellValueFactory(cellData -> {
            int index = tblBooking.getItems().indexOf(cellData.getValue()) + 1;
            return new SimpleIntegerProperty(index).asObject();
        });

        colCustomer.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getNamaCustomer()));

        colStudio.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getStudio().getNamaStudio()));

        colTanggal.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getTanggal() != null ?
                        cellData.getValue().getTanggal().format(dateFormatter) : ""));

        colJam.setCellValueFactory(cellData -> {
            Booking b = cellData.getValue();
            String jam = (b.getJamMulai() != null ? b.getJamMulai().format(timeFormatter) : "") +
                    " - " + (b.getJamSelesai() != null ? b.getJamSelesai().format(timeFormatter) : "");
            return new SimpleStringProperty(jam);
        });

        colStatusSaatIni.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getStatus()));

        colStatusSaatIni.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    Label badge = new Label(item);
                    badge.getStyleClass().add("badge");
                    switch (item) {
                        case "On Booking" -> badge.getStyleClass().add("badge-warning");
                        case "Selesai" -> badge.getStyleClass().add("badge-success");
                        case "Dibatalkan" -> badge.getStyleClass().add("badge-danger");
                    }
                    setGraphic(badge);
                    setText(null);
                }
            }
        });

        colUbahStatus.setCellFactory(column -> new TableCell<>() {
            private final ComboBox<String> cmbStatus = new ComboBox<>();
            private final Button btnUpdate = new Button("Update");
            private final HBox pane = new HBox(10);

            {
                cmbStatus.getItems().addAll("On Booking", "Selesai", "Dibatalkan");
                cmbStatus.setPrefWidth(140);
                btnUpdate.getStyleClass().addAll("btn-primary", "btn-small");
                btnUpdate.setPrefWidth(70);
                pane.setAlignment(Pos.CENTER_LEFT);
                pane.getChildren().addAll(cmbStatus, btnUpdate);

                btnUpdate.setOnAction(event -> {
                    Booking booking = getTableView().getItems().get(getIndex());
                    String newStatus = cmbStatus.getValue();
                    handleUpdateStatus(booking, newStatus);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    Booking booking = getTableView().getItems().get(getIndex());
                    cmbStatus.setValue(booking.getStatus());
                    setGraphic(pane);
                }
            }
        });
    }

    private void handleUpdateStatus(Booking booking, String newStatus) {
        if (newStatus == null || newStatus.isEmpty()) {
            DialogHelper.showWarning("Peringatan", "Pilih status baru terlebih dahulu.");
            return;
        }

        if (newStatus.equals(booking.getStatus())) {
            DialogHelper.showInfo("Info", "Status booking sudah '" + booking.getStatus() + "'.");
            return;
        }

        boolean confirmed = DialogHelper.showConfirm(
            "Konfirmasi Ubah Status",
            "Apakah Anda yakin ingin mengubah status booking\n\"" +
            booking.getNamaCustomer() + "\"\nmenjadi " + newStatus + "?"
        );

        if (confirmed) {
            bookingDAO.updateStatus(booking.getId(), newStatus);
            loadData();
            DialogHelper.showSuccess("Berhasil", "Status booking berhasil diubah menjadi " + newStatus + ".");
        }
    }

    private void loadData() {
        List<Booking> bookings = bookingDAO.getByUserId(Main.getCurrentUser().getId());
        tblBooking.setItems(FXCollections.observableArrayList(bookings));
    }
}
