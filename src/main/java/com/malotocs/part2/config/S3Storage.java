package com.malotocs.part2.config;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

import java.net.URL;
import java.time.Duration;

@Component
@RequiredArgsConstructor
public class S3Storage {
    private final S3Client s3;
    private final S3Presigner presigner;
    private final S3Props props;

    public void putBytes(String key, byte[] bytes, String contentType) {
        PutObjectRequest put = PutObjectRequest.builder()
                .bucket(props.getBucket())
                .key(key)
                .contentType(contentType)
                .build();
        s3.putObject(put, RequestBody.fromBytes(bytes));
    }

    public String presignGet(String key, Duration ttl) {
        GetObjectRequest get = GetObjectRequest.builder()
                .bucket(props.getBucket())
                .key(key)
                .build();
        GetObjectPresignRequest req = GetObjectPresignRequest.builder()
                .getObjectRequest(get)
                .signatureDuration(ttl)
                .build();
        URL url = presigner.presignGetObject(req).url();
        return url.toString();
    }

    // (선택) 삭제/존재확인 등
    public void delete(String key) {
        s3.deleteObject(DeleteObjectRequest.builder().bucket(props.getBucket()).key(key).build());
    }
    public boolean exists(String key) {
        try {
            s3.headObject(HeadObjectRequest.builder().bucket(props.getBucket()).key(key).build());
            return true;
        } catch (NoSuchKeyException e) { return false; }
    }
}
