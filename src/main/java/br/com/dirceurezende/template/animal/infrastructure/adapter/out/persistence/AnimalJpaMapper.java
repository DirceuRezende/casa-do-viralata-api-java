package br.com.dirceurezende.template.animal.infrastructure.adapter.out.persistence;

import br.com.dirceurezende.template.animal.domain.Animal;
import br.com.dirceurezende.template.animal.domain.AnimalId;
import br.com.dirceurezende.template.animal.domain.AnimalPhoto;
import br.com.dirceurezende.template.animal.domain.AnimalSlug;

import java.util.ArrayList;
import java.util.List;

final class AnimalJpaMapper {

    private AnimalJpaMapper() {
    }

    static AnimalJpaEntity toNewEntity(Animal animal) {
        var entity = new AnimalJpaEntity(animal.id().value(), animal.slug().value(), animal.createdAt());
        return updateEntity(entity, animal);
    }

    static AnimalJpaEntity updateEntity(AnimalJpaEntity entity, Animal animal) {
        List<AnimalPhotoJpaEntity> photoEntities = new ArrayList<>(animal.photos().size());
        var domainPhotos = animal.photos();
        for (int i = 0; i < domainPhotos.size(); i++) {
            AnimalPhoto photo = domainPhotos.get(i);
            photoEntities.add(new AnimalPhotoJpaEntity(
                    photo.id(), entity, photo.objectKey(), photo.url(), photo.alt(), i));
        }

        entity.setDetails(
                animal.name(),
                animal.species(),
                animal.size(),
                animal.ageGroup(),
                animal.ageLabel(),
                animal.sex(),
                animal.weightKg(),
                animal.isNeutered(),
                animal.isVaccinated(),
                animal.isDewormed(),
                animal.isGoodWithKids(),
                animal.isGoodWithPets(),
                animal.temperament(),
                animal.shortBio(),
                animal.story(),
                animal.location(),
                animal.isFeatured(),
                animal.status(),
                photoEntities,
                animal.rescuedAt(),
                animal.updatedAt());
        return entity;
    }

    static Animal toDomain(AnimalJpaEntity entity) {
        var photos = entity.getPhotos().stream()
                .map(p -> new AnimalPhoto(p.getId(), p.getObjectKey(), p.getUrl(), p.getAlt()))
                .toList();
        return Animal.rehydrate(
                new AnimalId(entity.getId()),
                new AnimalSlug(entity.getSlug()),
                entity.getName(),
                entity.getSpecies(),
                entity.getSize(),
                entity.getAgeGroup(),
                entity.getAgeLabel(),
                entity.getSex(),
                entity.getWeightKg(),
                entity.isNeutered(),
                entity.isVaccinated(),
                entity.isDewormed(),
                entity.isGoodWithKids(),
                entity.isGoodWithPets(),
                List.copyOf(entity.getTemperaments()),
                entity.getShortBio(),
                entity.getStory(),
                entity.getLocation(),
                entity.isFeatured(),
                entity.getStatus(),
                photos,
                entity.getRescuedAt(),
                entity.getCreatedAt(),
                entity.getUpdatedAt());
    }
}
