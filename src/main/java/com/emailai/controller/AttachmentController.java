package com.emailai.controller;

import com.emailai.dto.ApiResponse;
import com.emailai.model.Attachment;
import com.emailai.service.AttachmentService;
import com.emailai.service.AttachmentPreviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/attachments")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AttachmentController {

    private final AttachmentService attachmentService;
    private final AttachmentPreviewService previewService;

    @PostMapping("/upload")
    public ApiResponse<Attachment> uploadAttachment(
            @RequestParam Long emailId,
            @RequestParam("file") MultipartFile file) {
        try {
            Attachment attachment = attachmentService.uploadAttachment(emailId, file);
            return ApiResponse.success("附件上传成功", attachment);
        } catch (IOException e) {
            return ApiResponse.error("上传失败: " + e.getMessage());
        }
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> downloadAttachment(@PathVariable Long id) {
        try {
            Resource resource = attachmentService.downloadAttachment(id);
            Attachment attachment = attachmentService.getAttachment(id);

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(attachment.getContentType()))
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + attachment.getFilename() + "\"")
                    .body(resource);
        } catch (IOException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{id}/preview")
    public ResponseEntity<Resource> previewAttachment(@PathVariable Long id) {
        try {
            Resource resource = previewService.loadAttachment(id);
            Attachment attachment = attachmentService.getAttachment(id);

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(attachment.getContentType()))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline")
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{id}/thumbnail")
    public ResponseEntity<Resource> getThumbnail(@PathVariable Long id) {
        try {
            Resource resource = previewService.loadThumbnail(id);

            return ResponseEntity.ok()
                    .contentType(MediaType.IMAGE_JPEG)
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{id}/previewable")
    public ApiResponse<Boolean> isPreviewable(@PathVariable Long id) {
        try {
            Attachment attachment = attachmentService.getAttachment(id);
            boolean previewable = previewService.isPreviewable(attachment.getContentType());
            return ApiResponse.success("检查成功", previewable);
        } catch (Exception e) {
            return ApiResponse.error("检查失败: " + e.getMessage());
        }
    }

    @GetMapping("/email/{emailId}")
    public ApiResponse<List<Attachment>> getEmailAttachments(@PathVariable Long emailId) {
        try {
            List<Attachment> attachments = attachmentService.getEmailAttachments(emailId);
            return ApiResponse.success(attachments);
        } catch (Exception e) {
            return ApiResponse.error("获取附件列表失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteAttachment(@PathVariable Long id) {
        try {
            attachmentService.deleteAttachment(id);
            return ApiResponse.success("附件删除成功", null);
        } catch (IOException e) {
            return ApiResponse.error("删除失败: " + e.getMessage());
        }
    }
}
