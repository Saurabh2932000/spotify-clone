package com.spotify.clone.Controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.spotify.clone.Entity.History;
import com.spotify.clone.Entity.User;
import com.spotify.clone.Repository.UserRepository;
import com.spotify.clone.Service.HistoryService;

@RestController
@RequestMapping("/history")
public class HistoryController {

    @Autowired
    private HistoryService historyService;

    @Autowired
    private UserRepository userRepository;

    @GetMapping
    public List<History> getUserHistory(Authentication authentication) {
        String username = authentication.getName();
        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("User not found");
        }

        return historyService.getUserHistory(user.getId());
    }
}
