package com.spotify.clone.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.spotify.clone.Entity.History;
import com.spotify.clone.Entity.Song;
import com.spotify.clone.Entity.User;
import com.spotify.clone.Repository.HistoryRepository;
import com.spotify.clone.Repository.SongRepository;
import com.spotify.clone.Repository.UserRepository;

@Service
public class RecommendationService {

    @Autowired
    private HistoryRepository historyRepository;

    @Autowired
    private SongRepository songRepository;

    @Autowired
    private UserRepository userRepository;

    public List<Song> getRecommendedSongs(String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("User not found");
        }

        List<History> historyList = historyRepository.findByUserId(user.getId());

        if (historyList.isEmpty()) {
            return new ArrayList<>(); // No history, return empty list
        }

        // Count most played genres
        Map<String, Integer> genreCount = new HashMap<>();
        for (History history : historyList) {
            String genre = history.getSong().getGenre();
            genreCount.put(genre, genreCount.getOrDefault(genre, 0) + 1);
        }

        // Find top genre
        String topGenre = genreCount.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);

        if (topGenre == null) {
            return new ArrayList<>();
        }

        // Recommend songs from the top genre
        return songRepository.findByGenre(topGenre);
    }
}
