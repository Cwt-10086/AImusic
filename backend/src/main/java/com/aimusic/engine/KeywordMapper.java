package com.aimusic.engine;

import java.util.*;

public class KeywordMapper {

    private static final Map<String, List<String>> KEYWORD_TO_SCALES = new HashMap<>();
    private static final Map<String, List<String>> KEYWORD_TO_CHORDS = new HashMap<>();
    private static final Map<String, Integer> KEYWORD_TO_TEMPO = new HashMap<>();
    private static final Map<String, Integer> KEYWORD_TO_MOOD = new HashMap<>();
    private static final Map<String, List<String>> KEYWORD_TO_NOTE_PATTERNS = new HashMap<>();

    static {
        // Keywords to scales mapping
        KEYWORD_TO_SCALES.put("happy", Arrays.asList("MAJOR", "LYDIAN", "MIXOLYDIAN", "PENTATONIC_MAJOR"));
        KEYWORD_TO_SCALES.put("sad", Arrays.asList("MINOR", "DORIAN", "PHRYGIAN", "PENTATONIC_MINOR"));
        KEYWORD_TO_SCALES.put("excited", Arrays.asList("MAJOR", "LYDIAN", "MIXOLYDIAN"));
        KEYWORD_TO_SCALES.put("calm", Arrays.asList("MINOR", "DORIAN", "AEOLIAN"));
        KEYWORD_TO_SCALES.put("romantic", Arrays.asList("MAJOR", "MINOR", "HARMONIC_MINOR"));
        KEYWORD_TO_SCALES.put("energetic", Arrays.asList("MAJOR", "MIXOLYDIAN", "BLUES"));
        KEYWORD_TO_SCALES.put("mysterious", Arrays.asList("DORIAN", "PHRYGIAN", "LOCRIAN"));
        KEYWORD_TO_SCALES.put("peaceful", Arrays.asList("MAJOR", "MINOR", "MODAL"));
        KEYWORD_TO_SCALES.put("hopeful", Arrays.asList("MAJOR", "LYDIAN"));
        KEYWORD_TO_SCALES.put("nostalgic", Arrays.asList("MINOR", "DORIAN", "AEOLIAN"));
        KEYWORD_TO_SCALES.put("adventure", Arrays.asList("MIXOLYDIAN", "DORIAN"));
        KEYWORD_TO_SCALES.put("dreamy", Arrays.asList("LYDIAN", "DORIAN"));
        KEYWORD_TO_SCALES.put("sunny", Arrays.asList("MAJOR", "PENTATONIC_MAJOR"));
        KEYWORD_TO_SCALES.put("rainy", Arrays.asList("MINOR", "DORIAN"));
        KEYWORD_TO_SCALES.put("night", Arrays.asList("MINOR", "PHRYGIAN"));
        KEYWORD_TO_SCALES.put("morning", Arrays.asList("MAJOR", "LYDIAN"));
        KEYWORD_TO_SCALES.put("love", Arrays.asList("MAJOR", "MINOR"));
        KEYWORD_TO_SCALES.put("friendship", Arrays.asList("MAJOR", "LYDIAN"));
        KEYWORD_TO_SCALES.put("freedom", Arrays.asList("MAJOR", "LYDIAN", "MIXOLYDIAN"));
        KEYWORD_TO_SCALES.put("nature", Arrays.asList("MAJOR", "MINOR", "PENTATONIC_MAJOR"));
        KEYWORD_TO_SCALES.put("city", Arrays.asList("MIXOLYDIAN", "DORIAN"));
        KEYWORD_TO_SCALES.put("ocean", Arrays.asList("MINOR", "DORIAN"));
        KEYWORD_TO_SCALES.put("forest", Arrays.asList("MAJOR", "MINOR", "MODAL"));
        KEYWORD_TO_SCALES.put("mountain", Arrays.asList("MAJOR", "MIXOLYDIAN"));
        KEYWORD_TO_SCALES.put("space", Arrays.asList("LYDIAN", "PHRYGIAN"));
        KEYWORD_TO_SCALES.put("future", Arrays.asList("LYDIAN", "SYNTH"));
        KEYWORD_TO_SCALES.put("ancient", Arrays.asList("PENTATONIC_MAJOR", "MINOR"));
        KEYWORD_TO_SCALES.put("chinese", Arrays.asList("PENTATONIC_MAJOR", "PENTATONIC_MINOR"));
        KEYWORD_TO_SCALES.put("japanese", Arrays.asList("PENTATONIC_MAJOR", "MINOR"));

        // Keywords to chords mapping
        KEYWORD_TO_CHORDS.put("happy", Arrays.asList("C", "G", "Am", "F"));
        KEYWORD_TO_CHORDS.put("sad", Arrays.asList("Am", "Em", "Dm", "G"));
        KEYWORD_TO_CHORDS.put("excited", Arrays.asList("C", "F", "G", "Am"));
        KEYWORD_TO_CHORDS.put("calm", Arrays.asList("Em", "Am", "Dm", "G"));
        KEYWORD_TO_CHORDS.put("romantic", Arrays.asList("C", "Em", "Am", "F"));
        KEYWORD_TO_CHORDS.put("energetic", Arrays.asList("C", "G", "D", "Em"));
        KEYWORD_TO_CHORDS.put("mysterious", Arrays.asList("Dm", "G", "Am", "Em"));
        KEYWORD_TO_CHORDS.put("peaceful", Arrays.asList("Em", "Am", "C", "G"));
        KEYWORD_TO_CHORDS.put("hopeful", Arrays.asList("C", "F", "G", "Am"));
        KEYWORD_TO_CHORDS.put("nostalgic", Arrays.asList("Am", "Em", "F", "C"));
        KEYWORD_TO_CHORDS.put("adventure", Arrays.asList("G", "C", "D", "Em"));
        KEYWORD_TO_CHORDS.put("dreamy", Arrays.asList("F", "C", "G", "Am"));
        KEYWORD_TO_CHORDS.put("sunny", Arrays.asList("C", "G", "F", "Am"));
        KEYWORD_TO_CHORDS.put("rainy", Arrays.asList("Em", "Dm", "G", "Am"));
        KEYWORD_TO_CHORDS.put("night", Arrays.asList("Dm", "G", "Em", "Am"));
        KEYWORD_TO_CHORDS.put("morning", Arrays.asList("C", "F", "G", "Em"));
        KEYWORD_TO_CHORDS.put("love", Arrays.asList("C", "Em", "F", "G"));
        KEYWORD_TO_CHORDS.put("friendship", Arrays.asList("C", "G", "F", "Am"));
        KEYWORD_TO_CHORDS.put("freedom", Arrays.asList("C", "G", "D", "Em"));
        KEYWORD_TO_CHORDS.put("nature", Arrays.asList("C", "G", "Am", "F"));
        KEYWORD_TO_CHORDS.put("city", Arrays.asList("G", "C", "D", "Em"));
        KEYWORD_TO_CHORDS.put("ocean", Arrays.asList("Em", "Am", "Dm", "G"));
        KEYWORD_TO_CHORDS.put("forest", Arrays.asList("C", "Em", "Am", "F"));
        KEYWORD_TO_CHORDS.put("mountain", Arrays.asList("G", "C", "D", "Em"));
        KEYWORD_TO_CHORDS.put("space", Arrays.asList("F", "C", "G", "Am"));
        KEYWORD_TO_CHORDS.put("future", Arrays.asList("F", "C", "G", "Dm"));
        KEYWORD_TO_CHORDS.put("ancient", Arrays.asList("Am", "Em", "C", "G"));
        KEYWORD_TO_CHORDS.put("chinese", Arrays.asList("C", "G", "Am", "Em"));
        KEYWORD_TO_CHORDS.put("japanese", Arrays.asList("Am", "Em", "C", "F"));

        // Keywords to tempo mapping
        KEYWORD_TO_TEMPO.put("slow", 80);
        KEYWORD_TO_TEMPO.put("moderate", 100);
        KEYWORD_TO_TEMPO.put("fast", 140);
        KEYWORD_TO_TEMPO.put("energetic", 150);
        KEYWORD_TO_TEMPO.put("calm", 70);
        KEYWORD_TO_TEMPO.put("peaceful", 75);
        KEYWORD_TO_TEMPO.put("excited", 160);
        KEYWORD_TO_TEMPO.put("romantic", 90);
        KEYWORD_TO_TEMPO.put("nostalgic", 85);
        KEYWORD_TO_TEMPO.put("dreamy", 70);

        // Keywords to mood mapping (1-10, 1=sad, 10=happy)
        KEYWORD_TO_MOOD.put("happy", 9);
        KEYWORD_TO_MOOD.put("sad", 2);
        KEYWORD_TO_MOOD.put("excited", 10);
        KEYWORD_TO_MOOD.put("calm", 5);
        KEYWORD_TO_MOOD.put("romantic", 7);
        KEYWORD_TO_MOOD.put("energetic", 9);
        KEYWORD_TO_MOOD.put("mysterious", 3);
        KEYWORD_TO_MOOD.put("peaceful", 6);
        KEYWORD_TO_MOOD.put("hopeful", 8);
        KEYWORD_TO_MOOD.put("nostalgic", 4);
        KEYWORD_TO_MOOD.put("adventure", 8);
        KEYWORD_TO_MOOD.put("dreamy", 5);
        KEYWORD_TO_MOOD.put("sunny", 9);
        KEYWORD_TO_MOOD.put("rainy", 3);
        KEYWORD_TO_MOOD.put("night", 3);
        KEYWORD_TO_MOOD.put("morning", 8);
        KEYWORD_TO_MOOD.put("love", 7);
        KEYWORD_TO_MOOD.put("friendship", 8);
        KEYWORD_TO_MOOD.put("freedom", 9);
        KEYWORD_TO_MOOD.put("nature", 6);
        KEYWORD_TO_MOOD.put("city", 7);
        KEYWORD_TO_MOOD.put("ocean", 5);
        KEYWORD_TO_MOOD.put("forest", 6);
        KEYWORD_TO_MOOD.put("mountain", 8);
        KEYWORD_TO_MOOD.put("space", 4);
        KEYWORD_TO_MOOD.put("future", 7);
        KEYWORD_TO_MOOD.put("ancient", 4);
        KEYWORD_TO_MOOD.put("chinese", 6);
        KEYWORD_TO_MOOD.put("japanese", 5);

        // Keywords to note patterns
        KEYWORD_TO_NOTE_PATTERNS.put("happy", Arrays.asList("C5 E5 G5", "D5 F5 A5", "E5 G5 B5"));
        KEYWORD_TO_NOTE_PATTERNS.put("sad", Arrays.asList("A4 C5 E5", "D4 F4 A4", "E4 G4 B4"));
        KEYWORD_TO_NOTE_PATTERNS.put("excited", Arrays.asList("C5 D5 E5 F5", "G5 A5 B5 C6"));
        KEYWORD_TO_NOTE_PATTERNS.put("calm", Arrays.asList("C5 E5 G5 E5", "A4 C5 E5 C5"));
        KEYWORD_TO_NOTE_PATTERNS.put("romantic", Arrays.asList("E5 G5 B5 A5", "C5 E5 G5 F5"));
        KEYWORD_TO_NOTE_PATTERNS.put("energetic", Arrays.asList("C5 D5 E5", "G5 A5 B5"));
        KEYWORD_TO_NOTE_PATTERNS.put("mysterious", Arrays.asList("D5 F5 A5", "E5 G5 B5"));
        KEYWORD_TO_NOTE_PATTERNS.put("peaceful", Arrays.asList("C5 E5 G5", "F5 A5 C6"));
        KEYWORD_TO_NOTE_PATTERNS.put("hopeful", Arrays.asList("C5 E5 G5 C6", "G5 B5 D6"));
        KEYWORD_TO_NOTE_PATTERNS.put("nostalgic", Arrays.asList("A4 C5 E5", "D4 F4 A4"));
    }

