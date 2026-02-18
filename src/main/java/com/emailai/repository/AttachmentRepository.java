package com.emailai.repository;

import com.emailai.model.Attachment;
import com.emailai.model.Email;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AttachmentRepository extends JpaRepository<Attachment, Long> {
    List<Attachment> findByEmail(Email email);
    List<Attachment> findByEmailId(Long emailId);
}
