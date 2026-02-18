package com.emailai.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class AdvancedSearchRequest {
    private String keyword;
    private String fromAddress;
    private String toAddress;
    private String subject;
    private List<String> categories;
    private Integer minPriority;
    private Integer maxPriority;
    private Boolean isRead;
    private Boolean hasAttachment;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private int page = 0;
    private int size = 20;
}
