package br.com.dirceurezende.template.animal.infrastructure.adapter.out.persistence;

import br.com.dirceurezende.template.animal.application.port.in.AnimalFilter;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

final class AnimalSpecifications {

    private static final Pattern COMBINING_MARKS = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");

    private AnimalSpecifications() {
    }

    static Specification<AnimalJpaEntity> from(AnimalFilter filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filter.status() != null) {
                predicates.add(cb.equal(root.get("status"), filter.status()));
            }
            if (filter.species() != null) {
                predicates.add(cb.equal(root.get("species"), filter.species()));
            }
            if (filter.size() != null) {
                predicates.add(cb.equal(root.get("size"), filter.size()));
            }
            if (filter.ageGroup() != null) {
                predicates.add(cb.equal(root.get("ageGroup"), filter.ageGroup()));
            }
            if (filter.sex() != null) {
                predicates.add(cb.equal(root.get("sex"), filter.sex()));
            }
            if (filter.neutered() != null) {
                predicates.add(cb.equal(root.get("neutered"), filter.neutered()));
            }
            if (filter.vaccinated() != null) {
                predicates.add(cb.equal(root.get("vaccinated"), filter.vaccinated()));
            }
            if (filter.dewormed() != null) {
                predicates.add(cb.equal(root.get("dewormed"), filter.dewormed()));
            }
            if (filter.goodWithKids() != null) {
                predicates.add(cb.equal(root.get("goodWithKids"), filter.goodWithKids()));
            }
            if (filter.goodWithPets() != null) {
                predicates.add(cb.equal(root.get("goodWithPets"), filter.goodWithPets()));
            }
            if (filter.featured() != null) {
                predicates.add(cb.equal(root.get("featured"), filter.featured()));
            }

            if (filter.query() != null && !filter.query().isBlank()) {
                String pattern = "%" + escapeLike(normalizeSearch(filter.query())) + "%";

                var nameMatch = cb.like(
                        cb.function("unaccent", String.class, cb.lower(root.get("name"))), pattern, '\\');
                var bioMatch = cb.like(
                        cb.function("unaccent", String.class, cb.lower(root.get("shortBio"))), pattern, '\\');
                var locationMatch = cb.like(
                        cb.function("unaccent", String.class, cb.lower(root.get("location"))), pattern, '\\');

                Subquery<Integer> traitSubquery = query.subquery(Integer.class);
                Root<AnimalJpaEntity> subRoot = traitSubquery.correlate(root);
                Join<AnimalJpaEntity, String> traitJoin = subRoot.join("temperaments");
                traitSubquery.select(cb.literal(1)).where(
                        cb.like(cb.function("unaccent", String.class, cb.lower(traitJoin)), pattern, '\\'));

                predicates.add(cb.or(nameMatch, bioMatch, locationMatch, cb.exists(traitSubquery)));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    private static String normalizeSearch(String raw) {
        String decomposed = Normalizer.normalize(raw.trim(), Normalizer.Form.NFD);
        return COMBINING_MARKS.matcher(decomposed).replaceAll("").toLowerCase(Locale.ROOT);
    }

    private static String escapeLike(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }
}
