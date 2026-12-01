package br.com.dirceurezende.template.animal.application.port.in;

import br.com.dirceurezende.template.animal.domain.AnimalAgeGroup;
import br.com.dirceurezende.template.animal.domain.AnimalId;
import br.com.dirceurezende.template.animal.domain.AnimalSex;
import br.com.dirceurezende.template.animal.domain.AnimalSize;
import br.com.dirceurezende.template.animal.domain.AnimalSpecies;
import br.com.dirceurezende.template.animal.domain.AnimalStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record UpdateAnimalCommand(
        AnimalId id,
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
        List<AnimalPhotoInput> photos,
        LocalDate rescuedAt) {
}
