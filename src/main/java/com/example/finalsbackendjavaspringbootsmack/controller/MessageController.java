package com.example.finalsbackendjavaspringbootsmack.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.finalsbackendjavaspringbootsmack.dto.MessageRequest;
import com.example.finalsbackendjavaspringbootsmack.entity.Message;
import com.example.finalsbackendjavaspringbootsmack.entity.User;
import com.example.finalsbackendjavaspringbootsmack.service.MessageService;

@RestController
@RequestMapping("/api/rooms/{roomId}/messages")
public class MessageController {

    @Autowired
    private MessageService messageService;

    // C - Send a message
    @PostMapping
    public Message sendMessage(@RequestAttribute("currentUser") User currentUser,
            @PathVariable("roomId") Long roomId, @RequestBody MessageRequest request) {
        return messageService.sendMessage(currentUser, roomId, request.getContent());
    }

    // R - Chat history
    @GetMapping
    public List<Message> getHistory(@RequestAttribute("currentUser") User currentUser,
            @PathVariable("roomId") Long roomId) {
        return messageService.getHistory(currentUser, roomId);
    }
}
