package com.emailai.controller;

import com.emailai.dto.ApiResponse;
import com.emailai.dto.EmailRuleRequest;
import com.emailai.model.EmailRule;
import com.emailai.service.EmailRuleService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rules")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class EmailRuleController {

    private final EmailRuleService emailRuleService;

    @GetMapping
    public ApiResponse<List<EmailRule>> getUserRules(Authentication authentication) {
        try {
            String username = authentication.getName();
            List<EmailRule> rules = emailRuleService.getUserRules(username);
            return ApiResponse.success(rules);
        } catch (Exception e) {
            return ApiResponse.error("获取规则失败: " + e.getMessage());
        }
    }

    @PostMapping
    public ApiResponse<EmailRule> createRule(
            @RequestBody EmailRuleRequest request,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            EmailRule rule = emailRuleService.createRule(request, username);
            return ApiResponse.success("规则创建成功", rule);
        } catch (Exception e) {
            return ApiResponse.error("创建规则失败: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ApiResponse<EmailRule> updateRule(
            @PathVariable Long id,
            @RequestBody EmailRuleRequest request,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            EmailRule rule = emailRuleService.updateRule(id, request, username);
            return ApiResponse.success("规则更新成功", rule);
        } catch (Exception e) {
            return ApiResponse.error("更新规则失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteRule(
            @PathVariable Long id,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            emailRuleService.deleteRule(id, username);
            return ApiResponse.success("规则删除成功", null);
        } catch (Exception e) {
            return ApiResponse.error("删除规则失败: " + e.getMessage());
        }
    }

    @PostMapping("/{id}/toggle")
    public ApiResponse<EmailRule> toggleRule(
            @PathVariable Long id,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            EmailRule rule = emailRuleService.toggleRule(id, username);
            return ApiResponse.success("规则状态已切换", rule);
        } catch (Exception e) {
            return ApiResponse.error("切换规则状态失败: " + e.getMessage());
        }
    }
}
