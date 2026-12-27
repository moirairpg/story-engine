package me.moirai.storyengine.core.port.inbound.adventure;

import java.util.UUID;

import es.thalesalv.commons.cqs.query.Query;
import es.thalesalv.commons.psqlutils.PaginatedResult;
import es.thalesalv.commons.psqlutils.SortDirection;
import me.moirai.storyengine.core.port.inbound.LorebookEntrySummary;

public record SearchAdventureLorebookEntries(
        UUID adventureId,
        String name,
        AdventureLorebookSortField sortingField,
        SortDirection direction,
        Integer page,
        Integer size)
        implements Query<PaginatedResult<LorebookEntrySummary>> {
}
