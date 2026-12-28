package me.moirai.storyengine.core.port.inbound.world;

import es.thalesalv.commons.cqs.query.Query;
import es.thalesalv.commons.psqlutils.PaginatedResult;
import es.thalesalv.commons.psqlutils.SortDirection;
import me.moirai.storyengine.common.enums.SearchView;

public record SearchWorlds(
        String name,
        SearchView view,
        WorldSortField sortingField,
        SortDirection direction,
        Integer page,
        Integer size,
        Long requesterId)
        implements Query<PaginatedResult<WorldSummary>> {
}
