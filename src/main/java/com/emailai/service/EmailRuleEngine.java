package com.emailai.service;

import com.emailai.model.Email;
import com.emailai.model.EmailRule;
import com.emailai.repository.EmailRepository;
import com.emailai.repository.EmailRuleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailRuleEngine {

    private final EmailRuleRepository emailRuleRepository;
    private final EmailRepository emailRepository;

    @Transactional
    public void applyRules(Email email) {
        List<EmailRule> rules = emailRuleRepository.findByUserIdAndEnabledTrueOrderByPriorityDesc(
                email.getUser().getId()
        );

        for (EmailRule rule : rules) {
            if (matchesCondition(email, rule)) {
                applyAction(email, rule);
                log.info("Applied rule '{}' to email {}", rule.getName(), email.getId());
            }
        }

        emailRepository.save(email);
    }

    private boolean matchesCondition(Email email, EmailRule rule) {
        String conditionType = rule.getConditionType();
        String operator = rule.getConditionOperator();
        String value = rule.getConditionValue();

        if (conditionType == null || operator == null || value == null) {
            return false;
        }

        String fieldValue = getFieldValue(email, conditionType);
        if (fieldValue == null) {
            return false;
        }

        switch (operator) {
            case "contains":
                return fieldValue.toLowerCase().contains(value.toLowerCase());
            case "equals":
                return fieldValue.equalsIgnoreCase(value);
            case "startsWith":
                return fieldValue.toLowerCase().startsWith(value.toLowerCase());
            case "endsWith":
                return fieldValue.toLowerCase().endsWith(value.toLowerCase());
            case "greaterThan":
                try {
                    return Integer.parseInt(fieldValue) > Integer.parseInt(value);
                } catch (NumberFormatException e) {
                    return false;
                }
            case "lessThan":
                try {
                    return Integer.parseInt(fieldValue) < Integer.parseInt(value);
                } catch (NumberFormatException e) {
                    return false;
                }
            default:
                return false;
        }
    }

    private String getFieldValue(Email email, String fieldName) {
        switch (fieldName) {
            case "from":
                return email.getFromAddress();
            case "to":
                return email.getToAddress();
            case "subject":
                return email.getSubject();
            case "body":
                return email.getBody();
            case "category":
                return email.getCategory();
            case "priority":
                return String.valueOf(email.getPriority());
            default:
                return null;
        }
    }

    private void applyAction(Email email, EmailRule rule) {
        String actionType = rule.getActionType();
        String actionValue = rule.getActionValue();

        if (actionType == null) {
            return;
        }

        switch (actionType) {
            case "categorize":
                email.setCategory(actionValue);
                break;
            case "setPriority":
                try {
                    email.setPriority(Integer.parseInt(actionValue));
                } catch (NumberFormatException e) {
                    log.error("Invalid priority value: {}", actionValue);
                }
                break;
            case "markAsRead":
                email.setRead(true);
                break;
            case "delete":
                emailRepository.delete(email);
                break;
            default:
                log.warn("Unknown action type: {}", actionType);
        }
    }
}
