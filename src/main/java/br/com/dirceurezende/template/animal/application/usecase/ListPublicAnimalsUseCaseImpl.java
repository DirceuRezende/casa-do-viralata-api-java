package br.com.dirceurezende.template.animal.application.usecase;

import br.com.dirceurezende.template.animal.application.port.in.AnimalFilter;
import br.com.dirceurezende.template.animal.application.port.in.AnimalPage;
import br.com.dirceurezende.template.animal.application.port.in.AnimalView;
import br.com.dirceurezende.template.animal.application.port.in.ListPublicAnimalsUseCase;
import br.com.dirceurezende.template.animal.application.port.out.AnimalRepository;
import br.com.dirceurezende.template.animal.domain.AnimalStatus;
import br.com.dirceurezende.template.animal.domain.AnimalValidationException;

public final class ListPublicAnimalsUseCaseImpl implements ListPublicAnimalsUseCase {

    private static final int MAX_PAGE_SIZE = 50;

    private final AnimalRepository repository;

    public ListPublicAnimalsUseCaseImpl(AnimalRepository repository) {
        this.repository = repository;
    }

    @Override
    public AnimalPage<AnimalView> list(AnimalFilter filter, int page, int size) {
        if (page < 0 || size < 1 || size > MAX_PAGE_SIZE) {
            throw new AnimalValidationException("Paginação inválida");
        }
        var publicFilter = filter.withStatus(AnimalStatus.AVAILABLE);
        return repository.findAll(publicFilter, page, size).map(AnimalView::from);
    }
}
