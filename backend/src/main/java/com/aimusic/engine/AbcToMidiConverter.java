package com.aimusic.engine;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.*;

public class AbcToMidiConverter {

    private static final Map<String, Integer> NOTE_MAP = new HashMap<>();
    private static final Map<String, Integer> DYNAMICS_MAP = new HashMap<>();

    static {
        NOTE_MAP.put("C", 0); NOTE_MAP.put("^C", 1); NOTE_MAP.put("_C", -1);
        NOTE_MAP.put("D", 2); NOTE_MAP.put("^D", 3); NOTE_MAP.put("_D", 1);
        NOTE_MAP.put("E", 4); NOTE_MAP.put("^E", 5); NOTE_MAP.put("_E", 3);
        NOTE_MAP.put("F", 5); NOTE_MAP.put("^F", 6); NOTE_MAP.put("_F", 4);
        NOTE_MAP.put("G", 7); NOTE_MAP.put("^G", 8); NOTE_MAP.put("_G", 6);
        NOTE_MAP.put("A", 9); NOTE_MAP.put("^A", 10); NOTE_MAP.put("_A", 8);
        NOTE_MAP.put("B", 11); NOTE_MAP.put("^B", 0); NOTE_MAP.put("_B", 10);

        DYNAMICS_MAP.put("ppp", 20);
        DYNAMICS_MAP.put("pp", 30);
        DYNAMICS_MAP.put("p", 45);
        DYNAMICS_MAP.put("mp", 60);
        DYNAMICS_MAP.put("mf", 75);
        DYNAMICS_MAP.put("f", 90);
        DYNAMICS_MAP.put("ff", 105);
        DYNAMICS_MAP.put("fff", 120);
        DYNAMICS_MAP.put("fp", 90);
        DYNAMICS_MAP.put("sf", 100);
        DYNAMICS_MAP.put("sfz", 110);
    }

    private String key = "C";
    private String meter = "4/4";
    private int defaultNoteLength = 8;
    private int tempo = 120;
    private String title = "Untitled";
    private int instrument = 1;
    private List<Integer> instruments = new ArrayList<>();
    private int currentVelocity = 80;
    private int crescendoAmount = 0;
    private int noteCountForCrescendo = 0;
    private boolean lastNoteWasChord = false;
    private List<NoteEvent> lastEvents = null;

    public byte[] convert(String abcNotation) throws IOException {
        parseHeader(abcNotation);
        lastEvents = parseMusic(abcNotation);
        return createMidiFile(lastEvents);
    }

    public List<Map<String, Object>> getNoteEventsAsMaps() {
        List<Map<String, Object>> result = new ArrayList<>();
        if (lastEvents == null || lastEvents.isEmpty()) {
            return result;
        }

        Map<Integer, Map<String, Object>> activeNotes = new HashMap<>();
        
        for (NoteEvent event : lastEvents) {
            if ((event.status & 0xF0) == 0x90 && event.velocity > 0) {
                int channel = event.status & 0x0F;
                int key = (channel << 8) | event.note;
                
                Map<String, Object> noteMap = new HashMap<>();
                noteMap.put("note", event.note);
                noteMap.put("channel", channel);
                noteMap.put("startTick", event.tick);
                noteMap.put("velocity", event.velocity);
                
                activeNotes.put(key, noteMap);
            } else if ((event.status & 0xF0) == 0x80 || ((event.status & 0xF0) == 0x90 && event.velocity == 0)) {
                int channel = event.status & 0x0F;
                int key = (channel << 8) | event.note;
                
                Map<String, Object> noteMap = activeNotes.remove(key);
                if (noteMap != null) {
                    int startTick = (int) noteMap.get("startTick");
                    int durationTicks = event.tick - startTick;
                    
                    double tempoUs = 60000000.0 / tempo;
                    double ppqn = 480.0;
                    
                    double startTime = (startTick * tempoUs) / (ppqn * 1000000.0);
                    double duration = (durationTicks * tempoUs) / (ppqn * 1000000.0);
                    
                    noteMap.put("startTime", startTime);
                    noteMap.put("duration", duration);
                    noteMap.remove("startTick");
                    
                    result.add(noteMap);
                }
            }
        }
        
        return result;
    }

