package br.com.dirceurezende.template.animal.infrastructure.adapter.in.web;

import br.com.dirceurezende.template.animal.application.port.in.AnimalFilter;
import br.com.dirceurezende.template.animal.domain.AnimalAgeGroup;
import br.com.dirceurezende.template.animal.domain.AnimalSex;
import br.com.dirceurezende.template.animal.domain.AnimalSize;
import br.com.dirceurezende.template.animal.domain.AnimalSpecies;
import br.com.dirceurezende.template.animal.domain.AnimalStatus;
import org.jspecify.annotations.Nullable;

import java.util.function.Function;

final class AnimalFilterParser {

    private AnimalFilterParser() {
    }

    static AnimalFilter parse(
            @Nullable String species,
            @Nullable String size,
            @Nullable String ageGroup,
            @Nullable String sex,
            @Nullable Boolean neutered,
            @Nullable Boolean vaccinated,
            @Nullable Boolean dewormed,
            @Nullable Boolean goodWithKids,
            @Nullable Boolean goodWithPets,
            @Nullable Boolean featured,
            @Nullable String status,
            @Nullable String q) {
        return new AnimalFilter(
                parseOptional(species, AnimalSpecies::fromApiValue),
                parseOptional(size, AnimalSize::fromApiValue),
                parseOptional(ageGroup, AnimalAgeGroup::fromApiValue),
                parseOptional(sex, AnimalSex::fromApiValue),
                neutered,
                vaccinated,
                dewormed,
                goodWithKids,
                goodWithPets,
                featured,
                parseOptional(status, AnimalStatus::fromApiValue),
                q != null && !q.isBlank() ? q.trim() : null);
    }

    private static <T> @Nullable T parseOptional(@Nullable String raw, Function<String, T> parser) {
        if (raw == null || raw.isBlank() || "all".equalsIgnoreCase(raw.trim())) {
            return null;
        }
        return parser.apply(raw);
    }
}
