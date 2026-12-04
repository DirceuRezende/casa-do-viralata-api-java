package br.com.dirceurezende.template.animal.infrastructure.adapter.in.web;

import br.com.dirceurezende.template.animal.application.port.in.GetAnimalUseCase;
import br.com.dirceurezende.template.animal.application.port.in.ListFeaturedAnimalsUseCase;
import br.com.dirceurezende.template.animal.application.port.in.ListPublicAnimalsUseCase;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/animals")
class AnimalController {

    private final ListPublicAnimalsUseCase listPublic;
    private final ListFeaturedAnimalsUseCase listFeatured;
    private final GetAnimalUseCase getAnimal;

    AnimalController(
            ListPublicAnimalsUseCase listPublic,
            ListFeaturedAnimalsUseCase listFeatured,
            GetAnimalUseCase getAnimal) {
        this.listPublic = listPublic;
        this.listFeatured = listFeatured;
        this.getAnimal = getAnimal;
    }

    @GetMapping
    AnimalPageResponse list(
            @RequestParam(required = false) String species,
            @RequestParam(required = false) String size,
            @RequestParam(required = false) String ageGroup,
            @RequestParam(required = false) String sex,
            @RequestParam(required = false) Boolean neutered,
            @RequestParam(required = false) Boolean vaccinated,
            @RequestParam(required = false) Boolean dewormed,
            @RequestParam(required = false) Boolean goodWithKids,
            @RequestParam(required = false) Boolean goodWithPets,
            @RequestParam(required = false) @Size(max = 120) String q,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "12") @Min(1) @Max(50) int pageSize) {
        var filter = AnimalFilterParser.parse(
                species, size, ageGroup, sex,
                neutered, vaccinated, dewormed, goodWithKids, goodWithPets,
                null, null, q);
        return AnimalPageResponse.from(listPublic.list(filter, page, pageSize));
    }

    @GetMapping("/featured")
    List<AnimalResponse> featured(@RequestParam(defaultValue = "4") @Min(1) @Max(12) int limit) {
        return listFeatured.listFeatured(limit).stream().map(AnimalResponse::from).toList();
    }

    @GetMapping("/{idOrSlug}")
    ResponseEntity<AnimalResponse> byIdOrSlug(@PathVariable String idOrSlug) {
        return getAnimal.byIdOrSlug(idOrSlug)
                .map(AnimalResponse::from)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
