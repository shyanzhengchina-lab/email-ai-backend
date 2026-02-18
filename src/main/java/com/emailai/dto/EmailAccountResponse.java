package com.emailai.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class EmailAccountResponse {
    private Long id;
    private String email;
    private String imapHost;
    private Integer imapPort;
    private String smtpHost;
    private Integer smtpPort;
    private LocalDateTime lastSyncTime;
    private LocalDateTime createdAt;
}
