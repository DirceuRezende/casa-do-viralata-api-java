package br.com.dirceurezende.template.animal.application.usecase;

import br.com.dirceurezende.template.animal.application.port.in.AnimalFilter;
import br.com.dirceurezende.template.animal.application.port.in.AnimalPage;
import br.com.dirceurezende.template.animal.application.port.in.AnimalView;
import br.com.dirceurezende.template.animal.application.port.in.ListAdminAnimalsUseCase;
import br.com.dirceurezende.template.animal.application.port.out.AnimalRepository;
import br.com.dirceurezende.template.animal.domain.AnimalValidationException;

public final class ListAdminAnimalsUseCaseImpl implements ListAdminAnimalsUseCase {

    private static final int MAX_PAGE_SIZE = 100;

    private final AnimalRepository repository;

    public ListAdminAnimalsUseCaseImpl(AnimalRepository repository) {
        this.repository = repository;
    }

    @Override
    public AnimalPage<AnimalView> list(AnimalFilter filter, int page, int size) {
        if (page < 0 || size < 1 || size > MAX_PAGE_SIZE) {
            throw new AnimalValidationException("Paginação inválida");
        }
        return repository.findAll(filter, page, size).map(AnimalView::from);
    }
}
