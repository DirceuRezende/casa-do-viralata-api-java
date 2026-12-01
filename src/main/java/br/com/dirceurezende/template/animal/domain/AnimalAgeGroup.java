package br.com.dirceurezende.template.animal.domain;

import java.util.Locale;

public enum AnimalAgeGroup {
    PUPPY("puppy"),
    ADULT("adult"),
    SENIOR("senior");

    private final String apiValue;

    AnimalAgeGroup(String apiValue) {
        this.apiValue = apiValue;
    }

    public String apiValue() {
        return apiValue;
    }

    public static AnimalAgeGroup fromApiValue(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new AnimalValidationException("Faixa etária é obrigatória");
        }
        String normalized = raw.trim().toLowerCase(Locale.ROOT);
        for (var value : values()) {
            if (value.apiValue.equals(normalized)) {
                return value;
            }
        }
        throw new AnimalValidationException("Faixa etária inválida: " + raw);
    }
}
