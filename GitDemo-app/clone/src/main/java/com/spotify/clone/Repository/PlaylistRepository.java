package com.spotify.clone.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.spotify.clone.Entity.Playlist;

public interface PlaylistRepository extends JpaRepository<Playlist, Long> {
    @EntityGraph(attributePaths = { "songs" }) // Eagerly fetch songs
    List<Playlist> findByUserId(Long userId);

}
