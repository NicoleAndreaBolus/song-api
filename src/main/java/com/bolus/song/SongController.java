package com.bolus.song;

import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@Controller
@RequestMapping("/bolus/songs")
@CrossOrigin(originPatterns = "*", allowCredentials = "true")

public class SongController {

    private final SongRepository repository;

    public SongController(SongRepository repository) {
        this.repository = repository;
    }

    // POST /bolus/songs
    @PostMapping
    public @ResponseBody ResponseEntity<Song> createSong(@RequestBody Song song) {
        song.setId(null);
        Song saved = repository.save(song);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(saved.getId())
                .toUri();

        // Returns a 200 OK status instead of 201 Created
        return ResponseEntity.ok(saved);
    }

    // GET /bolus/songs
    @GetMapping
    public @ResponseBody List<Song> getAllSongs() {
        return repository.findAll(Sort.by("id").ascending());
    }

    // PUT /bolus/songs/{id}
    @PutMapping("/{id}")
    public @ResponseBody ResponseEntity<Song> updateSong(@PathVariable Long id, @RequestBody Song updatedSong) {
        return repository.findById(id)
                .map(existing -> {
                    existing.setTitle(updatedSong.getTitle());
                    existing.setArtist(updatedSong.getArtist());
                    existing.setAlbum(updatedSong.getAlbum());
                    existing.setGenre(updatedSong.getGenre());
                    existing.setUrl(updatedSong.getUrl());
                    Song saved = repository.save(existing);
                    return ResponseEntity.ok(saved);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // GET /bolus/songs/{id}
    @GetMapping("/{id}")
    public @ResponseBody ResponseEntity<?> getSongById(@PathVariable Long id) {
        return repository.findById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(404)
                        .body(new ApiError("Song with ID " + id + " not found.")));
    }

    // DELETE /bolus/songs/{id}
    @DeleteMapping("/{id}")
    public @ResponseBody ResponseEntity<?> deleteSong(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.status(404)
                    .body(new ApiError("Song with ID " + id + " not found."));
        }
        repository.deleteById(id);
        return ResponseEntity.ok("Song with ID " + id + " deleted.");
    }

    // GET /bolus/songs/search/{key}
    @GetMapping("/search/{key}")
    public @ResponseBody List<Song> searchSongs(@PathVariable String key) {
        return repository
                .findByTitleContainingIgnoreCaseOrArtistContainingIgnoreCaseOrAlbumContainingIgnoreCaseOrGenreContainingIgnoreCase(
                        key, key, key, key
                );
    }

    // Simple JSON error response class
    static class ApiError {
        private String message;

        public ApiError() {}

        public ApiError(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }
}