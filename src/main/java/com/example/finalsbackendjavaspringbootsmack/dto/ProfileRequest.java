package com.example.finalsbackendjavaspringbootsmack.dto;


public class ProfileRequest {

    private String displayName;
    private String bio;
    private String accentColor;
    private String defaultRoomView;
    private Boolean showFlaggedCount;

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

    public String getAccentColor() {
        return accentColor;
    }

    public void setAccentColor(String accentColor) {
        this.accentColor = accentColor;
    }

    public String getDefaultRoomView() {
        return defaultRoomView;
    }

    public void setDefaultRoomView(String defaultRoomView) {
        this.defaultRoomView = defaultRoomView;
    }

    public Boolean getShowFlaggedCount() {
        return showFlaggedCount;
    }

    public void setShowFlaggedCount(Boolean showFlaggedCount) {
        this.showFlaggedCount = showFlaggedCount;
    }
    
}
