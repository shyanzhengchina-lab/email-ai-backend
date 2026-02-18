package com.emailai.service;

import com.emailai.dto.SendEmailRequest;
import com.emailai.model.Attachment;
import com.emailai.model.Email;
import com.emailai.model.User;
import com.emailai.repository.AttachmentRepository;
import com.emailai.repository.EmailRepository;
import com.emailai.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import java.io.File;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailSendService {

    private final JavaMailSender mailSender;
    private final EmailRepository emailRepository;
    private final AttachmentRepository attachmentRepository;
    private final UserRepository userRepository;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Transactional
    public Email sendEmail(SendEmailRequest request, String username) throws MessagingException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        // 创建邮件记录
        Email email = new Email();
        email.setUser(user);
        email.setFromAddress(fromEmail);
        email.setToAddress(request.getTo());
        email.setCcAddress(request.getCc());
        email.setBccAddress(request.getBcc());
        email.setSubject(request.getSubject());
        email.setBody(request.getBody());
        email.setReceivedAt(LocalDateTime.now());
        email.setCategory("sent");
        email.setRead(true);

        // 发送邮件
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom(fromEmail);
        helper.setTo(request.getTo().split("[,;]"));

        if (request.getCc() != null && !request.getCc().isEmpty()) {
            helper.setCc(request.getCc().split("[,;]"));
        }

        if (request.getBcc() != null && !request.getBcc().isEmpty()) {
            helper.setBcc(request.getBcc().split("[,;]"));
        }

        helper.setSubject(request.getSubject());
        helper.setText(request.getBody(), true);

        // 添加附件
        if (request.getAttachmentIds() != null && !request.getAttachmentIds().isEmpty()) {
            List<Attachment> attachments = attachmentRepository.findAllById(request.getAttachmentIds());
            for (Attachment attachment : attachments) {
                File file = new File(attachment.getStoragePath());
                if (file.exists()) {
                    helper.addAttachment(attachment.getFilename(), file);
                }
            }
        }

        mailSender.send(message);

        // 保存邮件记录
        email = emailRepository.save(email);
        log.info("Email sent successfully to: {}", request.getTo());

        return email;
    }

    @Transactional
    public Email replyEmail(Long originalEmailId, SendEmailRequest request, String username) throws MessagingException {
        Email originalEmail = emailRepository.findById(originalEmailId)
                .orElseThrow(() -> new RuntimeException("原始邮件不存在"));

        // 设置回复的收件人为原邮件的发件人
        request.setTo(originalEmail.getFromAddress());

        // 设置主题为 Re: 原主题
        if (!request.getSubject().startsWith("Re:")) {
            request.setSubject("Re: " + originalEmail.getSubject());
        }

        return sendEmail(request, username);
    }

    @Transactional
    public Email forwardEmail(Long originalEmailId, SendEmailRequest request, String username) throws MessagingException {
        Email originalEmail = emailRepository.findById(originalEmailId)
                .orElseThrow(() -> new RuntimeException("原始邮件不存在"));

        // 设置主题为 Fwd: 原主题
        if (!request.getSubject().startsWith("Fwd:")) {
            request.setSubject("Fwd: " + originalEmail.getSubject());
        }

        // 在正文前添加原邮件信息
        String forwardedBody = request.getBody() + "\n\n---------- Forwarded message ----------\n" +
                "From: " + originalEmail.getFromAddress() + "\n" +
                "Date: " + originalEmail.getReceivedAt() + "\n" +
                "Subject: " + originalEmail.getSubject() + "\n" +
                "To: " + originalEmail.getToAddress() + "\n\n" +
                originalEmail.getBody();

        request.setBody(forwardedBody);

        return sendEmail(request, username);
    }
}
