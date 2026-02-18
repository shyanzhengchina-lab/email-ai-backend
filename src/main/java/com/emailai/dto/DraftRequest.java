package com.emailai.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DraftRequest {
    @NotNull(message = "账户ID不能为空")
    private Long accountId;

    private String toAddress;
    private String ccAddress;
    private String bccAddress;
    private String subject;
    private String content;
}
