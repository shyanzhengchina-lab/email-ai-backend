package com.emailai.service;

import com.emailai.dto.AdvancedSearchRequest;
import com.emailai.dto.EmailResponse;
import com.emailai.model.Email;
import com.emailai.repository.EmailRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import javax.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdvancedSearchService {

    private final EmailRepository emailRepository;

    public Page<EmailResponse> advancedSearch(AdvancedSearchRequest request, String username) {
        Specification<Email> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // 用户过滤
            predicates.add(criteriaBuilder.equal(root.get("user").get("username"), username));

            // 关键词搜索（在主题和正文中）
            if (request.getKeyword() != null && !request.getKeyword().isEmpty()) {
                String keyword = "%" + request.getKeyword() + "%";
                Predicate subjectMatch = criteriaBuilder.like(root.get("subject"), keyword);
                Predicate bodyMatch = criteriaBuilder.like(root.get("body"), keyword);
                predicates.add(criteriaBuilder.or(subjectMatch, bodyMatch));
            }

            // 发件人过滤
            if (request.getFromAddress() != null && !request.getFromAddress().isEmpty()) {
                predicates.add(criteriaBuilder.like(
                        root.get("fromAddress"),
                        "%" + request.getFromAddress() + "%"
                ));
            }

            // 收件人过滤
            if (request.getToAddress() != null && !request.getToAddress().isEmpty()) {
                predicates.add(criteriaBuilder.like(
                        root.get("toAddress"),
                        "%" + request.getToAddress() + "%"
                ));
            }

            // 主题过滤
            if (request.getSubject() != null && !request.getSubject().isEmpty()) {
                predicates.add(criteriaBuilder.like(
                        root.get("subject"),
                        "%" + request.getSubject() + "%"
                ));
            }

            // 分类过滤
            if (request.getCategories() != null && !request.getCategories().isEmpty()) {
                predicates.add(root.get("category").in(request.getCategories()));
            }

            // 优先级过滤
            if (request.getMinPriority() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(
                        root.get("priority"),
                        request.getMinPriority()
                ));
            }

            if (request.getMaxPriority() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(
                        root.get("priority"),
                        request.getMaxPriority()
                ));
            }

            // 已读/未读过滤
            if (request.getIsRead() != null) {
                predicates.add(criteriaBuilder.equal(root.get("isRead"), request.getIsRead()));
            }

            // 附件过滤
            if (request.getHasAttachment() != null && request.getHasAttachment()) {
                predicates.add(criteriaBuilder.isNotEmpty(root.get("attachments")));
            }

            // 日期范围过滤
            if (request.getStartDate() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(
                        root.get("receivedAt"),
                        request.getStartDate()
                ));
            }

            if (request.getEndDate() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(
                        root.get("receivedAt"),
                        request.getEndDate()
                ));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };

        Pageable pageable = PageRequest.of(
                request.getPage(),
                request.getSize(),
                Sort.by(Sort.Direction.DESC, "receivedAt")
        );

        Page<Email> emails = emailRepository.findAll(spec, pageable);

        return emails.map(this::convertToResponse);
    }

    private EmailResponse convertToResponse(Email email) {
        EmailResponse response = new EmailResponse();
        response.setId(email.getId());
        response.setFromAddress(email.getFromAddress());
        response.setToAddress(email.getToAddress());
        response.setSubject(email.getSubject());
        response.setBody(email.getBody());
        response.setReceivedAt(email.getReceivedAt());
        response.setRead(email.isRead());
        response.setCategory(email.getCategory());
        response.setPriority(email.getPriority());
        response.setHasAttachment(!email.getAttachments().isEmpty());
        return response;
    }
}
