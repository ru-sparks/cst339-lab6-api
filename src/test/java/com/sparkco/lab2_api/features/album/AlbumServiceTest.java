package com.sparkco.lab2_api.features.album;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

/**
 * Lab 6 Branch 6: filters and the summary query run in the repository, not after {@code findAll()}.
 */
@ExtendWith(MockitoExtension.class)
class AlbumServiceTest {

    @Mock
    private AlbumRepository albumRepository;

    @InjectMocks
    private AlbumService albumService;

    @Test
    void getAllAlbums_pagesThroughRepository() {
        Pageable pageable = PageRequest.of(0, 20);
        Album album = new Album("For Those About To Rock We Salute You", 1);
        album.setAlbumId(1);
        when(albumRepository.findAll(pageable))
                .thenReturn(new PageImpl<>(List.of(album), pageable, 372));

        Page<AlbumDTO> result = albumService.getAllAlbums(null, pageable);

        assertEquals(1, result.getContent().size());
        assertEquals(372, result.getTotalElements());
        assertEquals("For Those About To Rock We Salute You", result.getContent().get(0).title());
        verify(albumRepository).findAll(pageable);
        verify(albumRepository, never()).findAll();
        verify(albumRepository, never()).findByTitleContainingIgnoreCase(anyString(), any());
    }

    @Test
    void getAllAlbums_whenTitlePresent_filtersInRepository() {
        Pageable pageable = PageRequest.of(0, 20);
        Album album = new Album("Greatest Hits", 1);
        album.setAlbumId(1);
        when(albumRepository.findByTitleContainingIgnoreCase("greatest", pageable))
                .thenReturn(new PageImpl<>(List.of(album), PageRequest.of(0, 1), 4));

        Page<AlbumDTO> result = albumService.getAllAlbums("greatest", pageable);

        assertEquals(1, result.getContent().size());
        assertEquals(4, result.getTotalElements());
        assertEquals("Greatest Hits", result.getContent().get(0).title());
        verify(albumRepository).findByTitleContainingIgnoreCase("greatest", pageable);
        verify(albumRepository, never()).findAll();
        verify(albumRepository, never()).findAll(pageable);
    }

    @Test
    void getAllAlbums_whenTitleBlank_pagesUnfiltered() {
        Pageable pageable = PageRequest.of(0, 20);
        when(albumRepository.findAll(pageable))
                .thenReturn(new PageImpl<>(List.of(), pageable, 347));

        albumService.getAllAlbums("  ", pageable);

        verify(albumRepository).findAll(pageable);
        verify(albumRepository, never()).findByTitleContainingIgnoreCase(anyString(), any());
    }

    @Test
    void getAlbumSummaries_usesJoinQueryNotFindAll() {
        Pageable pageable = PageRequest.of(0, 20);
        AlbumSummary summary = new AlbumSummary(1, "For Those About To Rock We Salute You", "AC/DC", 10);
        when(albumRepository.findSummaries(pageable))
                .thenReturn(new PageImpl<>(List.of(summary), pageable, 347));

        Page<AlbumSummary> result = albumService.getAlbumSummaries(null, pageable);

        assertEquals("AC/DC", result.getContent().get(0).artistName());
        assertEquals(10, result.getContent().get(0).trackCount());
        assertEquals(347, result.getTotalElements());
        verify(albumRepository).findSummaries(pageable);
        verify(albumRepository, never()).findAll();
        verify(albumRepository, never()).findAll(pageable);
        verify(albumRepository, never()).findSummariesByArtistNameContainingIgnoreCase(anyString(), any());
    }

    @Test
    void getAlbumSummaries_whenArtistNamePresent_filtersInRepository() {
        Pageable pageable = PageRequest.of(0, 20);
        AlbumSummary summary = new AlbumSummary(1, "For Those About To Rock We Salute You", "AC/DC", 10);
        when(albumRepository.findSummariesByArtistNameContainingIgnoreCase("ac/dc", pageable))
                .thenReturn(new PageImpl<>(List.of(summary), PageRequest.of(0, 1), 2));

        Page<AlbumSummary> result = albumService.getAlbumSummaries("ac/dc", pageable);

        assertEquals("AC/DC", result.getContent().get(0).artistName());
        assertEquals(10, result.getContent().get(0).trackCount());
        assertEquals(2, result.getTotalElements());
        verify(albumRepository).findSummariesByArtistNameContainingIgnoreCase("ac/dc", pageable);
        verify(albumRepository, never()).findSummaries(pageable);
    }

    @Test
    void getAlbumSummaries_whenArtistNameBlank_pagesUnfiltered() {
        Pageable pageable = PageRequest.of(0, 20);
        when(albumRepository.findSummaries(pageable))
                .thenReturn(new PageImpl<>(List.of(), pageable, 347));

        albumService.getAlbumSummaries("  ", pageable);

        verify(albumRepository).findSummaries(pageable);
        verify(albumRepository, never()).findSummariesByArtistNameContainingIgnoreCase(anyString(), any());
    }
}
