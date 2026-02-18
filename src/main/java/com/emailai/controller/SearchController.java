package com.emailai.controller;

import com.emailai.dto.AdvancedSearchRequest;
import com.emailai.dto.ApiResponse;
import com.emailai.dto.EmailResponse;
import com.emailai.service.AdvancedSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class SearchController {

    private final AdvancedSearchService advancedSearchService;

    @PostMapping("/advanced")
    public ApiResponse<Page<EmailResponse>> advancedSearch(
            @RequestBody AdvancedSearchRequest request,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            Page<EmailResponse> results = advancedSearchService.advancedSearch(request, username);
            return ApiResponse.success(results);
        } catch (Exception e) {
            return ApiResponse.error("搜索失败: " + e.getMessage());
        }
    }
}
