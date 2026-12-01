package br.com.dirceurezende.template.animal.application.usecase;

import br.com.dirceurezende.template.animal.application.port.in.DeleteAnimalUseCase;
import br.com.dirceurezende.template.animal.application.port.out.AnimalPhotoStorage;
import br.com.dirceurezende.template.animal.application.port.out.AnimalRepository;
import br.com.dirceurezende.template.animal.domain.AnimalId;
import br.com.dirceurezende.template.animal.domain.AnimalPhoto;

import java.util.Objects;

public final class DeleteAnimalUseCaseImpl implements DeleteAnimalUseCase {

    private final AnimalRepository repository;
    private final AnimalPhotoStorage photoStorage;

    public DeleteAnimalUseCaseImpl(AnimalRepository repository, AnimalPhotoStorage photoStorage) {
        this.repository = repository;
        this.photoStorage = photoStorage;
    }

    @Override
    public boolean delete(AnimalId id) {
        var found = repository.findById(id);
        if (found.isEmpty()) {
            return false;
        }
        var keys = found.get().photos().stream()
                .map(AnimalPhoto::objectKey)
                .filter(Objects::nonNull)
                .toList();
        repository.deleteById(id);
        if (!keys.isEmpty()) {
            photoStorage.deleteObjects(keys);
        }
        return true;
    }
}
