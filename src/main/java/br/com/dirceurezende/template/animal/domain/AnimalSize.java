package br.com.dirceurezende.template.animal.domain;

import java.util.Locale;

public enum AnimalSize {
    SMALL("small"),
    MEDIUM("medium"),
    LARGE("large");

    private final String apiValue;

    AnimalSize(String apiValue) {
        this.apiValue = apiValue;
    }

    public String apiValue() {
        return apiValue;
    }

    public static AnimalSize fromApiValue(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new AnimalValidationException("Porte é obrigatório");
        }
        String normalized = raw.trim().toLowerCase(Locale.ROOT);
        for (var value : values()) {
            if (value.apiValue.equals(normalized)) {
                return value;
            }
        }
        throw new AnimalValidationException("Porte inválido: " + raw);
    }
}
