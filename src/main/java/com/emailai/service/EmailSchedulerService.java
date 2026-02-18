package com.emailai.service;

import com.emailai.model.EmailAccount;
import com.emailai.repository.EmailAccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailSchedulerService {

    private final EmailAccountRepository accountRepository;
    private final EmailSyncService emailSyncService;

    @Scheduled(fixedRate = 300000)
    public void syncAllAccounts() {
        log.info("Starting scheduled email sync for all accounts");
        List<EmailAccount> accounts = accountRepository.findAll();

        for (EmailAccount account : accounts) {
            try {
                emailSyncService.syncIncrementalEmails(account);
            } catch (Exception e) {
                log.error("Failed to sync account {} during scheduled task", account.getEmail(), e);
            }
        }

        log.info("Completed scheduled email sync");
    }
}
