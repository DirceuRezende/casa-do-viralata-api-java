package br.com.dirceurezende.template.animal.application.port.in;

import br.com.dirceurezende.template.animal.domain.AnimalId;
import br.com.dirceurezende.template.animal.domain.AnimalStatus;

import java.util.Optional;

@FunctionalInterface
public interface ChangeAnimalStatusUseCase {

    Optional<AnimalView> changeStatus(AnimalId id, AnimalStatus status);
}
