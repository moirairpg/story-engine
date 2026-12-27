package me.moirai.storyengine.core.application.query.adventure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import es.thalesalv.commons.psqlutils.PaginatedResult;
import me.moirai.storyengine.common.enums.SearchView;
import me.moirai.storyengine.core.port.inbound.adventure.SearchAdventures;
import me.moirai.storyengine.core.port.outbound.adventure.AdventureSearchReader;
import me.moirai.storyengine.core.port.outbound.adventure.AdventureSearchRow;
import me.moirai.storyengine.core.port.outbound.storage.StoragePort;

@ExtendWith(MockitoExtension.class)
public class SearchAdventuresHandlerTest {

    @Mock
    private AdventureSearchReader reader;

    @Mock
    private StoragePort storagePort;

    @InjectMocks
    private SearchAdventuresHandler handler;

    @Test
    public void searchAdventures_whenValidRequest_thenReturnResults() {

        // Given
        var query = new SearchAdventures(
                null,
                null,
                null,
                null,
                SearchView.MY_STUFF,
                null,
                null,
                1,
                2,
                1L);

        var expectedResult = PaginatedResult.<AdventureSearchRow>of(List.of(), 0L, 1, 2);

        when(reader.search(any(SearchAdventures.class))).thenReturn(expectedResult);

        // When
        var result = handler.execute(query);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.page()).isEqualTo(expectedResult.page());
        assertThat(result.items()).isEqualTo(expectedResult.items());
    }

    @Test
    public void searchAdventures_whenUserHasOwnerPermission_thenCanWriteIsTrue() {

        // Given
        var query = new SearchAdventures(
                null, null, null, null,
                SearchView.MY_STUFF, null, null, 1, 2, 1L);

        var row = new AdventureSearchRow(
                UUID.randomUUID(), "name", "desc", "world", "Aria", "PUBLIC", Instant.now(), null, "OWNER", null, null);

        when(reader.search(any(SearchAdventures.class)))
                .thenReturn(PaginatedResult.of(List.of(row), 1L, 1, 2));

        // When
        var result = handler.execute(query);

        // Then
        assertThat(result.data()).hasSize(1);
        assertThat(result.data().get(0).canWrite()).isTrue();
    }

    @Test
    public void searchAdventures_whenUserHasReadPermission_thenCanWriteIsFalse() {

        // Given
        var query = new SearchAdventures(
                null, null, null, null,
                SearchView.EXPLORE, null, null, 1, 2, null);

        var row = new AdventureSearchRow(
                UUID.randomUUID(), "name", "desc", "world", "Aria", "PUBLIC", Instant.now(), null, "READ", null, null);

        when(reader.search(any(SearchAdventures.class)))
                .thenReturn(PaginatedResult.of(List.of(row), 1L, 1, 2));

        // When
        var result = handler.execute(query);

        // Then
        assertThat(result.data()).hasSize(1);
        assertThat(result.data().get(0).canWrite()).isFalse();
    }

    @Test
    public void searchAdventures_whenUserHasNoPermission_thenCanWriteIsFalse() {

        // Given
        var query = new SearchAdventures(
                null, null, null, null,
                SearchView.EXPLORE, null, null, 1, 2, null);

        var row = new AdventureSearchRow(
                UUID.randomUUID(), "name", "desc", "world", "Aria", "PUBLIC", Instant.now(), null, null, null, null);

        when(reader.search(any(SearchAdventures.class)))
                .thenReturn(PaginatedResult.of(List.of(row), 1L, 1, 2));

        // When
        var result = handler.execute(query);

        // Then
        assertThat(result.data()).hasSize(1);
        assertThat(result.data().get(0).canWrite()).isFalse();
    }

    @Test
    public void shouldReturnTheSavedImagePositionWhenTheAdventureHasOne() {

        // Given
        var query = new SearchAdventures(
                null, null, null, null,
                SearchView.MY_STUFF, null, null, 1, 2, 1L);

        var row = new AdventureSearchRow(
                UUID.randomUUID(), "name", "desc", "world", "Aria", "PUBLIC", Instant.now(), null, "OWNER", 0.3, 0.7);

        when(reader.search(any(SearchAdventures.class)))
                .thenReturn(PaginatedResult.of(List.of(row), 1L, 1, 2));

        // When
        var result = handler.execute(query);

        // Then
        assertThat(result.data()).hasSize(1);
        assertThat(result.data().get(0).uiImagePositionX()).isEqualTo(0.3);
        assertThat(result.data().get(0).uiImagePositionY()).isEqualTo(0.7);
    }

    @Test
    public void shouldReturnNoImagePositionWhenTheAdventureHasNoneSaved() {

        // Given
        var query = new SearchAdventures(
                null, null, null, null,
                SearchView.MY_STUFF, null, null, 1, 2, 1L);

        var row = new AdventureSearchRow(
                UUID.randomUUID(), "name", "desc", "world", "Aria", "PUBLIC", Instant.now(), null, "OWNER", null, null);

        when(reader.search(any(SearchAdventures.class)))
                .thenReturn(PaginatedResult.of(List.of(row), 1L, 1, 2));

        // When
        var result = handler.execute(query);

        // Then
        assertThat(result.data()).hasSize(1);
        assertThat(result.data().get(0).uiImagePositionX()).isNull();
        assertThat(result.data().get(0).uiImagePositionY()).isNull();
    }
}
