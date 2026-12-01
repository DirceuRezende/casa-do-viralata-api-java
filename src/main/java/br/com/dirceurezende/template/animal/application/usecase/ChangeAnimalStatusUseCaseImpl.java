package br.com.dirceurezende.template.animal.application.usecase;

import br.com.dirceurezende.template.animal.application.port.in.AnimalView;
import br.com.dirceurezende.template.animal.application.port.in.ChangeAnimalStatusUseCase;
import br.com.dirceurezende.template.animal.application.port.out.AnimalRepository;
import br.com.dirceurezende.template.animal.domain.AnimalId;
import br.com.dirceurezende.template.animal.domain.AnimalStatus;

import java.time.Clock;
import java.util.Optional;

public final class ChangeAnimalStatusUseCaseImpl implements ChangeAnimalStatusUseCase {

    private final AnimalRepository repository;
    private final Clock clock;

    public ChangeAnimalStatusUseCaseImpl(AnimalRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Override
    public Optional<AnimalView> changeStatus(AnimalId id, AnimalStatus status) {
        return repository.findById(id).map(animal -> {
            animal.changeStatus(status, clock.instant());
            repository.save(animal);
            return AnimalView.from(animal);
        });
    }
}
