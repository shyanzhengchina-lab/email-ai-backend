package com.emailai.repository;

import com.emailai.model.EmailRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmailRuleRepository extends JpaRepository<EmailRule, Long> {

    List<EmailRule> findByUserIdAndEnabledTrueOrderByPriorityDesc(Long userId);

    List<EmailRule> findByUserIdOrderByPriorityDesc(Long userId);
}
