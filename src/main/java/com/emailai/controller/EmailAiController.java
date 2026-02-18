package com.emailai.controller;

import com.emailai.dto.ApiResponse;
import com.emailai.model.Email;
import com.emailai.model.EmailAccount;
import com.emailai.repository.EmailAccountRepository;
import com.emailai.repository.EmailRepository;
import com.emailai.service.EmailAiService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class EmailAiController {

    private final EmailAiService emailAiService;
    private final EmailRepository emailRepository;
    private final EmailAccountRepository accountRepository;

    @PostMapping("/analyze/{emailId}")
    public ApiResponse<Void> analyzeEmail(@PathVariable Long emailId) {
        try {
            Email email = emailRepository.findById(emailId)
                    .orElseThrow(() -> new RuntimeException("邮件不存在"));
            emailAiService.analyzeEmail(email);
            return ApiResponse.success("AI 分析任务已启动", null);
        } catch (Exception e) {
            return ApiResponse.error("分析失败: " + e.getMessage());
        }
    }

    @PostMapping("/reanalyze/{emailId}")
    public ApiResponse<Void> reanalyzeEmail(@PathVariable Long emailId) {
        try {
            emailAiService.reanalyzeEmail(emailId);
            return ApiResponse.success("重新分析任务已启动", null);
        } catch (Exception e) {
            return ApiResponse.error("重新分析失败: " + e.getMessage());
        }
    }

    @PostMapping("/batch-analyze")
    public ApiResponse<Void> batchAnalyzeUnprocessed(@RequestParam Long accountId) {
        try {
            EmailAccount account = accountRepository.findById(accountId)
                    .orElseThrow(() -> new RuntimeException("账号不存在"));

            List<Email> unprocessedEmails = emailRepository.findByAccountAndAiProcessedFalse(account);

            if (unprocessedEmails.isEmpty()) {
                return ApiResponse.success("没有待处理的邮件", null);
            }

            emailAiService.batchAnalyzeEmails(unprocessedEmails);
            return ApiResponse.success("批量分析任务已启动，共 " + unprocessedEmails.size() + " 封邮件", null);

        } catch (Exception e) {
            return ApiResponse.error("批量分析失败: " + e.getMessage());
        }
    }

    @GetMapping("/stats/{accountId}")
    public ApiResponse<AiStats> getAiStats(@PathVariable Long accountId) {
        try {
            EmailAccount account = accountRepository.findById(accountId)
                    .orElseThrow(() -> new RuntimeException("账号不存在"));

            List<Email> allEmails = emailRepository.findByAccountOrderByReceivedDateDesc(account);
            long totalEmails = allEmails.size();
            long processedEmails = allEmails.stream().filter(Email::getAiProcessed).count();
            long unprocessedEmails = totalEmails - processedEmails;

            long positiveEmails = allEmails.stream()
                    .filter(e -> "积极".equals(e.getAiSentiment()))
                    .count();
            long negativeEmails = allEmails.stream()
                    .filter(e -> "消极".equals(e.getAiSentiment()))
                    .count();
            long urgentEmails = allEmails.stream()
                    .filter(e -> "紧急".equals(e.getAiSentiment()))
                    .count();

            AiStats stats = new AiStats(
                    totalEmails,
                    processedEmails,
                    unprocessedEmails,
                    positiveEmails,
                    negativeEmails,
                    urgentEmails
            );

            return ApiResponse.success(stats);

        } catch (Exception e) {
            return ApiResponse.error("获取统计失败: " + e.getMessage());
        }
    }

    public record AiStats(
            long totalEmails,
            long processedEmails,
            long unprocessedEmails,
            long positiveEmails,
            long negativeEmails,
            long urgentEmails
    ) {}
}
