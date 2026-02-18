package com.emailai.repository;

import com.emailai.model.SearchHistory;
import com.emailai.model.User;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SearchHistoryRepository extends JpaRepository<SearchHistory, Long> {

    List<SearchHistory> findByUserOrderBySearchDateDesc(User user, Pageable pageable);

    @Query("SELECT DISTINCT sh.query FROM SearchHistory sh WHERE sh.user = :user AND sh.query LIKE :prefix% ORDER BY sh.searchDate DESC")
    List<String> findSuggestions(@Param("user") User user, @Param("prefix") String prefix, Pageable pageable);

    @Query("SELECT sh.query, COUNT(sh) as count FROM SearchHistory sh WHERE sh.user = :user AND sh.searchDate >= :since GROUP BY sh.query ORDER BY count DESC")
    List<Object[]> findPopularSearches(@Param("user") User user, @Param("since") LocalDateTime since, Pageable pageable);

    void deleteByUserAndSearchDateBefore(User user, LocalDateTime date);
}
