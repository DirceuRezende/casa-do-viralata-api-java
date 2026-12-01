package br.com.dirceurezende.template.animal.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AnimalTest {

    private static final Instant NOW = Instant.parse("2026-06-01T12:00:00Z");
    private static final List<AnimalPhoto> VALID_PHOTOS =
            List.of(new AnimalPhoto(UUID.randomUUID(), null, "/images/pets/pipoca.jpg", "Foto da Pipoca"));

    @Test
    void slugFromNameNormalizesAccentsAndPunctuation() {
        assertThat(AnimalSlug.fromName("Paçoca & Mel!").value()).isEqualTo("pacoca-mel");
        assertThat(AnimalSlug.fromName("Tangerina").withSuffix(2).value()).isEqualTo("tangerina-2");
    }

    @Test
    void createNormalizesTemperamentsAndClearsFeaturedWhenAdopted() {
        var animal = Animal.create(
                new AnimalSlug("thor"),
                "  Thor ",
                AnimalSpecies.DOG,
                AnimalSize.LARGE,
                AnimalAgeGroup.ADULT,
                "3 anos",
                AnimalSex.MALE,
                new BigDecimal("26.0"),
                true, true, true, true, true,
                List.of("Atlético", "atletico", "  Brincalhão "),
                "Grandão manchado.",
                "História completa do Thor.",
                "Guarulhos, SP",
                true,
                AnimalStatus.ADOPTED,
                VALID_PHOTOS,
                LocalDate.of(2026, 5, 29),
                NOW);

        assertThat(animal.name()).isEqualTo("Thor");
        assertThat(animal.temperament()).containsExactly("Atlético", "atletico", "Brincalhão");
        assertThat(animal.isFeatured()).isFalse();
    }

    @Test
    void deduplicatesCaseInsensitiveTemperaments() {
        var animal = sampleAvailable();
        animal.update(
                "Thor", AnimalSpecies.DOG, AnimalSize.LARGE, AnimalAgeGroup.ADULT,
                "3 anos", AnimalSex.MALE, new BigDecimal("26.0"),
                true, true, true, true, true,
                List.of("Calmo", "CALMO", "Docil"),
                "Resumo", "História", "Guarulhos, SP",
                false, AnimalStatus.AVAILABLE, VALID_PHOTOS, LocalDate.of(2026, 5, 29), NOW);

        assertThat(animal.temperament()).containsExactly("Calmo", "Docil");
    }

    @Test
    void rejectsInvalidWeightPhotosAndFeaturedOnAdopted() {
        assertThatThrownBy(() -> Animal.create(
                new AnimalSlug("x"), "X", AnimalSpecies.DOG, AnimalSize.SMALL, AnimalAgeGroup.PUPPY,
                "2 meses", AnimalSex.MALE, BigDecimal.ZERO,
                false, true, true, true, true,
                List.of("Calmo"), "Resumo", "História", "SP",
                false, AnimalStatus.AVAILABLE, VALID_PHOTOS, LocalDate.now(), NOW))
                .isInstanceOf(AnimalValidationException.class);

        assertThatThrownBy(() -> Animal.create(
                new AnimalSlug("x"), "X", AnimalSpecies.DOG, AnimalSize.SMALL, AnimalAgeGroup.PUPPY,
                "2 meses", AnimalSex.MALE, BigDecimal.ONE,
                false, true, true, true, true,
                List.of("Calmo"), "Resumo", "História", "SP",
                false, AnimalStatus.AVAILABLE, List.of(), LocalDate.now(), NOW))
                .isInstanceOf(AnimalValidationException.class);

        var animal = sampleAvailable();
        animal.changeStatus(AnimalStatus.ADOPTED, NOW.plusSeconds(60));
        assertThat(animal.isFeatured()).isFalse();
        assertThatThrownBy(() -> animal.changeFeatured(true, NOW.plusSeconds(120)))
                .isInstanceOf(AnimalValidationException.class);
    }

    private static Animal sampleAvailable() {
        return Animal.create(
                new AnimalSlug("thor"),
                "Thor",
                AnimalSpecies.DOG,
                AnimalSize.LARGE,
                AnimalAgeGroup.ADULT,
                "3 anos",
                AnimalSex.MALE,
                new BigDecimal("26.0"),
                true, true, true, true, true,
                List.of("Atlético", "Protetor gentil"),
                "Grandão manchado.",
                "História completa.",
                "Guarulhos, SP",
                true,
                AnimalStatus.AVAILABLE,
                VALID_PHOTOS,
                LocalDate.of(2026, 5, 29),
                NOW);
    }
}
