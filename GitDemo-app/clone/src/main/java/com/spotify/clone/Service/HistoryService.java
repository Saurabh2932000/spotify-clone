package com.spotify.clone.Service;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.spotify.clone.Entity.History;
import com.spotify.clone.Entity.Song;
import com.spotify.clone.Entity.User;
import com.spotify.clone.Repository.HistoryRepository;
import com.spotify.clone.Repository.SongRepository;
import com.spotify.clone.Repository.UserRepository;

@Service
public class HistoryService {

    @Autowired
    private HistoryRepository historyRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SongRepository songRepository;

    public void addToHistory(Long userId, Long songId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        Song song = songRepository.findById(songId).orElseThrow(() -> new RuntimeException("Song not found"));

        History history = new History();
        history.setUser(user);
        history.setSong(song);
        history.setPlayedAt(new Date());

        historyRepository.save(history);
    }

    public List<History> getUserHistory(Long userId) {
        return historyRepository.findByUserId(userId);
    }
}
