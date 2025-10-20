package com.malotocs.part2.controller;

import com.malotocs.part2.domain.entity.Problem;
import com.malotocs.part2.domain.service.ProblemService;
import com.malotocs.part2.domain.service.S3Service;
import com.malotocs.part2.domain.service.TemplateDetailsGenerator;
import com.malotocs.part2.repository.ProblemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.net.MalformedURLException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/problem")
@RequiredArgsConstructor
public class Part2Controller {
    private final ProblemService problemService;
    private final S3Service s3Service;
    private final ProblemRepository problemRepository;
    private final TemplateDetailsGenerator templateDetailsGenerator;


    @PostMapping("/step1/generate-keywords")
    public ResponseEntity<Problem> generateKeywordsAndSave() {
        Problem savedProblem = problemService.generateKeywordsAndSave();
        return ResponseEntity.ok(savedProblem);
    }


    // 이미지 생성 & 저장 (지금 네 메서드 호출)
    @PostMapping("/step2/latest/image")
    public ResponseEntity<Problem> generateImageForLatest() throws Exception {
        return ResponseEntity.ok(problemService.generateImageAndSave());
    }

    // 프리사인드 URL 발급 (프론트 표시용)
    @GetMapping("/step2/{problemId}/image-url")
    public ResponseEntity<Map<String, String>> getImageUrl(@PathVariable String problemId) {
        Problem p = problemRepository.findById(problemId)
                .orElseThrow(() -> new IllegalArgumentException("Problem not found"));
        if (p.getImageS3Key() == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "No image for this problem"));
        }
        String url = s3Service.presignGet(p.getImageS3Key(), java.time.Duration.ofMinutes(15));
        return ResponseEntity.ok(Map.of("url", url));
    }

    @PostMapping("/step3/latest/template")
    public ResponseEntity<String> generateForLatest() throws MalformedURLException {
        String id = templateDetailsGenerator.generateTemplateForLatestProblem();
        return ResponseEntity.ok(id);
    }

    @GetMapping
    public List<Problem> list(@RequestParam(defaultValue="10") int limit) {
        return problemRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"))
                .stream().limit(limit).toList();
    }

    @GetMapping("/{id}")
    public Problem get(@PathVariable String id) {
        return problemRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/latest")
    public Problem latest() {
        return problemRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"))
                .stream().findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

}


