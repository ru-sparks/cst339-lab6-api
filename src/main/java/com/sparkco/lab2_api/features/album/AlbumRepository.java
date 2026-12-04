package com.sparkco.lab2_api.features.album;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface AlbumRepository extends JpaRepository<Album, Integer> {

    /**
     * Case-insensitive title contains, paged in PostgreSQL — not {@code findAll()} plus a Java filter.
     */
    /* findByTitleContainingIgnoreCase is a custom query method that is used to find albums by title. 
    custom query methods are defined in the repository interface and are used to query the database.
    custom query methods are not part of the JpaRepository interface.
    the reciepe for creating custom query methods is to prefix the method name with findBy and then the property name.
    other common prefixes are countBy, deleteBy, existsBy, and more
    so prefix+property name is the name of the custom query method.*/
    Page<Album> findByTitleContainingIgnoreCase(String title, Pageable pageable);

    /*
     * Pages album summaries with artist name from a join.
     * The Java Persistence Query Language (JPQL) is in two parts.
     * value selects this page: it constructs an AlbumSummary from album id, title, artist name, and track count.
     * countQuery counts every album so the returned Page can set totalElements.
     * value and countQuery are always part of a Pageable query. We haven't seen them before because we have used standard repository methods.
     * the new keyword is used to create a new AlbumSummary object.
     * JPQL uses the new AlbumSummary constructor to create a new AlbumSummary object.
     * pageable supplies LIMIT, OFFSET, and ORDER BY on value.
     * 
     * JOIN Artist ... ON pairs keys. LEFT JOIN Track plus COUNT keeps album grain:
     * albums with no tracks still appear with trackCount 0. GROUP BY is required for COUNT.
     * countQuery still counts albums, not tracks.
     */
    @Query(
            value = """
                    SELECT new com.sparkco.lab2_api.features.album.AlbumSummary(
                            a.albumId, a.title, ar.name, CAST(COUNT(t.trackId) AS integer))
                    FROM Album a
                    JOIN Artist ar ON a.artistId = ar.artistId
                    LEFT JOIN Track t ON t.albumId = a.albumId
                    GROUP BY a.albumId, a.title, ar.name
                    """,
            countQuery = "SELECT COUNT(a) FROM Album a")
    Page<AlbumSummary> findSummaries(Pageable pageable);

    /*
     * Same join and aggregate as findSummaries. WHERE filters on artist name (not an Album field).
     * countQuery repeats the artist join and filter so totalElements is the album match count.
     */
    @Query(
            value = """
                    SELECT new com.sparkco.lab2_api.features.album.AlbumSummary(
                            a.albumId, a.title, ar.name, CAST(COUNT(t.trackId) AS integer))
                    FROM Album a
                    JOIN Artist ar ON a.artistId = ar.artistId
                    LEFT JOIN Track t ON t.albumId = a.albumId
                    WHERE LOWER(ar.name) LIKE LOWER(CONCAT('%', :artistName, '%'))
                    GROUP BY a.albumId, a.title, ar.name
                    """,
            countQuery = """
                    SELECT COUNT(a)
                    FROM Album a
                    JOIN Artist ar ON a.artistId = ar.artistId
                    WHERE LOWER(ar.name) LIKE LOWER(CONCAT('%', :artistName, '%'))
                    """)
    Page<AlbumSummary> findSummariesByArtistNameContainingIgnoreCase(
            @Param("artistName") String artistName, Pageable pageable);
}
