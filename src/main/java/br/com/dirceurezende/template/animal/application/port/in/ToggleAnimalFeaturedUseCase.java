package br.com.dirceurezende.template.animal.application.port.in;

import br.com.dirceurezende.template.animal.domain.AnimalId;

import java.util.Optional;

@FunctionalInterface
public interface ToggleAnimalFeaturedUseCase {

    Optional<AnimalView> setFeatured(AnimalId id, boolean featured);
}
