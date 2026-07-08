package com.aimusic.engine;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.*;

public class MusicEngine {

    private static final Map<String, Integer> INSTRUMENT_MAP = new HashMap<>();
    private static final Map<String, Integer[]> STYLE_INSTRUMENTS = new HashMap<>();

    static {
        INSTRUMENT_MAP.put("PIANO", 1);
        INSTRUMENT_MAP.put("VIOLIN", 41);
        INSTRUMENT_MAP.put("CELLO", 42);
        INSTRUMENT_MAP.put("FLUTE", 73);
        INSTRUMENT_MAP.put("SAXOPHONE", 65);
        INSTRUMENT_MAP.put("TRUMPET", 56);
        INSTRUMENT_MAP.put("BASS", 33);
        INSTRUMENT_MAP.put("DRUMS", 0);
        INSTRUMENT_MAP.put("GUITAR", 26);
        INSTRUMENT_MAP.put("KEYBOARD", 1);
        INSTRUMENT_MAP.put("ELECTRIC_GUITAR", 29);
        INSTRUMENT_MAP.put("SYNTHESIZER", 81);
        INSTRUMENT_MAP.put("PAD", 91);
        INSTRUMENT_MAP.put("GUZENG", 1);
        INSTRUMENT_MAP.put("ERHU", 42);
        INSTRUMENT_MAP.put("DIZI", 73);
        INSTRUMENT_MAP.put("PIPA", 25);

        STYLE_INSTRUMENTS.put("classical", new Integer[]{1, 41, 42, 73});
        STYLE_INSTRUMENTS.put("jazz", new Integer[]{65, 56, 1, 33, 0});
        STYLE_INSTRUMENTS.put("pop", new Integer[]{26, 33, 0, 1});
        STYLE_INSTRUMENTS.put("rock", new Integer[]{29, 33, 0, 1});
        STYLE_INSTRUMENTS.put("ambient", new Integer[]{81, 26, 33, 91});
        STYLE_INSTRUMENTS.put("chinese", new Integer[]{1, 42, 73, 25, 26});
    }

    private static final Map<String, Integer> NOTE_MAP = new HashMap<>();
    static {
        NOTE_MAP.put("C", 0); NOTE_MAP.put("C#", 1); NOTE_MAP.put("D", 2); NOTE_MAP.put("D#", 3);
        NOTE_MAP.put("E", 4); NOTE_MAP.put("F", 5); NOTE_MAP.put("F#", 6); NOTE_MAP.put("G", 7);
        NOTE_MAP.put("G#", 8); NOTE_MAP.put("A", 9); NOTE_MAP.put("A#", 10); NOTE_MAP.put("B", 11);
    }

    private final Random random = new Random();

    public byte[] generateMusic(String frontKeywords, String middleKeywords,
                                String endKeywords, String style) throws IOException {
        List<String> frontKeywordList = KeywordMapper.analyzeKeywords(frontKeywords);
        List<String> middleKeywordList = KeywordMapper.analyzeKeywords(middleKeywords);
        List<String> endKeywordList = KeywordMapper.analyzeKeywords(endKeywords);

        int frontMood = KeywordMapper.calculateAverageMood(frontKeywordList);
        int middleMood = KeywordMapper.calculateAverageMood(middleKeywordList);
        int endMood = KeywordMapper.calculateAverageMood(endKeywordList);

        String scaleType = KeywordMapper.selectScale(middleKeywordList, style);
        String rootNote = KeywordMapper.selectRootNote(middleMood);
        int tempo = KeywordMapper.calculateTempo(middleKeywordList, style);

        Integer[] instruments = STYLE_INSTRUMENTS.getOrDefault(style.toLowerCase(),
                STYLE_INSTRUMENTS.get("pop"));

        List<NoteEvent> events = new ArrayList<>();

        events.addAll(generateSectionEvents(frontKeywordList, scaleType, rootNote, instruments[0], 8, frontMood, 0));
        events.addAll(generateSectionEvents(middleKeywordList, scaleType, rootNote, instruments[0], 12, middleMood, 8));
        events.addAll(generateSectionEvents(endKeywordList, scaleType, rootNote, instruments[0], 8, endMood, 20));

        if (instruments.length > 1) {
            events.addAll(generateHarmonyEvents(middleKeywordList, scaleType, rootNote, instruments[1], 28, 0));
        }
        if (instruments.length > 2) {
            events.addAll(generateBassEvents(middleKeywordList, scaleType, rootNote, instruments[2], 28, 0));
        }

        return createMidiFile(events, tempo);
    }

