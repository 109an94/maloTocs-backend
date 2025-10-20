package com.malotocs.part2.domain.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.malotocs.part2.config.S3Props;
import com.malotocs.part2.domain.entity.Part2KeyWords;
import com.malotocs.part2.domain.entity.Problem;
import com.malotocs.part2.repository.ProblemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.image.ImageResponse;
import org.springframework.ai.openai.OpenAiImageModel;
import org.springframework.ai.openai.OpenAiImageOptions;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.Base64;

@Service
@RequiredArgsConstructor
public class ProblemService {
    private final ProblemRepository problemRepository;
    private final KeywordsGenerator keywordsGenerator;
    private final OpenAiImageModel openAiImageModel;
//    private final OpenAiImageApi.ImageModel

    private final S3Client s3;
    private final S3Props s3Props;
    private final S3Presigner presigner;
    /**
     * Part 2 문제 생성의 첫 단계: 키워드를 생성하고 MongoDB에 저장합니다.
     * @return DB에 저장된 Problem 도큐먼트
     */
    public Problem generateKeywordsAndSave(){
        try{
            Part2KeyWords generateKeywords = keywordsGenerator.generate();
            Problem newProblem = new Problem();
            newProblem.setKeywords(generateKeywords);

            Problem savedProblem = problemRepository.save(newProblem);
            return savedProblem;
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    @Transactional
    public Problem generateImageAndSave() throws Exception{
        // 가장 최근 저장된 거 조회
        Problem lastedProblem = problemRepository.findTopByOrderByCreatedAtDesc();
        if (lastedProblem == null){
            throw new IllegalStateException("No recent problem found in DB");
        }
        Part2KeyWords keyWords = lastedProblem.getKeywords();
        String promptText = buildPrompt(keyWords);
        OpenAiImageOptions options = OpenAiImageOptions.builder()
                .withModel("dall-e-3")
                .withN(1)
                .withWidth(1024)
                .withHeight(1024)
//                .withResponseFormat("b64_json")
                .build();

        ImagePrompt imagePrompt = new ImagePrompt(promptText, options);

        ImageResponse response = openAiImageModel.call(imagePrompt);

        var output = response.getResult().getOutput();
        String b64 = output.getB64Json();
        String url = output.getUrl();
        byte[] bytes;

        if (b64 != null && !b64.isBlank()) {
            bytes = Base64.getDecoder().decode(b64);
        } else if (url != null && !url.isBlank()) {
            // URL 응답이면 외부에서 가져온 다음 바이트 배열로 변환
            bytes = downloadUrlToBytes(url);
        } else {
            throw new IllegalStateException("Neither b64 nor url present in image response");
        }
        String contentType = "image/png";

        String key = "problems/%s/%s.png"
                .formatted(java.time.LocalDate.now(), java.util.UUID.randomUUID());

        Path localPath = Paths.get("local-images", key + ".png");
        Files.createDirectories(localPath.getParent());
        Files.write(localPath, bytes);
        s3.putObject(
                PutObjectRequest.builder()
                        .bucket(s3Props.getBucket())
                        .key(key)
                        .contentType(contentType)
                        .build(),
                RequestBody.fromBytes(bytes)
        );


        // 6) Problem 업데이트 & 저장
        lastedProblem.setImageS3Key(key);
        lastedProblem.setImageContentType(contentType);
        lastedProblem.setImageWidth(1024);
        lastedProblem.setImageHeight(1024);

        return problemRepository.save(lastedProblem);
    }

    private String buildPrompt(Part2KeyWords k) {
        // 모델이 영어에 더 최적화되어 있어서 영어 묘사 권장
        // 너가 만든 키워드 구조를 최대한 살려서 문장으로 변환
        String roles = (k.getRoles() == null || k.getRoles().isEmpty()) ? "" : String.join(", ", k.getRoles());
        String actions = (k.getActions() == null || k.getActions().isEmpty()) ? "" : String.join(", ", k.getActions());
        String props = (k.getProps() == null || k.getProps().isEmpty()) ? "" : String.join(", ", k.getProps());
        String extras = (k.getExtras() == null || k.getExtras().isEmpty()) ? "" : String.join(", ", k.getExtras());

        return """
            Generate a realistic photo suitable for TOEIC Speaking Part 2 practice.
            People: %s.
            Setting: %s.
            Roles: %s.
            Actions: %s.
            Props: %s.
            Mood: %s. Time of day: %s. Season: %s. Perspective: %s.
            Extras: %s.
            Composition: clear subject, contextual background, natural lighting, no text overlay or watermarks.
            """.formatted(
                k.getPeopleCount() == null ? "unspecified" : k.getPeopleCount(),
                nullTo(k.getSetting()),
                nullTo(roles),
                nullTo(actions),
                nullTo(props),
                nullTo(k.getMood()),
                nullTo(k.getTimeOfDay()),
                nullTo(k.getSeason()),
                nullTo(k.getPerspective()),
                nullTo(extras)
        );
    }


    private String nullTo(String v) { return (v == null || v.isBlank()) ? "unspecified" : v; }
    // 외부 URL 이미지를 바이트 배열로 가져오는 헬퍼 메소드
    private byte[] downloadUrlToBytes(String imageUrl) throws IOException {
        try (InputStream in = new URL(imageUrl).openStream()) {
            return in.readAllBytes();
        }
    }

}
