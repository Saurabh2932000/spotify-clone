package com.spotify.clone.Service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.spotify.clone.Entity.Playlist;
import com.spotify.clone.Entity.Song;
import com.spotify.clone.Entity.User;
import com.spotify.clone.Repository.PlaylistRepository;
import com.spotify.clone.Repository.SongRepository;
import com.spotify.clone.Repository.UserRepository;

import jakarta.transaction.Transactional;

@Service
public class PlaylistService {

    @Autowired
    private PlaylistRepository playlistRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SongRepository songRepository;

    // Create a new playlist for a user
    public Playlist createPlaylist(String username, String name) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("User not found");
        }

        Playlist playlist = new Playlist();
        playlist.setName(name);
        playlist.setUser(user);
        return playlistRepository.save(playlist);
    }

    // Get all playlists for a user
    @Transactional // Ensures session remains open while fetching playlists
    public List<Playlist> getUserPlaylists(String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("User not found");
        }

        return playlistRepository.findByUserId(user.getId());
    }

    // Add a song to a playlist
    @Transactional // ✅ Add this annotation
    public Playlist addSongToPlaylist(Long playlistId, Long songId) {
        Playlist playlist = playlistRepository.findById(playlistId).orElse(null);
        if (playlist == null) {
            throw new RuntimeException("Playlist not found");
        }

        Song song = songRepository.findById(songId).orElse(null);
        if (song == null) {
            throw new RuntimeException("Song not found");
        }

        playlist.getSongs().add(song);
        return playlistRepository.save(playlist);
    }
}
