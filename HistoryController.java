package com.chat.controller;

import com.chat.entity.ChatMessage;
import com.chat.repository.ChatMessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api")
public class HistoryController {

    @Autowired
    private ChatMessageRepository messageRepository;

    @GetMapping("/history")
    public List<ChatMessage> getHistory() {
        return messageRepository.findLatest100Messages();
    }
}