package com.spotify.clone.Controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.spotify.clone.Entity.Song;
import com.spotify.clone.Entity.User;
import com.spotify.clone.Repository.SongRepository;
import com.spotify.clone.Repository.UserRepository;

import jakarta.transaction.Transactional;

@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SongRepository songRepository;

    /**
     * Like a song by its ID.
     */
    @Transactional
    @PostMapping("/like/{songId}")
    public String likeSong(@PathVariable Long songId, Authentication authentication) {
        String username = authentication.getName();

        // Find user by username
        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("User not found");

        }

        // Find song by ID
        Song song = songRepository.findById(songId)
                .orElseThrow(() -> new RuntimeException("Song not found"));

        // Add song to user's liked songs
        if (!user.getLikedSongs().contains(song)) {
            user.getLikedSongs().add(song);
            userRepository.save(user);
            return "Song liked successfully!";
        }

        return "Song already liked!";
    }

    /**
     * Get the list of liked songs for the authenticated user.
     */
    @Transactional
    @GetMapping("/liked")
    public List<Song> getLikedSongs(Authentication authentication) {
        String username = authentication.getName();

        // Find user by username
        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("User not found");

        }

        return user.getLikedSongs();
    }
}