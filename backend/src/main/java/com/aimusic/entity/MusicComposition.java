package com.aimusic.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "music_compositions")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MusicComposition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "front_keywords", columnDefinition = "TEXT")
    private String frontKeywords;

    @Column(name = "middle_keywords", columnDefinition = "TEXT")
    private String middleKeywords;

    @Column(name = "end_keywords", columnDefinition = "TEXT")
    private String endKeywords;

    @Column(name = "style", nullable = false)
    private String style;

    @Column(name = "midi_data", columnDefinition = "BLOB")
    private byte[] midiData;

    @Column(name = "midi_path")
    private String midiPath;

    @Column(name = "duration_seconds")
    private Integer durationSeconds;

    @Column(name = "tempo")
    private Integer tempo;

    @Column(name = "instrument")
    private String instrument;

    @Column(name = "score_notation", columnDefinition = "TEXT")
    private String scoreNotation;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}