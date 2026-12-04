package com.sparkco.lab2_api.features.track;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Chinook {@code track} as a partial feature: persistence for Album query aggregates.
 * No controller, no public track CRUD, no {@code /api/tracks}.
 */
@Entity
@Table(name = "track")
class Track {

    @Id
    @Column(name = "track_id", nullable = false)
    private Integer trackId;

    @Column(name = "album_id")
    private Integer albumId;

    protected Track() {
    }

    Integer getTrackId() {
        return trackId;
    }

    Integer getAlbumId() {
        return albumId;
    }
}
