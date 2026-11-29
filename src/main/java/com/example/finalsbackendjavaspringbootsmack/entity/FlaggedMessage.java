package com.example.finalsbackendjavaspringbootsmack.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

// A message that was flagged as spam or abusive, and what the room owner decided about it.
@Entity
@Table(name = "flagged_messages")
public class FlaggedMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "flag_id")
    private Long flagId;

    // messages 1 -- 0..1 flagged_messages
    @OneToOne
    @JoinColumn(name = "message_id", nullable = false, unique = true)
    private Message message;

    // The owner who reviewed it. Empty until it is reviewed.
    @ManyToOne
    @JoinColumn(name = "reviewed_by")
    private User reviewedBy;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 7)
    private FlagReason reason;

    @Column(name = "confidence_score", nullable = false, precision = 4, scale = 3)
    private BigDecimal confidenceScore;

    @Enumerated(EnumType.STRING)
    @Column(name = "action_taken", nullable = false, length = 8)
    private ActionTaken actionTaken;

    @Enumerated(EnumType.STRING)
    @Column(name = "review_status", nullable = false, length = 8)
    private ReviewStatus reviewStatus = ReviewStatus.PENDING;

    @Column(name = "flagged_at", nullable = false)
    private LocalDateTime flaggedAt;

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    public FlaggedMessage() {
    }

    public void approve(User reviewer) {
        review(reviewer, ReviewStatus.APPROVED);
    }

    public void restore(User reviewer) {
        review(reviewer, ReviewStatus.RESTORED);
    }

    public void delete(User reviewer) {
        review(reviewer, ReviewStatus.DELETED);
    }

    private void review(User reviewer, ReviewStatus status) {
        this.reviewedBy = reviewer;
        this.reviewStatus = status;
        this.reviewedAt = LocalDateTime.now();
    }

    public Long getFlagId() {
        return flagId;
    }

    public void setFlagId(Long flagId) {
        this.flagId = flagId;
    }

    public Message getMessage() {
        return message;
    }

    public void setMessage(Message message) {
        this.message = message;
    }

    public User getReviewedBy() {
        return reviewedBy;
    }

    public void setReviewedBy(User reviewedBy) {
        this.reviewedBy = reviewedBy;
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

    public ActionTaken getActionTaken() {
        return actionTaken;
    }

    public void setActionTaken(ActionTaken actionTaken) {
        this.actionTaken = actionTaken;
    }

    public ReviewStatus getReviewStatus() {
        return reviewStatus;
    }

    public void setReviewStatus(ReviewStatus reviewStatus) {
        this.reviewStatus = reviewStatus;
    }

    public LocalDateTime getFlaggedAt() {
        return flaggedAt;
    }

    public void setFlaggedAt(LocalDateTime flaggedAt) {
        this.flaggedAt = flaggedAt;
    }

    public LocalDateTime getReviewedAt() {
        return reviewedAt;
    }

    public void setReviewedAt(LocalDateTime reviewedAt) {
        this.reviewedAt = reviewedAt;
    }
}
