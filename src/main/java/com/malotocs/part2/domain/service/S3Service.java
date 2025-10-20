package com.malotocs.part2.domain.service;

import com.malotocs.part2.config.S3Props;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;

import java.net.URL;
import java.time.Duration;

/**
 * S3 객체에 대한 프리사인드(GET) URL을 생성하는 서비스.
 * URL은 지정된 TTL 동안만 유효하며, 해당 기간 동안 누구나 접근 가능.
 */
@Service
@RequiredArgsConstructor
public class S3Service {
    private final S3Presigner s3Presigner;
    private final S3Props s3Props;
    /**
     * S3 key로부터 프리사인드 GET URL 생성
     * @param key S3 버킷 내 객체 key
     * @return Presigned URL (유효기간 props.presignTtlSeconds)
     */
    public String presignGet(String key, Duration ttl) {
        var get = GetObjectRequest.builder()
                .bucket(s3Props.getBucket())
                .key(key)
                .build();

        var presign = GetObjectPresignRequest.builder()
                .signatureDuration(ttl)
                .getObjectRequest(get)
                .build();

        return s3Presigner.presignGetObject(presign).url().toString();
    }

}