    private void parseHeader(String abc) {
        String[] lines = abc.split("\n");
        for (String line : lines) {
            line = line.trim();
            if (line.startsWith("T:")) {
                title = line.substring(2).trim();
            } else if (line.startsWith("K:")) {
                key = line.substring(2).trim();
            } else if (line.startsWith("M:")) {
                meter = line.substring(2).trim();
            } else if (line.startsWith("L:")) {
                String[] parts = line.substring(2).trim().split("/");
                if (parts.length == 2) {
                    defaultNoteLength = Integer.parseInt(parts[1]);
                }
            } else if (line.startsWith("Q:")) {
                try {
                    String qValue = line.substring(2).trim();
                    if (qValue.contains("=")) {
                        tempo = Integer.parseInt(qValue.split("=")[1]);
                    } else {
                        tempo = Integer.parseInt(qValue);
                    }
                } catch (Exception e) {
                    tempo = 120;
                }
            } else if (!line.isEmpty() && !line.startsWith("%") && 
                      (line.charAt(0) < 'A' || line.charAt(0) > 'Z')) {
                break;
            }
        }
    }

    private List<NoteEvent> parseMusic(String abc) {
        List<NoteEvent> events = new ArrayList<>();
        String[] lines = abc.split("\n");
        
        Map<Integer, StringBuilder> voiceContents = new HashMap<>();
        int currentVoice = 0;
        boolean foundMusic = false;
        
        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty() || line.startsWith("%")) continue;
            if (!foundMusic && line.startsWith("K:")) {
                foundMusic = true;
                continue;
            }
            if (line.startsWith("V:")) {
                int spaceIdx = line.indexOf(' ');
                String voicePart = spaceIdx > 0 ? line.substring(0, spaceIdx) : line;
                currentVoice = parseVoice(voicePart);
                if (!voiceContents.containsKey(currentVoice)) {
                    voiceContents.put(currentVoice, new StringBuilder());
                }
                continue;
            }
            if (line.startsWith("[V:")) {
                int endBracket = line.indexOf("]");
                if (endBracket > 0) {
                    String voicePart = "V:" + line.substring(3, endBracket);
                    currentVoice = parseVoice(voicePart);
                    if (!voiceContents.containsKey(currentVoice)) {
                        voiceContents.put(currentVoice, new StringBuilder());
                    }
                    line = line.substring(endBracket + 1).trim();
                }
            }
            if (foundMusic) {
                if (line.startsWith("[") && !line.startsWith("[V:")) {
                    continue;
                }
                voiceContents.computeIfAbsent(currentVoice, k -> new StringBuilder()).append(line).append(" ");
            }
        }

        if (voiceContents.isEmpty()) {
            StringBuilder allContent = new StringBuilder();
            for (String line : lines) {
                line = line.trim();
                if (line.startsWith("K:")) {
                    foundMusic = true;
                    continue;
                }
                if (foundMusic && !line.isEmpty() && !line.startsWith("%") && !line.startsWith("V:")) {
                    allContent.append(line).append(" ");
                }
            }
            voiceContents.put(0, allContent);
        }

        for (Map.Entry<Integer, StringBuilder> entry : voiceContents.entrySet()) {
            int voice = entry.getKey();
            String music = entry.getValue().toString();
            List<NoteEvent> voiceEvents = parseVoiceMusic(music, voice);
            events.addAll(voiceEvents);
        }

        return events;
    }

    private List<NoteEvent> parseVoiceMusic(String music, int voice) {
        List<NoteEvent> events = new ArrayList<>();
        int tick = 0;
        int currentOctave = 5;
        int defaultDuration = 480 / (defaultNoteLength / 4);
        int currentVel = currentVelocity;
        int crescAmount = crescendoAmount;
        int crescCount = noteCountForCrescendo;
        boolean inChord = false;
        List<Integer> chordNotes = new ArrayList<>();

        for (int i = 0; i < music.length(); i++) {
            char c = music.charAt(i);

            if (c == '|' || c == ':') {
                continue;
            }
            if (c == ' ') {
                continue;
            }
            if (c == '\t') {
                continue;
            }
            if (c == '"') {
                i++;
                while (i < music.length() && music.charAt(i) != '"') {
                    i++;
                }
                continue;
            }
            if (c == '(') {
                int depth = 1;
                i++;
                while (i < music.length() && depth > 0) {
                    if (music.charAt(i) == '(') depth++;
                    if (music.charAt(i) == ')') depth--;
                    i++;
                }
                continue;
            }
            if (c == '{') {
                while (i < music.length() && music.charAt(i) != '}') {
                    i++;
                }
                continue;
            }
            if (c == '[') {
                inChord = true;
                chordNotes.clear();
                i++;
                continue;
            }
            if (c == ']') {
                inChord = false;
                if (!chordNotes.isEmpty()) {
                    int duration = defaultDuration;
                    int noteIndex = i + 1;
                    StringBuilder durStr = new StringBuilder();
                    while (noteIndex < music.length() && Character.isDigit(music.charAt(noteIndex))) {
                        durStr.append(music.charAt(noteIndex));
                        noteIndex++;
                    }
                    if (durStr.length() > 0) {
                        duration = (480 * Integer.parseInt(durStr.toString())) / (defaultNoteLength / 4);
                    }
                    for (int noteValue : chordNotes) {
                        int velocity = applyCrescendo(currentVel, crescAmount, crescCount);
                        int channel = voice > 0 ? voice - 1 : 0;
                        events.add(new NoteEvent(tick, 0x90 | channel, noteValue, velocity));
                        events.add(new NoteEvent(tick + duration, 0x80 | channel, noteValue, 0));
                    }
                    tick += duration;
                    crescCount++;
                    i = noteIndex - 1;
                }
                continue;
            }
            if (c == '\\') {
                i++;
                continue;
            }
            if (c == '&') {
                i++;
                continue;
            }
            if (c == '!') {
                i++;
                StringBuilder dynamicStr = new StringBuilder();
                while (i < music.length() && music.charAt(i) != '!') {
                    dynamicStr.append(music.charAt(i));
                    i++;
                }
                String dynamics = dynamicStr.toString().trim().toLowerCase();
                currentVel = processDynamics(dynamics, currentVel);
                if (dynamics.equals("<")) {
                    crescAmount = 3;
                    crescCount = 0;
                } else if (dynamics.equals(">")) {
                    crescAmount = -3;
                    crescCount = 0;
                } else {
                    crescAmount = 0;
                }
                continue;
            }

            String noteName = "";
            if (c == '^' || c == '_') {
                noteName += c;
                i++;
                if (i < music.length()) {
                    c = music.charAt(i);
                }
            }

            if (Character.isLetter(c)) {
                noteName += c;
                
                int octave = currentOctave;
                i++;
                while (i < music.length()) {
                    char next = music.charAt(i);
                    if (next == '\'') {
                        octave++;
                        i++;
                    } else if (next == ',') {
                        octave--;
                        i++;
                    } else {
                        break;
                    }
                }
                currentOctave = octave;

                int duration = defaultDuration;
                StringBuilder durStr = new StringBuilder();
                while (i < music.length() && Character.isDigit(music.charAt(i))) {
                    durStr.append(music.charAt(i));
                    i++;
                }
                if (durStr.length() > 0) {
                    duration = (480 * Integer.parseInt(durStr.toString())) / (defaultNoteLength / 4);
                }

                if (i < music.length() && music.charAt(i) == '/') {
                    i++;
                    StringBuilder divisorStr = new StringBuilder();
                    while (i < music.length() && Character.isDigit(music.charAt(i))) {
                        divisorStr.append(music.charAt(i));
                        i++;
                    }
                    if (divisorStr.length() > 0) {
                        duration = duration / Integer.parseInt(divisorStr.toString());
                    }
                }

                if (i < music.length() && music.charAt(i) == '.') {
                    duration = duration + duration / 2;
                    i++;
                }

                int noteValue = getNoteValue(noteName, octave);
                if (noteValue >= 0) {
                    if (inChord) {
                        chordNotes.add(noteValue);
                    } else {
                        int velocity = applyCrescendo(currentVel, crescAmount, crescCount);
                        int channel = voice > 0 ? voice - 1 : 0;
                        events.add(new NoteEvent(tick, 0x90 | channel, noteValue, velocity));
                        events.add(new NoteEvent(tick + duration, 0x80 | channel, noteValue, 0));
                        tick += duration;
                        crescCount++;
                    }
                }
            } else if (c == 'z') {
                i++;
                while (i < music.length() && (music.charAt(i) == '\'' || music.charAt(i) == ',')) {
                    i++;
                }
                StringBuilder durStr = new StringBuilder();
                while (i < music.length() && Character.isDigit(music.charAt(i))) {
                    durStr.append(music.charAt(i));
                    i++;
                }
                int duration = defaultDuration;
                if (durStr.length() > 0) {
                    duration = (480 * Integer.parseInt(durStr.toString())) / (defaultNoteLength / 4);
                }
                tick += duration;
            } else if (Character.isDigit(c)) {
                StringBuilder numStr = new StringBuilder();
                numStr.append(c);
                i++;
                while (i < music.length() && Character.isDigit(music.charAt(i))) {
                    numStr.append(music.charAt(i));
                    i++;
                }
                if (i < music.length() && music.charAt(i) == '/') {
                    i++;
                    while (i < music.length() && Character.isDigit(music.charAt(i))) {
                        numStr.append(music.charAt(i));
                        i++;
                    }
                }
            }
        }

        return events;
    }

    private int parseVoice(String line) {
        String voiceStr = line.substring(2).trim();
        int spaceIdx = voiceStr.indexOf(' ');
        if (spaceIdx > 0) {
            voiceStr = voiceStr.substring(0, spaceIdx).trim();
        }
        int commaIdx = voiceStr.indexOf(',');
        if (commaIdx > 0) {
            voiceStr = voiceStr.substring(0, commaIdx).trim();
        }
        try {
            return Integer.parseInt(voiceStr);
        } catch (Exception e) {
            if (voiceStr.startsWith("1") || voiceStr.startsWith("one")) return 1;
            if (voiceStr.startsWith("2") || voiceStr.startsWith("two")) return 2;
            return 0;
        }
    }

    private int processDynamics(String dynamics, int currentVel) {
        if (dynamics.isEmpty()) return currentVel;
        
        if (DYNAMICS_MAP.containsKey(dynamics)) {
            return DYNAMICS_MAP.get(dynamics);
        }
        return currentVel;
    }

    private int applyCrescendo(int baseVelocity, int crescAmount, int count) {
        if (crescAmount != 0) {
            int newVelocity = baseVelocity + crescAmount * count;
            return Math.max(20, Math.min(127, newVelocity));
        }
        return baseVelocity;
    }

    private int getNoteValue(String noteName, int octave) {
        Integer baseValue = NOTE_MAP.get(noteName.toUpperCase());
        if (baseValue == null) {
            return -1;
        }
        int noteValue = baseValue + octave * 12;
        if (noteValue < 0) {
            return -1;
        }
        if (noteValue > 127) {
            return -1;
        }
        return noteValue;
    }

    private byte[] createMidiFile(List<NoteEvent> events) throws IOException {
        Collections.sort(events);
        
        System.out.println("Total events: " + events.size());
        int noteOnCount = 0;
        int noteOffCount = 0;
        for (NoteEvent e : events) {
            if ((e.status & 0xF0) == 0x90) noteOnCount++;
            if ((e.status & 0xF0) == 0x80) noteOffCount++;
        }
        System.out.println("Note On events: " + noteOnCount);
        System.out.println("Note Off events: " + noteOffCount);
        System.out.println("Instruments: " + instruments);
        if (events.size() > 0) {
            System.out.println("First 5 events:");
            for (int i = 0; i < Math.min(5, events.size()); i++) {
                NoteEvent e = events.get(i);
                System.out.println("  Tick: " + e.tick + ", Status: " + Integer.toHexString(e.status) + 
                                   ", Note: " + e.note + ", Velocity: " + e.velocity);
            }
        }

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(baos);

        dos.writeBytes("MThd");
        dos.writeInt(6);
        dos.writeShort(1);
        
        int numTracks = Math.max(instruments.size(), 2);
        dos.writeShort(numTracks);
        dos.writeShort(480);

        for (int track = 0; track < numTracks; track++) {
            List<NoteEvent> trackEvents = new ArrayList<>();
            for (NoteEvent event : events) {
                if ((event.status & 0x0F) == (track % 2)) {
                    trackEvents.add(event);
                }
            }

            dos.writeBytes("MTrk");
            ByteArrayOutputStream trackBaos = new ByteArrayOutputStream();
            DataOutputStream trackDos = new DataOutputStream(trackBaos);

            writeVarInt(trackDos, 0);
            trackDos.write(0xFF);
            trackDos.write(0x51);
            trackDos.write(0x03);
            int tempoUs = (60000000 / tempo);
            trackDos.write((tempoUs >> 16) & 0xFF);
            trackDos.write((tempoUs >> 8) & 0xFF);
            trackDos.write(tempoUs & 0xFF);

            int instForTrack = track < instruments.size() ? instruments.get(track) : instrument;
            writeVarInt(trackDos, 0);
            trackDos.write(0xC0 | track);
            trackDos.write(instForTrack);

            writeVarInt(trackDos, 0);
            trackDos.write(0xB0 | track);
            trackDos.write(0x07);
            trackDos.write(100);

            int lastTick = 0;
            for (NoteEvent event : trackEvents) {
                int delta = event.tick - lastTick;
                writeVarInt(trackDos, delta);
                trackDos.write(event.status);
                if ((event.status & 0xF0) == 0x90 || (event.status & 0xF0) == 0x80) {
                    trackDos.write(event.note);
                    trackDos.write(event.velocity);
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

    public void setInstrument(int instrument) {
        this.instrument = instrument;
        this.instruments.clear();
        this.instruments.add(instrument);
    }

    public void setInstruments(List<Integer> instruments) {
        this.instruments = new ArrayList<>(instruments);
        if (!this.instruments.isEmpty()) {
            this.instrument = this.instruments.get(0);
        }
    }

    public void setTempo(int tempo) {
        this.tempo = tempo;
    }

    public String getTitle() {
        return title;
    }

    private static class NoteEvent implements Comparable<NoteEvent> {
        int tick;
        int status;
        int note;
        int velocity;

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
}