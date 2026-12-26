package me.moirai.storyengine.core.port.inbound.adventure;

import java.util.UUID;

import es.thalesalv.commons.cqs.command.Command;

public record RemoveCharacterFromAdventure(
        UUID adventureId,
        UUID playerCharacterId,
        Long requesterId)
        implements Command<Void> {
}
