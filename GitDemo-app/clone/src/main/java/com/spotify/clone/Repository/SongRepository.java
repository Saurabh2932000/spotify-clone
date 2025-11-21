package com.spotify.clone.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.spotify.clone.Entity.Song;

public interface SongRepository extends JpaRepository<Song, Long> {

    Song findByUrl(String url); // ✅ Add this method

    List<Song> findByGenre(String genre);

}
