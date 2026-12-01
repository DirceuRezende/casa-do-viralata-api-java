package br.com.dirceurezende.template;

import br.com.dirceurezende.template.animal.application.port.in.PresignedPhotoUpload;
import br.com.dirceurezende.template.animal.application.port.out.AnimalPhotoStorage;
import br.com.dirceurezende.template.animal.domain.AnimalValidationException;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.regex.Pattern;

public class RecordingAnimalPhotoStorage implements AnimalPhotoStorage {

    private static final Pattern VALID_KEY =
            Pattern.compile("^animals/[a-f0-9]{8}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{12}\\.(jpg|png|webp)$");
    private static final Map<String, String> EXTENSIONS = Map.of(
            "image/jpeg", "jpg",
            "image/png", "png",
            "image/webp", "webp");

    private final List<String> deletedKeys = new CopyOnWriteArrayList<>();

    @Override
    public PresignedPhotoUpload createPresignedUpload(String contentType, long contentLength) {
        String ext = EXTENSIONS.get(contentType);
        if (ext == null) {
            throw new AnimalValidationException("Formato inválido");
        }
        String key = "animals/" + UUID.randomUUID() + "." + ext;
        return new PresignedPhotoUpload(
                "http://localhost:9000/presigned-upload/" + key,
                key,
                resolvePublicUrl(key),
                600);
    }

    @Override
    public String resolvePublicUrl(String objectKey) {
        validateObjectKey(objectKey);
        return "http://localhost:9000/casa-do-viralata/" + objectKey;
    }

    @Override
    public void validateObjectKey(String objectKey) {
        if (objectKey == null || !VALID_KEY.matcher(objectKey.trim()).matches()) {
            throw new AnimalValidationException("objectKey inválido: " + objectKey);
        }
    }

    @Override
    public void deleteObjects(Collection<String> objectKeys) {
        deletedKeys.addAll(objectKeys);
    }

    public List<String> deletedKeys() {
        return new ArrayList<>(deletedKeys);
    }

    public void clearDeletedKeys() {
        deletedKeys.clear();
    }
}
