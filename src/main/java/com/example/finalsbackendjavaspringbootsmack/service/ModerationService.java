package com.example.finalsbackendjavaspringbootsmack.service;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.finalsbackendjavaspringbootsmack.dto.ModerationSettingRequest;
import com.example.finalsbackendjavaspringbootsmack.entity.ChatRoom;
import com.example.finalsbackendjavaspringbootsmack.entity.ModerationSetting;
import com.example.finalsbackendjavaspringbootsmack.entity.User;
import com.example.finalsbackendjavaspringbootsmack.repository.ModerationSettingRepository;

// The AI moderator is design only for now. This service stores its settings and the
// owner's review decisions. Nothing here analyzes message text.
@Service
public class ModerationService {

    @Autowired
    private ModerationSettingRepository settingRepository;

    @Autowired
    private RoomService roomService;

    // Read the room's AI moderator settings (use case: Toggle AI Moderator). Owner only.
    public ModerationSetting getSetting(User owner, Long roomId) {
        ChatRoom room = roomService.findRoom(roomId);
        roomService.requireOwner(room, owner);
        return getOrCreateSetting(room);
    }

    // Turn the AI moderator on or off and choose what happens to a flagged message. Owner only.
    public ModerationSetting applySetting(User owner, Long roomId, ModerationSettingRequest request) {
        ChatRoom room = roomService.findRoom(roomId);
        roomService.requireOwner(room, owner);

        ModerationSetting setting = getOrCreateSetting(room);
        if (request.getAiEnabled() != null) {
            if (request.getAiEnabled()) {
                setting.enable();
            } else {
                setting.disable();
            }
        }
        if (request.getActionMode() != null) {
            setting.setActionMode(request.getActionMode());
        }
        return settingRepository.save(setting);
    }

    private ModerationSetting getOrCreateSetting(ChatRoom room) {
        return settingRepository.findByRoom(room).orElseGet(() -> {
            ModerationSetting setting = new ModerationSetting();
            setting.setRoom(room);
            return settingRepository.save(setting);
        });
    }
}
