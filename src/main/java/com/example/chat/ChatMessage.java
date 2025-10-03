package com.example.chat;

public class ChatMessage {

    public MessageType type;
    public String name;
    public String text;
    public String color;
    public boolean system;
    public String time;
    public String password;

    public ChatMessage() {
    }

    public static ChatMessage joinError(String msg) {
        ChatMessage m = new ChatMessage();
        m.type = MessageType.JOIN_ERROR;
        m.text = msg;
        m.system = true;
        return m;
    }
}