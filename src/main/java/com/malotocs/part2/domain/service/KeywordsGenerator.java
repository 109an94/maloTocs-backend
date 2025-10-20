package com.malotocs.part2.domain.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.malotocs.part2.api.dto.KeywordsGenerateRequest;
import com.malotocs.part2.domain.entity.Part2KeyWords;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

@Service
@RequiredArgsConstructor
public class KeywordsGenerator {
    private final ChatClient chatClient;
    private ObjectMapper objectMapper = new ObjectMapper();
    private final AtomicReference<Part2KeyWords> last = new AtomicReference<>();

    public Part2KeyWords generate(/*int count, String seedTopic*/) throws JsonProcessingException {
        int count = 1;
        String seedTopic = null;
        BeanOutputConverter<Part2KeyWords> parser = new BeanOutputConverter<>(Part2KeyWords.class);
        String schema = parser.getFormat();

        // 2) 시스템 프롬프트
        String system = """
                You are a TOEIC Speaking Part 2 keyword designer.
                Produce neutral, brand-free, face-agnostic, realistic photo description keywords.
                The output must be STRICTLY valid JSON for the provided schema per item.
                """;

        // 3) 사용자 프롬프트
        String user = """
                Generate %d distinct keyword sets suitable for TOEIC Speaking Part 2 picture description.
                Each set should be consistent and plausible for a single photo.
                Constraints:
                - Use generic descriptors (no real brand/place names).
                - Keep roles/actions/props diverse across sets.
                - Vary peopleCount, setting (indoor/outdoor/office/park/store/etc.), and perspective.
                - If a seed topic is given, align to it without becoming too specific.

                seedTopic: %s

                Return %d JSON objects, one per line, each matching this schema:
                %s
                """.formatted(count, (seedTopic == null ? "N/A" : seedTopic), count, schema);




        String content = chatClient.prompt()
                .system(system)
                .user(user)
                .options(OpenAiChatOptions.builder()
                        .temperature(0.6)
                        .maxTokens(600)
//                        .responseFormat(new ResponseFormat(ResponseFormat.Type.JSON_OBJECT, schema))
                        .build())
                .call()
                .content();

        if (content == null|| content.isBlank()){
            throw new IllegalStateException("Empty response from model");
        }
        String cleanContent = cleanup(content);
        try{
            Part2KeyWords result = objectMapper.readValue(cleanContent, Part2KeyWords.class);
            last.set(result);
            return result;
        } catch (JsonMappingException e) {
            throw new RuntimeException("Failed to parse JSON from LLM", e);
        }

//        // 5) 응답을 줄 단위로 파싱 (각 줄에 JSON 하나를 기대)

    }

    //혹시 코드펜스 제거
    private static String cleanup(String s){
        return s.replace("```json","")
                .replace("```","")
                .trim();
    }

    public Part2KeyWords peekLst(){
        return last.get();
    }
    private Part2KeyWords callLlmAndBuildKeywords() {
        // LLM 호출 로직 (생략)
        return new Part2KeyWords(/* ... */);
    }
}
