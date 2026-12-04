package br.com.dirceurezende.template.animal.infrastructure.adapter.out.storage;

import br.com.dirceurezende.template.animal.domain.AnimalValidationException;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

import java.net.URI;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class S3AnimalPhotoStorageTest {

    @Test
    void generatesPresignedPutUrlAndResolvesPublicUrl() {
        var props = new StorageProperties(
                "http://localhost:9000",
                "us-east-1",
                "casa-do-viralata",
                "minioadmin",
                "minioadmin",
                "http://localhost:9000/casa-do-viralata/",
                true,
                Duration.ofMinutes(10),
                5_242_880L);

        try (var s3 = S3Client.builder()
                .endpointOverride(URI.create(props.endpoint()))
                .region(Region.of(props.region()))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(props.accessKey(), props.secretKey())))
                .serviceConfiguration(S3Configuration.builder().pathStyleAccessEnabled(true).build())
                .build();
             var presigner = S3Presigner.builder()
                     .endpointOverride(URI.create(props.endpoint()))
                     .region(Region.of(props.region()))
                     .credentialsProvider(StaticCredentialsProvider.create(
                             AwsBasicCredentials.create(props.accessKey(), props.secretKey())))
                     .serviceConfiguration(S3Configuration.builder()
                             .pathStyleAccessEnabled(true)
                             .build())
                     .build()) {

            var storage = new S3AnimalPhotoStorage(s3, presigner, props);
            var upload = storage.createPresignedUpload("image/webp", 12_000L);

            assertThat(upload.objectKey()).matches("^animals/[a-f0-9-]{36}\\.webp$");
            assertThat(upload.uploadUrl()).startsWith("http://localhost:9000/casa-do-viralata/animals/");
            assertThat(upload.uploadUrl()).contains("X-Amz-Signature=");
            assertThat(upload.uploadUrl()).contains("content-length");
            assertThat(upload.publicUrl()).isEqualTo("http://localhost:9000/casa-do-viralata/" + upload.objectKey());
            assertThat(upload.expiresInSeconds()).isEqualTo(600);

            assertThat(props.toString())
                    .doesNotContain(props.accessKey())
                    .doesNotContain(props.secretKey());

            assertThatThrownBy(() -> storage.createPresignedUpload("image/webp", 0L))
                    .isInstanceOf(AnimalValidationException.class);
            assertThatThrownBy(() -> storage.createPresignedUpload("image/webp", props.maxFileSizeBytes() + 1))
                    .isInstanceOf(AnimalValidationException.class);

            assertThatThrownBy(() -> storage.validateObjectKey("../secret.txt"))
                    .isInstanceOf(AnimalValidationException.class);
            assertThatThrownBy(() -> storage.validateObjectKey("animals/../../etc/passwd.jpg"))
                    .isInstanceOf(AnimalValidationException.class);
        }
    }
}
