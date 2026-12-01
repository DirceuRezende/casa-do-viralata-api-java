package br.com.dirceurezende.template.animal.domain;

import java.util.Locale;

public enum AnimalSpecies {
    DOG("dog"),
    CAT("cat");

    private final String apiValue;

    AnimalSpecies(String apiValue) {
        this.apiValue = apiValue;
    }

    public String apiValue() {
        return apiValue;
    }

    public static AnimalSpecies fromApiValue(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new AnimalValidationException("Espécie é obrigatória");
        }
        String normalized = raw.trim().toLowerCase(Locale.ROOT);
        for (var value : values()) {
            if (value.apiValue.equals(normalized)) {
                return value;
            }
        }
        throw new AnimalValidationException("Espécie inválida: " + raw);
    }
}
