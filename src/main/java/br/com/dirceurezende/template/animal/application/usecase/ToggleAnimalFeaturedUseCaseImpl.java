package br.com.dirceurezende.template.animal.application.usecase;

import br.com.dirceurezende.template.animal.application.port.in.AnimalView;
import br.com.dirceurezende.template.animal.application.port.in.ToggleAnimalFeaturedUseCase;
import br.com.dirceurezende.template.animal.application.port.out.AnimalRepository;
import br.com.dirceurezende.template.animal.domain.AnimalId;

import java.time.Clock;
import java.util.Optional;

public final class ToggleAnimalFeaturedUseCaseImpl implements ToggleAnimalFeaturedUseCase {

    private final AnimalRepository repository;
    private final Clock clock;

    public ToggleAnimalFeaturedUseCaseImpl(AnimalRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Override
    public Optional<AnimalView> setFeatured(AnimalId id, boolean featured) {
        return repository.findById(id).map(animal -> {
            animal.changeFeatured(featured, clock.instant());
            repository.save(animal);
            return AnimalView.from(animal);
        });
    }
}
