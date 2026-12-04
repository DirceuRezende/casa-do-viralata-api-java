package br.com.dirceurezende.template.animal.application.usecase;

import br.com.dirceurezende.template.RecordingAnimalPhotoStorage;
import br.com.dirceurezende.template.animal.application.port.in.AnimalFilter;
import br.com.dirceurezende.template.animal.application.port.in.AnimalPage;
import br.com.dirceurezende.template.animal.application.port.in.AnimalPhotoInput;
import br.com.dirceurezende.template.animal.application.port.in.CreateAnimalCommand;
import br.com.dirceurezende.template.animal.application.port.in.PresignPhotoCommand;
import br.com.dirceurezende.template.animal.application.port.in.UpdateAnimalCommand;
import br.com.dirceurezende.template.animal.application.port.out.AnimalRepository;
import br.com.dirceurezende.template.animal.domain.Animal;
import br.com.dirceurezende.template.animal.domain.AnimalAgeGroup;
import br.com.dirceurezende.template.animal.domain.AnimalId;
import br.com.dirceurezende.template.animal.domain.AnimalSex;
import br.com.dirceurezende.template.animal.domain.AnimalSize;
import br.com.dirceurezende.template.animal.domain.AnimalSlug;
import br.com.dirceurezende.template.animal.domain.AnimalSpecies;
import br.com.dirceurezende.template.animal.domain.AnimalStatus;
import br.com.dirceurezende.template.animal.domain.AnimalValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AnimalUseCasesTest {

    private static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse("2026-08-01T10:00:00Z"), ZoneOffset.UTC);

    private InMemoryAnimalRepository repo;
    private RecordingAnimalPhotoStorage storage;
    private CreateAnimalUseCaseImpl createUseCase;
    private UpdateAnimalUseCaseImpl updateUseCase;
    private DeleteAnimalUseCaseImpl deleteUseCase;
    private PresignAnimalPhotoUseCaseImpl presignUseCase;

    @BeforeEach
    void setUp() {
        repo = new InMemoryAnimalRepository();
        storage = new RecordingAnimalPhotoStorage();
        createUseCase = new CreateAnimalUseCaseImpl(repo, storage, FIXED_CLOCK);
        updateUseCase = new UpdateAnimalUseCaseImpl(repo, storage, FIXED_CLOCK);
        deleteUseCase = new DeleteAnimalUseCaseImpl(repo, storage);
        presignUseCase = new PresignAnimalPhotoUseCaseImpl(storage, 5 * 1024 * 1024L);
    }

    @Test
    void createGeneratesUniqueSlugOnCollisionAndResolvesS3Urls() {
        var upload = presignUseCase.presign(new PresignPhotoCommand("image/jpeg", 1024));
        var cmd = sampleCreateCommand("Paçoca", List.of(new AnimalPhotoInput(upload.objectKey(), null, "Paçoca")));

        var first = createUseCase.create(cmd);
        var second = createUseCase.create(cmd);

        assertThat(first.slug()).isEqualTo("pacoca");
        assertThat(second.slug()).isEqualTo("pacoca-2");
        assertThat(first.photos().getFirst().url()).isEqualTo(upload.publicUrl());
    }

    @Test
    void updateDeletesRemovedPhotoKeysAndDeleteCleansRemainingKeys() {
        var upload1 = presignUseCase.presign(new PresignPhotoCommand("image/png", 2048));
        var upload2 = presignUseCase.presign(new PresignPhotoCommand("image/webp", 2048));
        var created = createUseCase.create(sampleCreateCommand("Pipoca", List.of(
                new AnimalPhotoInput(upload1.objectKey(), null, "Foto 1"),
                new AnimalPhotoInput(upload2.objectKey(), null, "Foto 2"))));

        updateUseCase.update(new UpdateAnimalCommand(
                new AnimalId(created.id()),
                "Pipoca Atualizada",
                AnimalSpecies.DOG,
                AnimalSize.MEDIUM,
                AnimalAgeGroup.ADULT,
                "2 anos",
                AnimalSex.FEMALE,
                new BigDecimal("14.0"),
                true, true, true, true, true,
                List.of("Carinhosa"),
                "Resumo", "História", "Guarulhos, SP",
                false,
                AnimalStatus.RESERVED,
                List.of(new AnimalPhotoInput(upload2.objectKey(), null, "Foto 2 mantida")),
                LocalDate.of(2026, 6, 14)));

        assertThat(storage.deletedKeys()).containsExactly(upload1.objectKey());

        storage.clearDeletedKeys();
        assertThat(deleteUseCase.delete(new AnimalId(created.id()))).isTrue();
        assertThat(storage.deletedKeys()).containsExactly(upload2.objectKey());
    }

    @Test
    void presignRejectsUnsupportedMimeAndOversizedFiles() {
        assertThatThrownBy(() -> presignUseCase.presign(new PresignPhotoCommand("application/pdf", 1000)))
                .isInstanceOf(AnimalValidationException.class);
        assertThatThrownBy(() -> presignUseCase.presign(new PresignPhotoCommand("image/jpeg", 6 * 1024 * 1024L)))
                .isInstanceOf(AnimalValidationException.class);
    }

    @Test
    void createRejectsRelativeImageTraversalUrls() {
        var cmd = sampleCreateCommand("Pipoca", List.of(
                new AnimalPhotoInput(null, "/images/../secret.jpg", "Foto inválida")));
        assertThatThrownBy(() -> createUseCase.create(cmd))
                .isInstanceOf(AnimalValidationException.class);
    }

    private static CreateAnimalCommand sampleCreateCommand(String name, List<AnimalPhotoInput> photos) {
        return new CreateAnimalCommand(
                name,
                AnimalSpecies.DOG,
                AnimalSize.MEDIUM,
                AnimalAgeGroup.PUPPY,
                "6 meses",
                AnimalSex.MALE,
                new BigDecimal("8.5"),
                true, true, true, true, true,
                List.of("Brincalhão"),
                "Filhotão",
                "História completa",
                "Guarulhos, SP",
                true,
                AnimalStatus.AVAILABLE,
                photos,
                LocalDate.of(2026, 6, 14));
    }

    private static final class InMemoryAnimalRepository implements AnimalRepository {
        private final Map<UUID, Animal> store = new LinkedHashMap<>();

        @Override
        public void save(Animal animal) {
            store.put(animal.id().value(), animal);
        }

        @Override
        public Optional<Animal> findById(AnimalId id) {
            return Optional.ofNullable(store.get(id.value()));
        }

        @Override
        public Optional<Animal> findBySlug(AnimalSlug slug) {
            return store.values().stream().filter(a -> a.slug().equals(slug)).findFirst();
        }

        @Override
        public boolean existsBySlug(AnimalSlug slug) {
            return store.values().stream().anyMatch(a -> a.slug().equals(slug));
        }

        @Override
        public AnimalPage<Animal> findAll(AnimalFilter filter, int page, int size) {
            var all = List.copyOf(store.values());
            return new AnimalPage<>(all, page, size, all.size());
        }

        @Override
        public List<Animal> findFeaturedAvailable(int limit) {
            return store.values().stream().limit(limit).toList();
        }

        @Override
        public void deleteById(AnimalId id) {
            store.remove(id.value());
        }

        @Override
        public long count() {
            return store.size();
        }
    }
}
