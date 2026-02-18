package com.emailai.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "emails")
@Data
public class Email {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "message_id", unique = true)
    private String messageId;

    @ManyToOne
    @JoinColumn(name = "account_id", nullable = false)
    private EmailAccount account;

    @Column(nullable = false)
    private String subject;

    @Column(name = "from_address")
    private String fromAddress;

    @Column(name = "to_address")
    private String toAddress;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(name = "received_date")
    private LocalDateTime receivedDate;

    @Column(name = "is_read")
    private Boolean isRead = false;

    @Column(name = "has_attachments")
    private Boolean hasAttachments = false;

    @Column(name = "ai_summary", columnDefinition = "TEXT")
    private String aiSummary;

    @Column(name = "ai_tasks", columnDefinition = "TEXT")
    private String aiTasks;

    @Column(name = "ai_sentiment")
    private String aiSentiment;

    @Column(name = "ai_suggested_reply", columnDefinition = "TEXT")
    private String aiSuggestedReply;

    @Column(name = "ai_category")
    private String aiCategory;

    @Column(name = "ai_priority")
    private Integer aiPriority;

    @Column(name = "ai_processed")
    private Boolean aiProcessed = false;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
