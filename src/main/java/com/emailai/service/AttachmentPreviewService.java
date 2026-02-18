package com.emailai.service;

import com.emailai.model.Attachment;
import com.emailai.repository.AttachmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.tika.Tika;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
@RequiredArgsConstructor
@Slf4j
public class AttachmentPreviewService {

    private final AttachmentRepository attachmentRepository;
    private final Tika tika = new Tika();

    @Value("${attachment.storage.path:./attachments}")
    private String storagePath;

    @Value("${attachment.thumbnail.path:./thumbnails}")
    private String thumbnailPath;

    private static final int THUMBNAIL_WIDTH = 200;
    private static final int THUMBNAIL_HEIGHT = 200;

    public Resource loadAttachment(Long attachmentId) {
        try {
            Attachment attachment = attachmentRepository.findById(attachmentId)
                    .orElseThrow(() -> new RuntimeException("附件不存在"));

            Path filePath = Paths.get(attachment.getStoragePath());
            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists() && resource.isReadable()) {
                return resource;
            } else {
                throw new RuntimeException("无法读取附件文件");
            }
        } catch (Exception e) {
            log.error("Failed to load attachment: {}", attachmentId, e);
            throw new RuntimeException("加载附件失败: " + e.getMessage());
        }
    }

    public Resource loadThumbnail(Long attachmentId) {
        try {
            Attachment attachment = attachmentRepository.findById(attachmentId)
                    .orElseThrow(() -> new RuntimeException("附件不存在"));

            // 如果缩略图已存在,直接返回
            if (attachment.getThumbnailPath() != null) {
                Path thumbPath = Paths.get(attachment.getThumbnailPath());
                Resource resource = new UrlResource(thumbPath.toUri());
                if (resource.exists() && resource.isReadable()) {
                    return resource;
                }
            }

            // 生成缩略图
            if (isImageFile(attachment.getContentType())) {
                generateThumbnail(attachment);
                Path thumbPath = Paths.get(attachment.getThumbnailPath());
                return new UrlResource(thumbPath.toUri());
            }

            throw new RuntimeException("该文件类型不支持缩略图");
        } catch (Exception e) {
            log.error("Failed to load thumbnail: {}", attachmentId, e);
            throw new RuntimeException("加载缩略图失败: " + e.getMessage());
        }
    }

    public boolean isPreviewable(String contentType) {
        if (contentType == null) return false;
        return isImageFile(contentType) ||
               contentType.equals("application/pdf") ||
               contentType.startsWith("text/");
    }

    private boolean isImageFile(String contentType) {
        if (contentType == null) return false;
        return contentType.startsWith("image/");
    }

    private void generateThumbnail(Attachment attachment) throws IOException {
        Path originalPath = Paths.get(attachment.getStoragePath());
        BufferedImage originalImage = ImageIO.read(originalPath.toFile());

        if (originalImage == null) {
            throw new IOException("无法读取图片文件");
        }

        // 计算缩略图尺寸(保持宽高比)
        int width = originalImage.getWidth();
        int height = originalImage.getHeight();
        double ratio = Math.min((double) THUMBNAIL_WIDTH / width, (double) THUMBNAIL_HEIGHT / height);
        int newWidth = (int) (width * ratio);
        int newHeight = (int) (height * ratio);

        // 创建缩略图
        BufferedImage thumbnail = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = thumbnail.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(originalImage, 0, 0, newWidth, newHeight, null);
        g.dispose();

        // 保存缩略图
        Path thumbDir = Paths.get(thumbnailPath);
        if (!Files.exists(thumbDir)) {
            Files.createDirectories(thumbDir);
        }

        String thumbFilename = "thumb_" + attachment.getId() + ".jpg";
        Path thumbPath = thumbDir.resolve(thumbFilename);
        ImageIO.write(thumbnail, "jpg", thumbPath.toFile());

        // 更新数据库
        attachment.setThumbnailPath(thumbPath.toString());
        attachmentRepository.save(attachment);

        log.info("Thumbnail generated for attachment: {}", attachment.getId());
    }

    public String detectContentType(Path filePath) throws IOException {
        return tika.detect(filePath);
    }
}
