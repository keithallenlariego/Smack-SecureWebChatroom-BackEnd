package com.example.finalsbackendjavaspringbootsmack.dto;

// The JSON body of POST /api/rooms/{roomId}/members (userId is only needed when the owner adds someone)
public class MemberRequest {

    private Long userId;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}
