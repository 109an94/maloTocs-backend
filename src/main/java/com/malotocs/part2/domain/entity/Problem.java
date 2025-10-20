package com.malotocs.part2.domain.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "problems")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Problem {
    @Id
    private String id; //object 자동으로 매핑된다네?
    private LocalDateTime createdAt = LocalDateTime.now();
    private Part2KeyWords keywords;
    private TemplateDetails template;
    private String imageUrl;
    private String localImagePath;
    private String imageS3Key;
    private String imageContentType;
    private Integer imageWidth;
    private Integer imageHeight;
}
