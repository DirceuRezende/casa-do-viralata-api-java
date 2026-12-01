package br.com.dirceurezende.template.animal.application.port.in;

import org.jspecify.annotations.Nullable;

public record AnimalPhotoInput(@Nullable String objectKey, @Nullable String url, String alt) {
}
