package com.example.finalsbackendjavaspringbootsmack.entity;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long userId;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    // Stored in the database but never sent back to the client.
    @JsonIgnore
    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Column(name = "display_name", length = 50)
    private String displayName;

    @Column(length = 255)
    private String bio;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    
    @Column(name = "accent_color", nullable = false, length = 10)
    private String accentColor = "#b5604a";      // same value as ACCENT_COLORS[0] in the frontend
    @Column(name = "default_room_view", nullable = false, length = 4)
    private String defaultRoomView = "grid";
    @Column(name = "show_flagged_count", nullable = false)
    private Boolean showFlaggedCount = true;


    public User() {
    }

    // Only the values that are not null are changed.
    public void updateProfile(String displayName, String bio) {
        if (displayName != null) {
            this.displayName = displayName;
        }
        if (bio != null) {
            this.bio = bio;
        }
    }



    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public void updateDashboardSettings(String accentColor, String defaultRoomView, Boolean showFlaggedCount) {
        if (accentColor != null) {
            this.accentColor = accentColor;
        }
        if (defaultRoomView != null) {
            this.defaultRoomView = defaultRoomView;
        }
        if (showFlaggedCount != null) {
            this.showFlaggedCount = showFlaggedCount;
        }
    }

    public String getAccentColor() { return accentColor; }
    public void setAccentColor(String accentColor) { this.accentColor = accentColor; }

    public String getDefaultRoomView() { return defaultRoomView; }
    public void setDefaultRoomView(String defaultRoomView) { this.defaultRoomView = defaultRoomView; }

    public Boolean getShowFlaggedCount() { return showFlaggedCount; }
    public void setShowFlaggedCount(Boolean showFlaggedCount) { this.showFlaggedCount = showFlaggedCount; }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
