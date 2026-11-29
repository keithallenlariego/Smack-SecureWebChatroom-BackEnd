package com.example.finalsbackendjavaspringbootsmack.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.finalsbackendjavaspringbootsmack.entity.ChatRoom;
import com.example.finalsbackendjavaspringbootsmack.entity.Role;
import com.example.finalsbackendjavaspringbootsmack.entity.RoomMembership;
import com.example.finalsbackendjavaspringbootsmack.entity.User;
import com.example.finalsbackendjavaspringbootsmack.exception.BadRequestException;
import com.example.finalsbackendjavaspringbootsmack.exception.ForbiddenException;
import com.example.finalsbackendjavaspringbootsmack.exception.ResourceNotFoundException;
import com.example.finalsbackendjavaspringbootsmack.repository.RoomMembershipRepository;
import com.example.finalsbackendjavaspringbootsmack.repository.UserRepository;

@Service
public class MembershipService {

    @Autowired
    private RoomMembershipRepository membershipRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoomService roomService;

    // Join a room (use case: Join Chat Room).
    // Anyone can join a public room. In a private room only the owner can add people.
    public RoomMembership joinRoom(User caller, Long roomId, Long targetUserId) {
        ChatRoom room = roomService.findRoom(roomId);

        User target = caller;
        if (targetUserId != null && !targetUserId.equals(caller.getUserId())) {
            roomService.requireOwner(room, caller);
            target = userRepository.findById(targetUserId)
                    .orElseThrow(() -> new ResourceNotFoundException("User " + targetUserId + " does not exist!"));
        } else if (room.isPrivate()) {
            throw new ForbiddenException("This room is private. Ask the room owner to add you.");
        }

        if (membershipRepository.existsByRoomAndUser(room, target)) {
            throw new BadRequestException("That user is already in this room.");
        }

        RoomMembership membership = new RoomMembership();
        membership.setRoom(room);
        membership.setUser(target);
        membership.changeRole(Role.MEMBER);
        membership.setJoinedAt(LocalDateTime.now());
        return membershipRepository.save(membership);
    }

    // Leave a room (use case: Leave Chat Room)
    public void leaveRoom(User user, Long roomId) {
        ChatRoom room = roomService.findRoom(roomId);
        RoomMembership membership = membershipRepository.findByRoomAndUser(room, user)
                .orElseThrow(() -> new ResourceNotFoundException("You are not in this room."));

        if (membership.isOwner()) {
            throw new BadRequestException("An owner cannot leave the room. Delete the room instead.");
        }
        membershipRepository.delete(membership);
    }

    // Remove a member (use case: Manage Member Access). Owner only.
    public void removeMember(User owner, Long roomId, Long targetUserId) {
        ChatRoom room = roomService.findRoom(roomId);
        roomService.requireOwner(room, owner);
        RoomMembership membership = findMembership(room, targetUserId);
        requireNotCreator(room, targetUserId);
        membershipRepository.delete(membership);
    }

    // Change a member's role (use case: Manage Member Access). Owner only.
    public RoomMembership changeRole(User owner, Long roomId, Long targetUserId, Role role) {
        ChatRoom room = roomService.findRoom(roomId);
        roomService.requireOwner(room, owner);
        if (role == null) {
            throw new BadRequestException("A role is required: OWNER or MEMBER.");
        }
        RoomMembership membership = findMembership(room, targetUserId);
        requireNotCreator(room, targetUserId);
        membership.changeRole(role);
        return membershipRepository.save(membership);
    }

    // Member list (use case: View Member List). Members only.
    public List<RoomMembership> listMembers(User user, Long roomId) {
        ChatRoom room = roomService.findRoom(roomId);
        if (!isAuthorized(user, room)) {
            throw new ForbiddenException("You are not a member of this room.");
        }
        return membershipRepository.findByRoom_RoomId(roomId);
    }

    // Verify Room Access (use case): is this user a member of this room?
    public boolean isAuthorized(User user, ChatRoom room) {
        return membershipRepository.existsByRoomAndUser(room, user);
    }

    private RoomMembership findMembership(ChatRoom room, Long userId) {
        User target = new User();
        target.setUserId(userId);
        return membershipRepository.findByRoomAndUser(room, target)
                .orElseThrow(() -> new ResourceNotFoundException("User " + userId + " is not in this room."));
    }

    // The person who created the room always stays its owner.
    private void requireNotCreator(ChatRoom room, Long userId) {
        if (room.getOwner().getUserId().equals(userId)) {
            throw new BadRequestException("The person who created the room cannot be changed or removed.");
        }
    }
}
