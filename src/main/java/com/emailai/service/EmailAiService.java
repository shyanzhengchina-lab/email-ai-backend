package com.emailai.service;

import com.emailai.model.Email;
import com.emailai.repository.EmailRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailAiService {

    private final EmailRepository emailRepository;
    private final ChatClient.Builder chatClientBuilder;

    @Async
    @Transactional
    public void analyzeEmail(Email email) {
        if (email.getAiProcessed()) {
            log.debug("Email {} already processed, skipping", email.getId());
            return;
        }

        try {
            log.info("Starting AI analysis for email: {}", email.getId());

            String summary = generateSummary(email);
            email.setAiSummary(summary);

            String tasks = extractTasks(email);
            email.setAiTasks(tasks);

            String sentiment = analyzeSentiment(email);
            email.setAiSentiment(sentiment);

            String suggestedReply = generateSuggestedReply(email);
            email.setAiSuggestedReply(suggestedReply);

            String category = categorizeEmail(email);
            email.setAiCategory(category);

            Integer priority = calculatePriority(email);
            email.setAiPriority(priority);

            email.setAiProcessed(true);
            emailRepository.save(email);

            log.info("AI analysis completed for email: {}", email.getId());

        } catch (Exception e) {
            log.error("Failed to analyze email {}: {}", email.getId(), e.getMessage(), e);
        }
    }

    private String generateSummary(Email email) {
        String promptText = """
                请用中文总结以下邮件的核心内容，控制在2-3句话以内：

                主题：{subject}
                发件人：{from}
                内容：{content}

                只返回摘要内容，不要添加任何前缀或说明。
                """;

        Map<String, Object> variables = new HashMap<>();
        variables.put("subject", email.getSubject());
        variables.put("from", email.getFromAddress());
        variables.put("content", truncateContent(email.getContent(), 2000));

        PromptTemplate promptTemplate = new PromptTemplate(promptText);
        Prompt prompt = promptTemplate.create(variables);

        ChatClient chatClient = chatClientBuilder.build();
        return chatClient.prompt(prompt).call().content();
    }

    private String extractTasks(Email email) {
        String promptText = """
                请从以下邮件中提取所有需要执行的任务或待办事项：

                主题：{subject}
                内容：{content}

                如果邮件中包含任务，请以列表形式返回（每行一个任务，使用 "- " 开头）。
                如果没有明确的任务，返回"无待办任务"。
                """;

        Map<String, Object> variables = new HashMap<>();
        variables.put("subject", email.getSubject());
        variables.put("content", truncateContent(email.getContent(), 2000));

        PromptTemplate promptTemplate = new PromptTemplate(promptText);
        Prompt prompt = promptTemplate.create(variables);

        ChatClient chatClient = chatClientBuilder.build();
        return chatClient.prompt(prompt).call().content();
    }

    private String analyzeSentiment(Email email) {
        String promptText = """
                请分析以下邮件的情感倾向，只返回以下选项之一：
                - 积极
                - 中性
                - 消极
                - 紧急

                主题：{subject}
                内容：{content}

                只返回一个词，不要添加任何解释。
                """;

        Map<String, Object> variables = new HashMap<>();
        variables.put("subject", email.getSubject());
        variables.put("content", truncateContent(email.getContent(), 1500));

        PromptTemplate promptTemplate = new PromptTemplate(promptText);
        Prompt prompt = promptTemplate.create(variables);

        ChatClient chatClient = chatClientBuilder.build();
        String sentiment = chatClient.prompt(prompt).call().content().trim();

        if (!List.of("积极", "中性", "消极", "紧急").contains(sentiment)) {
            sentiment = "中性";
        }

        return sentiment;
    }

    private String generateSuggestedReply(Email email) {
        String promptText = """
                请为以下邮件生成一个专业、礼貌的回复建议（中文）：

                主题：{subject}
                发件人：{from}
                内容：{content}

                回复要求：
                1. 简洁明了，控制在100字以内
                2. 语气专业礼貌
                3. 直接给出回复内容，不要添加"回复："等前缀
                4. 如果邮件不需要回复，返回"此邮件无需回复"
                """;

        Map<String, Object> variables = new HashMap<>();
        variables.put("subject", email.getSubject());
        variables.put("from", email.getFromAddress());
        variables.put("content", truncateContent(email.getContent(), 1500));

        PromptTemplate promptTemplate = new PromptTemplate(promptText);
        Prompt prompt = promptTemplate.create(variables);

        ChatClient chatClient = chatClientBuilder.build();
        return chatClient.prompt(prompt).call().content();
    }

    @Async
    @Transactional
    public void batchAnalyzeEmails(List<Email> emails) {
        log.info("Starting batch AI analysis for {} emails", emails.size());
        int processed = 0;

        for (Email email : emails) {
            try {
                analyzeEmail(email);
                processed++;
            } catch (Exception e) {
                log.error("Failed to analyze email {}: {}", email.getId(), e.getMessage());
            }
        }

        log.info("Batch analysis completed: {}/{} emails processed", processed, emails.size());
    }

    public void reanalyzeEmail(Long emailId) {
        Email email = emailRepository.findById(emailId)
                .orElseThrow(() -> new RuntimeException("邮件不存在"));

        email.setAiProcessed(false);
        email.setAiSummary(null);
        email.setAiTasks(null);
        email.setAiSentiment(null);
        email.setAiSuggestedReply(null);
        email.setAiCategory(null);
        email.setAiPriority(null);

        analyzeEmail(email);
    }

    private String categorizeEmail(Email email) {
        String promptText = """
                请将以下邮件分类到最合适的类别中，只返回以下选项之一：
                - 工作
                - 个人
                - 通知
                - 营销
                - 社交
                - 财务
                - 其他

                主题：{subject}
                发件人：{from}
                内容：{content}

                只返回类别名称，不要添加任何解释。
                """;

        Map<String, Object> variables = new HashMap<>();
        variables.put("subject", email.getSubject());
        variables.put("from", email.getFromAddress());
        variables.put("content", truncateContent(email.getContent(), 1000));

        PromptTemplate promptTemplate = new PromptTemplate(promptText);
        Prompt prompt = promptTemplate.create(variables);

        ChatClient chatClient = chatClientBuilder.build();
        String category = chatClient.prompt(prompt).call().content().trim();

        if (!List.of("工作", "个人", "通知", "营销", "社交", "财务", "其他").contains(category)) {
            category = "其他";
        }

        return category;
    }

    private Integer calculatePriority(Email email) {
        String promptText = """
                请评估以下邮件的优先级，返回1-5的数字：
                1 = 非常低（垃圾邮件、营销邮件）
                2 = 低（一般通知）
                3 = 中等（普通工作邮件）
                4 = 高（重要工作邮件、需要回复）
                5 = 非常高（紧急、重要决策）

                主题：{subject}
                发件人：{from}
                内容：{content}
                情感：{sentiment}

                只返回数字1-5，不要添加任何解释。
                """;

        Map<String, Object> variables = new HashMap<>();
        variables.put("subject", email.getSubject());
        variables.put("from", email.getFromAddress());
        variables.put("content", truncateContent(email.getContent(), 1000));
        variables.put("sentiment", email.getAiSentiment() != null ? email.getAiSentiment() : "未知");

        PromptTemplate promptTemplate = new PromptTemplate(promptText);
        Prompt prompt = promptTemplate.create(variables);

        ChatClient chatClient = chatClientBuilder.build();
        String priorityStr = chatClient.prompt(prompt).call().content().trim();

        try {
            int priority = Integer.parseInt(priorityStr);
            if (priority < 1 || priority > 5) {
                priority = 3;
            }
            return priority;
        } catch (NumberFormatException e) {
            log.warn("Failed to parse priority: {}, using default", priorityStr);
            return 3;
        }
    }

    private String truncateContent(String content, int maxLength) {
        if (content == null) {
            return "";
        }
        if (content.length() <= maxLength) {
            return content;
        }
        return content.substring(0, maxLength) + "...";
    }
}
