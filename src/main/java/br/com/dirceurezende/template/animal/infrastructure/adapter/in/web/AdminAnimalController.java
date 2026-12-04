package br.com.dirceurezende.template.animal.infrastructure.adapter.in.web;

import br.com.dirceurezende.template.animal.application.port.in.ChangeAnimalStatusUseCase;
import br.com.dirceurezende.template.animal.application.port.in.CreateAnimalUseCase;
import br.com.dirceurezende.template.animal.application.port.in.DeleteAnimalUseCase;
import br.com.dirceurezende.template.animal.application.port.in.GetAnimalUseCase;
import br.com.dirceurezende.template.animal.application.port.in.ListAdminAnimalsUseCase;
import br.com.dirceurezende.template.animal.application.port.in.PresignAnimalPhotoUseCase;
import br.com.dirceurezende.template.animal.application.port.in.PresignPhotoCommand;
import br.com.dirceurezende.template.animal.application.port.in.ToggleAnimalFeaturedUseCase;
import br.com.dirceurezende.template.animal.application.port.in.UpdateAnimalUseCase;
import br.com.dirceurezende.template.animal.domain.AnimalId;
import br.com.dirceurezende.template.animal.domain.AnimalStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/admin/animals")
@PreAuthorize("hasRole('ADMIN')")
class AdminAnimalController {

    private final ListAdminAnimalsUseCase listAdmin;
    private final GetAnimalUseCase getAnimal;
    private final CreateAnimalUseCase createAnimal;
    private final UpdateAnimalUseCase updateAnimal;
    private final ChangeAnimalStatusUseCase changeStatus;
    private final ToggleAnimalFeaturedUseCase toggleFeatured;
    private final DeleteAnimalUseCase deleteAnimal;
    private final PresignAnimalPhotoUseCase presignPhoto;

    AdminAnimalController(
            ListAdminAnimalsUseCase listAdmin,
            GetAnimalUseCase getAnimal,
            CreateAnimalUseCase createAnimal,
            UpdateAnimalUseCase updateAnimal,
            ChangeAnimalStatusUseCase changeStatus,
            ToggleAnimalFeaturedUseCase toggleFeatured,
            DeleteAnimalUseCase deleteAnimal,
            PresignAnimalPhotoUseCase presignPhoto) {
        this.listAdmin = listAdmin;
        this.getAnimal = getAnimal;
        this.createAnimal = createAnimal;
        this.updateAnimal = updateAnimal;
        this.changeStatus = changeStatus;
        this.toggleFeatured = toggleFeatured;
        this.deleteAnimal = deleteAnimal;
        this.presignPhoto = presignPhoto;
    }

    @GetMapping
    AnimalPageResponse list(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String species,
            @RequestParam(required = false) String size,
            @RequestParam(required = false) String ageGroup,
            @RequestParam(required = false) String sex,
            @RequestParam(required = false) Boolean featured,
            @RequestParam(required = false) @Size(max = 120) String q,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int pageSize) {
        var filter = AnimalFilterParser.parse(
                species, size, ageGroup, sex,
                null, null, null, null, null,
                featured, status, q);
        return AnimalPageResponse.from(listAdmin.list(filter, page, pageSize));
    }

    @GetMapping("/{id}")
    ResponseEntity<AnimalResponse> byId(@PathVariable String id) {
        AnimalId animalId = AnimalId.of(id);
        return getAnimal.byIdOrSlug(animalId.toString())
                .map(AnimalResponse::from)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    ResponseEntity<AnimalResponse> create(@Valid @RequestBody AnimalUpsertRequest request) {
        var created = createAnimal.create(request.toCreateCommand());
        var location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(AnimalResponse.from(created));
    }

    @PutMapping("/{id}")
    ResponseEntity<AnimalResponse> update(
            @PathVariable String id, @Valid @RequestBody AnimalUpsertRequest request) {
        return updateAnimal.update(request.toUpdateCommand(AnimalId.of(id)))
                .map(AnimalResponse::from)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/status")
    ResponseEntity<AnimalResponse> changeStatus(
            @PathVariable String id, @Valid @RequestBody ChangeAnimalStatusRequest request) {
        return changeStatus.changeStatus(AnimalId.of(id), AnimalStatus.fromApiValue(request.status()))
                .map(AnimalResponse::from)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/featured")
    ResponseEntity<AnimalResponse> toggleFeatured(
            @PathVariable String id, @Valid @RequestBody ToggleAnimalFeaturedRequest request) {
        return toggleFeatured.setFeatured(AnimalId.of(id), request.featured())
                .map(AnimalResponse::from)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> delete(@PathVariable String id) {
        return deleteAnimal.delete(AnimalId.of(id))
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @PostMapping("/photos/presign")
    PresignPhotoResponse presignPhoto(@Valid @RequestBody PresignPhotoRequest request) {
        var result = presignPhoto.presign(new PresignPhotoCommand(request.contentType(), request.contentLength()));
        return PresignPhotoResponse.from(result);
    }
}
