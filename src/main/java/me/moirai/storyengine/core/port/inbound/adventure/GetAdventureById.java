package me.moirai.storyengine.core.port.inbound.adventure;

import java.util.UUID;

import es.thalesalv.commons.cqs.query.Query;

public record GetAdventureById(
        UUID adventureId,
        UUID requesterId)
        implements Query<AdventureDetails> {
}
