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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.finalsbackendjavaspringbootsmack.dto.RoomRequest;
import com.example.finalsbackendjavaspringbootsmack.entity.ChatRoom;
import com.example.finalsbackendjavaspringbootsmack.entity.User;
import com.example.finalsbackendjavaspringbootsmack.service.RoomService;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    @Autowired
    private RoomService roomService;

    // C - Create
    @PostMapping
    public ChatRoom createRoom(@RequestAttribute("currentUser") User currentUser, @RequestBody RoomRequest request) {
        return roomService.createRoom(currentUser, request);
    }

    // R - Read (GET /api/rooms, or GET /api/rooms?joined=true for only your rooms)
    @GetMapping
    public List<ChatRoom> getRooms(@RequestAttribute("currentUser") User currentUser,
            @RequestParam(name = "joined", defaultValue = "false") boolean joined) {
        return roomService.getRooms(currentUser, joined);
    }

    @GetMapping("/{id}")
    public ChatRoom getRoom(@RequestAttribute("currentUser") User currentUser, @PathVariable("id") Long id) {
        return roomService.getRoom(currentUser, id);
    }

    // U - Update
    @PutMapping("/{id}")
    public ChatRoom updateRoom(@RequestAttribute("currentUser") User currentUser, @PathVariable("id") Long id,
            @RequestBody RoomRequest request) {
        return roomService.updateRoom(id, currentUser, request);
    }

    // D - Delete
    @DeleteMapping("/{id}")
    public String deleteRoom(@RequestAttribute("currentUser") User currentUser, @PathVariable("id") Long id) {
        return roomService.deleteRoom(id, currentUser);
    }
}
