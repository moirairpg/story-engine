package me.moirai.storyengine.core.port.outbound.world;

import es.thalesalv.commons.psqlutils.PaginatedResult;
import me.moirai.storyengine.core.port.inbound.world.SearchWorlds;

public interface WorldSearchReader {

    PaginatedResult<WorldSearchRow> search(SearchWorlds query);
}
