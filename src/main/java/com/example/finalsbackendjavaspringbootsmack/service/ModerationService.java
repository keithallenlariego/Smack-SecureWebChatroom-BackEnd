package com.example.finalsbackendjavaspringbootsmack.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.finalsbackendjavaspringbootsmack.dto.FlagRequest;
import com.example.finalsbackendjavaspringbootsmack.dto.ModerationSettingRequest;
import com.example.finalsbackendjavaspringbootsmack.dto.ReviewDecision;
import com.example.finalsbackendjavaspringbootsmack.entity.ActionTaken;
import com.example.finalsbackendjavaspringbootsmack.entity.ChatRoom;
import com.example.finalsbackendjavaspringbootsmack.entity.FlaggedMessage;
import com.example.finalsbackendjavaspringbootsmack.entity.Message;
import com.example.finalsbackendjavaspringbootsmack.entity.ModerationAction;
import com.example.finalsbackendjavaspringbootsmack.entity.ModerationSetting;
import com.example.finalsbackendjavaspringbootsmack.entity.ReviewStatus;
import com.example.finalsbackendjavaspringbootsmack.entity.User;
import com.example.finalsbackendjavaspringbootsmack.exception.BadRequestException;
import com.example.finalsbackendjavaspringbootsmack.exception.ResourceNotFoundException;
import com.example.finalsbackendjavaspringbootsmack.repository.FlaggedMessageRepository;
import com.example.finalsbackendjavaspringbootsmack.repository.MessageRepository;
import com.example.finalsbackendjavaspringbootsmack.repository.ModerationSettingRepository;

// The AI moderator is design only for now. This service stores its settings and the
// owner's review decisions. Nothing here analyzes message text.
@Service
public class ModerationService {

    @Autowired
    private ModerationSettingRepository settingRepository;

    @Autowired
    private RoomService roomService;

    @Autowired
    private FlaggedMessageRepository flaggedMessageRepository;

    @Autowired
    private MessageRepository messageRepository;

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

    // STAND-IN for analyze(message). The real AI will decide what to flag; until it exists the
    // room owner records a flag by hand. It follows the Send Message activity diagram: the
    // room's action setting decides what happens to the message.
    @Transactional
    public FlaggedMessage flagMessage(User owner, Long roomId, FlagRequest request) {
        ChatRoom room = roomService.findRoom(roomId);
        roomService.requireOwner(room, owner);

        ModerationSetting setting = getOrCreateSetting(room);
        if (!setting.getAiEnabled()) {
            throw new BadRequestException("Turn on the AI moderator for this room first.");
        }
        if (request.getMessageId() == null || request.getReason() == null || request.getConfidenceScore() == null) {
            throw new BadRequestException("messageId, reason and confidenceScore are required.");
        }
        BigDecimal score = request.getConfidenceScore();
        if (score.compareTo(BigDecimal.ZERO) < 0 || score.compareTo(BigDecimal.ONE) > 0) {
            throw new BadRequestException("confidenceScore must be between 0 and 1.");
        }

        Message message = messageRepository.findById(request.getMessageId())
                .orElseThrow(() -> new ResourceNotFoundException("Message " + request.getMessageId() + " does not exist!"));
        if (!message.getRoom().getRoomId().equals(roomId)) {
            throw new BadRequestException("That message is not in this room.");
        }
        if (flaggedMessageRepository.existsByMessage(message)) {
            throw new BadRequestException("That message is already flagged.");
        }

        ActionTaken action;
        if (setting.getActionMode() == ModerationAction.WARN) {
            action = ActionTaken.WARNED;
        } else if (setting.getActionMode() == ModerationAction.HIDE) {
            message.hide();
            messageRepository.save(message);
            action = ActionTaken.HIDDEN;
        } else {
            action = ActionTaken.NOTIFIED;
        }

        FlaggedMessage flag = new FlaggedMessage();
        flag.setMessage(message);
        flag.setReason(request.getReason());
        flag.setConfidenceScore(score.setScale(3, RoundingMode.HALF_UP));
        flag.setActionTaken(action);
        flag.setReviewStatus(ReviewStatus.PENDING);
        flag.setFlaggedAt(LocalDateTime.now());
        return flaggedMessageRepository.save(flag);
    }

    // Review a flagged message (use case: Review Flagged Messages). Owner only.
    // Approve or restore: the message stays visible. Delete: the message is marked DELETED.
    @Transactional
    public FlaggedMessage reviewFlag(User owner, Long roomId, Long flagId, ReviewDecision decision) {
        ChatRoom room = roomService.findRoom(roomId);
        roomService.requireOwner(room, owner);
        if (decision == null) {
            throw new BadRequestException("A decision is required: APPROVE, RESTORE or DELETE.");
        }

        FlaggedMessage flag = flaggedMessageRepository.findById(flagId)
                .orElseThrow(() -> new ResourceNotFoundException("Flag " + flagId + " does not exist!"));
        Message message = flag.getMessage();
        if (!message.getRoom().getRoomId().equals(roomId)) {
            throw new ResourceNotFoundException("Flag " + flagId + " does not exist!");
        }
        if (flag.getReviewStatus() != ReviewStatus.PENDING) {
            throw new BadRequestException("This flag has already been reviewed.");
        }

        if (decision == ReviewDecision.APPROVE) {
            flag.approve(owner);
            message.restore();
        } else if (decision == ReviewDecision.RESTORE) {
            flag.restore(owner);
            message.restore();
        } else {
            flag.delete(owner);
            message.markDeleted();
        }
        messageRepository.save(message);
        return flaggedMessageRepository.save(flag);
    }

    // The moderation log (use case: View Moderation Log). Owner only.
    // Pass a status such as PENDING to see only the flags that still need a decision.
    public List<FlaggedMessage> getModerationLog(User owner, Long roomId, ReviewStatus status) {
        ChatRoom room = roomService.findRoom(roomId);
        roomService.requireOwner(room, owner);
        if (status == null) {
            return flaggedMessageRepository.findByMessage_Room_RoomId(roomId);
        }
        return flaggedMessageRepository.findByMessage_Room_RoomIdAndReviewStatus(roomId, status);
    }

    private ModerationSetting getOrCreateSetting(ChatRoom room) {
        return settingRepository.findByRoom(room).orElseGet(() -> {
            ModerationSetting setting = new ModerationSetting();
            setting.setRoom(room);
            return settingRepository.save(setting);
        });
    }
}
