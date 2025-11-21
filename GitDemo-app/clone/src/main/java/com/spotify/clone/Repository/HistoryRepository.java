package com.spotify.clone.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.spotify.clone.Entity.History;

public interface HistoryRepository extends JpaRepository<History, Long> {
    List<History> findByUserId(Long userId);

}