    public static List<String> getScales(String keyword) {
        String lowerKeyword = keyword.toLowerCase().trim();
        return KEYWORD_TO_SCALES.getOrDefault(lowerKeyword, Arrays.asList("MAJOR", "MINOR"));
    }

    public static List<String> getChords(String keyword) {
        String lowerKeyword = keyword.toLowerCase().trim();
        return KEYWORD_TO_CHORDS.getOrDefault(lowerKeyword, Arrays.asList("C", "G", "Am", "F"));
    }

    public static Integer getTempo(String keyword) {
        String lowerKeyword = keyword.toLowerCase().trim();
        return KEYWORD_TO_TEMPO.getOrDefault(lowerKeyword, 120);
    }

    public static Integer getMood(String keyword) {
        String lowerKeyword = keyword.toLowerCase().trim();
        return KEYWORD_TO_MOOD.getOrDefault(lowerKeyword, 5);
    }

    public static List<String> getNotePatterns(String keyword) {
        String lowerKeyword = keyword.toLowerCase().trim();
        return KEYWORD_TO_NOTE_PATTERNS.getOrDefault(lowerKeyword, Arrays.asList("C5 E5 G5"));
    }

    public static List<String> analyzeKeywords(String keywords) {
        if (keywords == null || keywords.trim().isEmpty()) {
            return new ArrayList<>();
        }
        String[] parts = keywords.toLowerCase().split("[,，、\\s]+");
        return Arrays.asList(parts);
    }

