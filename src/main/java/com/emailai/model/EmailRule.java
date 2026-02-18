package com.emailai.model;

import lombok.Data;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "email_rules")
@Data
public class EmailRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private Boolean enabled = true;

    @Column(nullable = false)
    private Integer priority = 0;

    // 条件字段
    private String conditionType; // from, to, subject, body, category, priority

    private String conditionOperator; // contains, equals, startsWith, endsWith, greaterThan, lessThan

    @Column(columnDefinition = "TEXT")
    private String conditionValue;

    // 动作字段
    private String actionType; // move, categorize, forward, delete, markAsRead, setPriority

    @Column(columnDefinition = "TEXT")
    private String actionValue;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
