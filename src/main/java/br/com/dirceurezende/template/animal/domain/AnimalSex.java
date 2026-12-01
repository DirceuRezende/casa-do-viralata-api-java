package br.com.dirceurezende.template.animal.domain;

import java.util.Locale;

public enum AnimalSex {
    MALE("male"),
    FEMALE("female");

    private final String apiValue;

    AnimalSex(String apiValue) {
        this.apiValue = apiValue;
    }

    public String apiValue() {
        return apiValue;
    }

    public static AnimalSex fromApiValue(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new AnimalValidationException("Sexo é obrigatório");
        }
        String normalized = raw.trim().toLowerCase(Locale.ROOT);
        for (var value : values()) {
            if (value.apiValue.equals(normalized)) {
                return value;
            }
        }
        throw new AnimalValidationException("Sexo inválido: " + raw);
    }
}
