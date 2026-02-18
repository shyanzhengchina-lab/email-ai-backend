package com.emailai.service;

import com.emailai.dto.EmailRuleRequest;
import com.emailai.model.EmailRule;
import com.emailai.model.User;
import com.emailai.repository.EmailRuleRepository;
import com.emailai.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmailRuleService {

    private final EmailRuleRepository emailRuleRepository;
    private final UserRepository userRepository;

    public List<EmailRule> getUserRules(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        return emailRuleRepository.findByUserIdOrderByPriorityDesc(user.getId());
    }

    @Transactional
    public EmailRule createRule(EmailRuleRequest request, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        EmailRule rule = new EmailRule();
        rule.setUser(user);
        rule.setName(request.getName());
        rule.setDescription(request.getDescription());
        rule.setEnabled(request.getEnabled() != null ? request.getEnabled() : true);
        rule.setPriority(request.getPriority() != null ? request.getPriority() : 0);
        rule.setConditionType(request.getConditionType());
        rule.setConditionOperator(request.getConditionOperator());
        rule.setConditionValue(request.getConditionValue());
        rule.setActionType(request.getActionType());
        rule.setActionValue(request.getActionValue());

        return emailRuleRepository.save(rule);
    }

    @Transactional
    public EmailRule updateRule(Long id, EmailRuleRequest request, String username) {
        EmailRule rule = emailRuleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("规则不存在"));

        if (!rule.getUser().getUsername().equals(username)) {
            throw new RuntimeException("无权限修改此规则");
        }

        if (request.getName() != null) {
            rule.setName(request.getName());
        }
        if (request.getDescription() != null) {
            rule.setDescription(request.getDescription());
        }
        if (request.getEnabled() != null) {
            rule.setEnabled(request.getEnabled());
        }
        if (request.getPriority() != null) {
            rule.setPriority(request.getPriority());
        }
        if (request.getConditionType() != null) {
            rule.setConditionType(request.getConditionType());
        }
        if (request.getConditionOperator() != null) {
            rule.setConditionOperator(request.getConditionOperator());
        }
        if (request.getConditionValue() != null) {
            rule.setConditionValue(request.getConditionValue());
        }
        if (request.getActionType() != null) {
            rule.setActionType(request.getActionType());
        }
        if (request.getActionValue() != null) {
            rule.setActionValue(request.getActionValue());
        }

        return emailRuleRepository.save(rule);
    }

    @Transactional
    public void deleteRule(Long id, String username) {
        EmailRule rule = emailRuleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("规则不存在"));

        if (!rule.getUser().getUsername().equals(username)) {
            throw new RuntimeException("无权限删除此规则");
        }

        emailRuleRepository.delete(rule);
    }

    @Transactional
    public EmailRule toggleRule(Long id, String username) {
        EmailRule rule = emailRuleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("规则不存在"));

        if (!rule.getUser().getUsername().equals(username)) {
            throw new RuntimeException("无权限修改此规则");
        }

        rule.setEnabled(!rule.getEnabled());
        return emailRuleRepository.save(rule);
    }
}
