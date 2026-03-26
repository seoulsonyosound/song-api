package com.alejos.song;

import java.util.Collections;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/alejos/songs")
public class SongController {

    private final SongRepository songRepository;

    public SongController(SongRepository songRepository) {
        this.songRepository = songRepository;
    }

    @GetMapping
    public List<Song> getAllSongs() {
        return songRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Song> getSongById(@PathVariable Long id) {
        return songRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Song addSong(@RequestBody Song song) {
        song.setId(null);
        return songRepository.save(song);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Song> updateSong(@PathVariable Long id, @RequestBody Song updated) {
        return songRepository.findById(id)
                .map(existing -> {
                    existing.setTitle(updated.getTitle());
                    existing.setArtist(updated.getArtist());
                    existing.setAlbum(updated.getAlbum());
                    existing.setGenre(updated.getGenre());
                    existing.setUrl(updated.getUrl());
                    return ResponseEntity.ok(songRepository.save(existing));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteSong(@PathVariable Long id) {
        if (!songRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        songRepository.deleteById(id);
        return ResponseEntity.ok("Song with ID " + id + " deleted.");
    }


    @GetMapping("/search/{term}")
    public List<Song> search(@PathVariable String term) {
        if (term == null) {
            return Collections.emptyList();
        }

        String q = term.trim();

        if (q.isEmpty() || q.equalsIgnoreCase("empty")) {
            return Collections.emptyList();
        }

        return songRepository
                .findByTitleContainingIgnoreCaseOrArtistContainingIgnoreCaseOrAlbumContainingIgnoreCaseOrGenreContainingIgnoreCase(
                        q, q, q, q
                );
    }
}