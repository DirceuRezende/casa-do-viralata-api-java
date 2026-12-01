package br.com.dirceurezende.template.animal.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/**
 * Agregado Animal. Controla invariantes de cadastro, saúde, temperamento, fotos e status.
 */
public final class Animal {

    private static final int NAME_MAX_LENGTH = 120;
    private static final int AGE_LABEL_MAX_LENGTH = 60;
    private static final int SHORT_BIO_MAX_LENGTH = 400;
    private static final int STORY_MAX_LENGTH = 5000;
    private static final int LOCATION_MAX_LENGTH = 120;
    private static final int TRAIT_MAX_LENGTH = 80;
    private static final int MAX_TEMPERAMENTS = 12;
    private static final int MAX_PHOTOS = 10;
    private static final BigDecimal MAX_WEIGHT_KG = new BigDecimal("150.00");

    private final AnimalId id;
    private final AnimalSlug slug;
    private String name;
    private AnimalSpecies species;
    private AnimalSize size;
    private AnimalAgeGroup ageGroup;
    private String ageLabel;
    private AnimalSex sex;
    private BigDecimal weightKg;
    private boolean neutered;
    private boolean vaccinated;
    private boolean dewormed;
    private boolean goodWithKids;
    private boolean goodWithPets;
    private List<String> temperament;
    private String shortBio;
    private String story;
    private String location;
    private boolean featured;
    private AnimalStatus status;
    private List<AnimalPhoto> photos;
    private LocalDate rescuedAt;
    private final Instant createdAt;
    private Instant updatedAt;

    private Animal(
            AnimalId id,
            AnimalSlug slug,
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
            List<AnimalPhoto> photos,
            LocalDate rescuedAt,
            Instant createdAt,
            Instant updatedAt) {
        this.id = Objects.requireNonNull(id);
        this.slug = Objects.requireNonNull(slug);
        this.createdAt = Objects.requireNonNull(createdAt);
        applyState(
                name, species, size, ageGroup, ageLabel, sex, weightKg,
                neutered, vaccinated, dewormed, goodWithKids, goodWithPets,
                temperament, shortBio, story, location, featured, status,
                photos, rescuedAt, updatedAt);
    }

    public static Animal create(
            AnimalSlug slug,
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
            List<AnimalPhoto> photos,
            LocalDate rescuedAt,
            Instant now) {
        return new Animal(
                AnimalId.newId(), slug, name, species, size, ageGroup, ageLabel, sex, weightKg,
                neutered, vaccinated, dewormed, goodWithKids, goodWithPets,
                temperament, shortBio, story, location, featured, status,
                photos, rescuedAt, now, now);
    }

    public static Animal rehydrate(
            AnimalId id,
            AnimalSlug slug,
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
            List<AnimalPhoto> photos,
            LocalDate rescuedAt,
            Instant createdAt,
            Instant updatedAt) {
        return new Animal(
                id, slug, name, species, size, ageGroup, ageLabel, sex, weightKg,
                neutered, vaccinated, dewormed, goodWithKids, goodWithPets,
                temperament, shortBio, story, location, featured, status,
                photos, rescuedAt, createdAt, updatedAt);
    }

    public void update(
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
            List<AnimalPhoto> photos,
            LocalDate rescuedAt,
            Instant now) {
        applyState(
                name, species, size, ageGroup, ageLabel, sex, weightKg,
                neutered, vaccinated, dewormed, goodWithKids, goodWithPets,
                temperament, shortBio, story, location, featured, status,
                photos, rescuedAt, now);
    }

    public void changeStatus(AnimalStatus newStatus, Instant now) {
        this.status = Objects.requireNonNull(newStatus, "Status é obrigatório");
        if (this.status == AnimalStatus.ADOPTED) {
            this.featured = false;
        }
        this.updatedAt = Objects.requireNonNull(now);
    }

    public void changeFeatured(boolean featured, Instant now) {
        if (featured && this.status == AnimalStatus.ADOPTED) {
            throw new AnimalValidationException("Animal adotado não pode ficar em destaque");
        }
        this.featured = featured;
        this.updatedAt = Objects.requireNonNull(now);
    }

