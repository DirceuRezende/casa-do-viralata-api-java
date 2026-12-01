package br.com.dirceurezende.template.animal.domain;

import java.util.Objects;
import java.util.UUID;

public record AnimalId(UUID value) {

    public AnimalId {
        Objects.requireNonNull(value, "AnimalId não pode ser nulo");
    }

    public static AnimalId newId() {
        return new AnimalId(UUID.randomUUID());
    }

    public static AnimalId of(String value) {
        try {
            return new AnimalId(UUID.fromString(value));
        } catch (IllegalArgumentException e) {
            throw new AnimalValidationException("AnimalId inválido: " + value);
        }
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
