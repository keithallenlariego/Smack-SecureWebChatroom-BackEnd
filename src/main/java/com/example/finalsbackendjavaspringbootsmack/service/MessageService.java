package com.example.finalsbackendjavaspringbootsmack.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.finalsbackendjavaspringbootsmack.entity.ChatRoom;
import com.example.finalsbackendjavaspringbootsmack.entity.Message;
import com.example.finalsbackendjavaspringbootsmack.entity.MessageStatus;
import com.example.finalsbackendjavaspringbootsmack.entity.User;
import com.example.finalsbackendjavaspringbootsmack.exception.BadRequestException;
import com.example.finalsbackendjavaspringbootsmack.exception.ForbiddenException;
import com.example.finalsbackendjavaspringbootsmack.repository.MessageRepository;

// Follows the Send Message activity diagram. Messages are read with normal requests,
// so there is no broadcast to other members in real time yet.
@Service
public class MessageService {

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private RoomService roomService;

    @Autowired
    private MembershipService membershipService;

    // C - Send a message (use case: Send Message, which includes Verify Room Access)
    public Message sendMessage(User user, Long roomId, String text) {
        ChatRoom room = roomService.findRoom(roomId);

        // Is the user an authorized member of the room?
        if (!membershipService.isAuthorized(user, room)) {
            throw new ForbiddenException("You are not a member of this room.");
        }
        // Message empty or invalid?
        if (text == null || text.isBlank()) {
            throw new BadRequestException("Message cannot be empty.");
        }

        Message message = new Message();
        message.setRoom(room);
        message.setSender(user);
        message.setContent(text.trim());
        message.setStatus(MessageStatus.VISIBLE);
        message.setSentAt(LocalDateTime.now());
        return messageRepository.save(message);
    }

    // R - Chat history, oldest first (use case: View Chat History, which includes Verify Room Access).
    // Hidden messages are only shown to the room owner. Deleted messages are never shown.
    public List<Message> getHistory(User user, Long roomId) {
        ChatRoom room = roomService.findRoom(roomId);
        if (!membershipService.isAuthorized(user, room)) {
            throw new ForbiddenException("You are not a member of this room.");
        }

        List<MessageStatus> shown = roomService.isOwner(room, user)
                ? List.of(MessageStatus.VISIBLE, MessageStatus.HIDDEN)
                : List.of(MessageStatus.VISIBLE);
        return messageRepository.findByRoom_RoomIdAndStatusInOrderBySentAtAsc(roomId, shown);
    }
}
