package com.example.finalsbackendjavaspringbootsmack.dto;

import com.example.finalsbackendjavaspringbootsmack.entity.ModerationAction;

// The JSON body of PUT /api/rooms/{roomId}/moderation
public class ModerationSettingRequest {

    private Boolean aiEnabled;
    private ModerationAction actionMode;

    public Boolean getAiEnabled() {
        return aiEnabled;
    }

    public void setAiEnabled(Boolean aiEnabled) {
        this.aiEnabled = aiEnabled;
    }

    public ModerationAction getActionMode() {
        return actionMode;
    }

    public void setActionMode(ModerationAction actionMode) {
        this.actionMode = actionMode;
    }
}
