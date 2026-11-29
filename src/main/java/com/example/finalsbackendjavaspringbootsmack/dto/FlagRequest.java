package com.example.finalsbackendjavaspringbootsmack.dto;

import java.math.BigDecimal;
import com.example.finalsbackendjavaspringbootsmack.entity.FlagReason;

// The JSON body of POST /api/rooms/{roomId}/flags
public class FlagRequest {

    private Long messageId;
    private FlagReason reason;
    private BigDecimal confidenceScore;

    public Long getMessageId() {
        return messageId;
    }

    public void setMessageId(Long messageId) {
        this.messageId = messageId;
    }

    public FlagReason getReason() {
        return reason;
    }

    public void setReason(FlagReason reason) {
        this.reason = reason;
    }

    public BigDecimal getConfidenceScore() {
        return confidenceScore;
    }

    public void setConfidenceScore(BigDecimal confidenceScore) {
        this.confidenceScore = confidenceScore;
    }
}
