package com.malotocs.part2.config;

import lombok.*;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "malotocs.s3")
@Getter
@Setter
public class S3Props {
    private String bucket;
    private String region;
    private String accessKey;
    private String secretKey;
    private int presignTtlSeconds = 900;

}
