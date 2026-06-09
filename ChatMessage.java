package com.chat.entity;

import lombok.Data;
import javax.persistence.*;
import java.util.Date;

@Data
@Entity
@Table(name = "chat_message")
public class ChatMessage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nickname;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String message;

    @Column(name = "send_time", nullable = false)
    private Date sendTime;

    // 类型：CHAT（普通消息）或 SYSTEM（系统提示）
    @Column(nullable = false)
    private String type;
}