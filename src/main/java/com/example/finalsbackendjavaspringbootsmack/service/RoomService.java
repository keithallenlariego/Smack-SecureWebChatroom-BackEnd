package com.example.finalsbackendjavaspringbootsmack.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.finalsbackendjavaspringbootsmack.dto.RoomRequest;
import com.example.finalsbackendjavaspringbootsmack.entity.ChatRoom;
import com.example.finalsbackendjavaspringbootsmack.entity.Role;
import com.example.finalsbackendjavaspringbootsmack.entity.RoomMembership;
import com.example.finalsbackendjavaspringbootsmack.entity.User;
import com.example.finalsbackendjavaspringbootsmack.entity.Visibility;
import com.example.finalsbackendjavaspringbootsmack.exception.BadRequestException;
import com.example.finalsbackendjavaspringbootsmack.exception.ForbiddenException;
import com.example.finalsbackendjavaspringbootsmack.exception.ResourceNotFoundException;
import com.example.finalsbackendjavaspringbootsmack.repository.ChatRoomRepository;
import com.example.finalsbackendjavaspringbootsmack.repository.FlaggedMessageRepository;
import com.example.finalsbackendjavaspringbootsmack.repository.MessageRepository;
import com.example.finalsbackendjavaspringbootsmack.repository.ModerationSettingRepository;
import com.example.finalsbackendjavaspringbootsmack.repository.RoomMembershipRepository;

@Service
public class RoomService {

    @Autowired
    private ChatRoomRepository chatRoomRepository;

    @Autowired
    private RoomMembershipRepository membershipRepository;

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private ModerationSettingRepository moderationSettingRepository;

    @Autowired
    private FlaggedMessageRepository flaggedMessageRepository;

    // C - Create (use case: Create Chat Room). The logged-in user becomes the owner.
    @Transactional
    public ChatRoom createRoom(User owner, RoomRequest request) {
        if (request.getName() == null || request.getName().isBlank()) {
            throw new BadRequestException("Room name is required.");
        }
        if (request.getName().trim().length() > 100) {
            throw new BadRequestException("Room name can be at most 100 characters.");
        }
        if (request.getDescription() != null && request.getDescription().length() > 255) {
            throw new BadRequestException("Description can be at most 255 characters.");
        }

        ChatRoom room = new ChatRoom();
        room.setOwner(owner);
        room.rename(request.getName());
        room.setDescription(request.getDescription());
        room.changeVisibility(request.getVisibility() == null ? Visibility.PRIVATE : request.getVisibility());
        room.setCreatedAt(LocalDateTime.now());
        ChatRoom savedRoom = chatRoomRepository.save(room);

        // The creator is the first member, with the OWNER role.
        RoomMembership ownerMembership = new RoomMembership();
        ownerMembership.setRoom(savedRoom);
        ownerMembership.setUser(owner);
        ownerMembership.changeRole(Role.OWNER);
        ownerMembership.setJoinedAt(LocalDateTime.now());
        membershipRepository.save(ownerMembership);

        return savedRoom;
    }

    // R - Read. Shows public rooms plus the rooms the user belongs to.
    // With joinedOnly = true it only shows the rooms the user belongs to.
    public List<ChatRoom> getRooms(User user, boolean joinedOnly) {
        Set<Long> joinedRoomIds = new HashSet<>();
        for (RoomMembership membership : membershipRepository.findByUser_UserId(user.getUserId())) {
            joinedRoomIds.add(membership.getRoom().getRoomId());
        }
        List<ChatRoom> result = new ArrayList<>();
        for (ChatRoom room : chatRoomRepository.findAll()) {
            boolean joined = joinedRoomIds.contains(room.getRoomId());
            boolean visible = joined || room.getVisibility() == Visibility.PUBLIC;
            if (joinedOnly ? joined : visible) {
                result.add(room);
            }
        }
        return result;
    }

    // R - Read one room. A private room is closed to people who are not in it (the Access Denied screen).
    public ChatRoom getRoom(User user, Long id) {
        ChatRoom room = findRoom(id);
        if (!canAccess(user, room)) {
            throw new ForbiddenException("This room is private.");
        }
        return room;
    }

    // U - Update (use case: Update / Delete Room). Owner only.
    public ChatRoom updateRoom(Long id, User owner, RoomRequest request) {
        ChatRoom room = findRoom(id);
        requireOwner(room, owner);

        if (request.getName() != null) {
            if (request.getName().isBlank() || request.getName().trim().length() > 100) {
                throw new BadRequestException("Room name must be 1 to 100 characters.");
            }
            room.rename(request.getName());
        }
        if (request.getDescription() != null) {
            if (request.getDescription().length() > 255) {
                throw new BadRequestException("Description can be at most 255 characters.");
            }
            room.setDescription(request.getDescription());
        }
        if (request.getVisibility() != null) {
            room.changeVisibility(request.getVisibility());
        }
        return chatRoomRepository.save(room);
    }

    // D - Delete (use case: Update / Delete Room). Owner only. Everything inside the room goes too.
    @Transactional
    public String deleteRoom(Long id, User owner) {
        ChatRoom room = findRoom(id);
        requireOwner(room, owner);
        flaggedMessageRepository.deleteByMessage_Room(room);
        messageRepository.deleteByRoom(room);
        moderationSettingRepository.deleteByRoom(room);
        membershipRepository.deleteByRoom(room);
        chatRoomRepository.delete(room);
        return "Room " + id + " is successfully deleted!";
    }

    // ----- Helpers shared with the other services -----

    public ChatRoom findRoom(Long id) {
        return chatRoomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room " + id + " does not exist!"));
    }

    public boolean canAccess(User user, ChatRoom room) {
        if (room.getVisibility() == Visibility.PUBLIC) {
            return true;
        }
        return membershipRepository.existsByRoomAndUser(room, user);
    }

    public boolean isOwner(ChatRoom room, User user) {
        return membershipRepository.findByRoomAndUser(room, user).map(RoomMembership::isOwner).orElse(false);
    }

    public void requireOwner(ChatRoom room, User user) {
        if (!isOwner(room, user)) {
            throw new ForbiddenException("Only the room owner can do this.");
        }
    }
}
