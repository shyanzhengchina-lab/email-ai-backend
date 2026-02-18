package com.emailai.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class EmailResponse {
    private Long id;
    private String messageId;
    private String subject;
    private String fromAddress;
    private String toAddress;
    private String content;
    private LocalDateTime receivedDate;
    private Boolean isRead;
    private Boolean hasAttachments;
    private String aiSummary;
    private String aiTasks;
    private String aiSentiment;
    private String aiSuggestedReply;
    private String aiCategory;
    private Integer aiPriority;
    private Boolean aiProcessed;
}
