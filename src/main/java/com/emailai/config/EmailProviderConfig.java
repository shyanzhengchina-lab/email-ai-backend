package com.emailai.config;

import lombok.Data;
import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;

@Component
public class EmailProviderConfig {

    private final Map<String, ProviderSettings> providers = new HashMap<>();

    public EmailProviderConfig() {
        initializeProviders();
    }

    private void initializeProviders() {
        providers.put("aliyun.com", new ProviderSettings(
            "imap.aliyun.com", 993, "smtp.aliyun.com", 465
        ));
        providers.put("qq.com", new ProviderSettings(
            "imap.qq.com", 993, "smtp.qq.com", 465
        ));
        providers.put("163.com", new ProviderSettings(
            "imap.163.com", 993, "smtp.163.com", 465
        ));
        providers.put("126.com", new ProviderSettings(
            "imap.126.com", 993, "smtp.126.com", 465
        ));
        providers.put("gmail.com", new ProviderSettings(
            "imap.gmail.com", 993, "smtp.gmail.com", 587
        ));
        providers.put("outlook.com", new ProviderSettings(
            "outlook.office365.com", 993, "smtp.office365.com", 587
        ));
        providers.put("hotmail.com", new ProviderSettings(
            "outlook.office365.com", 993, "smtp.office365.com", 587
        ));
        providers.put("exmail.qq.com", new ProviderSettings(
            "imap.exmail.qq.com", 993, "smtp.exmail.qq.com", 465
        ));
    }

    public ProviderSettings getProviderSettings(String email) {
        String domain = email.substring(email.indexOf("@") + 1);
        return providers.getOrDefault(domain, getDefaultSettings());
    }

    private ProviderSettings getDefaultSettings() {
        return new ProviderSettings("", 993, "", 465);
    }

    @Data
    public static class ProviderSettings {
        private final String imapHost;
        private final int imapPort;
        private final String smtpHost;
        private final int smtpPort;

        public ProviderSettings(String imapHost, int imapPort, String smtpHost, int smtpPort) {
            this.imapHost = imapHost;
            this.imapPort = imapPort;
            this.smtpHost = smtpHost;
            this.smtpPort = smtpPort;
        }
    }
}
