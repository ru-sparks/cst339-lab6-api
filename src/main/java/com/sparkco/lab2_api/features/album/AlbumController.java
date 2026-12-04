package com.sparkco.lab2_api.features.album;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * REST controller for album CRUD operations.
 */
@RestController
@RequestMapping("/api/albums")
public class AlbumController {

        private final AlbumService albumService;

        public AlbumController(AlbumService albumService) {
                this.albumService = albumService;
        }

        /*
         * The method comment is for JavaDocs. @Operation and @Parameter are the API
         * contract in Swagger.
         * ?page=0&size=20&sort=title Spring builds something equivalent to:
         * Pageable(0, 20, Sort.by("title"))
         */
        /**
         * Retrieve a page of albums. Query parameters {@code page} (0-based),
         * {@code size}, and {@code sort} bind to Spring Data {@link Pageable}.
         * Optional {@code title} is a case-insensitive contains filter in the database.
         *
         * @param title    optional title fragment; omitted or blank pages the full
         *                 catalog
         * @param pageable page index, size, and optional sort from the request
         * @return a Spring Data page of album DTOs ({@code content} plus paging
         *         metadata)
         */
        @GetMapping
        @Operation(summary = "List albums (paged)", description = """
                        Returns a Spring Data Page of AlbumDTO (content plus metadata).
                        All query parameters are optional. Omit them for page 0, size 20, unsorted.
                        title is a case-insensitive contains filter; totalElements is then the match count.
                        page=0 with size and sort is a top N (for example size=20&sort=title is a top 20 by title).
                        sort must be an Album field (title, albumId, artistId), optionally with ,desc.
                        Do not send the OpenAPI placeholder string.
                        """)
        @Parameters({
                        @Parameter(name = "page", in = ParameterIn.QUERY, required = false, description = "0-based page index. Default 0.", schema = @Schema(type = "integer", defaultValue = "0", example = "0")),
                        @Parameter(name = "size", in = ParameterIn.QUERY, required = false, description = "Page size. Default 20. With page 0 and sort, this is a top N.", schema = @Schema(type = "integer", defaultValue = "20", example = "20")),
                        @Parameter(name = "sort", in = ParameterIn.QUERY, required = false, description = "Album property to sort by, optionally with direction. "
                                        + "Examples: title, title,desc, albumId. Omit for database order. "
                                        + "Do not send the type placeholder string.", schema = @Schema(type = "string", example = "title")),
                        @Parameter(name = "title", in = ParameterIn.QUERY, required = false, description = "Optional case-insensitive contains filter on album title. "
                                        + "When omitted, the full catalog is paged. "
                                        + "totalElements is the number of matches, not the full catalog.", schema = @Schema(type = "string", example = "greatest"))
        })
        public Page<AlbumDTO> getAllAlbums(
                        @RequestParam(required = false) String title,
                        @Parameter(hidden = true) @PageableDefault(size = 20) Pageable pageable) {
                /*
                 * The repository method is findAll(Pageable), provided by JpaRepository (Spring
                 * Data JPA; it comes from PagingAndSortingRepository).
                 * It translates Pageable into SQL LIMIT / OFFSET, plus ORDER BY when sort is
                 * present, and a COUNT query for totalElements.
                 * 
                 * Page is the response (the metadata)
                 * The return type is Page<AlbumDTO>, not List<AlbumDTO>. Jackson serializes a
                 * Spring Data Page as:
                 * content — this slice
                 * totalElements, totalPages
                 * number, size, first, last
                 * a nested echo of the Pageable you sent
                 * 
                 * Pageable in, Page out
                 * Note Spring does not, by default, constrain size requests.
                 * Constrain page sizes to prevent excessive resource consumption.
                 * In application.properties:
                 * spring.data.web.pageable.default-page-size=20
                 * spring.data.web.pageable.max-page-size=100
                 * Spring silently reduces requests exceeding the maximum to 100.
                 * Mine currently is limited to 25
                 */
                return albumService.getAllAlbums(title, pageable);
        }

