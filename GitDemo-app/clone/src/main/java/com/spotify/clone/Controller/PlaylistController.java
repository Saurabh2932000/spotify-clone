package com.spotify.clone.Controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.spotify.clone.Entity.Playlist;
import com.spotify.clone.Service.PlaylistService;

@RestController
@RequestMapping("/playlists")
public class PlaylistController {

    @Autowired
    private PlaylistService playlistService;

    // API to create a playlist
    @PostMapping("/create")
    public Playlist createPlaylist(@RequestParam String name, Authentication authentication) {
        String username = authentication.getName();
        return playlistService.createPlaylist(username, name);
    }

    // API to get all playlists of a user
    @GetMapping
    public List<Playlist> getUserPlaylists(Authentication authentication) {
        String username = authentication.getName();
        return playlistService.getUserPlaylists(username);
    }

    // API to add a song to a playlist

    @PostMapping("/{playlistId}/add/{songId}")
    public Playlist addSongToPlaylist(@PathVariable Long playlistId, @PathVariable Long songId) {
        return playlistService.addSongToPlaylist(playlistId, songId);
    }
}
