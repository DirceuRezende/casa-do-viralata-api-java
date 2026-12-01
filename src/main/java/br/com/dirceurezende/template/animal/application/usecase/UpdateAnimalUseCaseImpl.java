package br.com.dirceurezende.template.animal.application.usecase;

import br.com.dirceurezende.template.animal.application.port.in.AnimalView;
import br.com.dirceurezende.template.animal.application.port.in.UpdateAnimalCommand;
import br.com.dirceurezende.template.animal.application.port.in.UpdateAnimalUseCase;
import br.com.dirceurezende.template.animal.application.port.out.AnimalPhotoStorage;
import br.com.dirceurezende.template.animal.application.port.out.AnimalRepository;
import br.com.dirceurezende.template.animal.domain.Animal;
import br.com.dirceurezende.template.animal.domain.AnimalPhoto;

import java.time.Clock;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public final class UpdateAnimalUseCaseImpl implements UpdateAnimalUseCase {

    private final AnimalRepository repository;
    private final AnimalPhotoStorage photoStorage;
    private final Clock clock;

    public UpdateAnimalUseCaseImpl(AnimalRepository repository, AnimalPhotoStorage photoStorage, Clock clock) {
        this.repository = repository;
        this.photoStorage = photoStorage;
        this.clock = clock;
    }

    @Override
    public Optional<AnimalView> update(UpdateAnimalCommand command) {
        return repository.findById(command.id()).map(animal -> applyUpdate(animal, command));
    }

    private AnimalView applyUpdate(Animal animal, UpdateAnimalCommand command) {
        Set<String> oldKeys = animal.photos().stream()
                .map(AnimalPhoto::objectKey)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        var newPhotos = AnimalPhotoResolver.resolve(command.photos(), photoStorage);
        Set<String> retainedKeys = newPhotos.stream()
                .map(AnimalPhoto::objectKey)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        animal.update(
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
                newPhotos,
                command.rescuedAt(),
                clock.instant());
        repository.save(animal);

        var removedKeys = oldKeys.stream().filter(key -> !retainedKeys.contains(key)).toList();
        if (!removedKeys.isEmpty()) {
            photoStorage.deleteObjects(removedKeys);
        }
        return AnimalView.from(animal);
    }
}