        /**
         * Paged query Record: album id, title, artist name, and track count.
         * Mapped before {@code /{albumId}} so {@code summaries} is not treated as an
         * id.
         */
        @GetMapping("/summaries")
        @Operation(summary = "List album summaries (paged, with artist name and track count)", description = """
                        Returns a Spring Data Page of AlbumSummary (not AlbumDTO).
                        Each row includes artistName from a join and trackCount from an aggregate.
                        All query parameters are optional. Omit them for page 0, size 20.
                        artistName is a case-insensitive contains filter on the joined artist; totalElements is then the match count of albums.
                        sort must be an Album field (title, albumId), not artistName or trackCount.
                        """)
        @Parameters({
                        @Parameter(name = "page", in = ParameterIn.QUERY, required = false, description = "0-based page index. Default 0.", schema = @Schema(type = "integer", defaultValue = "0", example = "0")),
                        @Parameter(name = "size", in = ParameterIn.QUERY, required = false, description = "Page size. Default 20.", schema = @Schema(type = "integer", defaultValue = "20", example = "20")),
                        @Parameter(name = "sort", in = ParameterIn.QUERY, required = false, description = "Album property: title or albumId. artistName is not an Album field. "
                                        + "Do not send the type placeholder string.", schema = @Schema(type = "string", example = "title")),
                        @Parameter(name = "artistName", in = ParameterIn.QUERY, required = false, description = "Optional case-insensitive contains filter on artist name. "
                                        + "When omitted, the full catalog is paged. "
                                        + "totalElements is the number of matching albums, not the full catalog.", schema = @Schema(type = "string", example = "ac/dc"))
        })
        /*
         * Uses the same pageable wiring. artistName is a filter, not a sort key.
         */
        public Page<AlbumSummary> getAlbumSummaries(
                        @RequestParam(required = false) String artistName,
                        @Parameter(hidden = true) @PageableDefault(size = 20) Pageable pageable) {
                return albumService.getAlbumSummaries(artistName, pageable);
        }

        /**
         * Retrieve an album by its unique identifier.
         *
         * @param albumId the ID of the album to retrieve
         * @return the album DTO if found, or 404 Not Found otherwise
         */
        @GetMapping("/{albumId}")
        public ResponseEntity<AlbumDTO> getAlbumById(@PathVariable Integer albumId) {
                AlbumDTO albumDTO = albumService.getAlbumById(albumId);
                return albumDTO != null ? ResponseEntity.ok(albumDTO) : ResponseEntity.notFound().build();
        }

        /**
         * Create a new album.
         *
         * @param albumDTO the album data to create
         * @return the created album DTO with generated ID
         */
        @PostMapping
        @ResponseStatus(HttpStatus.CREATED)
        public AlbumDTO createAlbum(@RequestBody AlbumDTO albumDTO) {
                return albumService.createAlbum(albumDTO);
        }

        /**
         * Update an existing album.
         *
         * @param albumId  the ID of the album to update
         * @param albumDTO the album data to apply
         * @return the updated album DTO if found, or 404 Not Found otherwise
         */
        @PutMapping("/{albumId}")
        public ResponseEntity<AlbumDTO> updateAlbum(@PathVariable Integer albumId, @RequestBody AlbumDTO albumDTO) {
                AlbumDTO updatedAlbum = albumService.updateAlbum(albumId, albumDTO);
                return updatedAlbum != null ? ResponseEntity.ok(updatedAlbum) : ResponseEntity.notFound().build();
        }

        /**
         * Delete an album by its ID.
         *
         * @param albumId the ID of the album to delete
         * @return 204 No Content when deleted, or 404 Not Found if missing
         */
        @DeleteMapping("/{albumId}")
        public ResponseEntity<Void> deleteAlbum(@PathVariable Integer albumId) {
                if (albumService.deleteAlbum(albumId)) {
                        return ResponseEntity.noContent().build();
                }
                return ResponseEntity.notFound().build();
        }
}
