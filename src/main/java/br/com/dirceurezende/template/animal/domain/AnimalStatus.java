package br.com.dirceurezende.template.animal.domain;

import java.util.Locale;

public enum AnimalStatus {
    AVAILABLE("available"),
    RESERVED("reserved"),
    ADOPTED("adopted");

    private final String apiValue;

    AnimalStatus(String apiValue) {
        this.apiValue = apiValue;
    }

    public String apiValue() {
        return apiValue;
    }

    public static AnimalStatus fromApiValue(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new AnimalValidationException("Status é obrigatório");
        }
        String normalized = raw.trim().toLowerCase(Locale.ROOT);
        for (var value : values()) {
            if (value.apiValue.equals(normalized)) {
                return value;
            }
        }
        throw new AnimalValidationException("Status inválido: " + raw);
    }
}
