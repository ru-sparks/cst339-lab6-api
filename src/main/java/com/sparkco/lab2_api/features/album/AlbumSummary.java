package com.sparkco.lab2_api.features.album;

/**
 * Query message for a paged album list that includes artist name from a join
 * and track count from an aggregate. Not {@link Album} and not {@link AlbumDTO} —
 * create/update still use {@code artistId}.
 */
public record AlbumSummary(Integer albumId, String title, String artistName, Integer trackCount) {
}
