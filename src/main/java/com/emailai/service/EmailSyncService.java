package com.emailai.service;

import com.emailai.config.EmailProviderConfig;
import com.emailai.model.Email;
import com.emailai.model.EmailAccount;
import com.emailai.repository.EmailAccountRepository;
import com.emailai.repository.EmailRepository;
import jakarta.mail.*;
import jakarta.mail.internet.MimeMultipart;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailSyncService {

    private final EmailRepository emailRepository;
    private final EmailAccountRepository accountRepository;
    private final EmailProviderConfig providerConfig;
    private final EmailAiService emailAiService;
    private final EmailRuleEngine emailRuleEngine;

    @Async
    @Transactional
    public void syncEmails(EmailAccount account) {
        try {
            log.info("Starting email sync for account: {}", account.getEmail());
            Store store = connectToImap(account);
            Folder inbox = store.getFolder("INBOX");
            inbox.open(Folder.READ_ONLY);

            Message[] messages = inbox.getMessages();
            int newEmailCount = 0;
            int totalMessages = messages.length;
            int startIndex = Math.max(0, totalMessages - 100);

            log.info("Found {} total messages, syncing from index {}", totalMessages, startIndex);

            List<Email> newEmails = new ArrayList<>();

            for (int i = totalMessages - 1; i >= startIndex; i--) {
                try {
                    Message message = messages[i];
                    String messageId = getMessageId(message);

                    if (emailRepository.findByMessageId(messageId).isEmpty()) {
                        Email email = convertToEmail(message, account);
                        email = emailRepository.save(email);
                        newEmails.add(email);
                        newEmailCount++;
                        log.debug("Saved new email: {}", email.getSubject());
                    }
                } catch (Exception e) {
                    log.error("Failed to process message at index {}: {}", i, e.getMessage());
                }
            }

            inbox.close(false);
            store.close();

            account.setLastSyncTime(LocalDateTime.now());
            accountRepository.save(account);

            log.info("Sync completed for {}: {} new emails synced", account.getEmail(), newEmailCount);

            if (!newEmails.isEmpty()) {
                log.info("Starting AI analysis for {} new emails", newEmails.size());
                emailAiService.batchAnalyzeEmails(newEmails);

                log.info("Applying rules to {} new emails", newEmails.size());
                for (Email email : newEmails) {
                    emailRuleEngine.applyRules(email);
                }
            }

        } catch (Exception e) {
            log.error("Failed to sync emails for account: {}", account.getEmail(), e);
            throw new RuntimeException("邮件同步失败: " + e.getMessage(), e);
        }
    }

    @Async
    @Transactional
    public void syncIncrementalEmails(EmailAccount account) {
        try {
            log.info("Starting incremental sync for account: {}", account.getEmail());
            Store store = connectToImap(account);
            Folder inbox = store.getFolder("INBOX");
            inbox.open(Folder.READ_ONLY);

            LocalDateTime lastSyncTime = account.getLastSyncTime();
            if (lastSyncTime == null) {
                syncEmails(account);
                return;
            }

            Message[] messages = inbox.getMessages();
            int newEmailCount = 0;
            List<Email> newEmails = new ArrayList<>();

            for (int i = messages.length - 1; i >= 0; i--) {
                try {
                    Message message = messages[i];
                    LocalDateTime receivedDate = LocalDateTime.ofInstant(
                            message.getReceivedDate().toInstant(), ZoneId.systemDefault()
                    );

                    if (receivedDate.isBefore(lastSyncTime)) {
                        break;
                    }

                    String messageId = getMessageId(message);
                    if (emailRepository.findByMessageId(messageId).isEmpty()) {
                        Email email = convertToEmail(message, account);
                        email = emailRepository.save(email);
                        newEmails.add(email);
                        newEmailCount++;
                    }
                } catch (Exception e) {
                    log.error("Failed to process message: {}", e.getMessage());
                }
            }

            inbox.close(false);
            store.close();

            account.setLastSyncTime(LocalDateTime.now());
            accountRepository.save(account);

            log.info("Incremental sync completed for {}: {} new emails", account.getEmail(), newEmailCount);

            if (!newEmails.isEmpty()) {
                log.info("Starting AI analysis for {} new emails", newEmails.size());
                emailAiService.batchAnalyzeEmails(newEmails);

                log.info("Applying rules to {} new emails", newEmails.size());
                for (Email email : newEmails) {
                    emailRuleEngine.applyRules(email);
                }
            }

        } catch (Exception e) {
            log.error("Failed to sync emails incrementally for account: {}", account.getEmail(), e);
        }
    }

    public List<String> getFolders(EmailAccount account) {
        List<String> folderNames = new ArrayList<>();
        try {
            Store store = connectToImap(account);
            Folder[] folders = store.getDefaultFolder().list("*");
            for (Folder folder : folders) {
                folderNames.add(folder.getFullName());
            }
            store.close();
        } catch (Exception e) {
            log.error("Failed to get folders for account: {}", account.getEmail(), e);
        }
        return folderNames;
    }

    private Store connectToImap(EmailAccount account) throws MessagingException {
        Properties props = new Properties();
        props.put("mail.store.protocol", "imaps");
        props.put("mail.imaps.host", account.getImapHost());
        props.put("mail.imaps.port", account.getImapPort());
        props.put("mail.imaps.ssl.enable", "true");

        Session session = Session.getInstance(props);
        Store store = session.getStore("imaps");
        store.connect(account.getImapHost(), account.getEmail(), account.getAuthCode());
        return store;
    }

    private String getMessageId(Message message) throws MessagingException {
        String[] headers = message.getHeader("Message-ID");
        return headers != null && headers.length > 0 ? headers[0] : String.valueOf(message.getMessageNumber());
    }

    private Email convertToEmail(Message message, EmailAccount account) throws Exception {
        Email email = new Email();
        email.setAccount(account);
        email.setMessageId(getMessageId(message));
        email.setSubject(message.getSubject() != null ? message.getSubject() : "(无主题)");

        if (message.getFrom() != null && message.getFrom().length > 0) {
            email.setFromAddress(message.getFrom()[0].toString());
        }

        if (message.getAllRecipients() != null && message.getAllRecipients().length > 0) {
            email.setToAddress(message.getAllRecipients()[0].toString());
        }

        email.setContent(getTextFromMessage(message));

        if (message.getReceivedDate() != null) {
            email.setReceivedDate(LocalDateTime.ofInstant(
                    message.getReceivedDate().toInstant(), ZoneId.systemDefault()
            ));
        } else {
            email.setReceivedDate(LocalDateTime.now());
        }

        email.setIsRead(message.isSet(Flags.Flag.SEEN));

        String contentType = message.getContentType();
        email.setHasAttachments(contentType != null && contentType.toLowerCase().contains("multipart/mixed"));

        return email;
    }

    private String getTextFromMessage(Message message) throws Exception {
        if (message.isMimeType("text/plain")) {
            return message.getContent().toString();
        } else if (message.isMimeType("multipart/*")) {
            MimeMultipart mimeMultipart = (MimeMultipart) message.getContent();
            return getTextFromMimeMultipart(mimeMultipart);
        }
        return "";
    }

    private String getTextFromMimeMultipart(MimeMultipart mimeMultipart) throws Exception {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < mimeMultipart.getCount(); i++) {
            BodyPart bodyPart = mimeMultipart.getBodyPart(i);
            if (bodyPart.isMimeType("text/plain")) {
                result.append(bodyPart.getContent());
            } else if (bodyPart.isMimeType("text/html")) {
                String html = (String) bodyPart.getContent();
                result.append(html.replaceAll("<[^>]*>", ""));
            } else if (bodyPart.getContent() instanceof MimeMultipart) {
                result.append(getTextFromMimeMultipart((MimeMultipart) bodyPart.getContent()));
            }
        }
        return result.toString();
    }

    public boolean testConnection(EmailAccount account) {
        try {
            Store store = connectToImap(account);
            boolean connected = store.isConnected();
            store.close();
            return connected;
        } catch (Exception e) {
            log.error("Connection test failed for account: {}", account.getEmail(), e);
            return false;
        }
    }
}
