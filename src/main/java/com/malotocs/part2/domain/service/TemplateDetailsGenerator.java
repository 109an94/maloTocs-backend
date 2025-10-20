package com.malotocs.part2.domain.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.malotocs.part2.config.S3Props;
import com.malotocs.part2.domain.entity.Problem;
import com.malotocs.part2.domain.entity.TemplateDetails;
import com.malotocs.part2.repository.ProblemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.Media;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.stereotype.Service;
import org.springframework.util.MimeType;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TemplateDetailsGenerator {
    private final OpenAiChatModel chatModel;
    private final ObjectMapper objectMapper;
    private final S3Props s3Props;
    private final S3Service s3Service;
    private final ProblemRepository problemRepository;

    public TemplateDetails extractFromImageUrl(String presignedImageUrl) throws MalformedURLException {
        String system = """
            You are a TOEIC Speaking Part 2 assistant for Korean learners.
              You must produce a concise, natural, and accurate 6-sentence description of a picture in simple, clear English (IM3–4 tone).

              HARD RULES
              - Output EXACTLY 6 lines, following the template below. No extra text, no titles, no JSON.
              - Do NOT invent objects or actions that are not visible. Be conservative and generic if unsure.
              - Avoid brand names, personal identities, or sensitive guesses.
              - Grammar: present simple/progressive; natural articles/prepositions; no run-on sentences.

              TEMPLATE (exactly these 6 lines):
              1) This picture was taken {place}.
              2) What I notice first is {main_subject}.
              3) On the left, {left_detail}.
              4) On the right, {right_detail}.
              5) In the background, {background_detail}.
              6) Overall, it seems like {overall_impression}.

              STYLE & CONTENT RULES
              - {place}: short prepositional phrase (e.g., “in a park”, “at a restaurant”, “in an office”).
              - {main_subject}: compact NP or –ing phrase (e.g., “two women shopping”, “a family with a stroller”).
              - {left/right/background}_detail: a complete but concise clause that can stand after the comma.
                • Prefer present progressive or clear “there is/are …” wording.
                • Example: “a woman is tucking a blanket around the baby”; “there are books on the shelves”.
              - {overall_impression}: brief, neutral summary (e.g., “they are having a good time”, “people are working together”).
              - If a detail is unclear or not visible, keep it generic and safe:
                • left/right: “there are some items on display” / “a person is standing near the side”
                • background: “there are some buildings/trees in the distance” or “the area looks busy/quiet”
              - Keep each line to one concise sentence. End with a period. Natural capitalization.
            """;
        System.out.println(presignedImageUrl);
        String usertext = String.format("""
        Use the attached image. Return ONLY the JSON object for the schema above.
        image_url: %s
        """, presignedImageUrl);
        URL imageUrl = new URL(presignedImageUrl);
        Media image = new Media(MimeType.valueOf("image/png"),imageUrl);
        ChatResponse response = chatModel.call(
                    new Prompt(List.of(
                            new SystemMessage(system),
                            new UserMessage(usertext,List.of(image))
                    ), OpenAiChatOptions.builder()
                            .model("gpt-4o-mini")
                            .temperature(0.2)
                            .build())
            );
        String content = response.getResult().getOutput().getText();
        String jsonContent =extractJsonContent(content);
        System.out.println(jsonContent);
        TemplateDetails details;
            try {
                details= objectMapper.readValue(jsonContent, TemplateDetails.class);
            } catch (Exception e) {
                throw new IllegalStateException("Failed to parse TemplateDetails JSON: " + content, e);
            }
          // 완성 문장 생성 (renderTemplate 호출)
        String rendered = renderTemplate(details);

        System.out.println(" JSON Content:\n" + jsonContent);
        System.out.println(" Rendered Template:\n" + rendered);

        //  (옵션) details 객체 안에 완성된 문장도 함께 넣어 저장 가능
        // details.setRenderedText(rendered); //← TemplateDetails에 필드 추가 가능

        return details;
    }

    private String extractJsonContent(String rawContent) {
        if (rawContent == null || rawContent.isBlank()) {
            throw new IllegalStateException("LLM response content is empty.");
        }

        int start = rawContent.indexOf('{');
        int end = rawContent.lastIndexOf('}');
        if (start < 0 || end <= start) {
            throw new IllegalStateException("No JSON object found in model response: " + rawContent);
        }

        // substring 결과 트림 후 리턴
        return rawContent.substring(start, end + 1).trim();
    }

    public String generateTemplateForLatestProblem() throws MalformedURLException {
        Problem problem = problemRepository.findTopByOrderByCreatedAtDesc();
        if (problem == null) {
            throw new IllegalStateException("No recent problem found.");
        }
        if (problem.getImageS3Key() == null || problem.getImageS3Key().isBlank()) {
            throw new IllegalStateException("imageS3Key is missing for problem: " + problem.getId());
        }

        // 1) 프리사인드 URL 생성
        String url = s3Service.presignGet(
                problem.getImageS3Key(),
                Duration.ofSeconds(s3Props.getPresignTtlSeconds())
        );

        // 2) 비전 호출 → TemplateDetails 획득
        TemplateDetails details = extractFromImageUrl(url);

        // 3) 도큐먼트 갱신
        problem.setTemplate(details);
        problemRepository.save(problem);

        return problem.getId();
    }

    public String renderTemplate(TemplateDetails s) {
        StringBuilder sb = new StringBuilder();

        // line 1
        if (nonBlank(s.getPlace())) {
            sb.append("This picture was taken ").append(s.getPlace()).append(".\n\n");
        } else {
            sb.append("This picture was taken somewhere.\n\n"); // fallback (원하면 제거)
        }

        // line 2
        if (nonBlank(s.getMainSubject())) {
            sb.append("What I notice first is ").append(s.getMainSubject()).append(".\n\n");
        }

        // blocks (각 라인은 둘 다 있을 때만 출력)
        appendPositionLine(sb, "On the", s.getLeftPosition(), s.getLeftDetail());
        appendPositionLine(sb, "On the", s.getRightPosition(), s.getRightDetail());
        appendPositionLine(sb, "In the", s.getCenterPosition(), s.getCenterDetail());
        appendPositionLine(sb, "In the", s.getForegroundPosition(), s.getForegroundDetail());
        appendPositionLine(sb, "In the", s.getBackgroundPosition(), s.getBackgroundDetail());

        sb.append("\n");

        // final line
        if (nonBlank(s.getOverallImpression())) {
            sb.append("Overall, it seems like ").append(s.getOverallImpression()).append(".");
        }

        return sb.toString().trim();
    }

    private static void appendPositionLine(StringBuilder sb, String preposition, String pos, String detail) {
        if (nonBlank(pos) && nonBlank(detail)) {
            sb.append(preposition).append(" ").append(pos).append(", ").append(detail).append(".\n");
        }
    }

    private static boolean nonBlank(String v) {
        return v != null && !v.isBlank();
    }
}
