package com.example.finalsbackendjavaspringbootsmack.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.finalsbackendjavaspringbootsmack.entity.ChatRoom;
import com.example.finalsbackendjavaspringbootsmack.entity.RoomMembership;
import com.example.finalsbackendjavaspringbootsmack.entity.User;

@Repository
public interface RoomMembershipRepository extends JpaRepository<RoomMembership, Long> {

    List<RoomMembership> findByRoom_RoomId(Long roomId);

    List<RoomMembership> findByUser_UserId(Long userId);

    Optional<RoomMembership> findByRoomAndUser(ChatRoom room, User user);

    boolean existsByRoomAndUser(ChatRoom room, User user);

    void deleteByRoom(ChatRoom room);

    void deleteByUser(User user);

    Optional<RoomMembership> findByRoom_RoomIdAndUser_UserId(Long roomId, Long userId);
}
