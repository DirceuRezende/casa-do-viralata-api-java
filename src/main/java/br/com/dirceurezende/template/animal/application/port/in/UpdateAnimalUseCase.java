package br.com.dirceurezende.template.animal.application.port.in;

import java.util.Optional;

@FunctionalInterface
public interface UpdateAnimalUseCase {

    Optional<AnimalView> update(UpdateAnimalCommand command);
}
