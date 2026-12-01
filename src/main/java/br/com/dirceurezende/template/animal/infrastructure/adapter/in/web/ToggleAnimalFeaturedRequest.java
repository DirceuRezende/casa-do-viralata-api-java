package br.com.dirceurezende.template.animal.infrastructure.adapter.in.web;

import jakarta.validation.constraints.NotNull;

record ToggleAnimalFeaturedRequest(@NotNull Boolean featured) {
}
