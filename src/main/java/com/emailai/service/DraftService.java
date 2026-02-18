package com.emailai.service;

import com.emailai.dto.DraftRequest;
import com.emailai.dto.DraftResponse;
import com.emailai.model.Draft;
import com.emailai.model.EmailAccount;
import com.emailai.repository.DraftRepository;
import com.emailai.repository.EmailAccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DraftService {

    private final DraftRepository draftRepository;
    private final EmailAccountRepository emailAccountRepository;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String DRAFT_CACHE_PREFIX = "draft:";
    private static final long CACHE_EXPIRATION = 24; // 24 hours

    @Transactional
    public DraftResponse saveDraft(DraftRequest request) {
        EmailAccount account = emailAccountRepository.findById(request.getAccountId())
                .orElseThrow(() -> new RuntimeException("邮箱账户不存在"));

        Draft draft = new Draft();
        draft.setAccount(account);
        draft.setToAddress(request.getToAddress());
        draft.setCcAddress(request.getCcAddress());
        draft.setBccAddress(request.getBccAddress());
        draft.setSubject(request.getSubject());
        draft.setContent(request.getContent());

        draft = draftRepository.save(draft);
        log.info("Draft saved: {}", draft.getId());

        // 缓存到 Redis
        cacheDraft(draft);

        return convertToResponse(draft);
    }

    @Transactional
    public DraftResponse updateDraft(Long id, DraftRequest request) {
        Draft draft = draftRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("草稿不存在"));

        draft.setToAddress(request.getToAddress());
        draft.setCcAddress(request.getCcAddress());
        draft.setBccAddress(request.getBccAddress());
        draft.setSubject(request.getSubject());
        draft.setContent(request.getContent());

        draft = draftRepository.save(draft);
        log.info("Draft updated: {}", draft.getId());

        // 更新缓存
        cacheDraft(draft);

        return convertToResponse(draft);
    }

    public DraftResponse getDraft(Long id) {
        // 先从缓存获取
        String cacheKey = DRAFT_CACHE_PREFIX + id;
        DraftResponse cached = (DraftResponse) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return cached;
        }

        // 缓存未命中,从数据库获取
        Draft draft = draftRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("草稿不存在"));

        DraftResponse response = convertToResponse(draft);
        cacheDraft(draft);

        return response;
    }

    public List<DraftResponse> getDraftsByAccount(Long accountId) {
        EmailAccount account = emailAccountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("邮箱账户不存在"));

        List<Draft> drafts = draftRepository.findByAccountOrderByUpdatedAtDesc(account);
        return drafts.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteDraft(Long id) {
        Draft draft = draftRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("草稿不存在"));

        draftRepository.delete(draft);
        log.info("Draft deleted: {}", id);

        // 删除缓存
        String cacheKey = DRAFT_CACHE_PREFIX + id;
        redisTemplate.delete(cacheKey);
    }

    private void cacheDraft(Draft draft) {
        String cacheKey = DRAFT_CACHE_PREFIX + draft.getId();
        DraftResponse response = convertToResponse(draft);
        redisTemplate.opsForValue().set(cacheKey, response, CACHE_EXPIRATION, TimeUnit.HOURS);
    }

    private DraftResponse convertToResponse(Draft draft) {
        return new DraftResponse(
                draft.getId(),
                draft.getAccount().getId(),
                draft.getToAddress(),
                draft.getCcAddress(),
                draft.getBccAddress(),
                draft.getSubject(),
                draft.getContent(),
                draft.getSavedDate(),
                draft.getUpdatedAt()
        );
    }
}
