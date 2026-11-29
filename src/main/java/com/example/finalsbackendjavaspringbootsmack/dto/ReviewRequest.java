package com.example.finalsbackendjavaspringbootsmack.dto;

// The JSON body of PUT /api/rooms/{roomId}/flags/{flagId}
public class ReviewRequest {

    private ReviewDecision decision;

    public ReviewDecision getDecision() {
        return decision;
    }

    public void setDecision(ReviewDecision decision) {
        this.decision = decision;
    }
}
