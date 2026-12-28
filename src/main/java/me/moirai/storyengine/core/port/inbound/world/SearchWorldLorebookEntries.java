package me.moirai.storyengine.core.port.inbound.world;

import java.util.UUID;

import es.thalesalv.commons.cqs.query.Query;
import es.thalesalv.commons.psqlutils.PaginatedResult;
import es.thalesalv.commons.psqlutils.SortDirection;
import me.moirai.storyengine.core.port.inbound.LorebookEntrySummary;

public record SearchWorldLorebookEntries(
        UUID worldId,
        String name,
        WorldLorebookSortField sortingField,
        SortDirection direction,
        Integer page,
        Integer size)
        implements Query<PaginatedResult<LorebookEntrySummary>> {
}
