package com.spotify.clone.Controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.spotify.clone.Entity.Song;
import com.spotify.clone.Service.RecommendationService;

@RestController
@RequestMapping("/recommendations")
public class RecommendationController {

    @Autowired
    private RecommendationService recommendationService;

    @GetMapping
    public List<Song> getRecommendations(Authentication authentication) {
        String username = authentication.getName();
        System.out.println("User name:-" + username);
        return recommendationService.getRecommendedSongs(username);
    }
}
