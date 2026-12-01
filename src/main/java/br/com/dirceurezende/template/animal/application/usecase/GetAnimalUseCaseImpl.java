package br.com.dirceurezende.template.animal.application.usecase;

import br.com.dirceurezende.template.animal.application.port.in.AnimalView;
import br.com.dirceurezende.template.animal.application.port.in.GetAnimalUseCase;
import br.com.dirceurezende.template.animal.application.port.out.AnimalRepository;
import br.com.dirceurezende.template.animal.domain.AnimalId;
import br.com.dirceurezende.template.animal.domain.AnimalSlug;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

public final class GetAnimalUseCaseImpl implements GetAnimalUseCase {

    private final AnimalRepository repository;

    public GetAnimalUseCaseImpl(AnimalRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<AnimalView> byIdOrSlug(String idOrSlug) {
        if (idOrSlug == null || idOrSlug.isBlank()) {
            return Optional.empty();
        }
        String needle = idOrSlug.trim();
        Optional<UUID> maybeUuid = tryParseUuid(needle);
        if (maybeUuid.isPresent()) {
            return repository.findById(new AnimalId(maybeUuid.get())).map(AnimalView::from);
        }
        return repository.findBySlug(new AnimalSlug(needle.toLowerCase(Locale.ROOT))).map(AnimalView::from);
    }

    private static Optional<UUID> tryParseUuid(String raw) {
        try {
            return Optional.of(UUID.fromString(raw));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
