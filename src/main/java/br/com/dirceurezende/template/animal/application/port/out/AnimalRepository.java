package br.com.dirceurezende.template.animal.application.port.out;

import br.com.dirceurezende.template.animal.application.port.in.AnimalFilter;
import br.com.dirceurezende.template.animal.application.port.in.AnimalPage;
import br.com.dirceurezende.template.animal.domain.Animal;
import br.com.dirceurezende.template.animal.domain.AnimalId;
import br.com.dirceurezende.template.animal.domain.AnimalSlug;

import java.util.List;
import java.util.Optional;

public interface AnimalRepository {

    void save(Animal animal);

    Optional<Animal> findById(AnimalId id);

    Optional<Animal> findBySlug(AnimalSlug slug);

    boolean existsBySlug(AnimalSlug slug);

    AnimalPage<Animal> findAll(AnimalFilter filter, int page, int size);

    List<Animal> findFeaturedAvailable(int limit);

    void deleteById(AnimalId id);

    long count();
}
