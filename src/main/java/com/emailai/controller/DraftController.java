package com.emailai.controller;

import com.emailai.dto.ApiResponse;
import com.emailai.dto.DraftRequest;
import com.emailai.dto.DraftResponse;
import com.emailai.service.DraftService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/drafts")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class DraftController {

    private final DraftService draftService;

    @PostMapping
    public ApiResponse<DraftResponse> saveDraft(@Valid @RequestBody DraftRequest request, Authentication authentication) {
        try {
            DraftResponse response = draftService.saveDraft(request);
            return ApiResponse.success("草稿保存成功", response);
        } catch (Exception e) {
            return ApiResponse.error("保存失败: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ApiResponse<DraftResponse> updateDraft(
            @PathVariable Long id,
            @Valid @RequestBody DraftRequest request,
            Authentication authentication) {
        try {
            DraftResponse response = draftService.updateDraft(id, request);
            return ApiResponse.success("草稿更新成功", response);
        } catch (Exception e) {
            return ApiResponse.error("更新失败: " + e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ApiResponse<DraftResponse> getDraft(@PathVariable Long id, Authentication authentication) {
        try {
            DraftResponse response = draftService.getDraft(id);
            return ApiResponse.success("获取成功", response);
        } catch (Exception e) {
            return ApiResponse.error("获取失败: " + e.getMessage());
        }
    }

    @GetMapping("/account/{accountId}")
    public ApiResponse<List<DraftResponse>> getDraftsByAccount(
            @PathVariable Long accountId,
            Authentication authentication) {
        try {
            List<DraftResponse> drafts = draftService.getDraftsByAccount(accountId);
            return ApiResponse.success("获取成功", drafts);
        } catch (Exception e) {
            return ApiResponse.error("获取失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ApiResponse<String> deleteDraft(@PathVariable Long id, Authentication authentication) {
        try {
            draftService.deleteDraft(id);
            return ApiResponse.success("草稿删除成功", null);
        } catch (Exception e) {
            return ApiResponse.error("删除失败: " + e.getMessage());
        }
    }
}
