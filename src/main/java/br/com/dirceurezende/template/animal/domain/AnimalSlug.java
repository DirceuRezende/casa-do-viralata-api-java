package br.com.dirceurezende.template.animal.domain;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

public record AnimalSlug(String value) {

    private static final int MAX_LENGTH = 140;
    private static final int BASE_MAX_LENGTH = 120;
    private static final Pattern VALID_SLUG = Pattern.compile("^[a-z0-9]+(?:-[a-z0-9]+)*$");
    private static final Pattern COMBINING_MARKS = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");
    private static final Pattern NON_ALNUM = Pattern.compile("[^a-z0-9]+");

    public AnimalSlug {
        if (value == null || value.isBlank()) {
            throw new AnimalValidationException("Slug é obrigatório");
        }
        String normalized = value.trim();
        if (normalized.length() > MAX_LENGTH || !VALID_SLUG.matcher(normalized).matches()) {
            throw new AnimalValidationException("Slug inválido: " + value);
        }
        value = normalized;
    }

    public static AnimalSlug fromName(String name) {
        if (name == null || name.isBlank()) {
            throw new AnimalValidationException("Nome é obrigatório para gerar slug");
        }
        String decomposed = Normalizer.normalize(name, Normalizer.Form.NFD);
        String withoutAccents = COMBINING_MARKS.matcher(decomposed).replaceAll("");
        String kebab = NON_ALNUM.matcher(withoutAccents.toLowerCase(Locale.ROOT)).replaceAll("-");
        String trimmed = stripEdgeHyphens(kebab);
        if (trimmed.isEmpty()) {
            return new AnimalSlug("animal");
        }
        if (trimmed.length() > BASE_MAX_LENGTH) {
            trimmed = stripEdgeHyphens(trimmed.substring(0, BASE_MAX_LENGTH));
            if (trimmed.isEmpty()) {
                return new AnimalSlug("animal");
            }
        }
        return new AnimalSlug(trimmed);
    }

    public AnimalSlug withSuffix(int suffix) {
        if (suffix < 2) {
            throw new AnimalValidationException("Sufixo de slug deve ser >= 2");
        }
        return new AnimalSlug(value + "-" + suffix);
    }

    private static String stripEdgeHyphens(String s) {
        int start = 0;
        int end = s.length();
        while (start < end && s.charAt(start) == '-') start++;
        while (end > start && s.charAt(end - 1) == '-') end--;
        return s.substring(start, end);
    }

    @Override
    public String toString() {
        return value;
    }
}
