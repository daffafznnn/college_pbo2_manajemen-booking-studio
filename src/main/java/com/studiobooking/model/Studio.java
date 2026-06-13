package com.studiobooking.model;

import java.time.LocalDateTime;

public class Studio {
    private int id;
    private User user;
    private String namaStudio;
    private String deskripsi;
    private double tarifPerJam;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Studio() {}

    public Studio(int id, User user, String namaStudio, String deskripsi,
                  double tarifPerJam, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.user = user;
        this.namaStudio = namaStudio;
        this.deskripsi = deskripsi;
        this.tarifPerJam = tarifPerJam;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Studio(User user, String namaStudio, String deskripsi, double tarifPerJam) {
        this.user = user;
        this.namaStudio = namaStudio;
        this.deskripsi = deskripsi;
        this.tarifPerJam = tarifPerJam;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getNamaStudio() { return namaStudio; }
    public void setNamaStudio(String namaStudio) { this.namaStudio = namaStudio; }

    public String getDeskripsi() { return deskripsi; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }

    public double getTarifPerJam() { return tarifPerJam; }
    public void setTarifPerJam(double tarifPerJam) { this.tarifPerJam = tarifPerJam; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    @Override
    public String toString() {
        return namaStudio;
    }
}