    private void applyState(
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
            List<AnimalPhoto> photos,
            LocalDate rescuedAt,
            Instant updatedAt) {
        this.name = requireText(name, "Nome", NAME_MAX_LENGTH);
        this.species = Objects.requireNonNull(species, "Espécie é obrigatória");
        this.size = Objects.requireNonNull(size, "Porte é obrigatório");
        this.ageGroup = Objects.requireNonNull(ageGroup, "Faixa etária é obrigatória");
        this.ageLabel = requireText(ageLabel, "Idade", AGE_LABEL_MAX_LENGTH);
        this.sex = Objects.requireNonNull(sex, "Sexo é obrigatório");
        this.weightKg = validateWeight(weightKg);
        this.neutered = neutered;
        this.vaccinated = vaccinated;
        this.dewormed = dewormed;
        this.goodWithKids = goodWithKids;
        this.goodWithPets = goodWithPets;
        this.temperament = validateTemperament(temperament);
        this.shortBio = requireText(shortBio, "Resumo", SHORT_BIO_MAX_LENGTH);
        this.story = requireText(story, "História", STORY_MAX_LENGTH);
        this.location = requireText(location, "Localização", LOCATION_MAX_LENGTH);
        this.status = Objects.requireNonNull(status, "Status é obrigatório");
        this.featured = this.status == AnimalStatus.ADOPTED ? false : featured;
        this.photos = validatePhotos(photos);
        this.rescuedAt = Objects.requireNonNull(rescuedAt, "Data de resgate é obrigatória");
        this.updatedAt = Objects.requireNonNull(updatedAt);
    }

    private static String requireText(String raw, String field, int maxLength) {
        if (raw == null || raw.isBlank()) {
            throw new AnimalValidationException(field + " é obrigatório");
        }
        String trimmed = raw.trim();
        if (trimmed.length() > maxLength) {
            throw new AnimalValidationException(field + " excede " + maxLength + " caracteres");
        }
        return trimmed;
    }

    private static BigDecimal validateWeight(BigDecimal weightKg) {
        if (weightKg == null || weightKg.compareTo(BigDecimal.ZERO) <= 0) {
            throw new AnimalValidationException("Peso aproximado deve ser maior que zero");
        }
        if (weightKg.compareTo(MAX_WEIGHT_KG) > 0) {
            throw new AnimalValidationException("Peso aproximado deve ser no máximo " + MAX_WEIGHT_KG + " kg");
        }
        return weightKg;
    }

    private static List<String> validateTemperament(List<String> rawTraits) {
        if (rawTraits == null || rawTraits.isEmpty()) {
            throw new AnimalValidationException("Informe ao menos um traço de temperamento");
        }
        List<String> normalized = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (String trait : rawTraits) {
            String clean = requireText(trait, "Temperamento", TRAIT_MAX_LENGTH);
            String key = clean.toLowerCase(Locale.ROOT);
            if (seen.add(key)) {
                normalized.add(clean);
            }
        }
        if (normalized.isEmpty()) {
            throw new AnimalValidationException("Informe ao menos um traço de temperamento");
        }
        if (normalized.size() > MAX_TEMPERAMENTS) {
            throw new AnimalValidationException("Máximo de " + MAX_TEMPERAMENTS + " traços de temperamento");
        }
        return List.copyOf(normalized);
    }

    private static List<AnimalPhoto> validatePhotos(List<AnimalPhoto> rawPhotos) {
        if (rawPhotos == null || rawPhotos.isEmpty()) {
            throw new AnimalValidationException("Adicione ao menos uma foto do animal");
        }
        if (rawPhotos.size() > MAX_PHOTOS) {
            throw new AnimalValidationException("Máximo de " + MAX_PHOTOS + " fotos por animal");
        }
        return List.copyOf(rawPhotos);
    }

    public AnimalId id() { return id; }
    public AnimalSlug slug() { return slug; }
    public String name() { return name; }
    public AnimalSpecies species() { return species; }
    public AnimalSize size() { return size; }
    public AnimalAgeGroup ageGroup() { return ageGroup; }
    public String ageLabel() { return ageLabel; }
    public AnimalSex sex() { return sex; }
    public BigDecimal weightKg() { return weightKg; }
    public boolean isNeutered() { return neutered; }
    public boolean isVaccinated() { return vaccinated; }
    public boolean isDewormed() { return dewormed; }
    public boolean isGoodWithKids() { return goodWithKids; }
    public boolean isGoodWithPets() { return goodWithPets; }
    public List<String> temperament() { return temperament; }
    public String shortBio() { return shortBio; }
    public String story() { return story; }
    public String location() { return location; }
    public boolean isFeatured() { return featured; }
    public AnimalStatus status() { return status; }
    public List<AnimalPhoto> photos() { return photos; }
    public LocalDate rescuedAt() { return rescuedAt; }
    public Instant createdAt() { return createdAt; }
    public Instant updatedAt() { return updatedAt; }

    @Override
    public boolean equals(Object o) {
        return o instanceof Animal other && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
