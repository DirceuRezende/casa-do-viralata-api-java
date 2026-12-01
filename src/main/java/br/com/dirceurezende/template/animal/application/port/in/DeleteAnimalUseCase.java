package br.com.dirceurezende.template.animal.application.port.in;

import br.com.dirceurezende.template.animal.domain.AnimalId;

@FunctionalInterface
public interface DeleteAnimalUseCase {

    boolean delete(AnimalId id);
}
