package br.com.dirceurezende.template.animal.infrastructure.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "animal_photos")
class AnimalPhotoJpaEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "animal_id", nullable = false)
    private AnimalJpaEntity animal;

    @Column(name = "object_key", length = 255)
    private String objectKey;

    @Column(nullable = false, length = 500)
    private String url;

    @Column(nullable = false, length = 300)
    private String alt;

    @Column(nullable = false)
    private int position;

    protected AnimalPhotoJpaEntity() {
        // exigido pelo JPA
    }

    AnimalPhotoJpaEntity(UUID id, AnimalJpaEntity animal, String objectKey, String url, String alt, int position) {
        this.id = id;
        this.animal = animal;
        this.objectKey = objectKey;
        this.url = url;
        this.alt = alt;
        this.position = position;
    }

    UUID getId() { return id; }
    String getObjectKey() { return objectKey; }
    String getUrl() { return url; }
    String getAlt() { return alt; }
    int getPosition() { return position; }
}
