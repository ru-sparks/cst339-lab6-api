package com.sparkco.lab2_api.features.artist;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Chinook {@code artist} as a partial feature: persistence for Album query joins.
 * No controller, no public artist CRUD, no {@code /api/artists}.
 */
@Entity
@Table(name = "artist")
class Artist {

    @Id
    @Column(name = "artist_id", nullable = false)
    private Integer artistId;

    @Column(name = "name", length = 120)
    private String name;

    protected Artist() {
    }

    Integer getArtistId() {
        return artistId;
    }

    String getName() {
        return name;
    }
}