    private List<NoteEvent> generateSectionEvents(List<String> keywords, String scaleType, String rootNote,
                                                  int instrument, int measures, int mood, int startMeasure) {
        List<NoteEvent> events = new ArrayList<>();

        events.add(new NoteEvent(startMeasure * 480, 0xC0 | 0, instrument));

        List<Integer> scaleNotes = getScaleNotes(rootNote, scaleType);
        int noteCount = measures * 8;
        boolean ascending = mood > 6;

        for (int i = 0; i < noteCount; i++) {
            int noteIndex = random.nextInt(scaleNotes.size());

            if (ascending && i < noteCount / 2) {
                noteIndex = Math.min(noteIndex + i / 8, scaleNotes.size() - 1);
            } else if (!ascending && i < noteCount / 2) {
                noteIndex = Math.max(noteIndex - i / 8, 0);
            }

            int note = scaleNotes.get(noteIndex) + 60;
            int duration = getNoteDuration(mood);
            int tick = startMeasure * 480 + i * (480 / 8);

            events.add(new NoteEvent(tick, 0x90 | 0, note, 80));
            events.add(new NoteEvent(tick + duration, 0x80 | 0, note, 0));

            if (random.nextDouble() < 0.1) {
                i++;
            }
        }

        return events;
    }

    private List<NoteEvent> generateHarmonyEvents(List<String> keywords, String scaleType, String rootNote,
                                                  int instrument, int measures, int startMeasure) {
        List<NoteEvent> events = new ArrayList<>();

        events.add(new NoteEvent(startMeasure * 480, 0xC0 | 1, instrument));

        List<String> chords = new ArrayList<>();
        if (!keywords.isEmpty()) {
            chords = KeywordMapper.getChords(keywords.get(0));
        } else {
            chords = Arrays.asList("C", "G", "Am", "F");
        }

        for (int i = 0; i < measures; i++) {
            String chordName = chords.get(i % chords.size());
            List<Integer> chordNotes = getChordNotes(chordName);
            int tick = startMeasure * 480 + i * 480;

            for (int note : chordNotes) {
                events.add(new NoteEvent(tick, 0x90 | 1, note + 52, 60));
                events.add(new NoteEvent(tick + 480, 0x80 | 1, note + 52, 0));
            }
        }

        return events;
    }

    private List<NoteEvent> generateBassEvents(List<String> keywords, String scaleType, String rootNote,
                                               int instrument, int measures, int startMeasure) {
        List<NoteEvent> events = new ArrayList<>();

        events.add(new NoteEvent(startMeasure * 480, 0xC0 | 2, instrument));

        List<String> chords = new ArrayList<>();
        if (!keywords.isEmpty()) {
            chords = KeywordMapper.getChords(keywords.get(0));
        } else {
            chords = Arrays.asList("C", "G", "Am", "F");
        }

        for (int i = 0; i < measures; i++) {
            String chordName = chords.get(i % chords.size());
            List<Integer> chordNotes = getChordNotes(chordName);
            int tick = startMeasure * 480 + i * 480;

            int rootNoteVal = chordNotes.get(0);
            events.add(new NoteEvent(tick, 0x90 | 2, rootNoteVal + 36, 70));
            events.add(new NoteEvent(tick + 240, 0x80 | 2, rootNoteVal + 36, 0));
            events.add(new NoteEvent(tick + 240, 0x90 | 2, rootNoteVal + 36, 70));
            events.add(new NoteEvent(tick + 480, 0x80 | 2, rootNoteVal + 36, 0));
        }

        return events;
    }

    private List<Integer> getScaleNotes(String root, String scaleType) {
        int rootVal = NOTE_MAP.getOrDefault(root, 0);
        List<Integer> notes = new ArrayList<>();

        int[] scalePattern;
        switch (scaleType.toUpperCase()) {
            case "MINOR":
            case "AEOLIAN":
                scalePattern = new int[]{0, 2, 3, 5, 7, 8, 10};
                break;
            case "DORIAN":
                scalePattern = new int[]{0, 2, 3, 5, 7, 9, 10};
                break;
            case "PHRYGIAN":
                scalePattern = new int[]{0, 1, 3, 5, 7, 8, 10};
                break;
            case "LYDIAN":
                scalePattern = new int[]{0, 2, 4, 6, 7, 9, 11};
                break;
            case "MIXOLYDIAN":
                scalePattern = new int[]{0, 2, 4, 5, 7, 9, 10};
                break;
            case "PENTATONIC_MAJOR":
                scalePattern = new int[]{0, 2, 4, 7, 9};
                break;
            case "PENTATONIC_MINOR":
                scalePattern = new int[]{0, 3, 5, 7, 10};
                break;
            case "BLUES":
                scalePattern = new int[]{0, 3, 5, 6, 7, 10};
                break;
            case "HARMONIC_MINOR":
                scalePattern = new int[]{0, 2, 3, 5, 7, 8, 11};
                break;
            default:
                scalePattern = new int[]{0, 2, 4, 5, 7, 9, 11};
        }

        for (int i = 0; i < 2; i++) {
            for (int pattern : scalePattern) {
                notes.add(rootVal + pattern + i * 12);
            }
        }

        return notes;
    }

