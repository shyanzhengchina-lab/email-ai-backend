package com.emailai.repository;

import com.emailai.model.EmailAccount;
import com.emailai.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface EmailAccountRepository extends JpaRepository<EmailAccount, Long> {
    Optional<EmailAccount> findByEmail(String email);
    boolean existsByEmail(String email);
    List<EmailAccount> findByUser(User user);
    Optional<EmailAccount> findByIdAndUser(Long id, User user);
}
