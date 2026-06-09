package com.chat.handler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.chat.entity.ChatMessage;
import com.chat.repository.ChatMessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ChatWebSocketHandler extends TextWebSocketHandler {

    // 存储在线用户： sessionId -> (WebSocketSession, 昵称)
    private final Map<String, WebSocketSession> sessionMap = new ConcurrentHashMap<>();
    private final Map<String, String> sessionNicknameMap = new ConcurrentHashMap<>();

    @Autowired
    private ChatMessageRepository messageRepository;

    /**
     * 连接建立后
     */
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        // 从URL参数中获取昵称，如 ws://ip:8080/ws?nickname=张三
        String nickname = session.getUri().getQuery().split("=")[1];
        if (nickname == null || nickname.trim().isEmpty()) {
            session.close(CloseStatus.BAD_DATA);
            return;
        }
        nickname = nickname.trim();
        // 存储会话
        sessionMap.put(session.getId(), session);
        sessionNicknameMap.put(session.getId(), nickname);

        // 保存系统上线消息到数据库
        ChatMessage sysMsg = new ChatMessage();
        sysMsg.setNickname("系统");
        sysMsg.setMessage(nickname + " 加入了聊天室");
        sysMsg.setSendTime(new Date());
        sysMsg.setType("SYSTEM");
        messageRepository.save(sysMsg);

        // 广播上线通知（给所有人，包括自己）
        broadcastSystemMessage(nickname + " 加入了聊天室", new Date());

        // 广播更新后的在线用户列表
        broadcastOnlineUsers();
    }

    /**
     * 接收客户端消息
     */
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload();
        JSONObject json = JSON.parseObject(payload);
        String type = json.getString("type");

        if ("CHAT".equals(type)) {
            String msgContent = json.getString("message");
            String nickname = sessionNicknameMap.get(session.getId());
            Date now = new Date();

            // 保存聊天记录
            ChatMessage chatMsg = new ChatMessage();
            chatMsg.setNickname(nickname);
            chatMsg.setMessage(msgContent);
            chatMsg.setSendTime(now);
            chatMsg.setType("CHAT");
            messageRepository.save(chatMsg);

            // 广播给所有人
            JSONObject broadcast = new JSONObject();
            broadcast.put("type", "CHAT");
            broadcast.put("nickname", nickname);
            broadcast.put("message", msgContent);
            broadcast.put("time", now.getTime());
            broadcast.put("timeStr", String.format("%tH:%<tM:%<tS", now));

            for (WebSocketSession s : sessionMap.values()) {
                s.sendMessage(new TextMessage(broadcast.toJSONString()));
            }
        }
    }

    /**
     * 连接关闭后
     */
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        String nickname = sessionNicknameMap.remove(session.getId());
        if (nickname != null) {
            sessionMap.remove(session.getId());

            // 保存系统离开消息
            ChatMessage sysMsg = new ChatMessage();
            sysMsg.setNickname("系统");
            sysMsg.setMessage(nickname + " 离开了聊天室");
            sysMsg.setSendTime(new Date());
            sysMsg.setType("SYSTEM");
            messageRepository.save(sysMsg);

            // 广播离开通知
            broadcastSystemMessage(nickname + " 离开了聊天室", new Date());

            // 刷新在线列表
            broadcastOnlineUsers();
        }
    }

    /**
     * 广播系统消息
     */
    private void broadcastSystemMessage(String content, Date time) throws IOException {
        JSONObject sys = new JSONObject();
        sys.put("type", "SYSTEM");
        sys.put("message", content);
        sys.put("time", time.getTime());
        sys.put("timeStr", String.format("%tH:%<tM:%<tS", time));

        for (WebSocketSession s : sessionMap.values()) {
            s.sendMessage(new TextMessage(sys.toJSONString()));
        }
    }

    /**
     * 广播在线用户列表
     */
    private void broadcastOnlineUsers() throws IOException {
        JSONObject listMsg = new JSONObject();
        listMsg.put("type", "ONLINE_LIST");
        listMsg.put("users", sessionNicknameMap.values());

        for (WebSocketSession s : sessionMap.values()) {
            s.sendMessage(new TextMessage(listMsg.toJSONString()));
        }
    }
}