package com.emailai.service;

import com.emailai.config.EmailProviderConfig;
import com.emailai.dto.EmailAccountRequest;
import com.emailai.dto.EmailAccountResponse;
import com.emailai.model.EmailAccount;
import com.emailai.model.User;
import com.emailai.repository.EmailAccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailAccountService {

    private final EmailAccountRepository accountRepository;
    private final EmailProviderConfig providerConfig;
    private final EmailSyncService emailSyncService;
    private final AuthService authService;

    @Transactional
    public EmailAccountResponse addAccount(EmailAccountRequest request) {
        User currentUser = getCurrentUser();

        if (accountRepository.findByEmailAndUser(request.getEmail(), currentUser).isPresent()) {
            throw new RuntimeException("该邮箱账号已存在");
        }

        EmailAccount account = new EmailAccount();
        account.setUser(currentUser);
        account.setEmail(request.getEmail());
        account.setAuthCode(request.getAuthCode());

        EmailProviderConfig.ProviderSettings settings = providerConfig.getProviderSettings(request.getEmail());
        account.setImapHost(request.getImapHost() != null ? request.getImapHost() : settings.getImapHost());
        account.setImapPort(request.getImapPort() != null ? request.getImapPort() : settings.getImapPort());
        account.setSmtpHost(request.getSmtpHost() != null ? request.getSmtpHost() : settings.getSmtpHost());
        account.setSmtpPort(request.getSmtpPort() != null ? request.getSmtpPort() : settings.getSmtpPort());

        account = accountRepository.save(account);
        log.info("Added new email account: {} for user: {}", account.getEmail(), currentUser.getUsername());

        emailSyncService.syncEmails(account);

        return convertToResponse(account);
    }

    public List<EmailAccountResponse> getAllAccounts() {
        return accountRepository.findAll().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public EmailAccountResponse getAccount(Long id) {
        EmailAccount account = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("账号不存在"));
        return convertToResponse(account);
    }

    @Transactional
    public void deleteAccount(Long id) {
        if (!accountRepository.existsById(id)) {
            throw new RuntimeException("账号不存在");
        }
        accountRepository.deleteById(id);
        log.info("Deleted email account with id: {}", id);
    }

    @Transactional
    public void syncAccount(Long id) {
        EmailAccount account = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("账号不存在"));
        emailSyncService.syncEmails(account);
        account.setLastSyncTime(LocalDateTime.now());
        accountRepository.save(account);
    }

    private EmailAccountResponse convertToResponse(EmailAccount account) {
        EmailAccountResponse response = new EmailAccountResponse();
        response.setId(account.getId());
        response.setEmail(account.getEmail());
        response.setImapHost(account.getImapHost());
        response.setImapPort(account.getImapPort());
        response.setSmtpHost(account.getSmtpHost());
        response.setSmtpPort(account.getSmtpPort());
        response.setLastSyncTime(account.getLastSyncTime());
        response.setCreatedAt(account.getCreatedAt());
        return response;
    }
}
