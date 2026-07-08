package com.aimusic.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;

@Entity
@Table(name = "style_configs")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StyleConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "style_name", unique = true, nullable = false)
    private String styleName;

    @Column(name = "display_name", nullable = false)
    private String displayName;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "instruments", columnDefinition = "TEXT", nullable = false)
    private String instruments;

    @Column(name = "scales", columnDefinition = "TEXT")
    private String scales;

    @Column(name = "tempo_min")
    private Integer tempoMin;

    @Column(name = "tempo_max")
    private Integer tempoMax;

    @Column(name = "default_tempo")
    private Integer defaultTempo;

    @Column(name = "is_active")
    private Boolean isActive;

    @PrePersist
    protected void onCreate() {
        if (isActive == null) {
            isActive = true;
        }
    }
}