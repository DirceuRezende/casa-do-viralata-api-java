package br.com.dirceurezende.template.animal.infrastructure.adapter.out.persistence;

import br.com.dirceurezende.template.animal.domain.AnimalAgeGroup;
import br.com.dirceurezende.template.animal.domain.AnimalSex;
import br.com.dirceurezende.template.animal.domain.AnimalSize;
import br.com.dirceurezende.template.animal.domain.AnimalSpecies;
import br.com.dirceurezende.template.animal.domain.AnimalStatus;
import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "animals")
class AnimalJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true, length = 140)
    private String slug;

    @Column(nullable = false, length = 120)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private AnimalSpecies species;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private AnimalSize size;

    @Enumerated(EnumType.STRING)
    @Column(name = "age_group", nullable = false, length = 16)
    private AnimalAgeGroup ageGroup;

    @Column(name = "age_label", nullable = false, length = 60)
    private String ageLabel;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private AnimalSex sex;

    @Column(name = "weight_kg", nullable = false, precision = 5, scale = 2)
    private BigDecimal weightKg;

    @Column(nullable = false)
    private boolean neutered;

    @Column(nullable = false)
    private boolean vaccinated;

    @Column(nullable = false)
    private boolean dewormed;

    @Column(name = "good_with_kids", nullable = false)
    private boolean goodWithKids;

    @Column(name = "good_with_pets", nullable = false)
    private boolean goodWithPets;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "animal_temperaments", joinColumns = @JoinColumn(name = "animal_id"))
    @OrderColumn(name = "position")
    @Column(name = "trait", nullable = false, length = 80)
    private List<String> temperaments = new ArrayList<>();

    @Column(name = "short_bio", nullable = false, length = 400)
    private String shortBio;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String story;

    @Column(nullable = false, length = 120)
    private String location;

    @Column(nullable = false)
    private boolean featured;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private AnimalStatus status;

    @OneToMany(mappedBy = "animal", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("position ASC")
    private List<AnimalPhotoJpaEntity> photos = new ArrayList<>();

    @Column(name = "rescued_at", nullable = false)
    private LocalDate rescuedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected AnimalJpaEntity() {
        // exigido pelo JPA
    }

    AnimalJpaEntity(UUID id, String slug, Instant createdAt) {
        this.id = id;
        this.slug = slug;
        this.createdAt = createdAt;
    }

    void setDetails(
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
            List<String> temperaments,
            String shortBio,
            String story,
            String location,
            boolean featured,
            AnimalStatus status,
            List<AnimalPhotoJpaEntity> newPhotos,
            LocalDate rescuedAt,
            Instant updatedAt) {
        this.name = name;
        this.species = species;
        this.size = size;
        this.ageGroup = ageGroup;
        this.ageLabel = ageLabel;
        this.sex = sex;
        this.weightKg = weightKg;
        this.neutered = neutered;
        this.vaccinated = vaccinated;
        this.dewormed = dewormed;
        this.goodWithKids = goodWithKids;
        this.goodWithPets = goodWithPets;
        this.temperaments.clear();
        this.temperaments.addAll(temperaments);
        this.shortBio = shortBio;
        this.story = story;
        this.location = location;
        this.featured = featured;
        this.status = status;
        this.photos.clear();
        this.photos.addAll(newPhotos);
        this.rescuedAt = rescuedAt;
        this.updatedAt = updatedAt;
    }

    UUID getId() { return id; }
    String getSlug() { return slug; }
    String getName() { return name; }
    AnimalSpecies getSpecies() { return species; }
    AnimalSize getSize() { return size; }
    AnimalAgeGroup getAgeGroup() { return ageGroup; }
    String getAgeLabel() { return ageLabel; }
    AnimalSex getSex() { return sex; }
    BigDecimal getWeightKg() { return weightKg; }
    boolean isNeutered() { return neutered; }
    boolean isVaccinated() { return vaccinated; }
    boolean isDewormed() { return dewormed; }
    boolean isGoodWithKids() { return goodWithKids; }
    boolean isGoodWithPets() { return goodWithPets; }
    List<String> getTemperaments() { return temperaments; }
    String getShortBio() { return shortBio; }
    String getStory() { return story; }
    String getLocation() { return location; }
    boolean isFeatured() { return featured; }
    AnimalStatus getStatus() { return status; }
    List<AnimalPhotoJpaEntity> getPhotos() { return photos; }
    LocalDate getRescuedAt() { return rescuedAt; }
    Instant getCreatedAt() { return createdAt; }
    Instant getUpdatedAt() { return updatedAt; }
}
