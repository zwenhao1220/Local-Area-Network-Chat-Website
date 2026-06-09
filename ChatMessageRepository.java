package com.chat.repository;

import com.chat.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    // 获取最近100条消息（按时间升序）
    @Query("SELECT m FROM ChatMessage m ORDER BY m.sendTime ASC")
    List<ChatMessage> findLatest100Messages();
}