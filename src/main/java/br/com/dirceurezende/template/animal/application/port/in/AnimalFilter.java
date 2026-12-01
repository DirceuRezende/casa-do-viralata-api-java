package br.com.dirceurezende.template.animal.application.port.in;

import br.com.dirceurezende.template.animal.domain.AnimalAgeGroup;
import br.com.dirceurezende.template.animal.domain.AnimalSex;
import br.com.dirceurezende.template.animal.domain.AnimalSize;
import br.com.dirceurezende.template.animal.domain.AnimalSpecies;
import br.com.dirceurezende.template.animal.domain.AnimalStatus;
import org.jspecify.annotations.Nullable;

public record AnimalFilter(
        @Nullable AnimalSpecies species,
        @Nullable AnimalSize size,
        @Nullable AnimalAgeGroup ageGroup,
        @Nullable AnimalSex sex,
        @Nullable Boolean neutered,
        @Nullable Boolean vaccinated,
        @Nullable Boolean dewormed,
        @Nullable Boolean goodWithKids,
        @Nullable Boolean goodWithPets,
        @Nullable Boolean featured,
        @Nullable AnimalStatus status,
        @Nullable String query) {

    public static AnimalFilter empty() {
        return new AnimalFilter(null, null, null, null, null, null, null, null, null, null, null, null);
    }

    public static AnimalFilter featuredAvailable() {
        return new AnimalFilter(null, null, null, null, null, null, null, null, null, true, AnimalStatus.AVAILABLE, null);
    }

    public AnimalFilter withStatus(AnimalStatus forcedStatus) {
        return new AnimalFilter(
                species, size, ageGroup, sex,
                neutered, vaccinated, dewormed, goodWithKids, goodWithPets,
                featured, forcedStatus, query);
    }
}
