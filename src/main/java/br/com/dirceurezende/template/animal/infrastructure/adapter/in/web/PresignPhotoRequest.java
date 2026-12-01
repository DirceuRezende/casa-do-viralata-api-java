package br.com.dirceurezende.template.animal.infrastructure.adapter.in.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

record PresignPhotoRequest(@NotBlank String contentType, @Positive long contentLength) {
}
