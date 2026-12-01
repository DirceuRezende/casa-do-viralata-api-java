package br.com.dirceurezende.template.animal.application.port.in;

import java.util.Optional;

@FunctionalInterface
public interface GetAnimalUseCase {

    Optional<AnimalView> byIdOrSlug(String idOrSlug);
}
