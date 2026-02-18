package com.emailai.service;

import com.emailai.model.Attachment;
import com.emailai.model.Email;
import com.emailai.repository.AttachmentRepository;
import com.emailai.repository.EmailRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.tika.Tika;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AttachmentService {

    private final AttachmentRepository attachmentRepository;
    private final EmailRepository emailRepository;
    private final Tika tika = new Tika();

    @Value("${app.attachment.storage-path:./attachments}")
    private String storagePath;

    @Value("${app.attachment.max-size:10485760}")
    private Long maxFileSize; // 10MB

    @Transactional
    public Attachment uploadAttachment(Long emailId, MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new RuntimeException("文件不能为空");
        }

        if (file.getSize() > maxFileSize) {
            throw new RuntimeException("文件大小超过限制（最大 10MB）");
        }

        Email email = emailRepository.findById(emailId)
                .orElseThrow(() -> new RuntimeException("邮件不存在"));

        // 创建存储目录
        Path uploadPath = Paths.get(storagePath);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // 生成唯一文件名
        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename != null && originalFilename.contains(".")
                ? originalFilename.substring(originalFilename.lastIndexOf("."))
                : "";
        String uniqueFilename = UUID.randomUUID().toString() + extension;

        // 保存文件
        Path filePath = uploadPath.resolve(uniqueFilename);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        // 检测文件类型
        String contentType = tika.detect(filePath.toFile());

        // 创建附件记录
        Attachment attachment = new Attachment();
        attachment.setEmail(email);
        attachment.setFilename(originalFilename);
        attachment.setFileSize(file.getSize());
        attachment.setContentType(contentType);
        attachment.setStoragePath(filePath.toString());

        attachment = attachmentRepository.save(attachment);
        log.info("Attachment uploaded: {} for email: {}", originalFilename, emailId);

        return attachment;
    }

    public Resource downloadAttachment(Long attachmentId) throws IOException {
        Attachment attachment = attachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new RuntimeException("附件不存在"));

        Path filePath = Paths.get(attachment.getStoragePath());
        Resource resource = new UrlResource(filePath.toUri());

        if (resource.exists() && resource.isReadable()) {
            return resource;
        } else {
            throw new RuntimeException("无法读取附件文件");
        }
    }

    public List<Attachment> getEmailAttachments(Long emailId) {
        return attachmentRepository.findByEmailId(emailId);
    }

    @Transactional
    public void deleteAttachment(Long attachmentId) throws IOException {
        Attachment attachment = attachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new RuntimeException("附件不存在"));

        // 删除文件
        Path filePath = Paths.get(attachment.getStoragePath());
        Files.deleteIfExists(filePath);

        // 删除记录
        attachmentRepository.delete(attachment);
        log.info("Attachment deleted: {}", attachment.getFilename());
    }

    public Attachment getAttachment(Long attachmentId) {
        return attachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new RuntimeException("附件不存在"));
    }

    public String getAttachmentPreviewUrl(Long attachmentId) {
        Attachment attachment = getAttachment(attachmentId);

        // 判断是否可预览
        String contentType = attachment.getContentType();
        if (contentType != null && (
                contentType.startsWith("image/") ||
                contentType.equals("application/pdf") ||
                contentType.startsWith("text/"))) {
            return "/api/attachments/" + attachmentId + "/preview";
        }

        return null;
    }
}
