package br.com.dirceurezende.template.animal.application.usecase;

import br.com.dirceurezende.template.animal.application.port.in.AnimalView;
import br.com.dirceurezende.template.animal.application.port.in.CreateAnimalCommand;
import br.com.dirceurezende.template.animal.application.port.in.CreateAnimalUseCase;
import br.com.dirceurezende.template.animal.application.port.out.AnimalPhotoStorage;
import br.com.dirceurezende.template.animal.application.port.out.AnimalRepository;
import br.com.dirceurezende.template.animal.domain.Animal;
import br.com.dirceurezende.template.animal.domain.AnimalSlug;

import java.time.Clock;

public final class CreateAnimalUseCaseImpl implements CreateAnimalUseCase {

    private final AnimalRepository repository;
    private final AnimalPhotoStorage photoStorage;
    private final Clock clock;

    public CreateAnimalUseCaseImpl(AnimalRepository repository, AnimalPhotoStorage photoStorage, Clock clock) {
        this.repository = repository;
        this.photoStorage = photoStorage;
        this.clock = clock;
    }

    @Override
    public AnimalView create(CreateAnimalCommand command) {
        var slug = generateUniqueSlug(command.name());
        var photos = AnimalPhotoResolver.resolve(command.photos(), photoStorage);
        var animal = Animal.create(
                slug,
                command.name(),
                command.species(),
                command.size(),
                command.ageGroup(),
                command.ageLabel(),
                command.sex(),
                command.weightKg(),
                command.neutered(),
                command.vaccinated(),
                command.dewormed(),
                command.goodWithKids(),
                command.goodWithPets(),
                command.temperament(),
                command.shortBio(),
                command.story(),
                command.location(),
                command.featured(),
                command.status(),
                photos,
                command.rescuedAt(),
                clock.instant());
        repository.save(animal);
        return AnimalView.from(animal);
    }

    private AnimalSlug generateUniqueSlug(String name) {
        AnimalSlug base = AnimalSlug.fromName(name);
        if (!repository.existsBySlug(base)) {
            return base;
        }
        int suffix = 2;
        while (true) {
            AnimalSlug candidate = base.withSuffix(suffix);
            if (!repository.existsBySlug(candidate)) {
                return candidate;
            }
            suffix++;
        }
    }
}