    public static int calculateAverageMood(List<String> keywords) {
        int totalMood = 0;
        int count = 0;
        for (String keyword : keywords) {
            Integer mood = getMood(keyword);
            if (mood != null) {
                totalMood += mood;
                count++;
            }
        }
        return count > 0 ? totalMood / count : 5;
    }

    public static String selectScale(List<String> keywords, String style) {
        Set<String> availableScales = new HashSet<>();
        
        for (String keyword : keywords) {
            availableScales.addAll(getScales(keyword));
        }
        
        List<String> styleSpecificScales = getStyleScales(style);
        availableScales.retainAll(styleSpecificScales);
        
        if (availableScales.isEmpty()) {
            availableScales.addAll(styleSpecificScales);
        }
        
        List<String> scaleList = new ArrayList<>(availableScales);
        return scaleList.get(new Random().nextInt(scaleList.size()));
    }

    public static List<String> getStyleScales(String style) {
        String lowerStyle = style.toLowerCase();
        if ("classical".equals(lowerStyle)) {
            return Arrays.asList("MAJOR", "MINOR", "HARMONIC_MINOR");
        } else if ("jazz".equals(lowerStyle)) {
            return Arrays.asList("DORIAN", "MIXOLYDIAN", "BLUES", "LYDIAN");
        } else if ("pop".equals(lowerStyle)) {
            return Arrays.asList("MAJOR", "MINOR", "PENTATONIC_MAJOR");
        } else if ("rock".equals(lowerStyle)) {
            return Arrays.asList("MINOR", "PENTATONIC_MINOR", "BLUES");
        } else if ("ambient".equals(lowerStyle)) {
            return Arrays.asList("MAJOR", "MINOR", "MODAL");
        } else if ("chinese".equals(lowerStyle)) {
            return Arrays.asList("PENTATONIC_MAJOR", "PENTATONIC_MINOR", "MAJOR");
        } else {
            return Arrays.asList("MAJOR", "MINOR");
        }
    }

