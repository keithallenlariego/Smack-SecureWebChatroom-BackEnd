package com.example.finalsbackendjavaspringbootsmack.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

// The AI moderator settings of one room (chat_rooms 1 -- 0..1 moderation_settings).
// Only the settings are stored. The AI itself is not implemented yet.
@Entity
@Table(name = "moderation_settings")
public class ModerationSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "setting_id")
    private Long settingId;

    @OneToOne
    @JoinColumn(name = "room_id", nullable = false, unique = true)
    private ChatRoom room;

    @Column(name = "ai_enabled", nullable = false)
    private Boolean aiEnabled = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "action_mode", nullable = false, length = 6)
    private ModerationAction actionMode = ModerationAction.WARN;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public ModerationSetting() {
    }

    public void enable() {
        this.aiEnabled = true;
        this.updatedAt = LocalDateTime.now();
    }

    public void disable() {
        this.aiEnabled = false;
        this.updatedAt = LocalDateTime.now();
    }

    public void setActionMode(ModerationAction a) {
        this.actionMode = a;
        this.updatedAt = LocalDateTime.now();
    }

    public Long getSettingId() {
        return settingId;
    }

    public void setSettingId(Long settingId) {
        this.settingId = settingId;
    }

    public ChatRoom getRoom() {
        return room;
    }

    public void setRoom(ChatRoom room) {
        this.room = room;
    }

    public Boolean getAiEnabled() {
        return aiEnabled;
    }

    public void setAiEnabled(Boolean aiEnabled) {
        this.aiEnabled = aiEnabled;
    }

    public ModerationAction getActionMode() {
        return actionMode;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
