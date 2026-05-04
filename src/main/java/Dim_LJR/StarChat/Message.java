package Dim_LJR.StarChat;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Message {
    private String sender;
    private String content;
    private LocalDateTime timestamp;
    private boolean isUser;

    public Message(String sender, String content, boolean isUser) {
        this.sender = sender;
        this.content = content;
        this.timestamp = LocalDateTime.now();
        this.isUser = isUser;
    }

    public String getSender() { return sender; }
    public String getContent() { return content; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public boolean isUser() { return isUser; }

    public String getFormattedTime() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        return timestamp.format(formatter);
    }
}