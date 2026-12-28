package me.moirai.storyengine.core.port.inbound.character;

import java.util.UUID;

import es.thalesalv.commons.cqs.command.Command;

public record RemovePlayerCharacterImage(UUID characterId) implements Command<Void> {
}