    private List<Integer> getChordNotes(String chordName) {
        String root = chordName.substring(0, 1);
        boolean isMinor = chordName.contains("m");
        int rootVal = NOTE_MAP.getOrDefault(root, 0);

        if (isMinor) {
            return Arrays.asList(rootVal, rootVal + 3, rootVal + 7);
        }
        return Arrays.asList(rootVal, rootVal + 4, rootVal + 7);
    }

    private int getNoteDuration(int mood) {
        if (mood >= 8) {
            return random.nextDouble() > 0.5 ? 60 : 120;
        } else if (mood <= 3) {
            return random.nextDouble() > 0.5 ? 240 : 480;
        } else {
            double rand = random.nextDouble();
            if (rand < 0.3) return 60;
            if (rand < 0.6) return 120;
            if (rand < 0.8) return 240;
            return 480;
        }
    }

    private byte[] createMidiFile(List<NoteEvent> events, int tempo) throws IOException {
        Collections.sort(events);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(baos);

        dos.writeBytes("MThd");
        dos.writeInt(6);
        dos.writeShort(0);
        dos.writeShort(3);
        dos.writeShort(480);

        for (int track = 0; track < 3; track++) {
            List<NoteEvent> trackEvents = new ArrayList<>();
            for (NoteEvent event : events) {
                if ((event.status & 0x0F) == track) {
                    trackEvents.add(event);
                }
            }

            dos.writeBytes("MTrk");
            ByteArrayOutputStream trackBaos = new ByteArrayOutputStream();
            DataOutputStream trackDos = new DataOutputStream(trackBaos);

            int lastTick = 0;
            for (NoteEvent event : trackEvents) {
                int delta = event.tick - lastTick;
                writeVarInt(trackDos, delta);
                trackDos.write(event.status);
                if ((event.status & 0xF0) == 0x90 || (event.status & 0xF0) == 0x80) {
                    trackDos.write(event.note);
                    trackDos.write(event.velocity);
                } else if ((event.status & 0xF0) == 0xC0) {
                    trackDos.write(event.instrument);
                }
                lastTick = event.tick;
            }

            writeVarInt(trackDos, 0);
            trackDos.write(0xFF);
            trackDos.write(0x2F);
            trackDos.write(0x00);

            trackDos.close();
            byte[] trackData = trackBaos.toByteArray();
            dos.writeInt(trackData.length);
            dos.write(trackData);
        }

        dos.close();
        return baos.toByteArray();
    }

    private void writeVarInt(DataOutputStream dos, int value) throws IOException {
        if (value < 0) throw new IllegalArgumentException("Value must be non-negative");

        if (value < 128) {
            dos.write(value);
            return;
        }

        dos.write((value & 0x7F) | 0x80);
        value >>>= 7;

        while (value >= 128) {
            dos.write((value & 0x7F) | 0x80);
            value >>>= 7;
        }

        dos.write(value);
    }

    public String getMainInstrument(String style) {
        Map<String, String> styleToInstrument = new HashMap<>();
        styleToInstrument.put("classical", "PIANO");
        styleToInstrument.put("jazz", "SAXOPHONE");
        styleToInstrument.put("pop", "GUITAR");
        styleToInstrument.put("rock", "ELECTRIC_GUITAR");
        styleToInstrument.put("ambient", "SYNTHESIZER");
        styleToInstrument.put("chinese", "GUZENG");
        return styleToInstrument.getOrDefault(style.toLowerCase(), "PIANO");
    }

    public String[] getInstruments(String style) {
        Map<String, String[]> map = new HashMap<>();
        map.put("classical", new String[]{"PIANO", "VIOLIN", "CELLO", "FLUTE"});
        map.put("jazz", new String[]{"SAXOPHONE", "TRUMPET", "PIANO", "BASS", "DRUMS"});
        map.put("pop", new String[]{"GUITAR", "BASS", "DRUMS", "KEYBOARD"});
        map.put("rock", new String[]{"ELECTRIC_GUITAR", "BASS", "DRUMS", "KEYBOARD"});
        map.put("ambient", new String[]{"SYNTHESIZER", "GUITAR", "BASS", "PAD"});
        map.put("chinese", new String[]{"GUZENG", "ERHU", "DIZI", "PIPA", "GUITAR"});
        return map.getOrDefault(style.toLowerCase(), map.get("pop"));
    }

    private static class NoteEvent implements Comparable<NoteEvent> {
        int tick;
        int status;
        int note;
        int velocity;
        int instrument;

        NoteEvent(int tick, int status, int instrument) {
            this.tick = tick;
            this.status = status;
            this.instrument = instrument;
        }

        NoteEvent(int tick, int status, int note, int velocity) {
            this.tick = tick;
            this.status = status;
            this.note = note;
            this.velocity = velocity;
        }

        @Override
        public int compareTo(NoteEvent other) {
            int tickCompare = Integer.compare(this.tick, other.tick);
            if (tickCompare != 0) return tickCompare;
            return Integer.compare(this.status, other.status);
        }
    }

    public void playMusic(byte[] midiData) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'playMusic'");
    }
}