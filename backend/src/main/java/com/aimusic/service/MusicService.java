package com.aimusic.service;

import com.aimusic.entity.MusicComposition;
import com.aimusic.entity.StyleConfig;
import com.aimusic.engine.AbcToMidiConverter;
import com.aimusic.engine.MusicEngine;
import com.aimusic.repository.MusicCompositionRepository;
import com.aimusic.repository.StyleConfigRepository;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class MusicService implements InitializingBean {

    @Autowired
    private MusicCompositionRepository compositionRepository;

    @Autowired
    private StyleConfigRepository styleConfigRepository;

    @Autowired
    private MusicEngine musicEngine;

    @Autowired
    private DeepSeekService deepSeekService;

    private final Map<String, Integer> styleToInstrument = new HashMap<>();
    private final Map<String, Integer> instrumentNameToId = new HashMap<>();

    public MusicService() {
        styleToInstrument.put("classical", 1);
        styleToInstrument.put("jazz", 1);
        styleToInstrument.put("pop", 1);
        styleToInstrument.put("rock", 1);
        styleToInstrument.put("ambient", 1);
        styleToInstrument.put("chinese", 1);

        instrumentNameToId.put("piano", 1);
        instrumentNameToId.put("guitar", 25);
        instrumentNameToId.put("electric_guitar", 27);
        instrumentNameToId.put("saxophone", 66);
        instrumentNameToId.put("violin", 41);
        instrumentNameToId.put("guzheng", 80);
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        initStyleConfigs();
    }

    private void initStyleConfigs() {
        if (styleConfigRepository.count() == 0) {
            styleConfigRepository.save(StyleConfig.builder()
                    .styleName("classical")
                    .displayName("古典音乐")
                    .description("优雅的古典风格，使用钢琴、小提琴、大提琴等乐器")
                    .instruments("PIANO,VIOLIN,CELLO,FLUTE")
                    .scales("MAJOR,MINOR,HARMONIC_MINOR")
                    .tempoMin(90)
                    .tempoMax(130)
                    .defaultTempo(100)
                    .isActive(true)
                    .build());

            styleConfigRepository.save(StyleConfig.builder()
                    .styleName("jazz")
                    .displayName("爵士音乐")
                    .description("充满活力的爵士风格，使用萨克斯、小号等乐器")
                    .instruments("SAXOPHONE,TRUMPET,PIANO,BASS,DRUMS")
                    .scales("DORIAN,MIXOLYDIAN,BLUES,LYDIAN")
                    .tempoMin(100)
                    .tempoMax(160)
                    .defaultTempo(120)
                    .isActive(true)
                    .build());

            styleConfigRepository.save(StyleConfig.builder()
                    .styleName("pop")
                    .displayName("流行音乐")
                    .description("时尚的流行风格，使用吉他、贝斯、鼓等乐器")
                    .instruments("GUITAR,BASS,DRUMS,KEYBOARD")
                    .scales("MAJOR,MINOR,PENTATONIC_MAJOR")
                    .tempoMin(100)
                    .tempoMax(140)
                    .defaultTempo(120)
                    .isActive(true)
                    .build());

            styleConfigRepository.save(StyleConfig.builder()
                    .styleName("rock")
                    .displayName("摇滚音乐")
                    .description("激情的摇滚风格，使用电吉他、贝斯、鼓等乐器")
                    .instruments("ELECTRIC_GUITAR,BASS,DRUMS,KEYBOARD")
                    .scales("MINOR,PENTATONIC_MINOR,BLUES")
                    .tempoMin(120)
                    .tempoMax(180)
                    .defaultTempo(140)
                    .isActive(true)
                    .build());

            styleConfigRepository.save(StyleConfig.builder()
                    .styleName("ambient")
                    .displayName("氛围音乐")
                    .description("宁静的氛围风格，使用合成器、吉他等乐器")
                    .instruments("SYNTHESIZER,GUITAR,BASS,PAD")
                    .scales("MAJOR,MINOR,MODAL")
                    .tempoMin(60)
                    .tempoMax(90)
                    .defaultTempo(75)
                    .isActive(true)
                    .build());

            styleConfigRepository.save(StyleConfig.builder()
                    .styleName("chinese")
                    .displayName("中国风")
                    .description("传统的中国风格，使用古筝、二胡、笛子等乐器")
                    .instruments("GUZENG,ERHU,DIZI,PIPA,GUITAR")
                    .scales("PENTATONIC_MAJOR,PENTATONIC_MINOR,MAJOR")
                    .tempoMin(80)
                    .tempoMax(120)
                    .defaultTempo(100)
                    .isActive(true)
                    .build());
        }
    }

    public MusicComposition generateAndSaveMusic(String name, String frontKeywords,
                                                  String middleKeywords, String endKeywords,
                                                  String style) throws IOException {
        return generateAndSaveMusic(name, frontKeywords, middleKeywords, endKeywords, style, null);
    }

    public MusicComposition generateAndSaveMusic(String name, String frontKeywords,
                                                  String middleKeywords, String endKeywords,
                                                  String style, String instruments) throws IOException {
        String abcNotation = deepSeekService.generateMusicNotation(frontKeywords, middleKeywords, endKeywords, style);
        
        AbcToMidiConverter converter = new AbcToMidiConverter();
        
        List<Integer> instrumentIds = new ArrayList<>();
        List<String> instrumentNames = new ArrayList<>();
        
        if (instruments != null && !instruments.isEmpty()) {
            String[] instArray = instruments.split(",");
            for (String inst : instArray) {
                String instLower = inst.trim().toLowerCase();
                Integer id = instrumentNameToId.get(instLower);
                if (id != null) {
                    instrumentIds.add(id);
                    instrumentNames.add(instLower.toUpperCase());
                }
            }
        }
        
        if (instrumentIds.isEmpty()) {
            Integer defaultId = styleToInstrument.getOrDefault(style.toLowerCase(), 1);
            instrumentIds.add(defaultId);
            instrumentNames.add("PIANO");
        }
        
        if (instrumentIds.size() == 1) {
            converter.setInstrument(instrumentIds.get(0));
        } else {
            converter.setInstruments(instrumentIds);
        }
        
        byte[] midiData = converter.convert(abcNotation);

        String mainInstrument = instrumentNames.isEmpty() ? musicEngine.getMainInstrument(style) : instrumentNames.get(0);

        MusicComposition composition = MusicComposition.builder()
                .name(name)
                .frontKeywords(frontKeywords)
                .middleKeywords(middleKeywords)
                .endKeywords(endKeywords)
                .style(style)
                .midiData(midiData)
                .instrument(mainInstrument)
                .scoreNotation(abcNotation)
                .build();

        return compositionRepository.save(composition);
    }

    public Map<String, Object> generateMusicWithNotation(String frontKeywords, String middleKeywords,
                                                         String endKeywords, String style, String instruments) throws IOException {
        String abcNotation = deepSeekService.generateMusicNotation(frontKeywords, middleKeywords, endKeywords, style);
        
        AbcToMidiConverter converter = new AbcToMidiConverter();
        
        List<Integer> instrumentIds = new ArrayList<>();
        List<String> instrumentNames = new ArrayList<>();
        
        if (instruments != null && !instruments.isEmpty()) {
            String[] instArray = instruments.split(",");
            for (String inst : instArray) {
                String instLower = inst.trim().toLowerCase();
                Integer id = instrumentNameToId.get(instLower);
                if (id != null) {
                    instrumentIds.add(id);
                    instrumentNames.add(instLower.toUpperCase());
                }
            }
        }
        
        if (instrumentIds.isEmpty()) {
            Integer defaultId = styleToInstrument.getOrDefault(style.toLowerCase(), 1);
            instrumentIds.add(defaultId);
            instrumentNames.add("PIANO");
        }
        
        if (instrumentIds.size() == 1) {
            converter.setInstrument(instrumentIds.get(0));
        } else {
            converter.setInstruments(instrumentIds);
        }
        
        byte[] midiData = converter.convert(abcNotation);
        
        List<Map<String, Object>> notes = converter.getNoteEventsAsMaps();

        Map<String, Object> result = new HashMap<>();
        result.put("midiData", Base64.getEncoder().encodeToString(midiData));
        result.put("abcNotation", abcNotation);
        result.put("instruments", instrumentNames);
        result.put("instrumentIds", instrumentIds);
        result.put("notes", notes);

        return result;
    }

    public byte[] generateMusic(String frontKeywords, String middleKeywords,
                                 String endKeywords, String style) throws IOException {
        String abcNotation = deepSeekService.generateMusicNotation(frontKeywords, middleKeywords, endKeywords, style);
        
        AbcToMidiConverter converter = new AbcToMidiConverter();
        Integer instrumentId = styleToInstrument.getOrDefault(style.toLowerCase(), 1);
        converter.setInstrument(instrumentId);
        
        return converter.convert(abcNotation);
    }

    public Optional<MusicComposition> getCompositionById(Long id) {
        return compositionRepository.findById(id);
    }

    public List<MusicComposition> getAllCompositions() {
        return compositionRepository.findByOrderByCreatedAtDesc();
    }

    public List<MusicComposition> getCompositionsByStyle(String style) {
        return compositionRepository.findByStyle(style);
    }

    public List<MusicComposition> searchCompositions(String query) {
        return compositionRepository.findByNameContaining(query);
    }

    public void deleteComposition(Long id) {
        compositionRepository.deleteById(id);
    }

    public List<StyleConfig> getAllStyles() {
        return styleConfigRepository.findByIsActiveTrue();
    }

    public Optional<StyleConfig> getStyleByName(String styleName) {
        return styleConfigRepository.findByStyleName(styleName);
    }
}
