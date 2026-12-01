package br.com.dirceurezende.template.animal.application.port.in;

import br.com.dirceurezende.template.animal.domain.Animal;
import br.com.dirceurezende.template.animal.domain.AnimalAgeGroup;
import br.com.dirceurezende.template.animal.domain.AnimalSex;
import br.com.dirceurezende.template.animal.domain.AnimalSize;
import br.com.dirceurezende.template.animal.domain.AnimalSpecies;
import br.com.dirceurezende.template.animal.domain.AnimalStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record AnimalView(
        UUID id,
        String slug,
        String name,
        AnimalSpecies species,
        AnimalSize size,
        AnimalAgeGroup ageGroup,
        String ageLabel,
        AnimalSex sex,
        BigDecimal weightKg,
        boolean neutered,
        boolean vaccinated,
        boolean dewormed,
        boolean goodWithKids,
        boolean goodWithPets,
        List<String> temperament,
        String shortBio,
        String story,
        String location,
        boolean featured,
        AnimalStatus status,
        List<AnimalPhotoView> photos,
        LocalDate rescuedAt,
        Instant createdAt,
        Instant updatedAt) {

    public static AnimalView from(Animal animal) {
        return new AnimalView(
                animal.id().value(),
                animal.slug().value(),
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
                animal.photos().stream().map(AnimalPhotoView::from).toList(),
                animal.rescuedAt(),
                animal.createdAt(),
                animal.updatedAt());
    }
}
