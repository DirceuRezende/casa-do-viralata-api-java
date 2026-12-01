package br.com.dirceurezende.template.animal.infrastructure.adapter.in.web;

import br.com.dirceurezende.template.animal.application.port.in.AnimalPhotoInput;
import br.com.dirceurezende.template.animal.application.port.in.CreateAnimalCommand;
import br.com.dirceurezende.template.animal.application.port.in.UpdateAnimalCommand;
import br.com.dirceurezende.template.animal.domain.AnimalAgeGroup;
import br.com.dirceurezende.template.animal.domain.AnimalId;
import br.com.dirceurezende.template.animal.domain.AnimalSex;
import br.com.dirceurezende.template.animal.domain.AnimalSize;
import br.com.dirceurezende.template.animal.domain.AnimalSpecies;
import br.com.dirceurezende.template.animal.domain.AnimalStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

record AnimalUpsertRequest(
        @NotBlank @Size(max = 120) String name,
        @NotBlank String species,
        @NotBlank String size,
        @NotBlank String ageGroup,
        @NotBlank @Size(max = 60) String ageLabel,
        @NotBlank String sex,
        @NotNull @Positive @DecimalMax("150.00") BigDecimal weightKg,
        @NotNull Boolean neutered,
        @NotNull Boolean vaccinated,
        @NotNull Boolean dewormed,
        @NotNull Boolean goodWithKids,
        @NotNull Boolean goodWithPets,
        @NotEmpty @Size(max = 12) List<@NotBlank @Size(max = 80) String> temperament,
        @NotBlank @Size(max = 400) String shortBio,
        @NotBlank @Size(max = 5000) String story,
        @NotBlank @Size(max = 120) String location,
        @NotNull Boolean featured,
        @NotBlank String status,
        @NotEmpty @Size(max = 10) List<@Valid AnimalPhotoRequest> photos,
        @NotNull LocalDate rescuedAt) {

    record AnimalPhotoRequest(
            @Nullable @Size(max = 255) String objectKey,
            @Nullable @Size(max = 500) String url,
            @NotBlank @Size(max = 300) String alt) {

        AnimalPhotoInput toInput() {
            return new AnimalPhotoInput(objectKey, url, alt);
        }
    }

    CreateAnimalCommand toCreateCommand() {
        return new CreateAnimalCommand(
                name,
                AnimalSpecies.fromApiValue(species),
                AnimalSize.fromApiValue(size),
                AnimalAgeGroup.fromApiValue(ageGroup),
                ageLabel,
                AnimalSex.fromApiValue(sex),
                weightKg,
                neutered,
                vaccinated,
                dewormed,
                goodWithKids,
                goodWithPets,
                temperament,
                shortBio,
                story,
                location,
                featured,
                AnimalStatus.fromApiValue(status),
                photos.stream().map(AnimalPhotoRequest::toInput).toList(),
                rescuedAt);
    }

    UpdateAnimalCommand toUpdateCommand(AnimalId id) {
        return new UpdateAnimalCommand(
                id,
                name,
                AnimalSpecies.fromApiValue(species),
                AnimalSize.fromApiValue(size),
                AnimalAgeGroup.fromApiValue(ageGroup),
                ageLabel,
                AnimalSex.fromApiValue(sex),
                weightKg,
                neutered,
                vaccinated,
                dewormed,
                goodWithKids,
                goodWithPets,
                temperament,
                shortBio,
                story,
                location,
                featured,
                AnimalStatus.fromApiValue(status),
                photos.stream().map(AnimalPhotoRequest::toInput).toList(),
                rescuedAt);
    }
}
