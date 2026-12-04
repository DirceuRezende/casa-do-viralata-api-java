package br.com.dirceurezende.template.animal.infrastructure.adapter.out.storage;

import br.com.dirceurezende.template.animal.application.port.in.PresignedPhotoUpload;
import br.com.dirceurezende.template.animal.application.port.out.AnimalPhotoStorage;
import br.com.dirceurezende.template.animal.domain.AnimalStorageException;
import br.com.dirceurezende.template.animal.domain.AnimalValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

@Component
class S3AnimalPhotoStorage implements AnimalPhotoStorage {

    private static final Logger log = LoggerFactory.getLogger(S3AnimalPhotoStorage.class);
    private static final Pattern VALID_OBJECT_KEY =
            Pattern.compile("^animals/[a-f0-9]{8}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{12}\\.(jpg|png|webp)$");
    private static final Map<String, String> EXTENSIONS = Map.of(
            "image/jpeg", "jpg",
            "image/png", "png",
            "image/webp", "webp");

    private final S3Client s3Client;
    private final S3Presigner s3Presigner;
    private final StorageProperties properties;

    S3AnimalPhotoStorage(S3Client s3Client, S3Presigner s3Presigner, StorageProperties properties) {
        this.s3Client = s3Client;
        this.s3Presigner = s3Presigner;
        this.properties = properties;
    }

    @Override
    public PresignedPhotoUpload createPresignedUpload(String contentType, long contentLength) {
        String ext = EXTENSIONS.get(contentType);
        if (ext == null) {
            throw new AnimalValidationException("Formato de imagem não suportado: " + contentType);
        }
        if (contentLength <= 0 || contentLength > properties.maxFileSizeBytes()) {
            throw new AnimalValidationException(
                    "Tamanho do arquivo deve estar entre 1 byte e " + properties.maxFileSizeBytes() + " bytes");
        }
        String objectKey = "animals/" + UUID.randomUUID() + "." + ext;
        try {
            var putRequest = PutObjectRequest.builder()
                    .bucket(properties.bucket())
                    .key(objectKey)
                    .contentType(contentType)
                    .contentLength(contentLength)
                    .build();
            var presignRequest = PutObjectPresignRequest.builder()
                    .signatureDuration(properties.presignTtl())
                    .putObjectRequest(putRequest)
                    .build();
            var presigned = s3Presigner.presignPutObject(presignRequest);
            return new PresignedPhotoUpload(
                    presigned.url().toString(),
                    objectKey,
                    resolvePublicUrl(objectKey),
                    properties.presignTtl().toSeconds());
        } catch (SdkException e) {
            throw new AnimalStorageException("Não foi possível gerar URL de upload para a imagem", e);
        }
    }

    @Override
    public String resolvePublicUrl(String objectKey) {
        validateObjectKey(objectKey);
        String base = properties.publicBaseUrl();
        while (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        return base + "/" + objectKey;
    }

    @Override
    public void validateObjectKey(String objectKey) {
        if (objectKey == null || !VALID_OBJECT_KEY.matcher(objectKey.trim()).matches()) {
            throw new AnimalValidationException("objectKey da imagem inválido: " + objectKey);
        }
    }

    @Override
    public void deleteObjects(Collection<String> objectKeys) {
        for (String key : objectKeys) {
            if (key == null || key.isBlank()) {
                continue;
            }
            if (!VALID_OBJECT_KEY.matcher(key.trim()).matches()) {
                log.warn("Ignorando remoção de objectKey fora do padrão: {}", key);
                continue;
            }
            try {
                s3Client.deleteObject(DeleteObjectRequest.builder()
                        .bucket(properties.bucket())
                        .key(key.trim())
                        .build());
            } catch (SdkException e) {
                log.warn("Falha ao remover objeto {} do storage (limpeza best-effort)", key, e);
            }
        }
    }
}
