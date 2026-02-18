package com.emailai.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "search_history")
@Data
public class SearchHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 500)
    private String query;

    @Column(name = "result_count")
    private Integer resultCount;

    @Column(name = "search_date")
    private LocalDateTime searchDate;

    @PrePersist
    protected void onCreate() {
        searchDate = LocalDateTime.now();
    }
}
