package com.emailai.controller;

import com.emailai.dto.ApiResponse;
import com.emailai.dto.EmailAccountRequest;
import com.emailai.dto.EmailAccountResponse;
import com.emailai.service.EmailAccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class EmailAccountController {

    private final EmailAccountService accountService;

    @PostMapping
    public ApiResponse<EmailAccountResponse> addAccount(@Valid @RequestBody EmailAccountRequest request) {
        try {
            EmailAccountResponse response = accountService.addAccount(request);
            return ApiResponse.success("邮箱账号添加成功", response);
        } catch (Exception e) {
            return ApiResponse.error("添加失败: " + e.getMessage());
        }
    }

    @GetMapping
    public ApiResponse<List<EmailAccountResponse>> getAllAccounts() {
        try {
            List<EmailAccountResponse> accounts = accountService.getAllAccounts();
            return ApiResponse.success(accounts);
        } catch (Exception e) {
            return ApiResponse.error("获取账号列表失败: " + e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ApiResponse<EmailAccountResponse> getAccount(@PathVariable Long id) {
        try {
            EmailAccountResponse account = accountService.getAccount(id);
            return ApiResponse.success(account);
        } catch (Exception e) {
            return ApiResponse.error("获取账号失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteAccount(@PathVariable Long id) {
        try {
            accountService.deleteAccount(id);
            return ApiResponse.success("账号删除成功", null);
        } catch (Exception e) {
            return ApiResponse.error("删除失败: " + e.getMessage());
        }
    }

    @PostMapping("/{id}/sync")
    public ApiResponse<Void> syncAccount(@PathVariable Long id) {
        try {
            accountService.syncAccount(id);
            return ApiResponse.success("同步任务已启动", null);
        } catch (Exception e) {
            return ApiResponse.error("同步失败: " + e.getMessage());
        }
    }
}
