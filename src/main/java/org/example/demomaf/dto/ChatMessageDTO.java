package org.example.demomaf.dto;

import java.time.LocalDateTime;

public class ChatMessageDTO {
    private Long id;
    private String senderName; // логін відправника
    private String text;

    private boolean system; // чи системне повідомлення

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSenderName() {
        return senderName;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }



    public boolean isSystem() {
        return system;
    }

    public void setSystem(boolean system) {
        this.system = system;
    }
}