package br.com.dirceurezende.template.animal.domain;

import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.UUID;

public record AnimalPhoto(UUID id, @Nullable String objectKey, String url, String alt) {

    private static final int OBJECT_KEY_MAX_LENGTH = 255;
    private static final int URL_MAX_LENGTH = 500;
    private static final int ALT_MAX_LENGTH = 300;

    public AnimalPhoto {
        Objects.requireNonNull(id, "ID da foto é obrigatório");
        if (objectKey != null) {
            String trimmedKey = objectKey.trim();
            if (trimmedKey.isEmpty() || trimmedKey.length() > OBJECT_KEY_MAX_LENGTH) {
                throw new AnimalValidationException("objectKey da foto inválido");
            }
            objectKey = trimmedKey;
        }
        url = requireText(url, "URL da foto", URL_MAX_LENGTH);
        alt = requireText(alt, "Texto alternativo da foto", ALT_MAX_LENGTH);
    }

    private static String requireText(String raw, String field, int maxLength) {
        if (raw == null || raw.isBlank()) {
            throw new AnimalValidationException(field + " é obrigatório");
        }
        String trimmed = raw.trim();
        if (trimmed.length() > maxLength) {
            throw new AnimalValidationException(field + " excede " + maxLength + " caracteres");
        }
        return trimmed;
    }
}
