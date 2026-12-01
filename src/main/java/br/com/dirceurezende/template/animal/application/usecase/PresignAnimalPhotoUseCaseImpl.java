package br.com.dirceurezende.template.animal.application.usecase;

import br.com.dirceurezende.template.animal.application.port.in.PresignAnimalPhotoUseCase;
import br.com.dirceurezende.template.animal.application.port.in.PresignPhotoCommand;
import br.com.dirceurezende.template.animal.application.port.in.PresignedPhotoUpload;
import br.com.dirceurezende.template.animal.application.port.out.AnimalPhotoStorage;
import br.com.dirceurezende.template.animal.domain.AnimalValidationException;

import java.util.Locale;
import java.util.Set;

public final class PresignAnimalPhotoUseCaseImpl implements PresignAnimalPhotoUseCase {

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of("image/jpeg", "image/png", "image/webp");

    private final AnimalPhotoStorage photoStorage;
    private final long maxFileSizeBytes;

    public PresignAnimalPhotoUseCaseImpl(AnimalPhotoStorage photoStorage, long maxFileSizeBytes) {
        this.photoStorage = photoStorage;
        this.maxFileSizeBytes = maxFileSizeBytes;
    }

    @Override
    public PresignedPhotoUpload presign(PresignPhotoCommand command) {
        String contentType = command.contentType() != null
                ? command.contentType().trim().toLowerCase(Locale.ROOT)
                : "";
        if (!ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new AnimalValidationException("Formato de imagem não suportado. Envie JPEG, PNG ou WebP");
        }
        if (command.contentLength() <= 0 || command.contentLength() > maxFileSizeBytes) {
            throw new AnimalValidationException(
                    "Tamanho do arquivo deve estar entre 1 byte e " + (maxFileSizeBytes / (1024 * 1024)) + " MB");
        }
        return photoStorage.createPresignedUpload(contentType, command.contentLength());
    }
}
