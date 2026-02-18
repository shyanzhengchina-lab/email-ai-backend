package com.emailai.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "drafts")
@Data
public class Draft {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "account_id", nullable = false)
    private EmailAccount account;

    @Column(name = "to_address")
    private String toAddress;

    @Column(name = "cc_address", columnDefinition = "TEXT")
    private String ccAddress;

    @Column(name = "bcc_address", columnDefinition = "TEXT")
    private String bccAddress;

    @Column(length = 500)
    private String subject;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(name = "saved_date")
    private LocalDateTime savedDate;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        savedDate = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
