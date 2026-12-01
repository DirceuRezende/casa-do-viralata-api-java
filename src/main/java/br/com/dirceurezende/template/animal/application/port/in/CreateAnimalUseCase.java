package br.com.dirceurezende.template.animal.application.port.in;

@FunctionalInterface
public interface CreateAnimalUseCase {

    AnimalView create(CreateAnimalCommand command);
}
