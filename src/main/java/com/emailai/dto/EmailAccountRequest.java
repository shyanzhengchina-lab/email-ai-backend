package com.emailai.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class EmailAccountRequest {

    @NotBlank(message = "邮箱地址不能为空")
    @Email(message = "邮箱格式不正确")
    private String email;

    @NotBlank(message = "授权码不能为空")
    private String authCode;

    private String imapHost;
    private Integer imapPort;
    private String smtpHost;
    private Integer smtpPort;
}
