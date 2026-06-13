package com.studiobooking.controller;

import com.studiobooking.Main;
import com.studiobooking.dao.BookingDAO;
import com.studiobooking.dao.StudioDAO;
import com.studiobooking.model.Booking;
import com.studiobooking.model.Studio;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class JadwalController {
    @FXML private ComboBox<String> cmbFilterStudio;
    @FXML private DatePicker dpFilterTanggal;
    @FXML private TableView<Booking> tblJadwal;
    @FXML private TableColumn<Booking, Integer> colNo;
    @FXML private TableColumn<Booking, String> colCustomer;
    @FXML private TableColumn<Booking, String> colStudio;
    @FXML private TableColumn<Booking, String> colTanggal;
    @FXML private TableColumn<Booking, String> colJamMulai;
    @FXML private TableColumn<Booking, String> colJamSelesai;
    @FXML private TableColumn<Booking, String> colDurasi;
    @FXML private TableColumn<Booking, String> colTotalBiaya;
    @FXML private TableColumn<Booking, String> colStatus;

    private final BookingDAO bookingDAO = new BookingDAO();
    private final StudioDAO studioDAO = new StudioDAO();
    private final DecimalFormat rupiahFormat = new DecimalFormat("Rp #,###");
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

    @FXML
    public void initialize() {
        tblJadwal.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        loadFilterStudioOptions();
        setupTable();
        loadJadwal();
    }

    private void loadFilterStudioOptions() {
        cmbFilterStudio.getItems().add("Semua Studio");
        List<Studio> studios = studioDAO.getByUserId(Main.getCurrentUser().getId());
        for (Studio s : studios) {
            cmbFilterStudio.getItems().add(s.getNamaStudio());
        }
        cmbFilterStudio.setValue("Semua Studio");
    }

    private void setupTable() {
        colNo.setCellValueFactory(cellData -> {
            int index = tblJadwal.getItems().indexOf(cellData.getValue()) + 1;
            return new SimpleIntegerProperty(index).asObject();
        });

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

        colJamSelesai.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getJamSelesai() != null ?
                        cellData.getValue().getJamSelesai().format(timeFormatter) : ""));

        colDurasi.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getDurasi() + " jam"));

        colTotalBiaya.setCellValueFactory(cellData ->
                new SimpleStringProperty(rupiahFormat.format(cellData.getValue().getTotalBiaya())));

        colStatus.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getStatus()));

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

    @FXML
    private void handleFilter() {
        loadJadwal();
    }

    @FXML
    private void handleResetFilter() {
        cmbFilterStudio.setValue("Semua Studio");
        dpFilterTanggal.setValue(null);
        loadJadwal();
    }

    private void loadJadwal() {
        int userId = Main.getCurrentUser().getId();
        String selectedStudio = cmbFilterStudio.getValue();
        LocalDate selectedDate = dpFilterTanggal.getValue();

        List<Booking> bookings;

        if ("Semua Studio".equals(selectedStudio) && selectedDate == null) {
            bookings = bookingDAO.getByUserId(userId);
        } else if (!"Semua Studio".equals(selectedStudio) && selectedDate != null) {
            Studio studio = findStudioByName(selectedStudio);
            if (studio != null) {
                bookings = bookingDAO.getByUserIdStudioIdAndTanggal(userId, studio.getId(), selectedDate);
            } else {
                bookings = bookingDAO.getByUserId(userId);
            }
        } else if (!"Semua Studio".equals(selectedStudio)) {
            Studio studio = findStudioByName(selectedStudio);
            if (studio != null) {
                bookings = bookingDAO.getByUserIdAndStudioId(userId, studio.getId());
            } else {
                bookings = bookingDAO.getByUserId(userId);
            }
        } else {
            bookings = bookingDAO.getByUserIdAndTanggal(userId, selectedDate);
        }

        tblJadwal.setItems(FXCollections.observableArrayList(bookings));
    }

    private Studio findStudioByName(String name) {
        List<Studio> studios = studioDAO.getByUserId(Main.getCurrentUser().getId());
        for (Studio s : studios) {
            if (s.getNamaStudio().equals(name)) return s;
        }
        return null;
    }
}
