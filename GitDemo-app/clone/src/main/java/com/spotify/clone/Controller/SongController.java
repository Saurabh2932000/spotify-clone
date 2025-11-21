package com.spotify.clone.Controller;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.spotify.clone.Entity.Song;
import com.spotify.clone.Entity.User;
import com.spotify.clone.Repository.SongRepository;
import com.spotify.clone.Repository.UserRepository;
import com.spotify.clone.Service.HistoryService;
import com.spotify.clone.Service.StorageService;

@RestController
@RequestMapping("/songs")
public class SongController {

    private final String uploadDir = "C:/Users/sj293/OneDrive/Desktop/SpotifyClone/clone/src/main/resources/static/uploads/";

    @Autowired
    private HistoryService historyService;

    @Autowired
    private SongRepository songRepository;

    @Autowired
    private StorageService storageService;

    @Autowired
    private UserRepository userRepository;

    @GetMapping
    public List<Song> getAllSongs() {
        return songRepository.findAll();
    }

    @PostMapping("/upload")
    @PreAuthorize("hasAuthority('USER')")
    public Song uploadSong(@RequestParam("title") String title,
            @RequestParam("artist") String artist,
            @RequestParam("album") String album,
            @RequestParam("genre") String genre,
            @RequestParam("file") MultipartFile file) throws IOException {

        System.out.println("Received title: " + title);
        System.out.println("Received artist: " + artist);
        System.out.println("Received album: " + album);
        System.out.println("Received genre: " + genre);

        String fileUrl = storageService.storeFile(file);
        Song song = new Song();
        song.setTitle(title);
        song.setArtist(artist);
        song.setAlbum(album);
        song.setGenre(genre);
        song.setUrl(fileUrl);

        return songRepository.save(song);
    }

    // @GetMapping("/stream/{filename}")
    // public ResponseEntity<Resource> streamSong(@PathVariable String filename)
    // throws IOException {
    // Path filePath = Paths.get(uploadDir + filename);
    // Resource file = new UrlResource(filePath.toUri());

    // if (file.exists() || file.isReadable()) {
    // return ResponseEntity.ok()
    // .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename +
    // "\"")
    // .contentType(MediaType.parseMediaType("audio/mpeg"))
    // .body(file);
    // } else {
    // return ResponseEntity.status(404).build();
    // }
    // }

    // @GetMapping("/stream/{filename}")
    // public ResponseEntity<Resource> streamSong(@PathVariable String filename,
    // Authentication authentication) {
    // String username = authentication.getName();
    // User user = userRepository.findByUsername(username);
    // if (user == null) {
    // throw new RuntimeException("User not found");

    // }

    // Song song = songRepository.findByUrl("/songs/stream/" + filename)
    // .orElseThrow(() -> new RuntimeException("Song not found"));

    // historyService.addToHistory(user.getId(), song.getId());

    // return
    // ResponseEntity.ok().contentType(MediaType.parseMediaType("audio/mpeg"))
    // .body(new UrlResource(Paths.get("uploads/" + filename).toUri()));
    // }

    @GetMapping("/stream/{filename}")
    public ResponseEntity<Resource> streamSong(@PathVariable String filename, Authentication authentication) {
        // Get username from authentication
        String username = authentication.getName();
        System.out.println("🔍 Username: " + username);

        // Find user in database
        User user = userRepository.findByUsername(username);
        if (user == null) {
            System.out.println("❌ User not found: " + username);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }

        // Construct expected song URL
        String songUrl = "/songs/stream/" + filename;
        System.out.println("🔍 Searching for song with URL: " + songUrl);

        // Find song in database
        Song song = songRepository.findByUrl(songUrl);
        if (song == null) {
            System.out.println("❌ Song not found in database: " + songUrl);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }

        // Add to history
        historyService.addToHistory(user.getId(), song.getId());

        // Ensure uploads directory is correct
        Path filePath = Paths.get("clone/src/main/resources/static/uploads/").resolve(filename).normalize();

        System.out.println("🔍 Expected File Path: " + filePath.toAbsolutePath());

        try {
            Resource fileResource = new UrlResource(filePath.toUri());

            // Validate if file exists and is readable
            if (!fileResource.exists() || !fileResource.isReadable()) {
                System.out.println("❌ File not found: " + filePath.toAbsolutePath());
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
            }

            System.out.println("✅ Streaming file: " + filename);
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType("audio/mpeg"))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                    .body(fileResource);
        } catch (MalformedURLException e) {
            System.out.println("❌ Error: Malformed URL");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
    }

}
