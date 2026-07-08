package com.aimusic.engine;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public class AbcToMidiConverterTest {

    public static void main(String[] args) {
        System.out.println("=== Running ABC Voice Format Tests ===\n");

        int passed = 0;
        int failed = 0;

        passed += testVoiceFormatBasic() ? 1 : 0;
        failed += testVoiceFormatBasic() ? 0 : 1;

        passed += testVoiceFormatWithName() ? 1 : 0;
        failed += testVoiceFormatWithName() ? 0 : 1;

        passed += testVoiceFormatWithBrackets() ? 1 : 0;
        failed += testVoiceFormatWithBrackets() ? 0 : 1;

        passed += testVoiceFormatMixed() ? 1 : 0;
        failed += testVoiceFormatMixed() ? 0 : 1;

        passed += testVoiceFormatWithProgramAndChannel() ? 1 : 0;
        failed += testVoiceFormatWithProgramAndChannel() ? 0 : 1;

        passed += testNoteValuesInRange() ? 1 : 0;
        failed += testNoteValuesInRange() ? 0 : 1;

        System.out.println("\n=== Test Results ===");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);

        if (failed == 0) {
            System.out.println("\nAll tests passed!");
        } else {
            System.out.println("\nSome tests failed!");
            System.exit(1);
        }
    }

    public static boolean testVoiceFormatBasic() {
        try {
            String abc = "T:Test Basic Voice\n" +
                         "M:4/4\n" +
                         "L:1/8\n" +
                         "K:C\n" +
                         "V:1\n" +
                         "c'4 e'4 g'4 e'4 |\n" +
                         "V:2\n" +
                         "C,2 E,2 G,2 C2 |";

            AbcToMidiConverter converter = new AbcToMidiConverter();
            byte[] midi = converter.convert(abc);
            List<Map<String, Object>> notes = converter.getNoteEventsAsMaps();

            if (notes.size() == 0) {
                System.out.println("FAILED: testVoiceFormatBasic - No notes parsed");
                return false;
            }

            System.out.println("PASSED: testVoiceFormatBasic - " + notes.size() + " notes");
            return true;
        } catch (IOException e) {
            System.out.println("FAILED: testVoiceFormatBasic - " + e.getMessage());
            return false;
        }
    }

    public static boolean testVoiceFormatWithName() {
        try {
            String abc = "T:Test Voice With Name\n" +
                         "M:4/4\n" +
                         "L:1/8\n" +
                         "K:C\n" +
                         "V:1 name=\"右手旋律\"\n" +
                         "c'4 e'4 g'4 e'4 |\n" +
                         "V:2 name=\"左手伴奏\"\n" +
                         "C,2 E,2 G,2 C2 |";

            AbcToMidiConverter converter = new AbcToMidiConverter();
            byte[] midi = converter.convert(abc);
            List<Map<String, Object>> notes = converter.getNoteEventsAsMaps();

            if (notes.size() == 0) {
                System.out.println("FAILED: testVoiceFormatWithName - No notes parsed");
                return false;
            }

            System.out.println("PASSED: testVoiceFormatWithName - " + notes.size() + " notes");
            return true;
        } catch (IOException e) {
            System.out.println("FAILED: testVoiceFormatWithName - " + e.getMessage());
            return false;
        }
    }

    public static boolean testVoiceFormatWithBrackets() {
        try {
            String abc = "T:Test Voice With Brackets\n" +
                         "M:4/4\n" +
                         "L:1/8\n" +
                         "K:C\n" +
                         "[V:1] c'4 e'4 g'4 e'4 |\n" +
                         "[V:2] C,2 E,2 G,2 C2 |";

            AbcToMidiConverter converter = new AbcToMidiConverter();
            byte[] midi = converter.convert(abc);
            List<Map<String, Object>> notes = converter.getNoteEventsAsMaps();

            if (notes.size() == 0) {
                System.out.println("FAILED: testVoiceFormatWithBrackets - No notes parsed");
                return false;
            }

            System.out.println("PASSED: testVoiceFormatWithBrackets - " + notes.size() + " notes");
            return true;
        } catch (IOException e) {
            System.out.println("FAILED: testVoiceFormatWithBrackets - " + e.getMessage());
            return false;
        }
    }

    public static boolean testVoiceFormatMixed() {
        try {
            String abc = "T:Test Mixed Voice Formats\n" +
                         "M:4/4\n" +
                         "L:1/8\n" +
                         "K:C\n" +
                         "V:1\n" +
                         "c'4 e'4 |\n" +
                         "V:2 name=\"低音声部\"\n" +
                         "[V:1] g'4 e'4 |\n" +
                         "[V:2] G,2 C2 |";

            AbcToMidiConverter converter = new AbcToMidiConverter();
            byte[] midi = converter.convert(abc);
            List<Map<String, Object>> notes = converter.getNoteEventsAsMaps();

            if (notes.size() == 0) {
                System.out.println("FAILED: testVoiceFormatMixed - No notes parsed");
                return false;
            }

            System.out.println("PASSED: testVoiceFormatMixed - " + notes.size() + " notes");
            return true;
        } catch (IOException e) {
            System.out.println("FAILED: testVoiceFormatMixed - " + e.getMessage());
            return false;
        }
    }

    public static boolean testVoiceFormatWithProgramAndChannel() {
        try {
            String abc = "T:Test Voice With MIDI Settings\n" +
                         "M:4/4\n" +
                         "L:1/8\n" +
                         "K:C\n" +
                         "V:1\n" +
                         "%%MIDI program 1\n" +
                         "%%MIDI channel 1\n" +
                         "c'4 e'4 g'4 e'4 |\n" +
                         "V:2\n" +
                         "%%MIDI program 1\n" +
                         "%%MIDI channel 2\n" +
                         "C,2 E,2 G,2 C2 |";

            AbcToMidiConverter converter = new AbcToMidiConverter();
            byte[] midi = converter.convert(abc);
            List<Map<String, Object>> notes = converter.getNoteEventsAsMaps();

            if (notes.size() == 0) {
                System.out.println("FAILED: testVoiceFormatWithProgramAndChannel - No notes parsed");
                return false;
            }

            System.out.println("PASSED: testVoiceFormatWithProgramAndChannel - " + notes.size() + " notes");
            return true;
        } catch (IOException e) {
            System.out.println("FAILED: testVoiceFormatWithProgramAndChannel - " + e.getMessage());
            return false;
        }
    }

    public static boolean testNoteValuesInRange() {
        try {
            String abc = "T:Test Note Values\n" +
                         "M:4/4\n" +
                         "L:1/8\n" +
                         "K:C\n" +
                         "V:1\n" +
                         "c''8 d''8 e''8 f''8 |\n" +
                         "g'8 f'8 e'8 d'8 |\n" +
                         "c'8 B8 A8 G8 |";

            AbcToMidiConverter converter = new AbcToMidiConverter();
            byte[] midi = converter.convert(abc);
            List<Map<String, Object>> notes = converter.getNoteEventsAsMaps();

            for (Map<String, Object> note : notes) {
                int noteValue = ((Number) note.get("note")).intValue();
                if (noteValue < 0 || noteValue > 127) {
                    System.out.println("FAILED: testNoteValuesInRange - Invalid note value: " + noteValue);
                    return false;
                }
            }

            System.out.println("PASSED: testNoteValuesInRange - All note values in valid range (0-127)");
            return true;
        } catch (IOException e) {
            System.out.println("FAILED: testNoteValuesInRange - " + e.getMessage());
            return false;
        }
    }
}