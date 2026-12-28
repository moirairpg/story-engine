package me.moirai.storyengine.core.port.inbound.adventure;

import java.util.UUID;

import es.thalesalv.commons.cqs.query.Query;

public record GetAdventureLorebookEntryById(
        UUID entryId,
        UUID adventureId)
        implements Query<AdventureLorebookEntryDetails> {
}
