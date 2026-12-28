package me.moirai.storyengine.core.port.inbound.character;

import java.util.UUID;

import es.thalesalv.commons.cqs.query.Query;

public record GetPlayerCharacterById(
        UUID characterId,
        String requesterUsername)
        implements Query<PlayerCharacterDetails> {
}