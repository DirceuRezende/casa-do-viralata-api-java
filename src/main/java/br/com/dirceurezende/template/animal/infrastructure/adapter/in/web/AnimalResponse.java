package br.com.dirceurezende.template.animal.infrastructure.adapter.in.web;

import br.com.dirceurezende.template.animal.application.port.in.AnimalView;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record AnimalResponse(
        UUID id,
        String slug,
        String name,
        String species,
        String size,
        String ageGroup,
        String ageLabel,
        String sex,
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
        String status,
        List<AnimalPhotoResponse> photos,
        LocalDate rescuedAt,
        Instant createdAt,
        Instant updatedAt) {

    static AnimalResponse from(AnimalView view) {
        return new AnimalResponse(
                view.id(),
                view.slug(),
                view.name(),
                view.species().apiValue(),
                view.size().apiValue(),
                view.ageGroup().apiValue(),
                view.ageLabel(),
                view.sex().apiValue(),
                view.weightKg(),
                view.neutered(),
                view.vaccinated(),
                view.dewormed(),
                view.goodWithKids(),
                view.goodWithPets(),
                view.temperament(),
                view.shortBio(),
                view.story(),
                view.location(),
                view.featured(),
                view.status().apiValue(),
                view.photos().stream().map(AnimalPhotoResponse::from).toList(),
                view.rescuedAt(),
                view.createdAt(),
                view.updatedAt());
    }
}
