package com.aimusic.engine;

import java.io.IOException;

/**
 * Simple test for the MusicEngine
 */
public class MusicEngineTest {
    
    public static void main(String[] args) {
        System.out.println("================================================");
        System.out.println("  AI Music Engine Test");
        System.out.println("================================================");
        System.out.println();
        
        MusicEngine engine = new MusicEngine();
        
        // Test 1: Generate music with keywords
        System.out.println("Test 1: Generating music with keywords...");
        try {
            byte[] midiData = engine.generateMusic(
                "sunny, happy, morning",
                "excited, energetic, adventure",
                "calm, peaceful, sunset",
                "pop"
            );
            
            System.out.println("✓ Music generated successfully!");
            System.out.println("  MIDI data size: " + midiData.length + " bytes");
            System.out.println("  Main instrument: " + engine.getMainInstrument("pop"));
            System.out.println("  Instruments: " + String.join(", ", engine.getInstruments("pop")));
        } catch (IOException e) {
            System.out.println("✗ Failed to generate music: " + e.getMessage());
            e.printStackTrace();
            return;
        }
        
        System.out.println();
        
        // Test 2: Test different styles
        String[] styles = {"classical", "jazz", "pop", "rock", "ambient", "chinese"};
        System.out.println("Test 2: Testing different styles...");
        
        for (String style : styles) {
            try {
                byte[] data = engine.generateMusic("", "", "", style);
                System.out.println("✓ " + style + ": " + data.length + " bytes, main instrument: " + engine.getMainInstrument(style));
            } catch (IOException e) {
                System.out.println("✗ " + style + ": Failed - " + e.getMessage());
            }
        }
        
        System.out.println();
        
        // Test 3: Test keyword analysis
        System.out.println("Test 3: Testing keyword analysis...");
        KeywordMapper mapper = new KeywordMapper();
        
        System.out.println("  Scales for 'happy': " + KeywordMapper.getScales("happy"));
        System.out.println("  Chords for 'sad': " + KeywordMapper.getChords("sad"));
        System.out.println("  Tempo for 'energetic': " + KeywordMapper.getTempo("energetic"));
        System.out.println("  Mood for 'romantic': " + KeywordMapper.getMood("romantic"));
        
        System.out.println();
        System.out.println("================================================");
        System.out.println("  All tests completed!");
        System.out.println("================================================");
        System.out.println();
        System.out.println("To run the full application:");
        System.out.println("1. Install Maven 3.8+");
        System.out.println("2. Run: mvn spring-boot:run");
        System.out.println("3. Access: http://localhost:8080");
    }
}
