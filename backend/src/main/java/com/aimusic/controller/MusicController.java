package com.aimusic.controller;

import com.aimusic.entity.MusicComposition;
import com.aimusic.entity.StyleConfig;
import com.aimusic.service.MusicService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = "*")
public class MusicController {

    @Autowired
    private MusicService musicService;

    @GetMapping("/styles")
    public ResponseEntity<List<StyleConfig>> getAllStyles() {
        List<StyleConfig> styles = musicService.getAllStyles();
        return ResponseEntity.ok(styles);
    }

    @GetMapping("/styles/{styleName}")
    public ResponseEntity<StyleConfig> getStyleByName(@PathVariable String styleName) {
        Optional<StyleConfig> style = musicService.getStyleByName(styleName);
        return style.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/music/generate")
    public ResponseEntity<MusicComposition> generateMusic(@RequestBody Map<String, String> request) {
        try {
            String name = request.getOrDefault("name", "Untitled Composition");
            String frontKeywords = request.getOrDefault("frontKeywords", "");
            String middleKeywords = request.getOrDefault("middleKeywords", "");
            String endKeywords = request.getOrDefault("endKeywords", "");
            String style = request.getOrDefault("style", "pop");
            String instruments = request.getOrDefault("instruments", "");

            MusicComposition composition = musicService.generateAndSaveMusic(
                    name, frontKeywords, middleKeywords, endKeywords, style, instruments);

            return ResponseEntity.status(HttpStatus.CREATED).body(composition);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/music/generate/temp")
    public ResponseEntity<byte[]> generateTemporaryMusic(@RequestBody Map<String, String> request) {
        try {
            String frontKeywords = request.getOrDefault("frontKeywords", "");
            String middleKeywords = request.getOrDefault("middleKeywords", "");
            String endKeywords = request.getOrDefault("endKeywords", "");
            String style = request.getOrDefault("style", "pop");

            byte[] midiData = musicService.generateMusic(frontKeywords, middleKeywords, endKeywords, style);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("audio/midi"));
            headers.setContentDispositionFormData("attachment", "generated.mid");
            headers.setContentLength(midiData.length);

            return new ResponseEntity<>(midiData, headers, HttpStatus.OK);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/music/generate/with-notation")
    public ResponseEntity<Map<String, Object>> generateMusicWithNotation(@RequestBody Map<String, String> request) {
        try {
            String frontKeywords = request.getOrDefault("frontKeywords", "");
            String middleKeywords = request.getOrDefault("middleKeywords", "");
            String endKeywords = request.getOrDefault("endKeywords", "");
            String style = request.getOrDefault("style", "pop");
            String instruments = request.getOrDefault("instruments", "piano");

            Map<String, Object> result = musicService.generateMusicWithNotation(
                    frontKeywords, middleKeywords, endKeywords, style, instruments);

            return ResponseEntity.ok(result);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/music")
    public ResponseEntity<List<MusicComposition>> getAllCompositions() {
        List<MusicComposition> compositions = musicService.getAllCompositions();
        return ResponseEntity.ok(compositions);
    }

    @GetMapping("/music/{id}")
    public ResponseEntity<MusicComposition> getCompositionById(@PathVariable Long id) {
        Optional<MusicComposition> composition = musicService.getCompositionById(id);
        return composition.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/music/{id}/midi")
    public ResponseEntity<byte[]> getCompositionMidi(@PathVariable Long id) {
        Optional<MusicComposition> composition = musicService.getCompositionById(id);
        
        if (composition.isPresent()) {
            byte[] midiData = composition.get().getMidiData();
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("audio/midi"));
            headers.setContentDispositionFormData("attachment", 
                    "composition_" + id + ".mid");
            headers.setContentLength(midiData.length);

            return new ResponseEntity<>(midiData, headers, HttpStatus.OK);
        }
        
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/music/style/{style}")
    public ResponseEntity<List<MusicComposition>> getCompositionsByStyle(@PathVariable String style) {
        List<MusicComposition> compositions = musicService.getCompositionsByStyle(style);
        return ResponseEntity.ok(compositions);
    }

    @GetMapping("/music/search")
    public ResponseEntity<List<MusicComposition>> searchCompositions(@RequestParam String query) {
        List<MusicComposition> compositions = musicService.searchCompositions(query);
        return ResponseEntity.ok(compositions);
    }

    @DeleteMapping("/music/{id}")
    public ResponseEntity<Void> deleteComposition(@PathVariable Long id) {
        musicService.deleteComposition(id);
        return ResponseEntity.noContent().build();
    }
}
