package com.emailai.repository;

import com.emailai.model.Draft;
import com.emailai.model.EmailAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DraftRepository extends JpaRepository<Draft, Long> {
    List<Draft> findByAccountOrderByUpdatedAtDesc(EmailAccount account);
}
