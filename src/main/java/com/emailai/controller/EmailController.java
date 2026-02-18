package com.emailai.controller;

import com.emailai.dto.ApiResponse;
import com.emailai.dto.EmailResponse;
import com.emailai.dto.SendEmailRequest;
import com.emailai.model.Email;
import com.emailai.service.EmailService;
import com.emailai.service.EmailSendService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import javax.mail.MessagingException;
import java.util.List;

@RestController
@RequestMapping("/api/emails")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class EmailController {

    private final EmailService emailService;
    private final EmailSendService emailSendService;

    @GetMapping
    public ApiResponse<Page<EmailResponse>> getEmails(
            @RequestParam Long accountId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        try {
            Page<EmailResponse> emails = emailService.getEmailsByAccount(accountId, page, size);
            return ApiResponse.success(emails);
        } catch (Exception e) {
            return ApiResponse.error("获取邮件列表失败: " + e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ApiResponse<EmailResponse> getEmail(@PathVariable Long id) {
        try {
            EmailResponse email = emailService.getEmail(id);
            return ApiResponse.success(email);
        } catch (Exception e) {
            return ApiResponse.error("获取邮件失败: " + e.getMessage());
        }
    }

    @PutMapping("/{id}/read")
    public ApiResponse<Void> markAsRead(@PathVariable Long id) {
        try {
            emailService.markAsRead(id);
            return ApiResponse.success("标记成功", null);
        } catch (Exception e) {
            return ApiResponse.error("标记失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteEmail(@PathVariable Long id) {
        try {
            emailService.deleteEmail(id);
            return ApiResponse.success("删除成功", null);
        } catch (Exception e) {
            return ApiResponse.error("删除失败: " + e.getMessage());
        }
    }

    @GetMapping("/unread-count")
    public ApiResponse<Long> getUnreadCount(@RequestParam Long accountId) {
        try {
            long count = emailService.getUnreadCount(accountId);
            return ApiResponse.success(count);
        } catch (Exception e) {
            return ApiResponse.error("获取未读数失败: " + e.getMessage());
        }
    }

    @GetMapping("/by-category")
    public ApiResponse<List<EmailResponse>> getEmailsByCategory(
            @RequestParam Long accountId,
            @RequestParam String category) {
        try {
            List<EmailResponse> emails = emailService.getEmailsByCategory(accountId, category);
            return ApiResponse.success(emails);
        } catch (Exception e) {
            return ApiResponse.error("获取邮件失败: " + e.getMessage());
        }
    }

    @GetMapping("/by-priority")
    public ApiResponse<List<EmailResponse>> getEmailsByPriority(
            @RequestParam Long accountId,
            @RequestParam Integer minPriority) {
        try {
            List<EmailResponse> emails = emailService.getEmailsByPriority(accountId, minPriority);
            return ApiResponse.success(emails);
        } catch (Exception e) {
            return ApiResponse.error("获取邮件失败: " + e.getMessage());
        }
    }

    @PostMapping("/send")
    public ApiResponse<Email> sendEmail(
            @RequestBody SendEmailRequest request,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            Email email = emailSendService.sendEmail(request, username);
            return ApiResponse.success("邮件发送成功", email);
        } catch (MessagingException e) {
            return ApiResponse.error("邮件发送失败: " + e.getMessage());
        }
    }

    @PostMapping("/{id}/reply")
    public ApiResponse<Email> replyEmail(
            @PathVariable Long id,
            @RequestBody SendEmailRequest request,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            Email email = emailSendService.replyEmail(id, request, username);
            return ApiResponse.success("回复成功", email);
        } catch (MessagingException e) {
            return ApiResponse.error("回复失败: " + e.getMessage());
        }
    }

    @PostMapping("/{id}/forward")
    public ApiResponse<Email> forwardEmail(
            @PathVariable Long id,
            @RequestBody SendEmailRequest request,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            Email email = emailSendService.forwardEmail(id, request, username);
            return ApiResponse.success("转发成功", email);
        } catch (MessagingException e) {
            return ApiResponse.error("转发失败: " + e.getMessage());
        }
    }
}
