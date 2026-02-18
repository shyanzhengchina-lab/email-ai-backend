package com.emailai.repository;

import com.emailai.model.Email;
import com.emailai.model.EmailAccount;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface EmailRepository extends JpaRepository<Email, Long> {
    List<Email> findByAccountOrderByReceivedDateDesc(EmailAccount account);
    Page<Email> findByAccountOrderByReceivedDateDesc(EmailAccount account, Pageable pageable);
    Optional<Email> findByMessageId(String messageId);
    List<Email> findByAccountAndAiProcessedFalse(EmailAccount account);
    List<Email> findByAccountAndReceivedDateAfter(EmailAccount account, LocalDateTime date);
    List<Email> findByAccountAndAiCategory(EmailAccount account, String category);
    List<Email> findByAccountAndAiPriority(EmailAccount account, Integer priority);
    List<Email> findByAccountAndAiPriorityGreaterThanEqual(EmailAccount account, Integer priority);

    @Query("SELECT COUNT(e) FROM Email e WHERE e.account = :account AND e.isRead = false")
    long countUnreadByAccount(EmailAccount account);
}
