package br.com.dirceurezende.template.animal.infrastructure.adapter.out.persistence;

import br.com.dirceurezende.template.animal.application.port.in.AnimalFilter;
import br.com.dirceurezende.template.animal.application.port.in.AnimalPage;
import br.com.dirceurezende.template.animal.application.port.out.AnimalRepository;
import br.com.dirceurezende.template.animal.domain.Animal;
import br.com.dirceurezende.template.animal.domain.AnimalId;
import br.com.dirceurezende.template.animal.domain.AnimalSlug;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
class AnimalPersistenceAdapter implements AnimalRepository {

    private static final Sort DEFAULT_SORT = Sort.by(
            Sort.Order.desc("featured"),
            Sort.Order.desc("rescuedAt"),
            Sort.Order.desc("createdAt"),
            Sort.Order.asc("id"));

    private final SpringDataAnimalRepository jpa;

    AnimalPersistenceAdapter(SpringDataAnimalRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public void save(Animal animal) {
        var entity = jpa.findById(animal.id().value())
                .map(existing -> AnimalJpaMapper.updateEntity(existing, animal))
                .orElseGet(() -> AnimalJpaMapper.toNewEntity(animal));
        jpa.save(entity);
    }

    @Override
    public Optional<Animal> findById(AnimalId id) {
        return jpa.findById(id.value()).map(AnimalJpaMapper::toDomain);
    }

    @Override
    public Optional<Animal> findBySlug(AnimalSlug slug) {
        return jpa.findBySlug(slug.value()).map(AnimalJpaMapper::toDomain);
    }

    @Override
    public boolean existsBySlug(AnimalSlug slug) {
        return jpa.existsBySlug(slug.value());
    }

    @Override
    public AnimalPage<Animal> findAll(AnimalFilter filter, int page, int size) {
        var result = jpa.findAll(AnimalSpecifications.from(filter), PageRequest.of(page, size, DEFAULT_SORT));
        return new AnimalPage<>(
                result.getContent().stream().map(AnimalJpaMapper::toDomain).toList(),
                page,
                size,
                result.getTotalElements());
    }

    @Override
    public List<Animal> findFeaturedAvailable(int limit) {
        var page = jpa.findAll(
                AnimalSpecifications.from(AnimalFilter.featuredAvailable()),
                PageRequest.of(0, limit, DEFAULT_SORT));
        return page.getContent().stream().map(AnimalJpaMapper::toDomain).toList();
    }

    @Override
    public void deleteById(AnimalId id) {
        jpa.deleteById(id.value());
    }

    @Override
    public long count() {
        return jpa.count();
    }
}
