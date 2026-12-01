package br.com.dirceurezende.template.animal.infrastructure.adapter.in.web;

import br.com.dirceurezende.template.animal.application.port.in.AnimalPhotoView;
import org.jspecify.annotations.Nullable;

import java.util.UUID;

public record AnimalPhotoResponse(UUID id, @Nullable String objectKey, String url, String alt) {

    static AnimalPhotoResponse from(AnimalPhotoView view) {
        return new AnimalPhotoResponse(view.id(), view.objectKey(), view.url(), view.alt());
    }
}
