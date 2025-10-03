package com.example.chat;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class ChatHandler extends TextWebSocketHandler {
    private final ObjectMapper om = new ObjectMapper();

    private static final String PASSWORD = "e929294fd5984fbd1cbc069a2c38b60f1600acf7";
    //    private static final String[] COLORS = new String[]{"#353a37"};
    private static final String[] COLORS = new String[]{
            "#FF6B6B", "#4D96FF", "#6BCB77", "#FFD93D", "#B980F0",
            "#00C2A8", "#FF7B54", "#7353BA", "#00A7D1", "#F06595"
    };

    private final Map<String, String> sessionToName = new ConcurrentHashMap<>();
    private final Map<String, String> nameToColor = new ConcurrentHashMap<>();
    private final Map<String, Long> lastPasswordAttempt = new ConcurrentHashMap<>();
    private final Set<WebSocketSession> sessions = ConcurrentHashMap.newKeySet();

    private String getRandomColor() {
        Set<String> used = new HashSet<>(nameToColor.values());
        List<String> available = new ArrayList<>();
        for (String c : COLORS) if (!used.contains(c)) available.add(c);
        if (available.isEmpty()) return COLORS[new Random().nextInt(COLORS.length)];
        return available.get(new Random().nextInt(available.size()));
    }

    private String now() {
        return LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        sessions.add(session);
    }

    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        ChatMessage msg = om.readValue(message.getPayload(), ChatMessage.class);
        if (msg.type == MessageType.JOIN) {
            handleJoin(session, msg);
        } else if (msg.type == MessageType.CHAT_MESSAGE) {
            handleChat(session, msg);
        }
    }

    private void handleJoin(WebSocketSession session, ChatMessage join) throws Exception {
        long nowMs = System.currentTimeMillis();
        Long last = lastPasswordAttempt.getOrDefault(session.getId(), 0L);
        if (nowMs - last < 1000) {
            session.sendMessage(new TextMessage(om.writeValueAsString(
                    ChatMessage.joinError("Thao tác quá nhanh. Vui lòng thử lại.")
            )));
            return;
        }
        lastPasswordAttempt.put(session.getId(), nowMs);

//        if (!PASSWORD.equals(join.password)) {
//            session.sendMessage(new TextMessage(om.writeValueAsString(
//                    ChatMessage.joinError("Mật khẩu sai!")
//            )));
//            return;
//        }
        if (sessionToName.containsValue(join.name)) {
            session.sendMessage(new TextMessage(om.writeValueAsString(
                    ChatMessage.joinError("Tên đã được sử dụng!")
            )));
            return;
        }

        sessionToName.put(session.getId(), join.name);
        nameToColor.put(join.name, getRandomColor());

        ChatMessage sys = new ChatMessage();
        sys.type = MessageType.CHAT_MESSAGE;
        sys.system = true;
        sys.color = "#2ecc71";
        sys.text = join.name + " \u0111\u00E3 tham gia!";   // đã tham gia
        sys.time = now();
        broadcast(sys);
        updateUsers();
    }

    private void handleChat(WebSocketSession session, ChatMessage cm) throws Exception {
        String name = sessionToName.get(session.getId());
        if (name == null) return;

        ChatMessage out = new ChatMessage();
        out.type = MessageType.CHAT_MESSAGE;
        out.system = false;
        out.name = name;
        out.text = cm.text;
        out.color = nameToColor.get(name);
        out.time = now();

        broadcast(out);
    }

    private void updateUsers() throws Exception {
        ChatMessage u = new ChatMessage();
        u.type = MessageType.UPDATE_USERS;
        u.system = true;
        u.text = String.join("||", sessionToName.values());
        broadcast(u);
    }

    private void broadcast(ChatMessage m) throws Exception {
        String json = om.writeValueAsString(m);
        for (WebSocketSession s : sessions) {
            if (s.isOpen()) s.sendMessage(new TextMessage(json));
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        String name = sessionToName.remove(session.getId());
        sessions.remove(session);
        if (name != null) {
            nameToColor.remove(name);
            ChatMessage sys = new ChatMessage();
            sys.type = MessageType.CHAT_MESSAGE;
            sys.system = true;
            sys.color = "#e74c3c";
            sys.text = name + " \u0111\u00E3 r\u1EDDi kh\u1ECFi"; // đã rời khỏi
            sys.time = now();
            broadcast(sys);
            updateUsers();
        }
    }
}