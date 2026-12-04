package br.com.dirceurezende.template.user.domain;

import java.util.Locale;
import java.util.regex.Pattern;

public record Email(String value) {

    private static final int MAX_LENGTH = 320;
    private static final Pattern FORMAT = Pattern.compile("^[^@\\s]++@[^@.\\s]++(?:\\.[^@.\\s]++)++$");

    public Email {
        if (value == null || value.isBlank()) {
            throw new DomainValidationException("Email é obrigatório");
        }
        value = value.trim().toLowerCase(Locale.ROOT);
        if (value.length() > MAX_LENGTH) {
            throw new DomainValidationException("Email excede " + MAX_LENGTH + " caracteres");
        }
        if (!FORMAT.matcher(value).matches()) {
            throw new DomainValidationException("Email inválido: " + value);
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
