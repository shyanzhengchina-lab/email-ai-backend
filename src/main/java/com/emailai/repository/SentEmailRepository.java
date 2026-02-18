package com.emailai.repository;

import com.emailai.model.EmailAccount;
import com.emailai.model.SentEmail;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SentEmailRepository extends JpaRepository<SentEmail, Long> {
    List<SentEmail> findByAccountOrderBySentDateDesc(EmailAccount account);
    Page<SentEmail> findByAccountOrderBySentDateDesc(EmailAccount account, Pageable pageable);
    List<SentEmail> findByStatus(String status);
}
