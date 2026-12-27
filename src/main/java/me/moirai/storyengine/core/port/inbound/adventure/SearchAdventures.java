package me.moirai.storyengine.core.port.inbound.adventure;

import es.thalesalv.commons.cqs.query.Query;
import es.thalesalv.commons.psqlutils.PaginatedResult;
import es.thalesalv.commons.psqlutils.SortDirection;
import me.moirai.storyengine.common.enums.SearchView;

public record SearchAdventures(
        String name,
        String worldName,
        String model,
        String moderation,
        SearchView view,
        AdventureSortField sortingField,
        SortDirection direction,
        Integer page,
        Integer size,
        Long requesterId)
        implements Query<PaginatedResult<AdventureSummary>> {
}
