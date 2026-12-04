package com.example.finalsbackendjavaspringbootsmack.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.finalsbackendjavaspringbootsmack.dto.ProfileRequest;
import com.example.finalsbackendjavaspringbootsmack.entity.User;
import com.example.finalsbackendjavaspringbootsmack.exception.BadRequestException;
import com.example.finalsbackendjavaspringbootsmack.exception.ResourceNotFoundException;
import com.example.finalsbackendjavaspringbootsmack.repository.ChatRoomRepository;
import com.example.finalsbackendjavaspringbootsmack.repository.FlaggedMessageRepository;
import com.example.finalsbackendjavaspringbootsmack.repository.MessageRepository;
import com.example.finalsbackendjavaspringbootsmack.repository.RoomMembershipRepository;
import com.example.finalsbackendjavaspringbootsmack.repository.UserRepository;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ChatRoomRepository chatRoomRepository;

    @Autowired
    private RoomMembershipRepository membershipRepository;

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private FlaggedMessageRepository flaggedMessageRepository;

    // R - Read any user's public profile
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User " + id + " does not exist!"));
    }

    // U - Update the logged-in user's profile and dashboard settings
    public User updateProfile(User user, ProfileRequest request) {
        if (request.getDisplayName() != null && request.getDisplayName().length() > 50) {
            throw new BadRequestException("Display name can be at most 50 characters.");
        }
        if (request.getBio() != null && request.getBio().length() > 255) {
            throw new BadRequestException("Bio can be at most 255 characters.");
        }
        

        if (request.getAccentColor() != null && request.getAccentColor().length() > 10) {
            throw new BadRequestException("Accent color can be at most 10 characters.");
        }
        if (request.getDefaultRoomView() != null
        && !request.getDefaultRoomView().equals("grid") && !request.getDefaultRoomView().equals("list")) {
            throw new BadRequestException("Room view must be grid or list.");
        }

        user.updateProfile(request.getDisplayName(), request.getBio());
        user.updateDashboardSettings(request.getAccentColor(), request.getDefaultRoomView(), request.getShowFlaggedCount());
        return userRepository.save(user);
    }

    // D - Delete the logged-in user's account
    @Transactional
    public String deleteAccount(User user) {
        if (chatRoomRepository.existsByOwner(user)) {
            throw new BadRequestException("Delete the rooms you own before deleting your account.");
        }
        flaggedMessageRepository.deleteByMessage_Sender(user);
        messageRepository.deleteBySender(user);
        membershipRepository.deleteByUser(user);
        userRepository.delete(user);
        return "Your account is successfully deleted!";
    }
}
