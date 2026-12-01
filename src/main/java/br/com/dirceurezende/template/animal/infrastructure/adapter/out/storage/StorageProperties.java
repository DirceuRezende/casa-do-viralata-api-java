package br.com.dirceurezende.template.animal.infrastructure.adapter.out.storage;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties("app.storage")
public record StorageProperties(
        String endpoint,
        String region,
        String bucket,
        String accessKey,
        String secretKey,
        String publicBaseUrl,
        boolean pathStyleAccess,
        Duration presignTtl,
        long maxFileSizeBytes) {
}
