package com.studiobooking.model;

import java.time.LocalDateTime;

public class User {

    private int           id;
    private String        googleId;
    private String        email;
    private String        fullName;
    private String        pictureUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public User() {}

    public User(int id, String googleId, String email, String fullName, String pictureUrl,
                LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id         = id;
        this.googleId   = googleId;
        this.email      = email;
        this.fullName   = fullName;
        this.pictureUrl = pictureUrl;
        this.createdAt  = createdAt;
        this.updatedAt  = updatedAt;
    }

    public int    getId()       { return id; }
    public void   setId(int id) { this.id = id; }

    public String getGoogleId()                  { return googleId; }
    public void   setGoogleId(String googleId)   { this.googleId = googleId; }

    public String getEmail()                     { return email; }
    public void   setEmail(String email)         { this.email = email; }

    public String getFullName()                  { return fullName; }
    public void   setFullName(String fullName)   { this.fullName = fullName; }

    public String getPictureUrl()                { return pictureUrl; }
    public void   setPictureUrl(String url)      { this.pictureUrl = url; }

    public LocalDateTime getCreatedAt()                       { return createdAt; }
    public void          setCreatedAt(LocalDateTime createdAt){ this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt()                       { return updatedAt; }
    public void          setUpdatedAt(LocalDateTime updatedAt){ this.updatedAt = updatedAt; }
}
