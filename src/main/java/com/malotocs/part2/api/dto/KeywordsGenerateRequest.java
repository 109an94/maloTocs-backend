package com.malotocs.part2.api.dto;

import lombok.Data;

@Data
public class KeywordsGenerateRequest {
    private Integer count = 3;       // 몇 세트 생성?
    private String seedTopic;        // 선택: "construction site", "classroom" 같은 힌트
    private String locale = "en";    // "en" 기본 (원하면 "ko" 같이 받도록 확장 가능)
}
