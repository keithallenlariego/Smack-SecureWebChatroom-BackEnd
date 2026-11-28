package com.example.finalsbackendjavaspringbootsmack.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.finalsbackendjavaspringbootsmack.dto.ProfileRequest;
import com.example.finalsbackendjavaspringbootsmack.entity.User;
import com.example.finalsbackendjavaspringbootsmack.service.UserService;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    // R - The logged-in user (use case: Manage Profile and Dashboard)
    @GetMapping("/me")
    public User getMe(@RequestAttribute("currentUser") User currentUser) {
        return currentUser;
    }

    // U - Update profile and dashboard settings
    @PutMapping("/me")
    public User updateMe(@RequestAttribute("currentUser") User currentUser, @RequestBody ProfileRequest request) {
        return userService.updateProfile(currentUser, request);
    }

    // D - Delete account
    @DeleteMapping("/me")
    public String deleteMe(@RequestAttribute("currentUser") User currentUser) {
        return userService.deleteAccount(currentUser);
    }

    // R - Any user's public profile
    @GetMapping("/{id}")
    public User getUser(@PathVariable("id") Long id) {
        return userService.getUserById(id);
    }
}
