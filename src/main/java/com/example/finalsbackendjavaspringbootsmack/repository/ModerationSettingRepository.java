package com.example.finalsbackendjavaspringbootsmack.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.finalsbackendjavaspringbootsmack.entity.ChatRoom;
import com.example.finalsbackendjavaspringbootsmack.entity.ModerationSetting;

@Repository
public interface ModerationSettingRepository extends JpaRepository<ModerationSetting, Long> {

    Optional<ModerationSetting> findByRoom(ChatRoom room);

    void deleteByRoom(ChatRoom room);
}
