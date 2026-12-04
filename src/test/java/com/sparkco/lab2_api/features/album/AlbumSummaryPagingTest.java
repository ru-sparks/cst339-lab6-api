package com.sparkco.lab2_api.features.album;

import java.util.List;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.mockito.ArgumentCaptor;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.sparkco.lab2_api.features.user.SecurityConfig;
import com.sparkco.lab2_api.features.user.UserRepository;

/**
 * Lab 6 Branch 6: query endpoint contract.
 * {@code getSummaries_returnsPagedQueryRecordWithArtistNameAndTrackCount} — paging, artist name, trackCount.
 * {@code getSummaries_forwardsArtistNameFilter} / {@code getSummaries_artistNameFilterWithNoMatches_returnsEmptyPage}
 * — filter match and miss. Not {@code AlbumDTO}; no {@code artistId} or track list.
 */
@WebMvcTest(controllers = AlbumController.class)
@Import(SecurityConfig.class)
class AlbumSummaryPagingTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AlbumService albumService;

    @MockitoBean
    private UserRepository userRepository;

    @Test
    @WithMockUser(username = "alice", authorities = "USER")
    void getSummaries_returnsPagedQueryRecordWithArtistNameAndTrackCount() throws Exception {
        when(albumService.getAlbumSummaries(nullable(String.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(
                        List.of(new AlbumSummary(1, "For Those About To Rock We Salute You", "AC/DC", 10)),
                        PageRequest.of(0, 20), 347));

        mockMvc.perform(get("/api/albums/summaries"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].albumId").value(1))
                .andExpect(jsonPath("$.content[0].title").value("For Those About To Rock We Salute You"))
                .andExpect(jsonPath("$.content[0].artistName").value("AC/DC"))
                .andExpect(jsonPath("$.content[0].trackCount").value(10))
                .andExpect(jsonPath("$.content[0].artistId").doesNotExist())
                .andExpect(jsonPath("$.content[0].tracks").doesNotExist())
                .andExpect(jsonPath("$.totalElements").value(347))
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.number").value(0));

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(albumService).getAlbumSummaries(nullable(String.class), pageableCaptor.capture());
        assertEquals(0, pageableCaptor.getValue().getPageNumber());
        assertEquals(20, pageableCaptor.getValue().getPageSize());
    }

    @Test
    @WithMockUser(username = "alice", authorities = "USER")
    void getSummaries_isNotCapturedByAlbumIdPath() throws Exception {
        when(albumService.getAlbumSummaries(nullable(String.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 20), 347));

        mockMvc.perform(get("/api/albums/summaries").param("page", "0").param("size", "20"))
                .andExpect(status().isOk());

        verify(albumService).getAlbumSummaries(nullable(String.class), any(Pageable.class));
    }

    @Test
    @WithMockUser(username = "alice", authorities = "USER")
    void getSummaries_forwardsArtistNameFilter() throws Exception {
        when(albumService.getAlbumSummaries(eq("ac/dc"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(
                        List.of(new AlbumSummary(1, "For Those About To Rock We Salute You", "AC/DC", 10)),
                        PageRequest.of(0, 1), 2));

        mockMvc.perform(get("/api/albums/summaries").param("artistName", "ac/dc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].artistName").value("AC/DC"))
                .andExpect(jsonPath("$.content[0].trackCount").value(10))
                .andExpect(jsonPath("$.totalElements").value(2));

        verify(albumService).getAlbumSummaries(eq("ac/dc"), any(Pageable.class));
    }

    @Test
    @WithMockUser(username = "alice", authorities = "USER")
    void getSummaries_artistNameFilterWithNoMatches_returnsEmptyPage() throws Exception {
        when(albumService.getAlbumSummaries(eq("zzzz"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 20), 0));

        mockMvc.perform(get("/api/albums/summaries").param("artistName", "zzzz"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(0))
                .andExpect(jsonPath("$.totalElements").value(0))
                .andExpect(jsonPath("$.empty").value(true));
    }
}
