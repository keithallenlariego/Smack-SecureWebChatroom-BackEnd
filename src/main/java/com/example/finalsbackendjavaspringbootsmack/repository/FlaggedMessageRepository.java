package com.example.finalsbackendjavaspringbootsmack.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.finalsbackendjavaspringbootsmack.entity.ChatRoom;
import com.example.finalsbackendjavaspringbootsmack.entity.FlaggedMessage;
import com.example.finalsbackendjavaspringbootsmack.entity.Message;
import com.example.finalsbackendjavaspringbootsmack.entity.ReviewStatus;
import com.example.finalsbackendjavaspringbootsmack.entity.User;

@Repository
public interface FlaggedMessageRepository extends JpaRepository<FlaggedMessage, Long> {

    List<FlaggedMessage> findByMessage_Room_RoomId(Long roomId);

    List<FlaggedMessage> findByMessage_Room_RoomIdAndReviewStatus(Long roomId, ReviewStatus reviewStatus);

    boolean existsByMessage(Message message);

    void deleteByMessage_Room(ChatRoom room);

    void deleteByMessage_Sender(User sender);
}
