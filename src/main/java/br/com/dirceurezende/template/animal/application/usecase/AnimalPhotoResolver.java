package br.com.dirceurezende.template.animal.application.usecase;

import br.com.dirceurezende.template.animal.application.port.in.AnimalPhotoInput;
import br.com.dirceurezende.template.animal.application.port.out.AnimalPhotoStorage;
import br.com.dirceurezende.template.animal.domain.AnimalPhoto;
import br.com.dirceurezende.template.animal.domain.AnimalValidationException;

import java.util.List;
import java.util.UUID;

final class AnimalPhotoResolver {

    private AnimalPhotoResolver() {
    }

    static List<AnimalPhoto> resolve(List<AnimalPhotoInput> inputs, AnimalPhotoStorage storage) {
        if (inputs == null || inputs.isEmpty()) {
            throw new AnimalValidationException("Adicione ao menos uma foto do animal");
        }
        return inputs.stream().map(input -> resolveOne(input, storage)).toList();
    }

    private static AnimalPhoto resolveOne(AnimalPhotoInput input, AnimalPhotoStorage storage) {
        String key = input.objectKey() != null && !input.objectKey().isBlank() ? input.objectKey().trim() : null;
        if (key != null) {
            storage.validateObjectKey(key);
            String publicUrl = storage.resolvePublicUrl(key);
            return new AnimalPhoto(UUID.randomUUID(), key, publicUrl, input.alt());
        }

        String url = input.url() != null ? input.url().trim() : "";
        if (!isAllowedExternalOrSeedUrl(url)) {
            throw new AnimalValidationException("Foto deve possuir objectKey válido ou URL permitida");
        }
        return new AnimalPhoto(UUID.randomUUID(), null, url, input.alt());
    }

    private static boolean isAllowedExternalOrSeedUrl(String url) {
        return (url.startsWith("/images/") && !url.contains(".."))
                || url.startsWith("https://")
                || url.startsWith("http://");
    }
}
