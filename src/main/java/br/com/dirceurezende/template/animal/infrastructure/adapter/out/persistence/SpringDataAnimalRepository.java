package br.com.dirceurezende.template.animal.infrastructure.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

interface SpringDataAnimalRepository
        extends JpaRepository<AnimalJpaEntity, UUID>, JpaSpecificationExecutor<AnimalJpaEntity> {

    Optional<AnimalJpaEntity> findBySlug(String slug);

    boolean existsBySlug(String slug);
}
