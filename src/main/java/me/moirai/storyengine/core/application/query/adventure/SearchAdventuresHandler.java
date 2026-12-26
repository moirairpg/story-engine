package me.moirai.storyengine.core.application.query.adventure;

import es.thalesalv.commons.cqs.annotation.QueryHandler;
import es.thalesalv.commons.cqs.query.AbstractQueryHandler;
import me.moirai.storyengine.common.dto.PaginatedResult;
import me.moirai.storyengine.common.enums.PermissionLevel;
import me.moirai.storyengine.core.port.inbound.adventure.AdventureSummary;
import me.moirai.storyengine.core.port.inbound.adventure.SearchAdventures;
import me.moirai.storyengine.core.port.outbound.adventure.AdventureSearchReader;
import me.moirai.storyengine.core.port.outbound.storage.StoragePort;

@QueryHandler
public class SearchAdventuresHandler extends AbstractQueryHandler<SearchAdventures, PaginatedResult<AdventureSummary>> {

    private final AdventureSearchReader reader;
    private final StoragePort storagePort;

    public SearchAdventuresHandler(
            AdventureSearchReader reader,
            StoragePort storagePort) {

        this.reader = reader;
        this.storagePort = storagePort;
    }

    @Override
    public PaginatedResult<AdventureSummary> execute(SearchAdventures query) {

        var rows = reader.search(query);

        var summaries = rows.data().stream()
                .map(row -> {
                    var canWrite = PermissionLevel.WRITE.name().equals(row.userPermission())
                            || PermissionLevel.OWNER.name().equals(row.userPermission());

                    return new AdventureSummary(
                            row.id(),
                            row.name(),
                            row.description(),
                            row.worldName(),
                            row.narratorName(),
                            row.visibility(),
                            row.creationDate(),
                            storagePort.resolveUrl(row.imageKey()),
                            canWrite,
                            row.uiImagePositionX(),
                            row.uiImagePositionY());
                })
                .toList();

        return new PaginatedResult<>(summaries, rows.items(), rows.totalItems(), rows.page(), rows.totalPages());
    }
}
