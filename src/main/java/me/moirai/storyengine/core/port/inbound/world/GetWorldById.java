package me.moirai.storyengine.core.port.inbound.world;

import java.util.UUID;

import es.thalesalv.commons.cqs.query.Query;

public record GetWorldById(
        UUID worldId,
        UUID requesterId)
        implements Query<WorldDetails> {
}
