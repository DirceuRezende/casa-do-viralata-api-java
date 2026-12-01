package br.com.dirceurezende.template.animal.application.usecase;

import br.com.dirceurezende.template.animal.application.port.in.AnimalView;
import br.com.dirceurezende.template.animal.application.port.in.ListFeaturedAnimalsUseCase;
import br.com.dirceurezende.template.animal.application.port.out.AnimalRepository;
import br.com.dirceurezende.template.animal.domain.AnimalValidationException;

import java.util.List;

public final class ListFeaturedAnimalsUseCaseImpl implements ListFeaturedAnimalsUseCase {

    private static final int MAX_LIMIT = 12;

    private final AnimalRepository repository;

    public ListFeaturedAnimalsUseCaseImpl(AnimalRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<AnimalView> listFeatured(int limit) {
        if (limit < 1 || limit > MAX_LIMIT) {
            throw new AnimalValidationException("Limite de destaques deve estar entre 1 e " + MAX_LIMIT);
        }
        return repository.findFeaturedAvailable(limit).stream().map(AnimalView::from).toList();
    }
}
