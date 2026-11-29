package com.example.finalsbackendjavaspringbootsmack.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.finalsbackendjavaspringbootsmack.dto.MemberRequest;
import com.example.finalsbackendjavaspringbootsmack.dto.RoleRequest;
import com.example.finalsbackendjavaspringbootsmack.entity.RoomMembership;
import com.example.finalsbackendjavaspringbootsmack.entity.User;
import com.example.finalsbackendjavaspringbootsmack.service.MembershipService;

@RestController
@RequestMapping("/api/rooms/{roomId}/members")
public class MembershipController {

    @Autowired
    private MembershipService membershipService;

    // C - Join. Send no body to join yourself, or {"userId": 2} when the owner adds someone.
    @PostMapping
    public RoomMembership joinRoom(@RequestAttribute("currentUser") User currentUser,
            @PathVariable("roomId") Long roomId, @RequestBody(required = false) MemberRequest request) {
        Long targetUserId = request == null ? null : request.getUserId();
        return membershipService.joinRoom(currentUser, roomId, targetUserId);
    }

    // R - Member list
    @GetMapping
    public List<RoomMembership> listMembers(@RequestAttribute("currentUser") User currentUser,
            @PathVariable("roomId") Long roomId) {
        return membershipService.listMembers(currentUser, roomId);
    }

    // U - Change a member's role (owner only)
    @PutMapping("/{userId}")
    public RoomMembership changeRole(@RequestAttribute("currentUser") User currentUser,
            @PathVariable("roomId") Long roomId, @PathVariable("userId") Long userId,
            @RequestBody RoleRequest request) {
        return membershipService.changeRole(currentUser, roomId, userId, request.getRole());
    }

    // D - Leave the room (your own id) or remove a member (owner only)
    @DeleteMapping("/{userId}")
    public String removeOrLeave(@RequestAttribute("currentUser") User currentUser,
            @PathVariable("roomId") Long roomId, @PathVariable("userId") Long userId) {
        if (currentUser.getUserId().equals(userId)) {
            membershipService.leaveRoom(currentUser, roomId);
            return "You left the room.";
        }
        membershipService.removeMember(currentUser, roomId, userId);
        return "Member " + userId + " is removed from the room.";
    }
}
