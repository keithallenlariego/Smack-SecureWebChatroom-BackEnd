package com.example.finalsbackendjavaspringbootsmack.dto;

// The JSON body of POST /api/rooms/{roomId}/messages
public class MessageRequest {

    private String content;

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