    public static String selectRootNote(int mood) {
        String[] happyKeys = {"C", "G", "D", "F", "A"};
        String[] sadKeys = {"A", "D", "E", "G", "C"};
        
        if (mood >= 7) {
            return happyKeys[new Random().nextInt(happyKeys.length)];
        } else if (mood <= 4) {
            return sadKeys[new Random().nextInt(sadKeys.length)];
        } else {
            String[] neutralKeys = {"C", "G", "D", "A", "F"};
            return neutralKeys[new Random().nextInt(neutralKeys.length)];
        }
    }

    public static int calculateTempo(List<String> keywords, String style) {
        int totalTempo = 0;
        int count = 0;
        
        for (String keyword : keywords) {
            Integer tempo = getTempo(keyword);
            if (tempo != null) {
                totalTempo += tempo;
                count++;
            }
        }
        
        int baseTempo = count > 0 ? totalTempo / count : 120;
        int[] styleRange = getStyleTempoRange(style);
        
        return Math.max(styleRange[0], Math.min(styleRange[1], baseTempo));
    }

    public static int[] getStyleTempoRange(String style) {
        String lowerStyle = style.toLowerCase();
        if ("classical".equals(lowerStyle)) {
            return new int[]{90, 130};
        } else if ("jazz".equals(lowerStyle)) {
            return new int[]{100, 160};
        } else if ("pop".equals(lowerStyle)) {
            return new int[]{100, 140};
        } else if ("rock".equals(lowerStyle)) {
            return new int[]{120, 180};
        } else if ("ambient".equals(lowerStyle)) {
            return new int[]{60, 90};
        } else if ("chinese".equals(lowerStyle)) {
            return new int[]{80, 120};
        } else {
            return new int[]{100, 140};
        }
    }
}
