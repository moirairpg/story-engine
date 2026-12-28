package me.moirai.storyengine.core.port.inbound.world;

import java.util.UUID;

import es.thalesalv.commons.cqs.query.Query;

public record GetWorldLorebookEntryById(
        UUID entryId,
        UUID worldId)
        implements Query<WorldLorebookEntryDetails> {
}
