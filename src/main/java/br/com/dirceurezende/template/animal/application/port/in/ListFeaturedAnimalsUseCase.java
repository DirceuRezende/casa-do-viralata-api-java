package br.com.dirceurezende.template.animal.application.port.in;

import java.util.List;

@FunctionalInterface
public interface ListFeaturedAnimalsUseCase {

    List<AnimalView> listFeatured(int limit);
}
