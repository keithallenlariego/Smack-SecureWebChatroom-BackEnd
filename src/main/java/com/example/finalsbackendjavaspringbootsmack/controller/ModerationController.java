package com.example.finalsbackendjavaspringbootsmack.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.finalsbackendjavaspringbootsmack.dto.ModerationSettingRequest;
import com.example.finalsbackendjavaspringbootsmack.entity.ModerationSetting;
import com.example.finalsbackendjavaspringbootsmack.entity.User;
import com.example.finalsbackendjavaspringbootsmack.service.ModerationService;

@RestController
@RequestMapping("/api/rooms/{roomId}")
public class ModerationController {

    @Autowired
    private ModerationService moderationService;

    // R - AI moderator settings (owner only)
    @GetMapping("/moderation")
    public ModerationSetting getSetting(@RequestAttribute("currentUser") User currentUser,
            @PathVariable("roomId") Long roomId) {
        return moderationService.getSetting(currentUser, roomId);
    }

    // U - Turn it on or off and choose WARN, HIDE or NOTIFY (owner only)
    @PutMapping("/moderation")
    public ModerationSetting applySetting(@RequestAttribute("currentUser") User currentUser,
            @PathVariable("roomId") Long roomId, @RequestBody ModerationSettingRequest request) {
        return moderationService.applySetting(currentUser, roomId, request);
    }
}
