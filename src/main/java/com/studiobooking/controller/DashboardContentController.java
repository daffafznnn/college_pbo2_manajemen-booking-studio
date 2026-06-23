package com.studiobooking.controller;

import com.studiobooking.dao.BookingDAO;
import com.studiobooking.dao.StudioDAO;
import com.studiobooking.model.Booking;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;

import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class DashboardContentController {
    @FXML private Label lblStudioCount;
    @FXML private Label lblBookingTodayCount;
    @FXML private Label lblOnBookingCount;
    @FXML private Label lblSelesaiCount;
    @FXML private Label lblDibatalkanCount;
    @FXML private Label lblPendapatanHariIni;
    @FXML private Label lblPendapatan;
    @FXML private TableView<Booking> tblBookingTerbaru;
    @FXML private TableColumn<Booking, Integer> colNo;
    @FXML private TableColumn<Booking, String> colCustomer;
    @FXML private TableColumn<Booking, String> colStudio;
    @FXML private TableColumn<Booking, String> colTanggal;
    @FXML private TableColumn<Booking, String> colJam;
    @FXML private TableColumn<Booking, String> colStatus;

    private final StudioDAO studioDAO = new StudioDAO();
    private final BookingDAO bookingDAO = new BookingDAO();
    private final DecimalFormat rupiahFormat = new DecimalFormat("Rp #,###");
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

    @FXML
    public void initialize() {
        tblBookingTerbaru.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        int userId = com.studiobooking.Main.getCurrentUser().getId();

        int studioCount = studioDAO.countByUserId(userId);
        int bookingToday = bookingDAO.countByUserIdAndTanggal(userId, LocalDate.now());
        int onBooking = bookingDAO.countByUserIdAndStatus(userId, "On Booking");
        int selesai = bookingDAO.countByUserIdAndStatus(userId, "Selesai");
        int dibatalkan = bookingDAO.countByUserIdAndStatus(userId, "Dibatalkan");
        double pendapatanHariIni = bookingDAO.sumPendapatanByUserIdAndTanggal(userId, LocalDate.now());
        double pendapatan = bookingDAO.sumPendapatanByUserId(userId);

        lblStudioCount.setText(String.valueOf(studioCount));
        lblBookingTodayCount.setText(String.valueOf(bookingToday));
        lblOnBookingCount.setText(String.valueOf(onBooking));
        lblSelesaiCount.setText(String.valueOf(selesai));
        lblDibatalkanCount.setText(String.valueOf(dibatalkan));
        lblPendapatanHariIni.setText(rupiahFormat.format(pendapatanHariIni));
        lblPendapatan.setText(rupiahFormat.format(pendapatan));

        setupTable();
        List<Booking> latest = bookingDAO.getLatestByUserId(userId, 5);
        tblBookingTerbaru.setItems(FXCollections.observableArrayList(latest));
    }

    private void setupTable() {
        colNo.setCellValueFactory(cellData -> {
            ObservableList<Booking> items = tblBookingTerbaru.getItems();
            int index = items.indexOf(cellData.getValue()) + 1;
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

        colStatus.setCellValueFactory(cellData -> {
            String status = cellData.getValue().getStatus();
            return new SimpleStringProperty(status);
        });

        colStatus.setCellFactory(column -> new TableCell<>() {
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
    }
}
