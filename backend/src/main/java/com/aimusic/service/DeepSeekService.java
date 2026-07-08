package com.aimusic.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class DeepSeekService {

    @Value("${deepseek.api-key}")
    private String apiKey;

    @Value("${deepseek.base-url}")
    private String baseUrl;

    @Value("${deepseek.model}")
    private String model;

    private final RestTemplate restTemplate = new RestTemplate();

    public String generateMusicNotation(String frontKeywords, String middleKeywords,
                                       String endKeywords, String style) {
        String prompt = buildPrompt(frontKeywords, middleKeywords, endKeywords, style);
        
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", model);
        requestBody.put("temperature", 0.7);
        requestBody.put("max_tokens", 2500);

        List<Map<String, String>> messages = new ArrayList<>();
        Map<String, String> systemMessage = new HashMap<>();
        systemMessage.put("role", "system");
        systemMessage.put("content", "你是一位专业的钢琴作曲家和音乐理论专家。精通古典、爵士、流行等多种音乐风格。请根据用户提供的关键词和音乐风格，创作一首完整的钢琴曲，并以ABC记谱法格式输出。确保音乐结构完整，段落衔接自然流畅。");
        messages.add(systemMessage);

        Map<String, String> userMessage = new HashMap<>();
        userMessage.put("role", "user");
        userMessage.put("content", prompt);
        messages.add(userMessage);

        requestBody.put("messages", messages);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + apiKey);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(baseUrl, request, Map.class);
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                List<Map<String, Object>> choices = (List<Map<String, Object>>) response.getBody().get("choices");
                if (!choices.isEmpty()) {
                    Map<String, Object> firstChoice = choices.get(0);
                    Map<String, String> message = (Map<String, String>) firstChoice.get("message");
                    String content = message.get("content");
                    return extractAbcNotation(content);
                }
            }
        } catch (Exception e) {
            System.err.println("DeepSeek API call failed: " + e.getMessage());
        }

        return generateFallbackNotation(frontKeywords, middleKeywords, endKeywords, style);
    }

    private String buildPrompt(String frontKeywords, String middleKeywords,
                               String endKeywords, String style) {
        StringBuilder sb = new StringBuilder();
        sb.append("请创作一首完整的钢琴曲，使用ABC记谱法格式输出。\n\n");
        
        sb.append("【音乐风格】：").append(getStyleDescription(style)).append("\n\n");
        
        sb.append("【乐曲结构与情感要求】：\n");
        sb.append("▌前段（开篇，8小节）：").append(frontKeywords.isEmpty() ? "阳光、希望、宁静、优美" : frontKeywords).append("\n");
        sb.append("  - 情感：轻柔、舒缓、引人入胜\n");
        sb.append("  - 旋律：优美流畅的主题旋律，使用中高音区\n");
        sb.append("  - 伴奏：简单的分解和弦或柱式和弦\n");
        sb.append("  - 节奏：以八分音符和四分音符为主，节奏平稳\n");
        sb.append("\n");
        sb.append("▌中段（高潮，12小节）：").append(middleKeywords.isEmpty() ? "激情、能量、高潮、热烈" : middleKeywords).append("\n");
        sb.append("  - 情感：激昂、充满活力、情感丰富\n");
        sb.append("  - 旋律：主题动机的发展和变奏，音域更广\n");
        sb.append("  - 伴奏：更复杂的和弦进行，增加和声色彩\n");
        sb.append("  - 节奏：使用八分音符、十六分音符、附点节奏，增加动感\n");
        sb.append("\n");
        sb.append("▌后段（结尾，8小节）：").append(endKeywords.isEmpty() ? "平静、温馨、回味、宁静" : endKeywords).append("\n");
        sb.append("  - 情感：逐渐平静、温暖、余韵悠长\n");
        sb.append("  - 旋律：回顾前段主题，进行变奏或简化\n");
        sb.append("  - 伴奏：回归简单和弦，营造宁静氛围\n");
        sb.append("  - 节奏：使用更长时值的音符，如二分音符、全音符\n");
        sb.append("\n");
        
        sb.append("【段落衔接技巧】：\n");
        sb.append("1. 前段→中段过渡：\n");
        sb.append("   - 使用渐强标记(!<!)\n");
        sb.append("   - 音调逐步升高\n");
        sb.append("   - 保留共同的旋律动机\n");
        sb.append("   - 可以加入一段连接句（2-4小节）\n");
        sb.append("\n");
        sb.append("2. 中段→后段过渡：\n");
        sb.append("   - 使用渐弱标记(!>!)\n");
        sb.append("   - 音调逐步回落\n");
        sb.append("   - 引用前段主题作为呼应\n");
        sb.append("   - 节奏逐渐放缓\n");
        sb.append("\n");
        sb.append("3. 全曲统一性：\n");
        sb.append("   - 使用贯穿全曲的核心旋律动机\n");
        sb.append("   - 保持统一的和声进行风格\n");
        sb.append("   - 在不同段落中对主题进行变奏发展\n");
        sb.append("\n");
        
        sb.append("【钢琴写作技巧】：\n");
        sb.append("1. 双声部写作：\n");
        sb.append("   - V:1 右手（旋律声部）：高音区，旋律线条清晰\n");
        sb.append("   - V:2 左手（伴奏声部）：低音区，使用和弦或分解和弦\n");
        sb.append("\n");
        sb.append("2. 和弦进行：\n");
        sb.append("   - 使用丰富的和弦色彩（如七和弦、九和弦）\n");
        sb.append("   - 合理安排和弦连接，避免单调\n");
        sb.append("   - 左手可以使用阿尔贝蒂低音或分解和弦\n");
        sb.append("\n");
        sb.append("3. 音域安排：\n");
        sb.append("   - 右手：主要使用高音谱表（C4-C6）\n");
        sb.append("   - 左手：主要使用低音谱表（F2-C4）\n");
        sb.append("\n");
        
        sb.append("【动态与表情标记】：\n");
        sb.append("1. 动态标记：\n");
        sb.append("   - !p!（弱）、!mp!（中弱）、!mf!（中强）、!f!（强）、!ff!（很强）\n");
        sb.append("   - !<!（渐强）、!>!（渐弱）\n");
        sb.append("\n");
        sb.append("2. 使用建议：\n");
        sb.append("   - 前段：以!p!和!mp!为主，营造柔和氛围\n");
        sb.append("   - 中段：以!f!和!ff!为主，表现激情\n");
        sb.append("   - 后段：从!mf!逐渐过渡到!p!，营造宁静结尾\n");
        sb.append("   - 在段落过渡处使用!<!和!>!\n");
        sb.append("\n");
        
        sb.append("【节奏多样性】：\n");
        sb.append("1. 避免所有音符时值相同\n");
        sb.append("2. 混合使用：八分音符、四分音符、二分音符\n");
        sb.append("3. 适当使用附点音符（如d4.）和切分节奏\n");
        sb.append("4. 添加休止符增加呼吸感和节奏感\n");
        sb.append("5. 中段可以使用十六分音符增加动感\n");
        sb.append("\n");
        
        sb.append("【ABC记谱格式要求】：\n");
        sb.append("1. 必须包含：\n");
        sb.append("   - T: 标题\n");
        sb.append("   - C: 作曲家（AImusic System）\n");
        sb.append("   - M: 节拍（如4/4）\n");
        sb.append("   - L: 默认音符长度（如1/8）\n");
        sb.append("   - Q: 速度（如1/4=100）\n");
        sb.append("   - K: 调号\n");
        sb.append("\n");
        sb.append("2. 使用两个声部：\n");
        sb.append("   - V:1 标记为右手旋律\n");
        sb.append("   - V:2 标记为左手伴奏\n");
        sb.append("\n");
        sb.append("3. 总长度约28小节：前段8小节 + 中段12小节 + 后段8小节\n");
        sb.append("4. 使用标准ABC记谱语法\n");
        sb.append("5. 在适当位置添加动态标记\n");
        sb.append("6. 直接输出ABC记谱，不要包含任何解释性文字");
        
        return sb.toString();
    }

    private String getStyleDescription(String style) {
        Map<String, String> styleDescriptions = new HashMap<>();
        styleDescriptions.put("classical", "古典音乐 - 优雅庄重，使用钢琴演奏，注重结构和和声");
        styleDescriptions.put("jazz", "爵士音乐 - 充满活力，使用复杂和弦和即兴元素");
        styleDescriptions.put("pop", "流行音乐 - 时尚动感，旋律朗朗上口");
        styleDescriptions.put("rock", "摇滚音乐 - 激情奔放，节奏感强");
        styleDescriptions.put("ambient", "氛围音乐 - 宁静深邃，注重音色和空间感");
        styleDescriptions.put("chinese", "中国风 - 传统典雅，使用五声音阶");
        return styleDescriptions.getOrDefault(style.toLowerCase(), "流行音乐");
    }

    private String extractAbcNotation(String content) {
        if (content == null || content.isEmpty()) {
            return "";
        }

        int startIndex = content.indexOf("T:");
        if (startIndex == -1) {
            startIndex = content.indexOf("X:");
        }
        if (startIndex == -1) {
            startIndex = 0;
        }

        int endIndex = content.indexOf("```", startIndex);
        if (endIndex == -1) {
            endIndex = content.indexOf("---", startIndex);
        }
        if (endIndex == -1) {
            endIndex = content.length();
        }

        String abc = content.substring(startIndex, endIndex).trim();

        if (abc.contains("ABC记谱法") || abc.contains("abc") || abc.contains("代码") || abc.contains("输出")) {
            int codeStart = abc.indexOf("T:");
            if (codeStart != -1) {
                abc = abc.substring(codeStart).trim();
            }
        }

        return abc;
    }

    private String generateFallbackNotation(String frontKeywords, String middleKeywords,
                                            String endKeywords, String style) {
        String key = "C";
        String meter = "4/4";
        int tempo = 100;
        
        if ("chinese".equalsIgnoreCase(style)) {
            key = "C";
            tempo = 90;
        } else if ("jazz".equalsIgnoreCase(style)) {
            key = "F";
            tempo = 120;
        } else if ("rock".equalsIgnoreCase(style)) {
            key = "Am";
            tempo = 140;
        } else if ("ambient".equalsIgnoreCase(style)) {
            tempo = 75;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("T:AI Generated Piano Piece\n");
        sb.append("C:AImusic System\n");
        sb.append("M:").append(meter).append("\n");
        sb.append("L:1/8\n");
        sb.append("Q:1/4=").append(tempo).append("\n");
        sb.append("K:").append(key).append("\n");
        sb.append("V:1 name=RightHand clef=treble\n");
        sb.append("V:2 name=LeftHand clef=bass\n");
        sb.append("\n");
        
        sb.append("V:1 !p! c d e f | g a b c' | c' b a g | f e d c ||\n");
        sb.append("V:2 !p! C, E, G, C | C, E, G, C | F, A, C F | G, B,, D, G ||\n");
        sb.append("\n");
        
        sb.append("V:1 !<! d e f g | a b c' d' | d' c' b a | g f e d | c d e f | g a b c' ||\n");
        sb.append("V:2 !<! D, F, A, D | E, G, B, E | A, C, E, A | D, F, A, D | E, G, B, E | A, C, E, A ||\n");
        sb.append("\n");
        
        sb.append("V:1 !f! c' d' e' f' | g' a' b' c'' | c'' b' a' g' | f' e' d' c' ||\n");
        sb.append("V:2 !f! C E G C | D F A D | E G B E | C E G C ||\n");
        sb.append("\n");
        
        sb.append("V:1 !>! b' a' g' f' | e' d' c' b | a g f e | d c ||\n");
        sb.append("V:2 !>! B, G, E, C | A, F, D, B,, | G, E, C, A, | F, D, B,, G, ||\n");
        sb.append("\n");
        
        sb.append("V:1 !p! g e c | g e c | c e g | c2 ||\n");
        sb.append("V:2 !p! G, C, E, | G, C, E, | C, E, G, | C,2 ||\n");

        return sb.toString();
    }
}