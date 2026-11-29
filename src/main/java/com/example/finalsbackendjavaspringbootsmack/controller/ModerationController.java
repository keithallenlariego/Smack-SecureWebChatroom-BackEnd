package com.example.finalsbackendjavaspringbootsmack.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.finalsbackendjavaspringbootsmack.dto.FlagRequest;
import com.example.finalsbackendjavaspringbootsmack.dto.ModerationSettingRequest;
import com.example.finalsbackendjavaspringbootsmack.dto.ReviewRequest;
import com.example.finalsbackendjavaspringbootsmack.entity.FlaggedMessage;
import com.example.finalsbackendjavaspringbootsmack.entity.ModerationSetting;
import com.example.finalsbackendjavaspringbootsmack.entity.ReviewStatus;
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

    // C - Record a flag by hand (stand-in for the AI)
    @PostMapping("/flags")
    public FlaggedMessage flagMessage(@RequestAttribute("currentUser") User currentUser,
            @PathVariable("roomId") Long roomId, @RequestBody FlagRequest request) {
        return moderationService.flagMessage(currentUser, roomId, request);
    }

    // R - Moderation log. Add ?status=PENDING to see only flags waiting for a decision.
    @GetMapping("/flags")
    public List<FlaggedMessage> getModerationLog(@RequestAttribute("currentUser") User currentUser,
            @PathVariable("roomId") Long roomId,
            @RequestParam(name = "status", required = false) ReviewStatus status) {
        return moderationService.getModerationLog(currentUser, roomId, status);
    }

    // U - Review a flag: APPROVE, RESTORE or DELETE
    @PutMapping("/flags/{flagId}")
    public FlaggedMessage reviewFlag(@RequestAttribute("currentUser") User currentUser,
            @PathVariable("roomId") Long roomId, @PathVariable("flagId") Long flagId,
            @RequestBody ReviewRequest request) {
        return moderationService.reviewFlag(currentUser, roomId, flagId, request.getDecision());
    }
}
