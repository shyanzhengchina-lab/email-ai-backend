package com.emailai.service;

import com.emailai.dto.EmailResponse;
import com.emailai.model.Email;
import com.emailai.model.EmailAccount;
import com.emailai.repository.EmailAccountRepository;
import com.emailai.repository.EmailRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final EmailRepository emailRepository;
    private final EmailAccountRepository accountRepository;

    public Page<EmailResponse> getEmailsByAccount(Long accountId, int page, int size) {
        EmailAccount account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("账号不存在"));

        Pageable pageable = PageRequest.of(page, size);
        Page<Email> emails = emailRepository.findByAccountOrderByReceivedDateDesc(account, pageable);

        return emails.map(this::convertToResponse);
    }

    public EmailResponse getEmail(Long id) {
        Email email = emailRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("邮件不存在"));
        return convertToResponse(email);
    }

    @Transactional
    public void markAsRead(Long id) {
        Email email = emailRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("邮件不存在"));
        email.setIsRead(true);
        emailRepository.save(email);
    }

    @Transactional
    public void deleteEmail(Long id) {
        if (!emailRepository.existsById(id)) {
            throw new RuntimeException("邮件不存在");
        }
        emailRepository.deleteById(id);
    }

    public long getUnreadCount(Long accountId) {
        EmailAccount account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("账号不存在"));
        return emailRepository.countUnreadByAccount(account);
    }

    public List<EmailResponse> getEmailsByCategory(Long accountId, String category) {
        EmailAccount account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("账号不存在"));
        List<Email> emails = emailRepository.findByAccountAndAiCategory(account, category);
        return emails.stream().map(this::convertToResponse).toList();
    }

    public List<EmailResponse> getEmailsByPriority(Long accountId, Integer minPriority) {
        EmailAccount account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("账号不存在"));
        List<Email> emails = emailRepository.findByAccountAndAiPriorityGreaterThanEqual(account, minPriority);
        return emails.stream().map(this::convertToResponse).toList();
    }

    private EmailResponse convertToResponse(Email email) {
        EmailResponse response = new EmailResponse();
        response.setId(email.getId());
        response.setMessageId(email.getMessageId());
        response.setSubject(email.getSubject());
        response.setFromAddress(email.getFromAddress());
        response.setToAddress(email.getToAddress());
        response.setContent(email.getContent());
        response.setReceivedDate(email.getReceivedDate());
        response.setIsRead(email.getIsRead());
        response.setHasAttachments(email.getHasAttachments());
        response.setAiSummary(email.getAiSummary());
        response.setAiTasks(email.getAiTasks());
        response.setAiSentiment(email.getAiSentiment());
        response.setAiSuggestedReply(email.getAiSuggestedReply());
        response.setAiCategory(email.getAiCategory());
        response.setAiPriority(email.getAiPriority());
        response.setAiProcessed(email.getAiProcessed());
        return response;
    }
}
