package com.emailai.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DraftResponse {
    private Long id;
    private Long accountId;
    private String toAddress;
    private String ccAddress;
    private String bccAddress;
    private String subject;
    private String content;
    private LocalDateTime savedDate;
    private LocalDateTime updatedAt;
}
