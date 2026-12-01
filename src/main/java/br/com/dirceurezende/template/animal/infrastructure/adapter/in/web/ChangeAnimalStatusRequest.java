package br.com.dirceurezende.template.animal.infrastructure.adapter.in.web;

import jakarta.validation.constraints.NotBlank;

record ChangeAnimalStatusRequest(@NotBlank String status) {
}
