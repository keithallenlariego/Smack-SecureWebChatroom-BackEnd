package com.example.finalsbackendjavaspringbootsmack.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.finalsbackendjavaspringbootsmack.entity.ChatRoom;
import com.example.finalsbackendjavaspringbootsmack.entity.Message;
import com.example.finalsbackendjavaspringbootsmack.entity.MessageStatus;
import com.example.finalsbackendjavaspringbootsmack.entity.User;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    List<Message> findByRoom_RoomIdAndStatusInOrderBySentAtAsc(Long roomId, List<MessageStatus> statuses);

    void deleteByRoom(ChatRoom room);

    void deleteBySender(User sender);
}
