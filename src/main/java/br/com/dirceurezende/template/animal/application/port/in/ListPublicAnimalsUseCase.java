package br.com.dirceurezende.template.animal.application.port.in;

@FunctionalInterface
public interface ListPublicAnimalsUseCase {

    AnimalPage<AnimalView> list(AnimalFilter filter, int page, int size);
}
