package com.emailai.dto;

import lombok.Data;

import java.util.List;

@Data
public class SendEmailRequest {
    private String to;
    private String cc;
    private String bcc;
    private String subject;
    private String body;
    private List<Long> attachmentIds;
}
