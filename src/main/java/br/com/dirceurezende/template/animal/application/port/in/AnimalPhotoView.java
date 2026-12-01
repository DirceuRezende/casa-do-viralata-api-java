package br.com.dirceurezende.template.animal.application.port.in;

import br.com.dirceurezende.template.animal.domain.AnimalPhoto;
import org.jspecify.annotations.Nullable;

import java.util.UUID;

public record AnimalPhotoView(UUID id, @Nullable String objectKey, String url, String alt) {

    public static AnimalPhotoView from(AnimalPhoto photo) {
        return new AnimalPhotoView(photo.id(), photo.objectKey(), photo.url(), photo.alt());
    }
}
