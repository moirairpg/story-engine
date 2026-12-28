package me.moirai.storyengine.core.port.outbound.adventure;

import es.thalesalv.commons.psqlutils.PaginatedResult;
import me.moirai.storyengine.core.port.inbound.adventure.SearchAdventures;

public interface AdventureSearchReader {

    PaginatedResult<AdventureSearchRow> search(SearchAdventures query);
}
